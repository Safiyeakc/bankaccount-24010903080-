package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.hasSize;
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
 * Entegrasyon testleri (Bölüm 5.5): TransactionController (/api/transactions/...).
 * Her endpoint için en az bir başarılı ve bir hatalı istek vardır.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class TransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    private String hesapAc(double bakiye) {
        return accountService.createAccount("Transfer Kullanici", "STANDARD", bakiye).getAccountNumber();
    }

    private String transferGovdesi(String kaynak, String hedef, double tutar) {
        return "{\"fromAccount\":\"" + kaynak + "\",\"toAccount\":\"" + hedef + "\",\"amount\":" + tutar + "}";
    }

    private void transferIstegi(String govde, int beklenenKod) throws Exception {
        mockMvc.perform(post("/api/transactions/transfer").contentType(MediaType.APPLICATION_JSON).content(govde))
                .andExpect(status().is(beklenenKod));
    }

    // ---------- POST /api/transactions/transfer ----------

    @Test
    void transfer_gecerliIstek_200VeBakiyelerGuncellenmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(0.0);

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferGovdesi(kaynak, hedef, 250.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transfer başarılı"))
                .andExpect(jsonPath("$.fromAccount").value(kaynak))
                .andExpect(jsonPath("$.toAccount").value(hedef))
                .andExpect(jsonPath("$.amount").value(250.0));

        mockMvc.perform(get("/api/accounts/" + kaynak)).andExpect(jsonPath("$.balance").value(750.0));
        mockMvc.perform(get("/api/accounts/" + hedef)).andExpect(jsonPath("$.balance").value(250.0));
    }

    @Test
    void transfer_yetersizBakiye_422DonmeliVeBakiyeDegismemeli() throws Exception {
        String kaynak = hesapAc(100.0);
        String hedef = hesapAc(0.0);

        transferIstegi(transferGovdesi(kaynak, hedef, 500.0), 422);

        mockMvc.perform(get("/api/accounts/" + kaynak)).andExpect(jsonPath("$.balance").value(100.0));
        mockMvc.perform(get("/api/accounts/" + hedef)).andExpect(jsonPath("$.balance").value(0.0));
    }

    @Test
    void transfer_olmayanHedefHesap_404Donmeli() throws Exception {
        String kaynak = hesapAc(100.0);

        transferIstegi(transferGovdesi(kaynak, "0000000000", 10.0), 404);
    }

    @Test
    void transfer_dondurulmusKaynakHesap_409Donmeli() throws Exception {
        String kaynak = hesapAc(100.0);
        String hedef = hesapAc(0.0);
        accountService.freezeAccount(kaynak);

        transferIstegi(transferGovdesi(kaynak, hedef, 10.0), 409);
    }

    @Test
    void transfer_eksikAlan_400Donmeli() throws Exception {
        String kaynak = hesapAc(100.0);

        transferIstegi("{\"fromAccount\":\"" + kaynak + "\",\"amount\":10.0}", 400);
    }

    @Test
    void transfer_sifirTutar_400Donmeli() throws Exception {
        String kaynak = hesapAc(100.0);
        String hedef = hesapAc(0.0);

        transferIstegi(transferGovdesi(kaynak, hedef, 0.0), 400);
    }

    // ---------- GET /api/transactions/{no} ----------

    @Test
    void history_transferSonrasi_200VeTransferKaydiDonmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(0.0);
        transferIstegi(transferGovdesi(kaynak, hedef, 300.0), 200);

        mockMvc.perform(get("/api/transactions/" + kaynak))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("TRANSFER"))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[0].amount").value(300.0))
                .andExpect(jsonPath("$[0].balanceAfter").value(700.0));
    }

    @Test
    void history_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/transactions/0000000000"))
                .andExpect(status().isNotFound());
    }
}