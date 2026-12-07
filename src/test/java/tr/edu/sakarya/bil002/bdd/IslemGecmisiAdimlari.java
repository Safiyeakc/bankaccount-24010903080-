package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * İşlem geçmişi sorgulama adımları (islem_gecmisi.feature). Kurallar: GEREKSINIMLER R-9.1 ... R-9.4 ve Bölüm 6.
 */
public class IslemGecmisiAdimlari {

    private static final String OLMAYAN_HESAP_NO = "0000000000";

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    @When("işlem geçmişi sorgulanır")
    public void islemGecmisiSorgulanir() {
        String hesapNo = baglam.getHesapNo();
        baglam.dene(() -> accountService.getTransactionHistory(hesapNo));
    }

    @When("sistemde olmayan bir hesabın işlem geçmişi sorgulanır")
    public void olmayanHesabinGecmisiSorgulanir() {
        baglam.dene(() -> accountService.getTransactionHistory(OLMAYAN_HESAP_NO));
    }

    @Then("işlem geçmişinde {int} kayıt bulunmalı")
    public void islemGecmisindeKayitSayisi(int beklenen) {
        assertEquals(beklenen, gecmis().size(), "İşlem geçmişindeki kayıt sayısı beklenenden farklı");
    }

    @Then("en yeni kayıt {word} tipinde olmalı")
    public void enYeniKayitTipi(String tip) {
        List<Transaction> kayitlar = gecmis();
        assertFalse(kayitlar.isEmpty(), "İşlem geçmişi boş");
        assertEquals(TransactionType.valueOf(tip), kayitlar.get(0).getType());
    }

    @Then("en eski kayıt {word} tipinde olmalı")
    public void enEskiKayitTipi(String tip) {
        List<Transaction> kayitlar = gecmis();
        assertFalse(kayitlar.isEmpty(), "İşlem geçmişi boş");
        assertEquals(TransactionType.valueOf(tip), kayitlar.get(kayitlar.size() - 1).getType());
    }

    @Then("işlem geçmişinde başarısız {word} kaydı bulunmalı")
    public void islemGecmisindeBasarisizKayitBulunmali(String tip) {
        TransactionType beklenenTip = TransactionType.valueOf(tip);
        boolean varMi = gecmis().stream()
                .anyMatch(t -> t.getType() == beklenenTip && t.getStatus() == TransactionStatus.FAILED);
        assertTrue(varMi, "İşlem geçmişinde FAILED durumunda " + tip + " kaydı bulunamadı");
    }

    private List<Transaction> gecmis() {
        return accountService.getTransactionHistory(baglam.getHesapNo());
    }
}
