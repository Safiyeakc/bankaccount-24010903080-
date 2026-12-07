package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Aylık faiz uygulama adımları (faiz_hesaplama.feature). Formül: GEREKSINIMLER R-8.2 ... R-8.5.
 */
public class FaizAdimlari {

    private static final double TOLERANS = 0.001;

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    @When("hesaba aylık faiz uygulanması istenir")
    public void aylikFaizUygulanmasiIstenir() {
        baglam.bakiyeleriKaydet(accountService);
        String hesapNo = baglam.getHesapNo();
        baglam.dene(() -> accountService.calculateInterest(hesapNo));
    }

    @Then("faiz kaydının tutarı {double} TL olmalı")
    public void faizKaydininTutariOlmali(double beklenen) {
        Transaction faizKaydi = accountService.getTransactionHistory(baglam.getHesapNo()).stream()
                .filter(t -> t.getType() == TransactionType.INTEREST && t.getStatus() == TransactionStatus.SUCCESS)
                .findFirst()
                .orElse(null);
        assertNotNull(faizKaydi, "Başarılı INTEREST kaydı bulunamadı");
        assertEquals(beklenen, faizKaydi.getAmount(), TOLERANS);
    }
}
