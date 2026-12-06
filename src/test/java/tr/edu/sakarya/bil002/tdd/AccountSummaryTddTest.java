package tr.edu.sakarya.bil002.tdd;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * TDD (Bölüm 5.3): GET /api/accounts/{no}/summary özelliği.
 * Özet kuralları: toplam yatırılan ve toplam çekilen yalnızca SUCCESS DEPOSIT / WITHDRAWAL işlemlerinden,
 * işlem sayısı ise hesabın tüm SUCCESS işlemlerinden (transfer ve faiz dahil) hesaplanır.
 * Her test yeni bir hesap açar; sabit hesap numarasına güvenmez.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountSummaryTddTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    private String hesapAc(double bakiye) {
        return accountService.createAccount("TDD Kullanici", "STANDARD", bakiye).getAccountNumber();
    }

    private void islemYap(String hesapNo, String islem, double tutar) throws Exception {
        mockMvc.perform(post("/api/accounts/" + hesapNo + "/" + islem)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":" + tutar + "}"))
                .andExpect(status().isOk());
    }

    @Test
    void summary_islemsizHesap_sifirDegerlerDonmeli() throws Exception {
        String hesapNo = hesapAc(0.0);

        mockMvc.perform(get("/api/accounts/" + hesapNo + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(hesapNo))
                .andExpect(jsonPath("$.totalDeposited").value(0.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(0.0))
                .andExpect(jsonPath("$.transactionCount").value(0));
    }

    @Test
    void summary_yatirmaVeCekme_toplamlarDogruDonmeli() throws Exception {
        String hesapNo = hesapAc(0.0);
        islemYap(hesapNo, "deposit", 1000.0);
        islemYap(hesapNo, "deposit", 500.0);
        islemYap(hesapNo, "withdraw", 200.0);

        mockMvc.perform(get("/api/accounts/" + hesapNo + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(1500.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(200.0))
                .andExpect(jsonPath("$.transactionCount").value(3));
    }

    @Test
    void summary_transfer_yatirilanVeCekilenToplamaDahilOlmamali() throws Exception {
        String kaynak = hesapAc(0.0);
        String hedef = hesapAc(0.0);
        islemYap(kaynak, "deposit", 1000.0);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccount\":\"" + kaynak + "\",\"toAccount\":\"" + hedef
                                + "\",\"amount\":300.0}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/accounts/" + kaynak + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(1000.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(0.0))
                .andExpect(jsonPath("$.transactionCount").value(2));

        mockMvc.perform(get("/api/accounts/" + hedef + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(0.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(0.0))
                .andExpect(jsonPath("$.transactionCount").value(1));
    }

    @Test
    void summary_baskaHesabinIslemleri_ozeteKarismamali() throws Exception {
        String hesapA = hesapAc(0.0);
        String hesapB = hesapAc(0.0);
        islemYap(hesapA, "deposit", 700.0);
        islemYap(hesapB, "deposit", 50.0);

        mockMvc.perform(get("/api/accounts/" + hesapA + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(700.0))
                .andExpect(jsonPath("$.transactionCount").value(1));
    }

    @Test
    void summary_dondurulmusHesap_sorgulanabilmeli() throws Exception {
        String hesapNo = hesapAc(0.0);
        islemYap(hesapNo, "deposit", 100.0);
        mockMvc.perform(post("/api/accounts/" + hesapNo + "/freeze")).andExpect(status().isOk());

        mockMvc.perform(get("/api/accounts/" + hesapNo + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(100.0))
                .andExpect(jsonPath("$.transactionCount").value(1));
    }

    @Test
    void summary_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/0000000000/summary"))
                .andExpect(status().isNotFound());
    }
}