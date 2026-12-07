package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Hesap durum geçişleri ve duruma bağlı yasak işlemler (hesap_durumu.feature).
 * Durum geçiş tablosu: docs/GEREKSINIMLER.md §4.2, izin verilen işlemler: §4.3.
 */
public class HesapDurumuAdimlari {

    private static final double DENEME_TUTARI = 100.0;

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    @When("hesap için {string} işlemi istenir")
    public void hesapIcinDurumIslemiIstenir(String olay) {
        baglam.bakiyeleriKaydet(accountService);
        String hesapNo = baglam.getHesapNo();
        switch (olay) {
            case "dondurma":
                baglam.dene(() -> accountService.freezeAccount(hesapNo));
                break;
            case "dondurmayı kaldırma":
                baglam.dene(() -> accountService.unfreezeAccount(hesapNo));
                break;
            case "kapatma":
                baglam.dene(() -> accountService.closeAccount(hesapNo));
                break;
            default:
                throw new IllegalArgumentException("Bilinmeyen durum işlemi: " + olay);
        }
    }

    @When("hesapta {string} işlemi denenir")
    public void hesaptaYasakIslemDenenir(String islem) {
        baglam.bakiyeleriKaydet(accountService);
        String hesapNo = baglam.getHesapNo();
        switch (islem) {
            case "para yatırma":
                baglam.dene(() -> accountService.deposit(hesapNo, DENEME_TUTARI));
                break;
            case "faiz uygulama":
                baglam.dene(() -> accountService.calculateInterest(hesapNo));
                break;
            case "transfer gönderme":
                Account alici = accountService.createAccount("Alıcı Müşteri", "STANDARD", 0.0);
                baglam.dene(() -> accountService.transfer(hesapNo, alici.getAccountNumber(), DENEME_TUTARI));
                break;
            default:
                throw new IllegalArgumentException("Bilinmeyen işlem: " + islem);
        }
    }

    @Then("işlem sonucu {string} olmalı")
    public void islemSonucuOlmali(String sonuc) {
        switch (sonuc) {
            case "başarılı":
                assertNull(baglam.getHata(), "İşlemin başarılı olması bekleniyordu ama hata alındı: " + baglam.getHata());
                break;
            case "reddedilir":
                assertNotNull(baglam.getHata(), "İşlemin reddedilmesi bekleniyordu ama başarılı oldu");
                assertTrue(baglam.getHata() instanceof InvalidAccountStateException,
                        "Beklenen hata: InvalidAccountStateException, gerçekleşen: "
                                + baglam.getHata().getClass().getSimpleName());
                break;
            default:
                throw new IllegalArgumentException("Bilinmeyen sonuç: " + sonuc);
        }
    }
}
