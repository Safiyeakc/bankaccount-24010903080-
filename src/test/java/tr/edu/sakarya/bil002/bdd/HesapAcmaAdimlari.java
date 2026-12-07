package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Hesap açma adımları (hesap_acma.feature).
 * Başarılı açılışta oluşan hesabın numarası SenaryoBaglami içine yazılır; böylece ortak adımlar
 * ("bakiye ... olmalı", "işlem geçmişinde ... bulunmalı") açılan hesap üzerinde çalışır.
 */
public class HesapAcmaAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    @When("{string} adıyla {string} türünde {double} TL bakiyeli hesap açılmaya çalışılır")
    public void hesapAcilmayaCalisilir(String ad, String tur, double bakiye) {
        hesapAcmayiDene(ad, tur, bakiye);
    }

    @When("{string} adıyla {string} türünde başlangıç bakiyesi belirtilmeden hesap açılmaya çalışılır")
    public void bakiyesizHesapAcilmayaCalisilir(String ad, String tur) {
        hesapAcmayiDene(ad, tur, null);
    }

    @When("hesap sahibi adı belirtilmeden {string} türünde hesap açılmaya çalışılır")
    public void adsizHesapAcilmayaCalisilir(String tur) {
        hesapAcmayiDene(null, tur, 100.0);
    }

    @Then("hesap açılmış olmalı")
    public void hesapAcilmisOlmali() {
        assertNull(baglam.getHata(), "Hesabın açılması bekleniyordu ama hata alındı: " + baglam.getHata());
        assertNotNull(baglam.getHesapNo(), "Açılan hesabın numarası alınamadı");
    }

    @Then("hesap türü {string} olmalı")
    public void hesapTuruOlmali(String tur) {
        assertEquals(tur, accountService.getAccount(baglam.getHesapNo()).getAccountType());
    }

    @Then("hesap numarası 10 haneli olmalı ve sıfırla başlamamalı")
    public void hesapNumarasiBicimi() {
        String numara = baglam.getHesapNo();
        assertNotNull(numara, "Hesap numarası yok");
        assertTrue(numara.matches("[1-9][0-9]{9}"), "Hesap numarası biçimi hatalı: " + numara);
    }

    @Then("yeni hesap oluşturulmamış olmalı")
    public void yeniHesapOlusturulmamisOlmali() {
        assertEquals(baglam.getOncekiHesapSayisi(), accountService.getAllAccounts().size(),
                "Reddedilen işlemde yeni hesap oluşmamalıydı");
    }

    private void hesapAcmayiDene(String ad, String tur, Double bakiye) {
        baglam.setHesapNo(null);
        baglam.setIkinciHesapNo(null);
        baglam.bakiyeleriKaydet(accountService);
        baglam.dene(() -> {
            Account hesap = accountService.createAccount(ad, tur, bakiye);
            baglam.setHesapNo(hesap.getAccountNumber());
        });
    }
}
