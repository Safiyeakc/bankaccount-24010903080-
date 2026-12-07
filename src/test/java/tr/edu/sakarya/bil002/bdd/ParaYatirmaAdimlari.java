package tr.edu.sakarya.bil002.bdd;

import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Para yatırma işlemine ait When adımları (para_yatirma.feature ve ornek_senaryo.feature).
 * Hesap hazırlama ve ortak doğrulama adımları OrtakAdimlar sınıfındadır;
 * durum SenaryoBaglami üzerinden paylaşılır.
 */
public class ParaYatirmaAdimlari {

    private static final String OLMAYAN_HESAP_NO = "0000000000";

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    @When("hesaba {double} TL yatırılır")
    public void hesabaParaYatirilir(double tutar) {
        accountService.deposit(baglam.getHesapNo(), tutar);
    }

    @When("hesaba {double} TL yatırılmaya çalışılır")
    public void hesabaParaYatirilmayaCalisilir(double tutar) {
        baglam.bakiyeleriKaydet(accountService);
        String hesapNo = baglam.getHesapNo();
        baglam.dene(() -> accountService.deposit(hesapNo, tutar));
    }

    @When("sistemde olmayan bir hesaba {double} TL yatırılmaya çalışılır")
    public void olmayanHesabaParaYatirilmayaCalisilir(double tutar) {
        baglam.bakiyeleriKaydet(accountService);
        baglam.dene(() -> accountService.deposit(OLMAYAN_HESAP_NO, tutar));
    }
}
