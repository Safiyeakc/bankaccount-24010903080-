package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnızca docs/GEREKSINIMLER.md belgesine bakarak yazılmalıdır.
 * Kaynak kodu okumadan, girdi/çıktı davranışını test edin.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    private static final double TOLERANS = 0.001;

    /** Başı 0 olan numara sistem tarafından hiç üretilmez (Gereksinimler §2.1). */
    private static final String OLMAYAN_HESAP = "0000000000";

    /** Gereksinimler §7: geçersiz girdi 400 -> IllegalArgumentException. */
    private static final Class<IllegalArgumentException> GECERSIZ_GIRDI =
            IllegalArgumentException.class;

    @Autowired
    private AccountService accountService;

    // ===================== YARDIMCI METOTLAR =====================

    /** Her testte yeni hesap açar, hesap numarasını döndürür. */
    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Test Kullanici", tur, bakiye).getAccountNumber();
    }

    private double bakiye(String no) {
        return accountService.getAccount(no).getBalance();
    }

    private AccountStatus durum(String no) {
        return accountService.getAccount(no).getStatus();
    }

    private void bakiyeDogrula(double beklenen, String no) {
        assertEquals(beklenen, bakiye(no), TOLERANS);
    }

    private void durumDogrula(AccountStatus beklenen, String no) {
        assertEquals(beklenen, durum(no));
    }

    private List<Transaction> gecmis(String no) {
        return accountService.getTransactionHistory(no);
    }

    private long kayitSayisi(String no, TransactionType tip, TransactionStatus sonuc) {
        return gecmis(no).stream()
                .filter(k -> k.getType() == tip && k.getStatus() == sonuc)
                .count();
    }

    private Transaction ilkKayit(String no, TransactionType tip, TransactionStatus sonuc) {
        return gecmis(no).stream()
                .filter(k -> k.getType() == tip && k.getStatus() == sonuc)
                .findFirst()
                .orElseThrow();
    }

    /** Reddedilen yatırma: beklenen istisna fırlar, bakiye ve durum (G-4) değişmez. */
    private void yatirmaReddedilmeli(String no, double tutar, Class<? extends Throwable> hata) {
        double oncekiBakiye = bakiye(no);
        AccountStatus oncekiDurum = durum(no);
        assertThrows(hata, () -> accountService.deposit(no, tutar));
        bakiyeDogrula(oncekiBakiye, no);
        durumDogrula(oncekiDurum, no);
    }

    /** Reddedilen çekim: beklenen istisna fırlar, bakiye ve durum (G-4) değişmez. */
    private void cekimReddedilmeli(String no, double tutar, Class<? extends Throwable> hata) {
        double oncekiBakiye = bakiye(no);
        AccountStatus oncekiDurum = durum(no);
        assertThrows(hata, () -> accountService.withdraw(no, tutar));
        bakiyeDogrula(oncekiBakiye, no);
        durumDogrula(oncekiDurum, no);
    }

    /** Reddedilen transfer: istisna fırlar, iki hesap da (G-4, G-5) değişmez. */
    private void transferReddedilmeli(String kaynak, String hedef, double tutar,
            Class<? extends Throwable> hata) {
        double kaynakOnceki = bakiye(kaynak);
        double hedefOnceki = bakiye(hedef);
        AccountStatus kaynakDurum = durum(kaynak);
        AccountStatus hedefDurum = durum(hedef);
        assertThrows(hata, () -> accountService.transfer(kaynak, hedef, tutar));
        bakiyeDogrula(kaynakOnceki, kaynak);
        bakiyeDogrula(hedefOnceki, hedef);
        durumDogrula(kaynakDurum, kaynak);
        durumDogrula(hedefDurum, hedef);
    }

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    void deposit_gecerliMiktar_basarili() {
        // EP-01 | R-2.5: geçerli sınıf (0 < tutar <= limit, ACTIVE hesap)
        String no = hesapAc("STANDARD", 100.0);
        accountService.deposit(no, 500.0);
        bakiyeDogrula(600.0, no);
    }

    @Test
    @Tag("hata")
    void deposit_sifirMiktar_reddedilmeli() {
        // EP-02 | R-2.2: geçersiz sınıf (tutar = 0)
        String no = hesapAc("STANDARD", 100.0);
        yatirmaReddedilmeli(no, 0.0, GECERSIZ_GIRDI);
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        // EP-03 | R-2.2: geçersiz sınıf (tutar < 0)
        String no = hesapAc("STANDARD", 100.0);
        yatirmaReddedilmeli(no, -50.0, GECERSIZ_GIRDI);
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        // EP-04 | R-2.3: geçersiz sınıf (hesap FROZEN)
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        yatirmaReddedilmeli(no, 50.0, InvalidAccountStateException.class);
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        // EP-05 | R-2.3: geçersiz sınıf (hesap CLOSED)
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        yatirmaReddedilmeli(no, 50.0, InvalidAccountStateException.class);
    }

    // --- Eklenen EP testleri: yatırma ---

    @Test
    void deposit_olmayanHesap_reddedilmeli() {
        // EP-06 | R-2.1: geçersiz sınıf (hesap yok)
        assertThrows(AccountNotFoundException.class,
                () -> accountService.deposit(OLMAYAN_HESAP, 100.0));
    }

    @Test
    void deposit_premiumHesapGecerliMiktar_basarili() {
        // EP-07 | R-2.4, R-2.5: geçerli sınıf (PREMIUM, STANDARD limitinin üstü)
        String no = hesapAc("PREMIUM", 0.0);
        accountService.deposit(no, 30000.0);
        bakiyeDogrula(30000.0, no);
    }

    // --- Eklenen EP testleri: çekim ---

    @Test
    void withdraw_gecerliMiktar_basarili() {
        // EP-08 | R-3.6: geçerli sınıf
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 300.0);
        bakiyeDogrula(700.0, no);
    }

    @Test
    void withdraw_negatifMiktar_reddedilmeli() {
        // EP-09 | R-3.2: geçersiz sınıf (tutar < 0)
        String no = hesapAc("STANDARD", 1000.0);
        cekimReddedilmeli(no, -10.0, GECERSIZ_GIRDI);
    }

    @Test
    @Tag("hata")
    void withdraw_dondurulmusHesap_reddedilmeli() {
        // EP-10 | R-3.3: geçersiz sınıf (hesap FROZEN)
        String no = hesapAc("STANDARD", 1000.0);
        accountService.freezeAccount(no);
        cekimReddedilmeli(no, 100.0, InvalidAccountStateException.class);
    }

    @Test
    @Tag("hata")
    void withdraw_kapaliHesap_reddedilmeli() {
        // EP-11 | R-3.3: geçersiz sınıf (hesap CLOSED)
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        cekimReddedilmeli(no, 100.0, InvalidAccountStateException.class);
    }

    @Test
    void withdraw_olmayanHesap_reddedilmeli() {
        // EP-12 | R-3.1: geçersiz sınıf (hesap yok)
        assertThrows(AccountNotFoundException.class,
                () -> accountService.withdraw(OLMAYAN_HESAP, 100.0));
    }

    // --- Eklenen EP testleri: hesap açma ---

    @Test
    void createAccount_bosluklardanOlusanIsim_reddedilmeli() {
        // EP-13 | R-1.1: geçersiz sınıf (yalnızca boşluk)
        assertThrows(GECERSIZ_GIRDI,
                () -> accountService.createAccount("   ", "STANDARD", 100.0));
    }

    @Test
    void createAccount_nullIsim_reddedilmeli() {
        // EP-14 | R-1.1: geçersiz sınıf (ownerName = null)
        assertThrows(GECERSIZ_GIRDI,
                () -> accountService.createAccount(null, "STANDARD", 100.0));
    }

    @Test
    void createAccount_bosStringIsim_reddedilmeli() {
        // EP-15 | R-1.1: geçersiz sınıf (ownerName = "")
        assertThrows(GECERSIZ_GIRDI,
                () -> accountService.createAccount("", "STANDARD", 100.0));
    }

    @Test
    void createAccount_kucukHarfliHesapTuru_reddedilmeli() {
        // EP-16 | R-1.2: geçersiz sınıf (büyük/küçük harf uyumsuz, birebir eşleşme yok)
        assertThrows(GECERSIZ_GIRDI,
                () -> accountService.createAccount("Ali", "standard", 100.0));
    }

    @Test
    void createAccount_nullHesapTuru_reddedilmeli() {
        // EP-17 | R-1.2: geçersiz sınıf (accountType = null)
        assertThrows(GECERSIZ_GIRDI,
                () -> accountService.createAccount("Ali", null, 100.0));
    }

    @Test
    void createAccount_tanimsizHesapTuru_reddedilmeli() {
        // EP-18 | R-1.2: geçersiz sınıf (tanımsız tür)
        assertThrows(GECERSIZ_GIRDI,
                () -> accountService.createAccount("Ali", "GOLD", 100.0));
    }

    @Test
    void createAccount_nullBaslangicBakiyesi_sifirKabulEdilir() {
        // EP-19 | R-1.3: initialBalance = null -> bakiye 0.0
        String no = accountService.createAccount("Ali", "STANDARD", null).getAccountNumber();
        bakiyeDogrula(0.0, no);
    }

    @Test
    void createAccount_gecerli_aktifDurumdaOlusur() {
        // EP-20 | R-1.6: geçerli sınıf; hesap ACTIVE oluşturulur
        String no = hesapAc("STANDARD", 0.0);
        durumDogrula(AccountStatus.ACTIVE, no);
    }

    @Test
    void createAccount_100HesapBenzersizNumaraUretir() {
        // EP-21 | R-1.5: 100 hesap, hepsi 10 haneli, ilk hane 0 değil, hiçbiri tekrar etmez
        Set<String> numaralar = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            String no = hesapAc("STANDARD", 0.0);
            assertTrue(no.matches("[1-9][0-9]{9}"), no);
            numaralar.add(no);
        }
        assertEquals(100, numaralar.size());
    }

    @Test
    void createAccount_islemKaydiOlusmaz() {
        // EP-22 | R-1.7, R-9.4: hesap açılışı kayıt üretmez, geçmiş boş liste döner
        String no = hesapAc("STANDARD", 500.0);
        assertTrue(gecmis(no).isEmpty());
    }

    // --- Eklenen EP testleri: işlem kayıtları (R-2.6, R-2.7, R-3.7, R-3.8) ---

    @Test
    @Tag("hata")
    void deposit_gecersizTutar_failedKaydiOlusur() {
        // EP-23 | R-2.7: geçersiz tutar nedeniyle reddedilen yatırma FAILED kayıt bırakır
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(GECERSIZ_GIRDI, () -> accountService.deposit(no, -5.0));
        List<Transaction> kayitlar = gecmis(no);
        assertEquals(1, kayitlar.size());
        assertEquals(TransactionType.DEPOSIT, kayitlar.get(0).getType());
        assertEquals(TransactionStatus.FAILED, kayitlar.get(0).getStatus());
    }

    @Test
    @Tag("hata")
    void deposit_dondurulmusHesap_failedKaydiOlusur() {
        // EP-24 | R-2.7: hesap durumu nedeniyle reddedilen yatırma FAILED kayıt bırakır
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 50.0));
        assertEquals(1, kayitSayisi(no, TransactionType.DEPOSIT, TransactionStatus.FAILED));
        Transaction kayit = ilkKayit(no, TransactionType.DEPOSIT, TransactionStatus.FAILED);
        assertEquals(100.0, kayit.getBalanceAfter(), TOLERANS);
    }

    @Test
    @Tag("hata")
    void deposit_limitAsimi_failedKaydiOlusur() {
        // EP-25 | R-2.7: limit aşımı nedeniyle reddedilen yatırma FAILED kayıt bırakır
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 10000.01));
        assertEquals(1, kayitSayisi(no, TransactionType.DEPOSIT, TransactionStatus.FAILED));
        Transaction kayit = ilkKayit(no, TransactionType.DEPOSIT, TransactionStatus.FAILED);
        assertEquals(100.0, kayit.getBalanceAfter(), TOLERANS);
    }

    @Test
    void deposit_basarili_successKaydiOlusur() {
        // EP-26 | R-2.6: başarılı yatırma DEPOSIT/SUCCESS kaydı, balanceAfter = yeni bakiye
        String no = hesapAc("STANDARD", 100.0);
        accountService.deposit(no, 500.0);
        assertEquals(1, kayitSayisi(no, TransactionType.DEPOSIT, TransactionStatus.SUCCESS));
        Transaction kayit = ilkKayit(no, TransactionType.DEPOSIT, TransactionStatus.SUCCESS);
        assertEquals(500.0, kayit.getAmount(), TOLERANS);
        assertEquals(600.0, kayit.getBalanceAfter(), TOLERANS);
    }

    @Test
    void withdraw_basarili_successKaydiOlusur() {
        // EP-27 | R-3.7: başarılı çekim WITHDRAWAL/SUCCESS kaydı, balanceAfter = yeni bakiye
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 300.0);
        assertEquals(1,
                kayitSayisi(no, TransactionType.WITHDRAWAL, TransactionStatus.SUCCESS));
        Transaction kayit = ilkKayit(no, TransactionType.WITHDRAWAL, TransactionStatus.SUCCESS);
        assertEquals(300.0, kayit.getAmount(), TOLERANS);
        assertEquals(700.0, kayit.getBalanceAfter(), TOLERANS);
    }

    @Test
    @Tag("hata")
    void withdraw_yetersizBakiye_failedKaydiOlusur() {
        // EP-28 | R-3.8: yetersiz bakiye nedeniyle reddedilen çekim FAILED kayıt bırakır
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(no, 1000.01));
        assertEquals(1, kayitSayisi(no, TransactionType.WITHDRAWAL, TransactionStatus.FAILED));
        Transaction kayit = ilkKayit(no, TransactionType.WITHDRAWAL, TransactionStatus.FAILED);
        assertEquals(1000.0, kayit.getBalanceAfter(), TOLERANS);
    }

    @Test
    @Tag("hata")
    void withdraw_dondurulmusHesap_failedKaydiOlusur() {
        // EP-29 | R-3.8: hesap durumu nedeniyle reddedilen çekim FAILED kayıt bırakır
        String no = hesapAc("STANDARD", 1000.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.withdraw(no, 100.0));
        assertEquals(1, kayitSayisi(no, TransactionType.WITHDRAWAL, TransactionStatus.FAILED));
    }

    // --- Eklenen EP testleri: mevcut olmayan hesap ---

    @Test
    void transactionHistory_olmayanHesap_reddedilmeli() {
        // EP-30 | R-9.1: geçersiz sınıf (hesap yok)
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getTransactionHistory(OLMAYAN_HESAP));
    }

    @Test
    void olmayanHesap_dondurCozKapatFaiz_reddedilmeli() {
        // EP-31 | §6, API Ref. 404: mevcut olmayan hesaba durum/faiz işlemleri
        assertThrows(AccountNotFoundException.class,
                () -> accountService.freezeAccount(OLMAYAN_HESAP));
        assertThrows(AccountNotFoundException.class,
                () -> accountService.unfreezeAccount(OLMAYAN_HESAP));
        assertThrows(AccountNotFoundException.class,
                () -> accountService.closeAccount(OLMAYAN_HESAP));
        assertThrows(AccountNotFoundException.class,
                () -> accountService.calculateInterest(OLMAYAN_HESAP));
    }

    // --- Eklenen EP testleri: faiz (R-8.x) ---

    @Test
    @Tag("hata")
    void interest_standard1000_1002_50() {
        // EP-32 | R-8.2, R-8.3, R-8.4: STANDARD 1.000,00 -> faiz 2,50 -> 1.002,50
        String no = hesapAc("STANDARD", 1000.0);
        accountService.calculateInterest(no);
        bakiyeDogrula(1002.50, no);
    }

    @Test
    @Tag("hata")
    void interest_premium1000_1004_17() {
        // EP-33 | R-8.2, R-8.3: PREMIUM 1.000,00 -> faiz 4,1666 -> 4,17 -> 1.004,17
        String no = hesapAc("PREMIUM", 1000.0);
        accountService.calculateInterest(no);
        bakiyeDogrula(1004.17, no);
    }

    @Test
    void interest_sifirBakiye_bakiyeDegismez() {
        // EP-34 | R-8.3: STANDARD 0,00 -> faiz 0,00 -> 0,00
        String no = hesapAc("STANDARD", 0.0);
        accountService.calculateInterest(no);
        bakiyeDogrula(0.0, no);
    }

    @Test
    void interest_dondurulmusHesap_reddedilmeli() {
        // EP-35 | R-8.1: FROZEN hesaba faiz uygulanmaz, bakiye değişmez
        String no = hesapAc("STANDARD", 1000.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(no));
        bakiyeDogrula(1000.0, no);
    }

    @Test
    void interest_kapaliHesap_reddedilmeli() {
        // EP-36 | R-8.1: CLOSED hesaba faiz uygulanmaz
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(no));
        bakiyeDogrula(0.0, no);
    }

    @Test
    @Tag("hata")
    void interest_interestKaydiOlusur() {
        // EP-37 | R-8.5: INTEREST/SUCCESS kaydı, amount = faiz tutarı, balanceAfter = yeni bakiye
        String no = hesapAc("STANDARD", 1000.0);
        accountService.calculateInterest(no);
        assertEquals(1, kayitSayisi(no, TransactionType.INTEREST, TransactionStatus.SUCCESS));
        Transaction kayit = ilkKayit(no, TransactionType.INTEREST, TransactionStatus.SUCCESS);
        assertEquals(2.50, kayit.getAmount(), TOLERANS);
        assertEquals(1002.50, kayit.getBalanceAfter(), TOLERANS);
    }

    // --- Eklenen EP testleri: işlem geçmişi (R-9.x) ---

    @Test
    @Tag("hata")
    void history_successVeFailedBirlikteDoner() {
        // EP-38 | R-9.2: geçmiş hem SUCCESS hem FAILED kayıtları içerir
        String no = hesapAc("STANDARD", 0.0);
        accountService.deposit(no, 100.0);
        assertThrows(GECERSIZ_GIRDI, () -> accountService.deposit(no, -1.0));
        accountService.withdraw(no, 40.0);
        assertEquals(3, gecmis(no).size());
        assertEquals(2, gecmis(no).stream()
                .filter(k -> k.getStatus() == TransactionStatus.SUCCESS).count());
        assertEquals(1, gecmis(no).stream()
                .filter(k -> k.getStatus() == TransactionStatus.FAILED).count());
    }

    @Test
    void history_enYeniIslemIlkSirada() throws InterruptedException {
        // EP-39 | R-9.3: tarihe göre azalan sıralama (en yeni ilk sırada)
        String no = hesapAc("STANDARD", 0.0);
        accountService.deposit(no, 100.0);
        Thread.sleep(20);
        accountService.withdraw(no, 10.0);
        Thread.sleep(20);
        accountService.deposit(no, 5.0);
        List<Transaction> kayitlar = gecmis(no);
        assertEquals(3, kayitlar.size());
        assertEquals(5.0, kayitlar.get(0).getAmount(), TOLERANS);
        assertEquals(10.0, kayitlar.get(1).getAmount(), TOLERANS);
        assertEquals(100.0, kayitlar.get(2).getAmount(), TOLERANS);
    }

    @Test
    void hesap_dondurulmusVeKapaliHesapSorgulanabilir() {
        // EP-40 | §4.3, R-9.4: FROZEN ve CLOSED hesapta sorgulama / geçmiş engellenmez
        String dondurulmus = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(dondurulmus);
        String kapali = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(kapali);
        assertDoesNotThrow(() -> accountService.getAccount(dondurulmus));
        assertDoesNotThrow(() -> accountService.getAccount(kapali));
        assertDoesNotThrow(() -> accountService.getTransactionHistory(dondurulmus));
        assertTrue(gecmis(kapali).isEmpty());
    }

        // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    @Test
    @Tag("hata")
    void deposit_sifirTL_sinirDegeri() {
        // BVA-01 | R-2.2: sınır = 0 -> reddedilmeli
        String no = hesapAc("STANDARD", 100.0);
        yatirmaReddedilmeli(no, 0.0, GECERSIZ_GIRDI);
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        // BVA-02 | R-2.2: sınırın hemen üstü = 0,01 -> kabul
        String no = hesapAc("STANDARD", 100.0);
        accountService.deposit(no, 0.01);
        bakiyeDogrula(100.01, no);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        // BVA-03 | R-2.4: STANDARD üst sınır = 10.000,00 -> kabul (kapsayıcı)
        String no = hesapAc("STANDARD", 0.0);
        accountService.deposit(no, 10000.0);
        bakiyeDogrula(10000.0, no);
    }

    @Test
    void deposit_standartMaksimumuAsan_10001TL() {
        // BVA-04 | R-2.4: STANDARD sınırın üstü = 10.000,01 -> red
        String no = hesapAc("STANDARD", 0.0);
        yatirmaReddedilmeli(no, 10000.01, LimitExceededException.class);
    }

    @Test
    @Tag("hata")
    void withdraw_tamBakiye_cekilebilmeli() {
        // BVA-05 | R-3.4: tutar = bakiye -> kabul, bakiye 0 olur
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 1000.0);
        bakiyeDogrula(0.0, no);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        // BVA-06 | R-3.4: tutar = bakiye + 0,01 -> red
        String no = hesapAc("STANDARD", 1000.0);
        cekimReddedilmeli(no, 1000.01, InsufficientBalanceException.class);
    }

    // --- Eklenen BVA testleri ---

    @Test
    void deposit_standartMaksimumunAlti_9999_99TL() {
        // BVA-07 | R-2.4: STANDARD sınırın hemen altı = 9.999,99 -> kabul
        String no = hesapAc("STANDARD", 0.0);
        accountService.deposit(no, 9999.99);
        bakiyeDogrula(9999.99, no);
    }

    @Test
    void deposit_premiumMaksimum_50000TL() {
        // BVA-08 | R-2.4: PREMIUM üst sınır = 50.000,00 -> kabul
        String no = hesapAc("PREMIUM", 0.0);
        accountService.deposit(no, 50000.0);
        bakiyeDogrula(50000.0, no);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000_01TL() {
        // BVA-09 | R-2.4: PREMIUM sınırın üstü = 50.000,01 -> red
        String no = hesapAc("PREMIUM", 0.0);
        yatirmaReddedilmeli(no, 50000.01, LimitExceededException.class);
    }

    @Test
    void withdraw_bakiyedenBirKurusAz_cekilebilmeli() {
        // BVA-10 | R-3.4: tutar = bakiye - 0,01 -> kabul, kalan 0,01
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 999.99);
        bakiyeDogrula(0.01, no);
    }

    @Test
    void withdraw_sifirTL_reddedilmeli() {
        // BVA-11 | R-3.2: sınır = 0 -> red
        String no = hesapAc("STANDARD", 1000.0);
        cekimReddedilmeli(no, 0.0, GECERSIZ_GIRDI);
    }

    @Test
    void withdraw_birKurus_minimumGecerli() {
        // BVA-12 | R-3.2: sınırın hemen üstü = 0,01 -> kabul
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 0.01);
        bakiyeDogrula(999.99, no);
    }

    @Test
    void withdraw_standartGunlukLimit_5000TL() {
        // BVA-13 | R-3.5: STANDARD tek çekim = 5.000,00 -> kabul (kapsayıcı)
        String no = hesapAc("STANDARD", 10000.0);
        accountService.withdraw(no, 5000.0);
        bakiyeDogrula(5000.0, no);
    }

    @Test
    void withdraw_standartGunlukLimitiAsan_5000_01TL() {
        // BVA-14 | R-3.5: STANDARD tek çekim 5.000,01 -> red
        String no = hesapAc("STANDARD", 10000.0);
        cekimReddedilmeli(no, 5000.01, LimitExceededException.class);
    }

    @Test
    void withdraw_standartGunlukToplamTamLimit_kabul() {
        // BVA-15 | R-3.5: 4.999,99 + 0,01 = 5.000,00 -> ikinci çekim kabul
        String no = hesapAc("STANDARD", 10000.0);
        accountService.withdraw(no, 4999.99);
        accountService.withdraw(no, 0.01);
        bakiyeDogrula(5000.0, no);
    }

    @Test
    void withdraw_standartGunlukToplamLimiteBirKurusAsar_reddedilmeli() {
        // BVA-16 | R-3.5: 4.999,99 + 0,02 = 5.000,01 -> ikinci çekim red
        String no = hesapAc("STANDARD", 10000.0);
        accountService.withdraw(no, 4999.99);
        cekimReddedilmeli(no, 0.02, LimitExceededException.class);
    }

    @Test
    @Tag("hata")
    void withdraw_premiumGunlukLimit_20000TL() {
        // BVA-17 | R-3.5: PREMIUM tek çekim = 20.000,00 -> kabul
        String no = hesapAc("PREMIUM", 30000.0);
        accountService.withdraw(no, 20000.0);
        bakiyeDogrula(10000.0, no);
    }

    @Test
    void withdraw_premiumGunlukLimitiAsan_20000_01TL() {
        // BVA-18 | R-3.5: PREMIUM tek çekim 20.000,01 -> red
        String no = hesapAc("PREMIUM", 30000.0);
        cekimReddedilmeli(no, 20000.01, LimitExceededException.class);
    }

    @Test
    void createAccount_sifirBaslangicBakiyesi_kabul() {
        // BVA-19 | R-1.4: sınır = 0 -> kabul
        String no = hesapAc("STANDARD", 0.0);
        bakiyeDogrula(0.0, no);
    }

    @Test
    @Tag("hata")
    void createAccount_eksiBirKurusBaslangicBakiyesi_reddedilmeli() {
        // BVA-20 | R-1.4: sınırın hemen altı = -0,01 -> red
        assertThrows(GECERSIZ_GIRDI,
                () -> accountService.createAccount("Ali", "STANDARD", -0.01));
    }

    @Test
    @Tag("hata")
    void interest_kurusYuvarlama_yarimYukari() {
        // BVA-21 | R-8.3: STANDARD 5,00 -> faiz 0,0125 -> 0,01 -> 5,01
        String no = hesapAc("STANDARD", 5.0);
        accountService.calculateInterest(no);
        bakiyeDogrula(5.01, no);
    }

  // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        // ST-01 | R-5.2: ACTIVE --freeze--> FROZEN, bakiye korunur
        String no = hesapAc("STANDARD", 250.0);
        accountService.freezeAccount(no);
        durumDogrula(AccountStatus.FROZEN, no);
        bakiyeDogrula(250.0, no);
    }

    @Test
    void hesap_donduruldutanAktife() {
        // ST-02 | R-6.2: FROZEN --unfreeze--> ACTIVE, bakiye korunur
        String no = hesapAc("STANDARD", 250.0);
        accountService.freezeAccount(no);
        accountService.unfreezeAccount(no);
        durumDogrula(AccountStatus.ACTIVE, no);
        bakiyeDogrula(250.0, no);
    }

    @Test
    void hesap_aktiftenKapali() {
        // ST-03 | R-7.3: ACTIVE --close [bakiye=0]--> CLOSED
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        durumDogrula(AccountStatus.CLOSED, no);
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        // ST-04 | R-6.1, R-7.4: CLOSED --unfreeze--> CLOSED (reddedilir)
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(no));
        durumDogrula(AccountStatus.CLOSED, no);
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // ST-05 | R-7.1, R-7.3: FROZEN --close [bakiye=0]--> CLOSED
        String no = hesapAc("STANDARD", 0.0);
        accountService.freezeAccount(no);
        accountService.closeAccount(no);
        durumDogrula(AccountStatus.CLOSED, no);
    }

    // --- Eklenen durum geçiş testleri (§4.2 tablosunun kalan satırları ve §4.3) ---

    @Test
    void hesap_aktifHesapDondurmaKaldirma_reddedilmeli() {
        // ST-06 | R-6.1: ACTIVE --unfreeze--> ACTIVE (reddedilir)
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(no));
        durumDogrula(AccountStatus.ACTIVE, no);
    }

    @Test
    @Tag("hata")
    void hesap_aktifHesapBakiyeliKapatma_reddedilmeli() {
        // ST-07 | R-7.2: ACTIVE --close [bakiye!=0]--> ACTIVE (reddedilir)
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));
        durumDogrula(AccountStatus.ACTIVE, no);
        bakiyeDogrula(100.0, no);
    }

    @Test
    @Tag("hata")
    void hesap_dondurulmusHesapTekrarDondurma_reddedilmeli() {
        // ST-08 | R-5.1: FROZEN --freeze--> FROZEN (reddedilir)
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no));
        durumDogrula(AccountStatus.FROZEN, no);
    }

    @Test
    @Tag("hata")
    void hesap_dondurulmusHesapBakiyeliKapatma_reddedilmeli() {
        // ST-09 | R-7.2: FROZEN --close [bakiye!=0]--> FROZEN (reddedilir)
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));
        durumDogrula(AccountStatus.FROZEN, no);
        bakiyeDogrula(100.0, no);
    }

    @Test
    void hesap_kapaliHesapDondurma_reddedilmeli() {
        // ST-10 | R-5.1: CLOSED --freeze--> CLOSED (reddedilir)
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no));
        durumDogrula(AccountStatus.CLOSED, no);
    }

    @Test
    void hesap_kapaliHesapTekrarKapatma_reddedilmeli() {
        // ST-11 | R-7.1: CLOSED --close--> CLOSED (reddedilir)
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));
        durumDogrula(AccountStatus.CLOSED, no);
    }

    @Test
    void hesap_dondurCozKapat_islemKaydiOlusturmaz() {
        // ST-12 | §6: dondurma / çözme / kapatma işlem kaydı üretmez
        String no = hesapAc("STANDARD", 0.0);
        accountService.freezeAccount(no);
        accountService.unfreezeAccount(no);
        accountService.closeAccount(no);
        assertTrue(gecmis(no).isEmpty());
    }

    @Test
    void hesap_cozulenHesapta_islemYapilabilir() {
        // ST-13 | §4.3, R-6.2: FROZEN --unfreeze--> ACTIVE sonrası deposit tekrar çalışır
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        accountService.unfreezeAccount(no);
        accountService.deposit(no, 50.0);
        bakiyeDogrula(150.0, no);
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        // KT-K01 | R-4.6: kaynak ACTIVE, hedef ACTIVE, farklı hesap, bakiye yeterli -> başarılı
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 100.0);
        accountService.transfer(kaynak, hedef, 250.0);
        bakiyeDogrula(750.0, kaynak);
        bakiyeDogrula(350.0, hedef);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // KT-K02 | R-4.3: kaynak FROZEN -> red
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(kaynak);
        transferReddedilmeli(kaynak, hedef, 100.0, InvalidAccountStateException.class);
    }

    @Test
    @Tag("hata")
    void transfer_hedefDondurulmus_reddedilmeli() {
        // KT-K03 | R-4.3: hedef FROZEN -> red
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(hedef);
        transferReddedilmeli(kaynak, hedef, 100.0, InvalidAccountStateException.class);
    }

    @Test
    @Tag("hata")
    void transfer_ayniHesap_reddedilmeli() {
        // KT-K04 | R-4.4: kaynak = hedef -> red
        String no = hesapAc("STANDARD", 1000.0);
        transferReddedilmeli(no, no, 100.0, GECERSIZ_GIRDI);
    }

    // --- Eklenen karar tablosu kuralları ---

    @Test
    void transfer_kaynakKapali_reddedilmeli() {
        // KT-K05 | R-4.3: kaynak CLOSED -> red
        String kaynak = hesapAc("STANDARD", 0.0);
        String hedef = hesapAc("STANDARD", 100.0);
        accountService.closeAccount(kaynak);
        transferReddedilmeli(kaynak, hedef, 10.0, InvalidAccountStateException.class);
    }

    @Test
    @Tag("hata")
    void transfer_hedefKapali_reddedilmeli() {
        // KT-K06 | R-4.3: hedef CLOSED -> red
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(hedef);
        transferReddedilmeli(kaynak, hedef, 10.0, InvalidAccountStateException.class);
    }

    @Test
    void transfer_yetersizBakiye_reddedilmeli() {
        // KT-K07 | R-4.5: bakiye < tutar -> red
        String kaynak = hesapAc("STANDARD", 100.0);
        String hedef = hesapAc("STANDARD", 0.0);
        transferReddedilmeli(kaynak, hedef, 100.01, InsufficientBalanceException.class);
    }

    @Test
    void transfer_tamBakiye_basarili() {
        // KT-K08 | R-4.5: tutar = bakiye -> başarılı (kapsayıcı)
        String kaynak = hesapAc("STANDARD", 100.0);
        String hedef = hesapAc("STANDARD", 0.0);
        accountService.transfer(kaynak, hedef, 100.0);
        bakiyeDogrula(0.0, kaynak);
        bakiyeDogrula(100.0, hedef);
    }

    @Test
    void transfer_sifirTutar_reddedilmeli() {
        // KT-K09 | R-4.1: tutar <= 0 (sınır = 0) -> red
        String kaynak = hesapAc("STANDARD", 100.0);
        String hedef = hesapAc("STANDARD", 0.0);
        transferReddedilmeli(kaynak, hedef, 0.0, GECERSIZ_GIRDI);
    }

    @Test
    void transfer_birKurus_basarili() {
        // KT-K10 | R-4.1: sınırın hemen üstü = 0,01 -> başarılı
        String kaynak = hesapAc("STANDARD", 100.0);
        String hedef = hesapAc("STANDARD", 0.0);
        accountService.transfer(kaynak, hedef, 0.01);
        bakiyeDogrula(99.99, kaynak);
        bakiyeDogrula(0.01, hedef);
    }

    @Test
    void transfer_olmayanHedef_reddedilmeli() {
        // KT-K11 | R-4.2: hedef hesap yok -> red, kaynak bakiyesi değişmez
        String kaynak = hesapAc("STANDARD", 100.0);
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer(kaynak, OLMAYAN_HESAP, 10.0));
        bakiyeDogrula(100.0, kaynak);
    }

    @Test
    void transfer_olmayanKaynak_reddedilmeli() {
        // KT-K12 | R-4.2: kaynak hesap yok -> red, hedef bakiyesi değişmez
        String hedef = hesapAc("STANDARD", 100.0);
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer(OLMAYAN_HESAP, hedef, 10.0));
        bakiyeDogrula(100.0, hedef);
    }

    @Test
    void transfer_basarili_ikiHesapIcinKayitOlusur() {
        // KT-K13 | R-4.7: her iki hesap için TRANSFER/SUCCESS kaydı, balanceAfter = yeni bakiye
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 100.0);
        accountService.transfer(kaynak, hedef, 250.0);
        assertEquals(1, kayitSayisi(kaynak, TransactionType.TRANSFER, TransactionStatus.SUCCESS));
        assertEquals(1, kayitSayisi(hedef, TransactionType.TRANSFER, TransactionStatus.SUCCESS));
        assertEquals(750.0, ilkKayit(kaynak, TransactionType.TRANSFER,
                TransactionStatus.SUCCESS).getBalanceAfter(), TOLERANS);
        assertEquals(350.0, ilkKayit(hedef, TransactionType.TRANSFER,
                TransactionStatus.SUCCESS).getBalanceAfter(), TOLERANS);
    }

    @Test
    void transfer_ustLimitYok_100000TL() {
        // KT-K14 | R-4.8: transfer için ayrı limit yok (yatırma limitleri uygulanmaz)
        String kaynak = hesapAc("PREMIUM", 100000.0);
        String hedef = hesapAc("STANDARD", 0.0);
        accountService.transfer(kaynak, hedef, 100000.0);
        bakiyeDogrula(0.0, kaynak);
        bakiyeDogrula(100000.0, hedef);
    }

    @Test
    void transfer_gunlukCekimLimitineDahilDegil() {
        // KT-K15 | R-4.8: 5.000 TL transfer sonrası 5.000 TL çekim hâlâ yapılabilmeli
        // (bakiye 10.000,01: tam bakiye çekimi - BVA-05 - bu testi etkilemesin)
        String kaynak = hesapAc("STANDARD", 10000.01);
        String hedef = hesapAc("STANDARD", 0.0);
        accountService.transfer(kaynak, hedef, 5000.0);
        accountService.withdraw(kaynak, 5000.0);
        bakiyeDogrula(0.01, kaynak);
    }

    // ================= KARAR TABLOSU — Limit kuralları (hesap türü x tutar) =================
    // Tablonun hücreleri BVA-03/04/08/09/13/14/17/18 ile kapsanır; burada yalnızca
    // "hangi işlemler limite dahil edilir" kuralı (§3) test edilir.

    @Test
    void withdraw_basarisizDeneme_gunlukLimiteDahilDegil() {
        // KL-01 | §3: reddedilen deneme limite dahil edilmez
        // (3.000 + red 2.000,01 + 2.000 = 5.000)
        String no = hesapAc("STANDARD", 10000.0);
        accountService.withdraw(no, 3000.0);
        cekimReddedilmeli(no, 2000.01, LimitExceededException.class);
        accountService.withdraw(no, 2000.0);
        bakiyeDogrula(5000.0, no);
    }
}