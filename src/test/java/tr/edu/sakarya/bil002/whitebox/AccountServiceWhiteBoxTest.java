package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.AopTestUtils;
import org.springframework.test.util.ReflectionTestUtils;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

/**
 * Beyaz kutu testleri: kaynak kodu inceleyerek dal kapsama (branch coverage) hedefler.
 * Her test yeni bir hesap açar; sabit hesap numarasına güvenmez.
 * Kasıtlı hatayı yakalayan testler @Tag("hata") ile işaretlidir (Rapor Bölüm 9).
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    private static final double TOLERANS = 0.001;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    // ===================== YARDIMCI METOTLAR =====================

    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Test Kullanici", tur, bakiye).getAccountNumber();
    }

    private double bakiye(String no) {
        return accountService.getAccount(no).getBalance();
    }

    private AccountStatus durum(String no) {
        return accountService.getAccount(no).getStatus();
    }

    /** Veritabanına doğrudan işlem kaydı ekler (zaman/durum kontrolü için). */
    private void kayitEkle(String no, TransactionType tip, double tutar, TransactionStatus sonuc,
                           LocalDateTime zaman) {
        Transaction kayit = new Transaction(no, tip, tutar, 0.0, "beyaz kutu hazirlik", sonuc);
        kayit.setTimestamp(zaman);
        transactionRepository.save(kayit);
    }

    // ===================== createAccount =====================

    @Test
    void createAccount_nullIsim_ilkKosulDogru() {
        // if (ownerName == null || ...) -> null dalı
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount(null, "STANDARD", 10.0));
    }

    @Test
    void createAccount_bosIsim_ikinciKosulDogru() {
        // ownerName != null, isBlank() == true dalı
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount("   ", "STANDARD", 10.0));
    }

    @Test
    void createAccount_gecersizTur_standardDegilPremiumDegil() {
        // !STANDARD.equals(t) && !PREMIUM.equals(t) -> ikisi de doğru
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount("Ali", "GOLD", 10.0));
    }

    @Test
    void createAccount_premiumTur_ikinciKosulYanlis() {
        // !STANDARD.equals(t) doğru, !PREMIUM.equals(t) yanlış -> kabul
        Account hesap = accountService.createAccount("Ali", "PREMIUM", 10.0);
        assertEquals("PREMIUM", hesap.getAccountType());
    }

    @Test
    void createAccount_standardTur_ilkKosulYanlis() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 10.0);
        assertEquals("STANDARD", hesap.getAccountType());
        assertEquals(AccountStatus.ACTIVE, hesap.getStatus());
    }

    @Test
    void createAccount_nullBakiye_sifirAtanir() {
        // initialBalance != null ? ... : 0.0 -> null dalı
        Account hesap = accountService.createAccount("Ali", "STANDARD", null);
        assertEquals(0.0, hesap.getBalance(), TOLERANS);
    }

    @Test
    void createAccount_doluBakiye_degerKullanilir() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 250.0);
        assertEquals(250.0, hesap.getBalance(), TOLERANS);
    }

    @Test
    void createAccount_isimKirpilir() {
        Account hesap = accountService.createAccount("  Ali Veli  ", "STANDARD", 0.0);
        assertEquals("Ali Veli", hesap.getOwnerName());
    }

    @Test
    @Tag("hata")
    void createAccount_negatifBakiyeKontroluYok() {
        // R-1.4: kodda initialBalance < 0 için dal yok. Rapor: H-08
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount("Ali", "STANDARD", -5.0));
    }

    // ===================== findAccount / getAccount / getAllAccounts =====================

    @Test
    void findAccount_mevcutHesap_doludur() {
        String no = hesapAc("STANDARD", 0.0);
        assertTrue(accountService.findAccount(no).isPresent());
    }

    @Test
    void findAccount_olmayanHesap_bostur() {
        assertTrue(accountService.findAccount("0000000000").isEmpty());
    }

    @Test
    void getAccount_olmayanHesap_istisnaFirlatir() {
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount("0000000000"));
    }

    @Test
    void getAllAccounts_yeniHesapListedeVar() {
        String no = hesapAc("STANDARD", 0.0);
        List<Account> hepsi = accountService.getAllAccounts();
        assertTrue(hepsi.stream().anyMatch(h -> no.equals(h.getAccountNumber())));
    }

    // ===================== deposit =====================

    @Test
    void deposit_nullTutar_reddedilir() {
        // amount == null dalı (kara kutu testlerinde kapsanmamıştı)
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, null));
        assertEquals(100.0, bakiye(no), TOLERANS);
    }

    @Test
    void deposit_negatifTutar_reddedilir() {
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, -1.0));
    }

    @Test
    @Tag("hata")
    void deposit_sifirTutar_kosulSinirHatasi() {
        // R-2.2: kodda "amount < 0" var, "<= 0" olmalı. Rapor: H-01
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, 0.0));
    }

    @Test
    void deposit_donmusHesap_requireActiveDali() {
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 10.0));
        assertEquals(100.0, bakiye(no), TOLERANS);
    }

    @Test
    void deposit_standartLimitAsimi_ternaryStandartDali() {
        String no = hesapAc("STANDARD", 0.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 10_000.01));
    }

    @Test
    void deposit_premiumLimitAsimi_ternaryPremiumDali() {
        String no = hesapAc("PREMIUM", 0.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 50_000.01));
    }

    @Test
    void deposit_premiumLimitIci_basarili() {
        // PREMIUM'a 10.000 < 50.000: premium dalında limit aşılmaz
        String no = hesapAc("PREMIUM", 0.0);
        accountService.deposit(no, 20_000.0);
        assertEquals(20_000.0, bakiye(no), TOLERANS);
    }

    @Test
    void deposit_standartTamLimit_basarili() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.deposit(no, 10_000.0);
        assertEquals(10_000.0, bakiye(no), TOLERANS);
    }

    // ===================== withdraw =====================

    @Test
    void withdraw_nullTutar_reddedilir() {
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, null));
    }

    @Test
    void withdraw_sifirTutar_reddedilir() {
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, 0.0));
    }

    @Test
    void withdraw_yetersizBakiye_reddedilir() {
        String no = hesapAc("STANDARD", 1000.0);
        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(no, 1000.01));
        assertEquals(1000.0, bakiye(no), TOLERANS);
    }

    @Test
    @Tag("hata")
    void withdraw_tamBakiye_esitlikDaliHatasi() {
        // R-3.4: ensureSufficientBalance içinde ">=" kullanılmış, ">" olmalı. Rapor: H-06
        String no = hesapAc("STANDARD", 1000.0);
        accountService.withdraw(no, 1000.0);
        assertEquals(0.0, bakiye(no), TOLERANS);
    }

    @Test
    @Tag("hata")
    void withdraw_donmusHesap_durumKontroluYok() {
        // R-3.3: withdraw içinde requireActive çağrısı yok. Rapor: H-02
        String no = hesapAc("STANDARD", 1000.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.withdraw(no, 100.0));
        assertEquals(1000.0, bakiye(no), TOLERANS);
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        // STANDARD dalı: total > 5000 -> reddedilir, total <= 5000 -> kabul
        String no = hesapAc("STANDARD", 20_000.0);
        accountService.withdraw(no, 3000.0);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 2000.01));
        assertEquals(17_000.0, bakiye(no), TOLERANS);
        accountService.withdraw(no, 2000.0);
        assertEquals(15_000.0, bakiye(no), TOLERANS);
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        // PREMIUM dalı: limitin altında kabul, üstünde ret
        String no = hesapAc("PREMIUM", 30_000.0);
        accountService.withdraw(no, 10_000.0);
        assertEquals(20_000.0, bakiye(no), TOLERANS);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 10_000.01));
        assertEquals(20_000.0, bakiye(no), TOLERANS);
    }

    @Test
    @Tag("hata")
    void withdraw_premiumTamLimit_esitlikDaliHatasi() {
        // R-3.5: PREMIUM dalında "total >= limit" var, "total > limit" olmalı. Rapor: H-07
        String no = hesapAc("PREMIUM", 30_000.0);
        accountService.withdraw(no, 20_000.0);
        assertEquals(10_000.0, bakiye(no), TOLERANS);
    }

    @Test
    @Tag("hata")
    void withdraw_oncekiGununCekimleri_limiteSayilmamali() {
        // R-3 / G-6: yalnızca BUGÜNÜN çekimleri toplanır. getDailyWithdrawalTotal tarih filtresi yapmıyor.
        // Dünkü 5000 TL'lik çekim kaydı doğrudan veritabanına eklenir. Rapor: H-15
        String no = hesapAc("STANDARD", 10_000.0);
        kayitEkle(no, TransactionType.WITHDRAWAL, 5000.0, TransactionStatus.SUCCESS,
                LocalDateTime.now().minusDays(1));
        assertDoesNotThrow(() -> accountService.withdraw(no, 100.0));
        assertEquals(9900.0, bakiye(no), TOLERANS);
    }

    @Test
    void withdraw_basarisizCekimKaydi_limiteSayilmaz() {
        // Repository sorgusundaki status = SUCCESS filtresi: bugünkü FAILED kayıt toplama girmez
        String no = hesapAc("STANDARD", 10_000.0);
        kayitEkle(no, TransactionType.WITHDRAWAL, 4000.0, TransactionStatus.FAILED, LocalDateTime.now());
        accountService.withdraw(no, 1000.0);
        assertEquals(9000.0, bakiye(no), TOLERANS);
    }

    @Test
    void withdraw_transferKaydi_limiteSayilmaz() {
        // Repository sorgusundaki type = WITHDRAWAL filtresi
        String no = hesapAc("STANDARD", 20_000.0);
        kayitEkle(no, TransactionType.TRANSFER, 4000.0, TransactionStatus.SUCCESS, LocalDateTime.now());
        accountService.withdraw(no, 5000.0);
        assertEquals(15_000.0, bakiye(no), TOLERANS);
    }

    // ===================== transfer =====================

    @Test
    void transfer_nullTutar_reddedilir() {
        String a = hesapAc("STANDARD", 100.0);
        String b = hesapAc("STANDARD", 0.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(a, b, null));
    }

    @Test
    void transfer_sifirTutar_reddedilir() {
        String a = hesapAc("STANDARD", 100.0);
        String b = hesapAc("STANDARD", 0.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(a, b, 0.0));
    }

    @Test
    void transfer_olmayanKaynak_reddedilir() {
        String b = hesapAc("STANDARD", 0.0);
        assertThrows(AccountNotFoundException.class, () -> accountService.transfer("0000000000", b, 10.0));
    }

    @Test
    void transfer_olmayanHedef_reddedilir() {
        String a = hesapAc("STANDARD", 100.0);
        assertThrows(AccountNotFoundException.class, () -> accountService.transfer(a, "0000000000", 10.0));
        assertEquals(100.0, bakiye(a), TOLERANS);
    }

    @Test
    void transfer_kaynakDonmus_validateTransferPartiesDali() {
        String a = hesapAc("STANDARD", 100.0);
        String b = hesapAc("STANDARD", 0.0);
        accountService.freezeAccount(a);
        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(a, b, 10.0));
    }

    @Test
    @Tag("hata")
    void transfer_hedefDonmus_hedefKontroluYok() {
        // R-4.3: validateTransferParties yalnızca source.getStatus() kontrol ediyor. Rapor: H-12
        String a = hesapAc("STANDARD", 100.0);
        String b = hesapAc("STANDARD", 0.0);
        accountService.freezeAccount(b);
        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(a, b, 10.0));
        assertEquals(100.0, bakiye(a), TOLERANS);
        assertEquals(0.0, bakiye(b), TOLERANS);
    }

    @Test
    @Tag("hata")
    void transfer_hedefKapali_hedefKontroluYok() {
        // R-4.3: hedef CLOSED. Rapor: H-13
        String a = hesapAc("STANDARD", 100.0);
        String b = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(b);
        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(a, b, 10.0));
        assertEquals(0.0, bakiye(b), TOLERANS);
    }

    @Test
    @Tag("hata")
    void transfer_ayniHesap_kontrolDaliYok() {
        // R-4.4: kodda fromAccount.equals(toAccount) dalı yok. Rapor: H-14
        String a = hesapAc("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(a, a, 10.0));
    }

    @Test
    void transfer_yetersizBakiye_reddedilir() {
        String a = hesapAc("STANDARD", 50.0);
        String b = hesapAc("STANDARD", 0.0);
        assertThrows(InsufficientBalanceException.class, () -> accountService.transfer(a, b, 50.01));
        assertEquals(50.0, bakiye(a), TOLERANS);
        assertEquals(0.0, bakiye(b), TOLERANS);
    }

    @Test
    void transfer_tamBakiye_basarili() {
        // "source.getBalance() < amount" eşitlikte yanlış -> transfer kabul
        String a = hesapAc("STANDARD", 100.0);
        String b = hesapAc("STANDARD", 5.0);
        accountService.transfer(a, b, 100.0);
        assertEquals(0.0, bakiye(a), TOLERANS);
        assertEquals(105.0, bakiye(b), TOLERANS);
    }

    @Test
    void transfer_basarili_ikiKayitVeBalanceAfter() {
        String a = hesapAc("STANDARD", 100.0);
        String b = hesapAc("STANDARD", 10.0);
        accountService.transfer(a, b, 40.0);
        Transaction giden = accountService.getTransactionHistory(a).get(0);
        Transaction gelen = accountService.getTransactionHistory(b).get(0);
        assertEquals(TransactionType.TRANSFER, giden.getType());
        assertEquals(60.0, giden.getBalanceAfter(), TOLERANS);
        assertEquals(TransactionType.TRANSFER, gelen.getType());
        assertEquals(50.0, gelen.getBalanceAfter(), TOLERANS);
    }

    // ===================== freeze / unfreeze / close =====================

    @Test
    void freeze_aktifHesap_donar() {
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        assertEquals(AccountStatus.FROZEN, durum(no));
        assertEquals(100.0, bakiye(no), TOLERANS);
    }

    @Test
    void freeze_kapaliHesap_reddedilir() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no));
        assertEquals(AccountStatus.CLOSED, durum(no));
    }

    @Test
    @Tag("hata")
    void freeze_zatenDonmusHesap_dalEksik() {
        // R-5.1: kodda yalnızca CLOSED kontrol ediliyor, FROZEN kontrolü yok. Rapor: H-11
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no));
    }

    @Test
    void unfreeze_aktifHesap_reddedilir() {
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no));
        assertEquals(AccountStatus.ACTIVE, durum(no));
    }

    @Test
    void unfreeze_donmusHesap_aktifOlur() {
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);
        accountService.unfreezeAccount(no);
        assertEquals(AccountStatus.ACTIVE, durum(no));
        assertEquals(100.0, bakiye(no), TOLERANS);
    }

    @Test
    void close_sifirBakiyeliAktif_kapanir() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        assertEquals(AccountStatus.CLOSED, durum(no));
    }

    @Test
    void close_zatenKapali_reddedilir() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));
    }

    @Test
    @Tag("hata")
    void close_bakiyeliHesap_bakiyeKontroluYok() {
        // R-7.2: closeAccount içinde bakiye == 0 dalı yok. Rapor: H-09 / H-10
        String no = hesapAc("STANDARD", 100.0);
        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));
        assertEquals(AccountStatus.ACTIVE, durum(no));
    }

    // ===================== calculateInterest =====================

    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        // STANDARD dalı (annualRate = 3). 1200 * 0.03 / 12 = 3.00 (tam sayı olduğu için hatadan etkilenmez)
        String no = hesapAc("STANDARD", 1200.0);
        accountService.calculateInterest(no);
        assertEquals(1203.0, bakiye(no), TOLERANS);
    }

    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        // PREMIUM dalı (annualRate = 5). 2400 * 0.05 / 12 = 10.00
        String no = hesapAc("PREMIUM", 2400.0);
        accountService.calculateInterest(no);
        assertEquals(2410.0, bakiye(no), TOLERANS);
    }

    @Test
    void calculateInterest_interestKaydiOlusur() {
        String no = hesapAc("STANDARD", 1200.0);
        accountService.calculateInterest(no);
        Transaction kayit = accountService.getTransactionHistory(no).get(0);
        assertEquals(TransactionType.INTEREST, kayit.getType());
        assertEquals(TransactionStatus.SUCCESS, kayit.getStatus());
        assertEquals(3.0, kayit.getAmount(), TOLERANS);
    }

    @Test
    void calculateInterest_donmusHesap_reddedilir() {
        String no = hesapAc("STANDARD", 1200.0);
        accountService.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accountService.calculateInterest(no));
        assertEquals(1200.0, bakiye(no), TOLERANS);
    }

    @Test
    @Tag("hata")
    void calculateInterest_longValueKusurKaybi() {
        // R-8.3: getBalance().longValue() ile ondalık kısım atılıyor ve tamsayı bölme yapılıyor. Rapor: H-04
        // 1000.50 * 0.03 / 12 = 2.50125 -> 2.50
        String no = hesapAc("STANDARD", 1000.5);
        accountService.calculateInterest(no);
        assertEquals(1003.0, bakiye(no), TOLERANS);
    }

    // ===================== getTransactionHistory =====================

    @Test
    void getTransactionHistory_olmayanHesap_reddedilir() {
        assertThrows(AccountNotFoundException.class, () -> accountService.getTransactionHistory("0000000000"));
    }

    @Test
    void getTransactionHistory_bosListe() {
        String no = hesapAc("STANDARD", 100.0);
        assertTrue(accountService.getTransactionHistory(no).isEmpty());
    }

    @Test
    void getTransactionHistory_enYeniIlkSirada() {
        String no = hesapAc("STANDARD", 1000.0);
        accountService.deposit(no, 100.0);
        accountService.withdraw(no, 50.0);
        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(2, gecmis.size());
        assertEquals(TransactionType.WITHDRAWAL, gecmis.get(0).getType());
        assertEquals(TransactionType.DEPOSIT, gecmis.get(1).getType());
    }

    // ===================== TransactionService (doğrudan) =====================

    @Test
    void transactionService_record_basariliKayitOlusturur() {
        Account hesap = accountService.createAccount("Ali", "STANDARD", 77.0);
        Transaction kayit = transactionService.record(hesap, TransactionType.DEPOSIT, 5.0, "deneme");
        assertEquals(TransactionStatus.SUCCESS, kayit.getStatus());
        assertEquals(77.0, kayit.getBalanceAfter(), TOLERANS);
    }

    @Test
    void transactionService_gunlukToplam_kayitYokkenSifir() {
        String no = hesapAc("STANDARD", 0.0);
        assertEquals(0.0, transactionService.getDailyWithdrawalTotal(no), TOLERANS);
    }

    @Test
    void transactionService_gunlukToplam_yalnizBasariliCekimleriTopla() {
        String no = hesapAc("STANDARD", 100.0);
        kayitEkle(no, TransactionType.WITHDRAWAL, 10.0, TransactionStatus.SUCCESS, LocalDateTime.now());
        kayitEkle(no, TransactionType.WITHDRAWAL, 20.0, TransactionStatus.SUCCESS, LocalDateTime.now());
        kayitEkle(no, TransactionType.WITHDRAWAL, 999.0, TransactionStatus.FAILED, LocalDateTime.now());
        kayitEkle(no, TransactionType.DEPOSIT, 999.0, TransactionStatus.SUCCESS, LocalDateTime.now());
        assertEquals(30.0, transactionService.getDailyWithdrawalTotal(no), TOLERANS);
    }

    // ===================== generateAccountNumber =====================

    @Test
    @Tag("hata")
    void createAccount_ayniRastgeleTohum_hesapNumarasiCakisir() {
        // R-1.5: generateAccountNumber üretilen numaranın benzersizliğini kontrol etmiyor.
        // Random alanı yansıma (reflection) ile aynı tohumla kurulunca iki hesap aynı numarayı alır. Rapor: H-16
        AccountService hedef = AopTestUtils.getTargetObject(accountService);
        Object orijinal = ReflectionTestUtils.getField(hedef, "random");
        try {
            ReflectionTestUtils.setField(hedef, "random", new Random(42L));
            String ilk = accountService.createAccount("Ali", "STANDARD", 0.0).getAccountNumber();
            ReflectionTestUtils.setField(hedef, "random", new Random(42L));
            String ikinci = accountService.createAccount("Veli", "STANDARD", 0.0).getAccountNumber();
            assertNotEquals(ilk, ikinci);
        } finally {
            ReflectionTestUtils.setField(hedef, "random", orijinal);
        }
    }
}