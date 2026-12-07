package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Birden fazla feature dosyasında kullanılan ortak adımlar (hesap hazırlama ve genel doğrulamalar).
 * Aynı adım cümlesi başka hiçbir sınıfta tanımlanmamalıdır.
 */
public class OrtakAdimlar {

    private static final double TOLERANS = 0.001;

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    // ---------- Given: hesap hazırlama ----------

    @Given("aktif bir hesap mevcut ve bakiyesi {double} TL")
    public void aktifBirHesapMevcut(double bakiye) {
        hesapAc("STANDARD", bakiye);
    }

    @Given("{string} türünde aktif bir hesap mevcut ve bakiyesi {double} TL")
    public void turluAktifHesapMevcut(String tur, double bakiye) {
        hesapAc(tur, bakiye);
    }

    @Given("dondurulmuş bir hesap mevcut")
    public void dondurulmusBirHesapMevcut() {
        Account hesap = hesapAc("STANDARD", 250.0);
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @Given("bakiyesi {double} TL olan dondurulmuş bir hesap mevcut")
    public void bakiyeliDondurulmusHesapMevcut(double bakiye) {
        Account hesap = hesapAc("STANDARD", bakiye);
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @Given("kapatılmış bir hesap mevcut")
    public void kapatilmisBirHesapMevcut() {
        Account hesap = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
    }

    @Given("hesap {string} durumunda ve bakiyesi {double} TL")
    public void hesapBelirliDurumdaMevcut(String durum, double bakiye) {
        Account hesap = hesapAc("STANDARD", bakiye);
        switch (durum) {
            case "aktif":
                break;
            case "dondurulmuş":
                accountService.freezeAccount(hesap.getAccountNumber());
                break;
            case "kapalı":
                accountService.closeAccount(hesap.getAccountNumber());
                break;
            default:
                throw new IllegalArgumentException("Bilinmeyen hesap durumu: " + durum);
        }
    }

    // ---------- Then: ortak doğrulamalar ----------

    @Then("bakiye {double} TL olmalı")
    public void bakiyeOlmali(double beklenen) {
        double gercek = accountService.getAccount(baglam.getHesapNo()).getBalance();
        assertEquals(beklenen, gercek, TOLERANS);
    }

    @Then("bakiye değişmemeli")
    public void bakiyeDegismemeli() {
        double gercek = accountService.getAccount(baglam.getHesapNo()).getBalance();
        assertEquals(baglam.getOncekiBakiye(), gercek, TOLERANS);
    }

    @Then("hesap durumu {string} olmalı")
    public void hesapDurumuOlmali(String durum) {
        assertEquals(SenaryoBaglami.durumCevir(durum), accountService.getAccount(baglam.getHesapNo()).getStatus());
    }

    @Then("işlem geçmişinde {word} kaydı bulunmalı")
    public void islemGecmisindeKayitBulunmali(String tip) {
        TransactionType beklenenTip = TransactionType.valueOf(tip);
        boolean varMi = accountService.getTransactionHistory(baglam.getHesapNo()).stream()
                .anyMatch(t -> t.getType() == beklenenTip);
        assertTrue(varMi, "İşlem geçmişinde " + tip + " kaydı bulunamadı");
    }

    @Then("işlem başarılı olmalı")
    public void islemBasarili() {
        assertNull(baglam.getHata(), "İşlemin başarılı olması bekleniyordu ama hata alındı: " + baglam.getHata());
    }

    @Then("işlem reddedilmeli")
    public void islemReddedilmeli() {
        assertNotNull(baglam.getHata(), "İşlemin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("işlem {string} nedeniyle reddedilmeli")
    public void islemNedenleReddedilmeli(String neden) {
        Class<? extends RuntimeException> beklenen = hataSinifi(neden);
        RuntimeException hata = baglam.getHata();
        assertNotNull(hata, "İşlemin '" + neden + "' nedeniyle reddedilmesi bekleniyordu ama başarılı oldu");
        assertTrue(beklenen.isInstance(hata),
                "Beklenen hata: " + beklenen.getSimpleName() + ", gerçekleşen: " + hata.getClass().getSimpleName());
    }

    // ---------- yardımcılar ----------

    private Account hesapAc(String tur, double bakiye) {
        Account hesap = accountService.createAccount("Örnek Müşteri", tur, bakiye);
        baglam.setHesapNo(hesap.getAccountNumber());
        return hesap;
    }

    private static Class<? extends RuntimeException> hataSinifi(String neden) {
        switch (neden) {
            case "geçersiz girdi":
                return IllegalArgumentException.class;
            case "hesap durumu":
                return InvalidAccountStateException.class;
            case "yetersiz bakiye":
                return InsufficientBalanceException.class;
            case "limit aşımı":
                return LimitExceededException.class;
            case "hesap bulunamadı":
                return AccountNotFoundException.class;
            default:
                throw new IllegalArgumentException("Bilinmeyen red nedeni: " + neden);
        }
    }
}