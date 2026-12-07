package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Hesaplar arası transfer adımları (para_transferi.feature).
 * "Birinci hesap" her zaman gönderen hesaptır ve SenaryoBaglami.hesapNo ile tutulur;
 * "ikinci hesap" alıcıdır ve SenaryoBaglami.ikinciHesapNo ile tutulur.
 */
public class ParaTransferiAdimlari {

    private static final double TOLERANS = 0.001;
    private static final String OLMAYAN_HESAP_NO = "0000000000";

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    // ---------- Given ----------

    @Given("bakiyesi {double} TL olan ikinci bir hesap mevcut")
    public void ikinciHesapMevcut(double bakiye) {
        Account hesap = accountService.createAccount("İkinci Müşteri", "STANDARD", bakiye);
        baglam.setIkinciHesapNo(hesap.getAccountNumber());
    }

    @Given("ikinci hesap dondurulmuş")
    public void ikinciHesapDondurulmus() {
        accountService.freezeAccount(baglam.getIkinciHesapNo());
    }

    @Given("ikinci hesap kapatılmış")
    public void ikinciHesapKapatilmis() {
        accountService.closeAccount(baglam.getIkinciHesapNo());
    }

    // ---------- When ----------

    @When("birinci hesaptan ikinci hesaba {double} TL aktarılır")
    public void ikinciHesabaAktarilir(double tutar) {
        accountService.transfer(baglam.getHesapNo(), baglam.getIkinciHesapNo(), tutar);
    }

    @When("birinci hesaptan ikinci hesaba {double} TL aktarılmaya çalışılır")
    public void ikinciHesabaAktarilmayaCalisilir(double tutar) {
        baglam.bakiyeleriKaydet(accountService);
        String gonderen = baglam.getHesapNo();
        String alici = baglam.getIkinciHesapNo();
        baglam.dene(() -> accountService.transfer(gonderen, alici, tutar));
    }

    @When("birinci hesaptan kendi hesabına {double} TL aktarılmaya çalışılır")
    public void kendiHesabinaAktarilmayaCalisilir(double tutar) {
        baglam.bakiyeleriKaydet(accountService);
        String hesapNo = baglam.getHesapNo();
        baglam.dene(() -> accountService.transfer(hesapNo, hesapNo, tutar));
    }

    @When("birinci hesaptan sistemde olmayan bir hesaba {double} TL aktarılmaya çalışılır")
    public void olmayanHesabaAktarilmayaCalisilir(double tutar) {
        baglam.bakiyeleriKaydet(accountService);
        String gonderen = baglam.getHesapNo();
        baglam.dene(() -> accountService.transfer(gonderen, OLMAYAN_HESAP_NO, tutar));
    }

    // ---------- Then ----------

    @Then("birinci hesabın bakiyesi {double} TL olmalı")
    public void birinciHesapBakiyesiOlmali(double beklenen) {
        assertEquals(beklenen, accountService.getAccount(baglam.getHesapNo()).getBalance(), TOLERANS);
    }

    @Then("ikinci hesabın bakiyesi {double} TL olmalı")
    public void ikinciHesapBakiyesiOlmali(double beklenen) {
        assertEquals(beklenen, accountService.getAccount(baglam.getIkinciHesapNo()).getBalance(), TOLERANS);
    }

    @Then("bakiyeler değişmemeli")
    public void bakiyelerDegismemeli() {
        double birinci = accountService.getAccount(baglam.getHesapNo()).getBalance();
        assertEquals(baglam.getOncekiBakiye(), birinci, TOLERANS, "Birinci hesabın bakiyesi değişmemeliydi");
        if (baglam.getIkinciHesapNo() != null) {
            double ikinci = accountService.getAccount(baglam.getIkinciHesapNo()).getBalance();
            assertEquals(baglam.getOncekiIkinciBakiye(), ikinci, TOLERANS, "İkinci hesabın bakiyesi değişmemeliydi");
        }
    }

    @Then("her iki hesapta da TRANSFER kaydı bulunmalı")
    public void herIkiHesaptaTransferKaydiBulunmali() {
        for (String hesapNo : new String[] {baglam.getHesapNo(), baglam.getIkinciHesapNo()}) {
            boolean varMi = accountService.getTransactionHistory(hesapNo).stream()
                    .anyMatch(t -> t.getType() == TransactionType.TRANSFER);
            assertTrue(varMi, hesapNo + " numaralı hesapta TRANSFER kaydı bulunamadı");
        }
    }
}
