package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Entegrasyon testleri (Bölüm 5.5): HTTP katmanından veritabanına kadar tüm akış.
 * Her endpoint için en az bir başarılı ve bir hatalı istek vardır. Beklenen kodlar: docs/API.md ve Gereksinimler §7.
 * Her test yeni bir hesap açar; sabit hesap numarasına güvenmez.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Entegrasyon Kullanici", tur, bakiye).getAccountNumber();
    }

    private void postJson(String yol, String govde, int beklenenKod) throws Exception {
        mockMvc.perform(post(yol).contentType(MediaType.APPLICATION_JSON).content(govde))
                .andExpect(status().is(beklenenKod));
    }

    // ---------- POST /api/accounts ----------

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"Ayşe Yılmaz\",\"accountType\":\"STANDARD\","
                                + "\"initialBalance\":1000.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber", matchesPattern("[1-9][0-9]{9}")))
                .andExpect(jsonPath("$.ownerName").value("Ayşe Yılmaz"))
                .andExpect(jsonPath("$.balance").value(1000.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.accountType").value("STANDARD"));
    }

    @Test
    void createAccount_bakiyeGonderilmezse_sifirBakiyeIleAcilmali() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"Ali Veli\",\"accountType\":\"PREMIUM\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(0.0));
    }

    @Test
    void createAccount_bosAd_400Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"\",\"accountType\":\"STANDARD\",\"initialBalance\":100.0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void createAccount_gecersizHesapTuru_400Donmeli() throws Exception {
        postJson("/api/accounts", "{\"ownerName\":\"Ali\",\"accountType\":\"GOLD\",\"initialBalance\":100.0}", 400);
    }

    @Test
    void createAccount_bozukJson_400Donmeli() throws Exception {
        postJson("/api/accounts", "{ozellikle-bozuk-json", 400);
    }

    // ---------- GET /api/accounts ----------

    @Test
    void getAllAccounts_acilanHesapListedeOlmali() throws Exception {
        String hesapNo = hesapAc("STANDARD", 100.0);

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].accountNumber", hasItem(hesapNo)));
    }

    // ---------- GET /api/accounts/{no} ----------

    @Test
    void getAccount_mevcutHesap_200Donmeli() throws Exception {
        String hesapNo = hesapAc("PREMIUM", 250.0);

        mockMvc.perform(get("/api/accounts/" + hesapNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(hesapNo))
                .andExpect(jsonPath("$.balance").value(250.0))
                .andExpect(jsonPath("$.accountType").value("PREMIUM"));
    }

    @Tag("hata")
    @Test
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        // R-10.2: Hesap mevcut değilse 404 Not Found dönmeli. Rapor: H-17
        mockMvc.perform(get("/api/accounts/0000000000"))
                .andExpect(status().isNotFound());
    }

    // ---------- POST /api/accounts/{no}/deposit ----------

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 100.0);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":500.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(hesapNo))
                .andExpect(jsonPath("$.balance").value(600.0));
    }

    @Test
    void deposit_olmayanHesap_404HataGovdesiIleDonmeli() throws Exception {
        mockMvc.perform(post("/api/accounts/0000000000/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.0}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.path").value("/api/accounts/0000000000/deposit"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void deposit_eksikTutar_400Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 100.0);

        postJson("/api/accounts/" + hesapNo + "/deposit", "{}", 400);
    }

    @Test
    void deposit_dondurulmusHesap_409Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(hesapNo);

        postJson("/api/accounts/" + hesapNo + "/deposit", "{\"amount\":50.0}", 409);
    }

    @Test
    void deposit_limitAsimi_422Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 0.0);

        postJson("/api/accounts/" + hesapNo + "/deposit", "{\"amount\":10000.01}", 422);
    }

    // ---------- POST /api/accounts/{no}/withdraw ----------

    @Test
    void withdraw_aktifHesap_200Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":200.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(800.0));
    }

    @Test
    void withdraw_yetersizBakiye_422Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 100.0);

        postJson("/api/accounts/" + hesapNo + "/withdraw", "{\"amount\":200.0}", 422);
    }

    @Test
    void withdraw_olmayanHesap_404Donmeli() throws Exception {
        postJson("/api/accounts/0000000000/withdraw", "{\"amount\":10.0}", 404);
    }

    // ---------- POST /api/accounts/{no}/freeze ----------

    @Test
    void freeze_aktifHesap_200VeFrozenDonmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 100.0);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/freeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"))
                .andExpect(jsonPath("$.balance").value(100.0));
    }

    @Test
    void freeze_kapaliHesap_409Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(hesapNo);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/freeze"))
                .andExpect(status().isConflict());
    }

    // ---------- POST /api/accounts/{no}/unfreeze ----------

    @Test
    void unfreeze_dondurulmusHesap_200VeActiveDonmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(hesapNo);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/unfreeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void unfreeze_aktifHesap_409Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 100.0);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/unfreeze"))
                .andExpect(status().isConflict());
    }

    // ---------- POST /api/accounts/{no}/close ----------

    @Test
    void close_sifirBakiyeliHesap_200VeClosedDonmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 0.0);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void close_zatenKapaliHesap_409Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(hesapNo);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/close"))
                .andExpect(status().isConflict());
    }

    // ---------- POST /api/accounts/{no}/interest ----------

    @Test
    void interest_aktifHesap_200Donmeli() throws Exception {
        // Faiz tutarının doğruluğu (H-04) kara/beyaz kutu testlerinde; burada yalnızca HTTP sözleşmesi doğrulanır.
        String hesapNo = hesapAc("STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/interest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.balance", greaterThanOrEqualTo(1000.0)));
    }

    @Test
    void interest_dondurulmusHesap_409Donmeli() throws Exception {
        String hesapNo = hesapAc("STANDARD", 1000.0);
        accountService.freezeAccount(hesapNo);

        mockMvc.perform(post("/api/accounts/" + hesapNo + "/interest"))
                .andExpect(status().isConflict());
    }

    // ---------- GET /api/accounts/{no}/transactions ----------

    @Test
    void transactions_islemSonrasi_200VeEnYeniIlkSirada() throws Exception {
        String hesapNo = hesapAc("STANDARD", 1000.0);
        postJson("/api/accounts/" + hesapNo + "/deposit", "{\"amount\":100.0}", 200);
        postJson("/api/accounts/" + hesapNo + "/withdraw", "{\"amount\":50.0}", 200);

        mockMvc.perform(get("/api/accounts/" + hesapNo + "/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].type").value("WITHDRAWAL"))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[0].balanceAfter").value(1050.0))
                .andExpect(jsonPath("$[1].type").value("DEPOSIT"));
    }

    @Test
    void transactions_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/0000000000/transactions"))
                .andExpect(status().isNotFound());
    }
}