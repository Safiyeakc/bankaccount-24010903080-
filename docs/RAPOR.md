# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Safiye Akçay
**Öğrenci No:** 24010903080
**Tarih:** 05.12.2026
**Kısım 1 Repo URL (BankAccount):** https://github.com/Safiyeakc/bankaccount-24010903080-
**Kısım 2 Repo URL (Selenium + Cucumber):** https://github.com/Safiyeakc/bil002-kisim2-selenium-cucumber
---
# KISIM 1 — BankAccount API Testleri
## 1. Statik Test Sonuçları
(SonarQube / Checkstyle bulguları)

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | Checkstyle | Proje geneli | `mvn checkstyle:check` çalıştırıldı, stil/format ihlali bulunmadı (`BUILD SUCCESS`). | Bilgi | Mevcut kaynak ve test dosyaları proje Checkstyle kurallarına uygundur. |
| 2 | SonarQube | `AccountService.java:200` | `java:S1172` — Kullanılmayan metot parametresi `target` (`validateTransferParties(Account source, Account target)`) | Orta | **Gereksinim ihlalinin belirtisi.** `target` parametresi alınıyor ama hiç denetlenmiyor: hedef hesabın durumu ve kaynak = hedef koşulu kontrol edilmiyor (R-4.3, R-4.4). Testlerle doğrulandı → **H-12, H-13, H-14** |
| 3 | SonarQube | `TransactionService.java:29` | `java:S6213` — Metot adı `record`, Java 16+ kısıtlı tanımlayıcısıyla aynı | Düşük | Bakım/okunabilirlik bulgusu; derlemeyi ve davranışı etkilemiyor, gereksinim ihlali değil |
| 4 | SonarQube | `Account.java:56` | `java:S8688` — `LocalDateTime.now()` saat dilimi (`ZoneId`/`Clock`) belirtilmeden çağrılıyor | Bilgi | Zaman damgası sunucunun varsayılan saat dilimine bağlı. G-6 "gün"ü zaten sunucu yerel saatine göre tanımladığı için ihlal değil; ancak `Clock` enjekte edilmemesi zamana bağlı kuralların (günlük limit) test edilmesini zorlaştırıyor |
| 5 | SonarQube | `Account.java:63` | `java:S8688` — `updatedAt = LocalDateTime.now()` saat dilimi belirtilmeden | Bilgi | Satır 4 ile aynı gerekçe |
| 6 | SonarQube | `Transaction.java:59` | `java:S8688` — İşlem `timestamp`'i `LocalDateTime.now()` ile saat dilimi belirtilmeden atanıyor | Bilgi | Günlük çekim limiti bu zaman damgasına göre hesaplandığından test edilebilirliği etkiler (bkz. H-15 bağlamı); tek başına gereksinim ihlali değil |
| 7 | SonarQube | `GlobalExceptionHandler.java:71` | `java:S8688` — Hata yanıtındaki `timestamp` saat dilimi belirtilmeden üretiliyor | Bilgi | Yalnızca hata gövdesindeki zaman alanını etkiler; §7 formatına uygun |
---

## 2. Kara Kutu Test Vakaları

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---------|-------|----------|-------------|-------|
| EP-01 (`deposit_gecerliMiktar_basarili`) | ACTIVE STANDARD hesap (100 TL), `amount = 500.0` (geçerli sınıf) | Bakiye 600.0 TL olur | Bakiye 600.0 TL oldu | ✔ |
| EP-02 (`deposit_sifirMiktar_reddedilmeli`) | ACTIVE STANDARD hesap (100 TL), `amount = 0.0` (geçersiz sınıf) | `IllegalArgumentException` fırlatılır, bakiye 100.0 kalır | İşlem reddedilmedi, 0 TL yatırma kabul edildi (`@Tag("hata")`) | ✘ |
| EP-03 (`deposit_negatifMiktar_reddedilmeli`) | ACTIVE STANDARD hesap (100 TL), `amount = -50.0` (geçersiz sınıf) | `IllegalArgumentException` fırlatılır, bakiye 100.0 kalır | `IllegalArgumentException` fırlatıldı, bakiye korundu | ✔ |
| EP-04 (`deposit_dondurulmusHesap_reddedilmeli`) | `FROZEN` STANDARD hesap (100 TL), `amount = 50.0` | `InvalidAccountStateException` fırlatılır, durum/bakiye değişmez | `InvalidAccountStateException` fırlatıldı | ✔ |
| EP-05 (`deposit_kapaliHesap_reddedilmeli`) | `CLOSED` STANDARD hesap (0 TL), `amount = 50.0` | `InvalidAccountStateException` fırlatılır, durum/bakiye değişmez | `InvalidAccountStateException` fırlatıldı | ✔ |
| EP-06 (`deposit_olmayanHesap_reddedilmeli`) | Olmayan hesap no (`0000000000`), `amount = 100.0` | `AccountNotFoundException` fırlatılır | `AccountNotFoundException` fırlatıldı | ✔ |
| EP-07 (`deposit_premiumHesapGecerliMiktar_basarili`) | ACTIVE `PREMIUM` hesap (0 TL), `amount = 30000.0` | Bakiye 30000.0 TL olur | Bakiye 30000.0 TL oldu | ✔ |
| EP-08 (`withdraw_gecerliMiktar_basarili`) | ACTIVE STANDARD hesap (1000 TL), `amount = 300.0` | Bakiye 700.0 TL olur | Bakiye 700.0 TL oldu | ✔ |
| EP-09 (`withdraw_negatifMiktar_reddedilmeli`) | ACTIVE STANDARD hesap (1000 TL), `amount = -10.0` | `IllegalArgumentException` fırlatılır, bakiye 1000.0 kalır | `IllegalArgumentException` fırlatıldı | ✔ |
| EP-10 (`withdraw_dondurulmusHesap_reddedilmeli`) | `FROZEN` STANDARD hesap (1000 TL), `amount = 100.0` | `InvalidAccountStateException` fırlatılır, bakiye 1000.0 kalır | Dondurulmuş hesaptan çekim reddedilmedi (`@Tag("hata")`) | ✘ |
| EP-11 (`withdraw_kapaliHesap_reddedilmeli`) | `CLOSED` STANDARD hesap (0 TL), `amount = 100.0` | `InvalidAccountStateException` fırlatılır | Durum kontrolü yerine önce `InsufficientBalanceException` fırlatıldı (`@Tag("hata")`) | ✘ |
| EP-12 (`withdraw_olmayanHesap_reddedilmeli`) | Olmayan hesap no (`0000000000`), `amount = 100.0` | `AccountNotFoundException` fırlatılır | `AccountNotFoundException` fırlatıldı | ✔ |
| EP-13 (`createAccount_bosluklardanOlusanIsim_reddedilmeli`) | `ownerName = "   "`, `accountType = "STANDARD"`, `initialBalance = 100.0` | `IllegalArgumentException` fırlatılır | `IllegalArgumentException` fırlatıldı | ✔ |
| EP-14 (`createAccount_nullIsim_reddedilmeli`) | `ownerName = null`, `accountType = "STANDARD"`, `initialBalance = 100.0` | `IllegalArgumentException` fırlatılır | `IllegalArgumentException` fırlatıldı | ✔ |
| EP-15 (`createAccount_bosStringIsim_reddedilmeli`) | `ownerName = ""`, `accountType = "STANDARD"`, `initialBalance = 100.0` | `IllegalArgumentException` fırlatılır | `IllegalArgumentException` fırlatıldı | ✔ |
| EP-16 (`createAccount_kucukHarfliHesapTuru_reddedilmeli`) | `ownerName = "Ali"`, `accountType = "standard"`, `initialBalance = 100.0` | `IllegalArgumentException` fırlatılır | `IllegalArgumentException` fırlatıldı | ✔ |
| EP-17 (`createAccount_nullHesapTuru_reddedilmeli`) | `ownerName = "Ali"`, `accountType = null`, `initialBalance = 100.0` | `IllegalArgumentException` fırlatılır | `IllegalArgumentException` fırlatıldı | ✔ |
| EP-18 (`createAccount_tanimsizHesapTuru_reddedilmeli`) | `ownerName = "Ali"`, `accountType = "GOLD"`, `initialBalance = 100.0` | `IllegalArgumentException` fırlatılır | `IllegalArgumentException` fırlatıldı | ✔ |
| EP-19 (`createAccount_nullBaslangicBakiyesi_sifirKabulEdilir`) | `ownerName = "Ali"`, `accountType = "STANDARD"`, `initialBalance = null` | Bakiye varsayılan `0.0` olarak oluşturulur | Bakiye `0.0` olarak oluşturuldu | ✔ |
| EP-20 (`createAccount_gecerli_aktifDurumdaOlusur`) | Geçerli hesap açma bilgileri (`"STANDARD"`, `0.0`) | Hesap `ACTIVE` durumunda oluşturulur | Hesap `ACTIVE` durumunda oluşturuldu | ✔ |
| EP-21 (`createAccount_100HesapBenzersizNumaraUretir`) | 100 ardışık `createAccount` çağrısı | 10 haneli, 0 ile başlamayan 100 benzersiz numara | 100 benzersiz, kurala uygun numara üretildi | ✔ |
| EP-22 (`createAccount_islemKaydiOlusmaz`) | Yeni hesap açma (`initialBalance = 500.0`) | İşlem geçmişi boş liste döner | İşlem geçmişi boş liste döndü | ✔ |
| EP-23 (`deposit_gecersizTutar_failedKaydiOlusur`) | Geçersiz tutarla yatırma (`amount = -5.0`) | `DEPOSIT / FAILED` işlem kaydı oluşur | Başarısız işlem kaydı oluşturulmadı (`@Tag("hata")`) | ✘ |
| EP-24 (`deposit_dondurulmusHesap_failedKaydiOlusur`) | `FROZEN` hesaba reddedilen yatırma (`amount = 50.0`) | `DEPOSIT / FAILED` kaydı oluşur (`balanceAfter = 100.0`) | Başarısız işlem kaydı oluşturulmadı (`@Tag("hata")`) | ✘ |
| EP-25 (`deposit_limitAsimi_failedKaydiOlusur`) | STANDARD limit üstü yatırma (`amount = 10000.01`) | `DEPOSIT / FAILED` kaydı oluşur (`balanceAfter = 100.0`) | Başarısız işlem kaydı oluşturulmadı (`@Tag("hata")`) | ✘ |
| EP-26 (`deposit_basarili_successKaydiOlusur`) | Başarılı yatırma (100 TL üzerine `500.0` TL) | `DEPOSIT / SUCCESS` kaydı (`amount=500.0`, `balanceAfter=600.0`) | Beklenen `SUCCESS` kaydı oluştu | ✔ |
| EP-27 (`withdraw_basarili_successKaydiOlusur`) | Başarılı çekim (1000 TL bakiyeden `300.0` TL) | `WITHDRAWAL / SUCCESS` kaydı (`amount=300.0`, `balanceAfter=700.0`) | Beklenen `SUCCESS` kaydı oluştu | ✔ |
| EP-28 (`withdraw_yetersizBakiye_failedKaydiOlusur`) | Yetersiz bakiye ile çekim (1000 TL bakiyeden `1000.01` TL) | `WITHDRAWAL / FAILED` kaydı (`balanceAfter = 1000.0`) | Başarısız işlem kaydı oluşturulmadı (`@Tag("hata")`) | ✘ |
| EP-29 (`withdraw_dondurulmusHesap_failedKaydiOlusur`) | `FROZEN` hesaptan reddedilen çekim (`amount = 100.0`) | `InvalidAccountStateException` fırlatılır ve `WITHDRAWAL / FAILED` kaydı oluşur | İşlem reddedilmedi (istisna fırlatılmadı) (`@Tag("hata")`) | ✘ |
| EP-30 (`transactionHistory_olmayanHesap_reddedilmeli`) | Olmayan hesap numarası (`0000000000`) ile geçmiş sorgusu | `AccountNotFoundException` fırlatılır | `AccountNotFoundException` fırlatıldı | ✔ |
| EP-31 (`olmayanHesap_dondurCozKapatFaiz_reddedilmeli`) | Olmayan hesap no ile `freeze`, `unfreeze`, `close`, `calculateInterest` | Her biri `AccountNotFoundException` fırlatır | Tümü `AccountNotFoundException` fırlattı | ✔ |
| EP-32 (`interest_standard1000_1002_50`) | `STANDARD` hesap (`1000.0` TL) aylık faiz uygulaması | Faiz `2.50` TL, yeni bakiye `1002.50` TL | Kuruş kısmı kesilerek faiz `2.0` TL hesaplandı, bakiye `1002.0` TL oldu (`@Tag("hata")`) | ✘ |
| EP-33 (`interest_premium1000_1004_17`) | `PREMIUM` hesap (`1000.0` TL) aylık faiz uygulaması | Faiz `4.17` TL, yeni bakiye `1004.17` TL | Kuruş kısmı kesilerek faiz `4.0` TL hesaplandı, bakiye `1004.0` TL oldu (`@Tag("hata")`) | ✘ |
| EP-34 (`interest_sifirBakiye_bakiyeDegismez`) | `STANDARD` sıfır bakiyeli hesaba faiz uygulaması | Faiz `0.00` TL, bakiye `0.00` TL kalır | Bakiye `0.00` TL kaldı | ✔ |
| EP-35 (`interest_dondurulmusHesap_reddedilmeli`) | `FROZEN` hesaba (`1000.0` TL) faiz uygulaması | `InvalidAccountStateException` fırlatılır, bakiye `1000.0` | `InvalidAccountStateException` fırlatıldı, bakiye korundu | ✔ |
| EP-36 (`interest_kapaliHesap_reddedilmeli`) | `CLOSED` hesaba (`0.0` TL) faiz uygulaması | `InvalidAccountStateException` fırlatılır, bakiye `0.0` | `InvalidAccountStateException` fırlatıldı | ✔ |
| EP-37 (`interest_interestKaydiOlusur`) | Başarılı faiz uygulaması sonrası işlem kaydı | `INTEREST / SUCCESS` kaydı (`amount=2.50`, `balanceAfter=1002.50`) | Kayıtta `amount = 2.0` ve `balanceAfter = 1002.0` oluştu (`@Tag("hata")`) | ✘ |
| EP-38 (`history_successVeFailedBirlikteDoner`) | 2 başarılı + 1 başarısız işlem sonrası geçmiş sorgusu | Toplam 3 kayıt (2 `SUCCESS`, 1 `FAILED`) döner | Sadece `SUCCESS` kayıtları döndü (`@Tag("hata")`) | ✘ |
| EP-39 (`history_enYeniIslemIlkSirada`) | Zaman aralıklı 3 ardışık işlem sonrası geçmiş sıralaması | İşlemler en yeniden eskiye (azalan tarih) sıralanır | En yeni işlem ilk sırada döndü | ✔ |
| EP-40 (`hesap_dondurulmusVeKapaliHesapSorgulanabilir`) | `FROZEN` ve `CLOSED` hesaplarda hesap ve geçmiş sorgusu | Sorgulama engellenmez, istisna fırlatılmaz | Hesap bilgisi ve geçmiş başarıyla sorgulandı | ✔ |

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---------|----------|-------|-------------|----------|-------------|-------|
| BVA-01 (`deposit_sifirTL_sinirDegeri`) | `amount` (yatırma) | Alt sınır: 0 | `0.0` (STANDARD, bakiye 100) | `IllegalArgumentException`, bakiye 100.0 kalır | İstisna fırlatılmadı, 0 TL yatırma kabul edildi (H-01) | ✘ |
| BVA-02 (`deposit_birKurus_minimumGecerli`) | `amount` (yatırma) | Alt sınırın hemen üstü | `0.01` | Kabul, bakiye 100.01 | Bakiye 100.01 oldu | ✔ |
| BVA-03 (`deposit_standartMaksimum_10000TL`) | `amount`, STANDARD yatırma limiti | Üst sınır: 10.000,00 (kapsayıcı) | `10000.0` | Kabul, bakiye 10000.0 | Bakiye 10000.0 oldu | ✔ |
| BVA-04 (`deposit_standartMaksimumuAsan_10001TL`) | `amount`, STANDARD yatırma limiti | Üst sınır: 10.000,00 | `10000.01` | `LimitExceededException`, bakiye değişmez | `LimitExceededException` fırlatıldı, bakiye korundu | ✔ |
| BVA-05 (`withdraw_tamBakiye_cekilebilmeli`) | `amount` (çekim) | Bakiye (1000,00) | `1000.0` (= bakiye) | Kabul, bakiye 0.0 olur | `InsufficientBalanceException` fırlatıldı (H-06) | ✘ |
| BVA-06 (`withdraw_bakiyedenFazla_reddedilmeli`) | `amount` (çekim) | Bakiye (1000,00) | `1000.01` | `InsufficientBalanceException`, bakiye 1000.0 kalır | `InsufficientBalanceException` fırlatıldı, bakiye korundu | ✔ |
| BVA-07 (`deposit_standartMaksimumunAlti_9999_99TL`) | `amount`, STANDARD yatırma limiti | Üst sınırın hemen altı | `9999.99` | Kabul, bakiye 9999.99 | Bakiye 9999.99 oldu | ✔ |
| BVA-08 (`deposit_premiumMaksimum_50000TL`) | `amount`, PREMIUM yatırma limiti | Üst sınır: 50.000,00 | `50000.0` | Kabul, bakiye 50000.0 | Bakiye 50000.0 oldu | ✔ |
| BVA-09 (`deposit_premiumMaksimumuAsan_50000_01TL`) | `amount`, PREMIUM yatırma limiti | Üst sınır: 50.000,00 | `50000.01` | `LimitExceededException`, bakiye değişmez | `LimitExceededException` fırlatıldı, bakiye korundu | ✔ |
| BVA-10 (`withdraw_bakiyedenBirKurusAz_cekilebilmeli`) | `amount` (çekim) | Bakiyenin hemen altı | `999.99` (bakiye 1000) | Kabul, kalan 0.01 | Bakiye 0.01 oldu | ✔ |
| BVA-11 (`withdraw_sifirTL_reddedilmeli`) | `amount` (çekim) | Alt sınır: 0 | `0.0` | `IllegalArgumentException`, bakiye değişmez | `IllegalArgumentException` fırlatıldı | ✔ |
| BVA-12 (`withdraw_birKurus_minimumGecerli`) | `amount` (çekim) | Alt sınırın hemen üstü | `0.01` | Kabul, bakiye 999.99 | Bakiye 999.99 oldu | ✔ |
| BVA-13 (`withdraw_standartGunlukLimit_5000TL`) | `amount`, STANDARD günlük çekim limiti | 5.000,00 (kapsayıcı) | `5000.0` (tek çekim) | Kabul, bakiye 5000.0 | Bakiye 5000.0 oldu | ✔ |
| BVA-14 (`withdraw_standartGunlukLimitiAsan_5000_01TL`) | `amount`, STANDARD günlük çekim limiti | 5.000,00 | `5000.01` | `LimitExceededException`, bakiye değişmez | `LimitExceededException` fırlatıldı, bakiye korundu | ✔ |
| BVA-15 (`withdraw_standartGunlukToplamTamLimit_kabul`) | Günlük çekim toplamı, STANDARD | 5.000,00 | `4999.99` + `0.01` (toplam 5000.00) | İkinci çekim kabul, bakiye 5000.0 | Bakiye 5000.0 oldu | ✔ |
| BVA-16 (`withdraw_standartGunlukToplamLimiteBirKurusAsar_reddedilmeli`) | Günlük çekim toplamı, STANDARD | 5.000,00 | `4999.99` + `0.02` (toplam 5000.01) | İkinci çekim `LimitExceededException`, bakiye değişmez | `LimitExceededException` fırlatıldı, bakiye korundu | ✔ |
| BVA-17 (`withdraw_premiumGunlukLimit_20000TL`) | `amount`, PREMIUM günlük çekim limiti | 20.000,00 (kapsayıcı) | `20000.0` (bakiye 30000) | Kabul, bakiye 10000.0 | `LimitExceededException`: "Günlük çekim limiti aşıldı: 20000.0 TL" (H-07) | ✘ |
| BVA-18 (`withdraw_premiumGunlukLimitiAsan_20000_01TL`) | `amount`, PREMIUM günlük çekim limiti | 20.000,00 | `20000.01` | `LimitExceededException`, bakiye değişmez | `LimitExceededException` fırlatıldı, bakiye korundu | ✔ |
| BVA-19 (`createAccount_sifirBaslangicBakiyesi_kabul`) | `initialBalance` | Alt sınır: 0 | `0.0` | Hesap açılır, bakiye 0.0 | Bakiye 0.0 ile açıldı | ✔ |
| BVA-20 (`createAccount_eksiBirKurusBaslangicBakiyesi_reddedilmeli`) | `initialBalance` | Alt sınırın hemen altı | `-0.01` | `IllegalArgumentException` | İstisna fırlatılmadı, negatif başlangıç bakiyesi kabul edildi (H-08) | ✘ |
| BVA-21 (`interest_kurusYuvarlama_yarimYukari`) | Aylık faiz tutarı (kuruş yuvarlama) | 0,01 TL (faiz 0,0125 → 0,01) | STANDARD, bakiye `5.00` | Faiz 0.01, bakiye 5.01 | Faiz kuruş kısmı kaybolarak bakiye 5.0 kaldı (H-04) | ✘ |

### 2.3 Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 | K7 | K8 | K9 | K10 | K11 | K12 | K13 | K14 | K15 | KL-01 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| **Koşul 1:** Kaynak hesap mevcut mu? | E | E | E | E | E | E | E | E | E | E | E | **H** | E | E | E | E |
| **Koşul 2:** Hedef hesap mevcut mu? | E | E | E | E | E | E | E | E | E | E | **H** | - | E | E | E | E |
| **Koşul 3:** Kaynak ve hedef farklı mı? | E | E | E | **H** | E | E | E | E | E | E | - | - | E | E | E | E |
| **Koşul 4:** Kaynak hesap `ACTIVE` mı? | E | **H** (FROZEN) | E | - | **H** (CLOSED) | E | E | E | E | E | - | - | E | E | E | E |
| **Koşul 5:** Hedef hesap `ACTIVE` mı? | E | - | **H** (FROZEN) | - | - | **H** (CLOSED) | E | E | E | E | - | - | E | E | E | E |
| **Koşul 6:** Tutar geçerli mi (`> 0`)? | E | - | - | - | - | - | E | E | **H** (`0.0`) | E (`0.01`) | - | - | E | E | E | - |
| **Koşul 7:** Bakiye yeterli mi (`>= tutar`)? | E | - | - | - | - | - | **H** | E (`=bakiye`) | - | E | - | - | E | E (`100K`) | E | - |
| **Eylem:** Beklenen Sonuç | Transfer onaylanır | `InvalidAccountStateException` | `InvalidAccountStateException` | `IllegalArgumentException` | `InvalidAccountStateException` | `InvalidAccountStateException` | `InsufficientBalanceException` | Transfer onaylanır (bakiye 0) | `IllegalArgumentException` | Transfer onaylanır | `AccountNotFoundException` | `AccountNotFoundException` | 2 hesapta `TRANSFER/SUCCESS` | Üst limit uygulanmaz, onaylanır | Günlük çekim limitini etkilemez | Reddedilen deneme limite eklenmez |
| **Test ID** | KT-K01 | KT-K02 | KT-K03 | KT-K04 | KT-K05 | KT-K06 | KT-K07 | KT-K08 | KT-K09 | KT-K10 | KT-K11 | KT-K12 | KT-K13 | KT-K14 | KT-K15 | KL-01 |
| **Sonuç** | ✔ | ✔ | ✘ (H-12) | ✘ (H-14) | ✔ | ✘ (H-13) | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |

### 2.4 Durum Geçiş Tablosu

| Test ID | Başlangıç Durumu | Olay / Koşul | Beklenen Durum ve Sonuç | Gerçekleşen Durum ve Sonuç | Sonuç |
|---------|------------------|--------------|-------------------------|----------------------------|-------|
| ST-01 (`hesap_aktiftenDonduruldu`) | `ACTIVE` (250 TL) | `freezeAccount()` | `FROZEN`, bakiye 250.0 korunur | `FROZEN`, bakiye 250.0 korundu | ✔ |
| ST-02 (`hesap_donduruldutanAktife`) | `FROZEN` (250 TL) | `unfreezeAccount()` | `ACTIVE`, bakiye 250.0 korunur | `ACTIVE`, bakiye 250.0 korundu | ✔ |
| ST-03 (`hesap_aktiftenKapali`) | `ACTIVE` (0 TL) | `closeAccount()` `[bakiye == 0]` | `CLOSED` | `CLOSED` | ✔ |
| ST-04 (`hesap_kapaliHesapYenidenAcilamaz`) | `CLOSED` (0 TL) | `unfreezeAccount()` | `InvalidAccountStateException`, durum `CLOSED` kalır | `InvalidAccountStateException` fırlatıldı, `CLOSED` kaldı | ✔ |
| ST-05 (`hesap_dondurulmusHesapKapatma_bakiyeSifirsa`) | `FROZEN` (0 TL) | `closeAccount()` `[bakiye == 0]` | `CLOSED` | `CLOSED` | ✔ |
| ST-06 (`hesap_aktifHesapDondurmaKaldirma_reddedilmeli`) | `ACTIVE` (100 TL) | `unfreezeAccount()` | `InvalidAccountStateException`, durum `ACTIVE` kalır | `InvalidAccountStateException` fırlatıldı, `ACTIVE` kaldı | ✔ |
| ST-07 (`hesap_aktifHesapBakiyeliKapatma_reddedilmeli`) | `ACTIVE` (100 TL) | `closeAccount()` `[bakiye != 0]` | `InvalidAccountStateException`, durum `ACTIVE` kalır | İstisna fırlatılmadı, bakiyeli hesap kapatıldı (H-09) | ✘ |
| ST-08 (`hesap_dondurulmusHesapTekrarDondurma_reddedilmeli`) | `FROZEN` (100 TL) | `freezeAccount()` | `InvalidAccountStateException`, durum `FROZEN` kalır | İstisna fırlatılmadı, tekrar dondurma kabul edildi (H-11) | ✘ |
| ST-09 (`hesap_dondurulmusHesapBakiyeliKapatma_reddedilmeli`) | `FROZEN` (100 TL) | `closeAccount()` `[bakiye != 0]` | `InvalidAccountStateException`, durum `FROZEN` kalır | İstisna fırlatılmadı, bakiyeli dondurulmuş hesap kapatıldı (H-10) | ✘ |
| ST-10 (`hesap_kapaliHesapDondurma_reddedilmeli`) | `CLOSED` (0 TL) | `freezeAccount()` | `InvalidAccountStateException`, durum `CLOSED` kalır | `InvalidAccountStateException` fırlatıldı, `CLOSED` kaldı | ✔ |
| ST-11 (`hesap_kapaliHesapTekrarKapatma_reddedilmeli`) | `CLOSED` (0 TL) | `closeAccount()` | `InvalidAccountStateException`, durum `CLOSED` kalır | `InvalidAccountStateException` fırlatıldı, `CLOSED` kaldı | ✔ |
| ST-12 (`hesap_dondurCozKapat_islemKaydiOlusturmaz`) | `ACTIVE` (0 TL) | `freeze` → `unfreeze` → `close` | İşlem geçmişi boş kalır | İşlem geçmişi boş döndü | ✔ |
| ST-13 (`hesap_cozulenHesapta_islemYapilabilir`) | `FROZEN` (100 TL) | `unfreezeAccount()` → `deposit(50.0)` | Durum `ACTIVE`, bakiye 150.0 olur | Durum `ACTIVE`, bakiye 150.0 oldu | ✔ |
---

## 3. Beyaz Kutu Test Sonuçları

![JaCoCo Kapsama Raporu Ekran Görüntüsü](img/jacoco_kod_kapsama.png)

**JaCoCo Kod Kapsama Raporu Değerlendirmesi:**

Yukarıdaki JaCoCo raporunda görüldüğü üzere, beyaz kutu testleri sonrasında projenin iş mantığını barındıran `tr.edu.sakarya.bil002.service` paketinde hem **komut (statement)** hem de **dal (branch)** bazında **%100 kapsama** sağlanmıştır.

* **Proje Geneli (`Total`):** Toplam 1.283 komuttan 839'u kapsanmış (**%65**), karar noktası içeren toplam 52 daldan 50'si çalıştırılarak **%96 dal kapsamına** ulaşılmıştır.
* **Kapsanmayan Diğer Paketler:** `tr.edu.sakarya.bil002.exception` paketindeki 2 kaçırılmış dal `GlobalExceptionHandler` sınıfına aittir. `controller` (**%10**), `dto` (**%0**) ve `exception` (**%16**) paketlerinin düşük görünmesinin nedeni, beyaz kutu birim testlerinin doğrudan servis katmanı (`AccountService` ve `TransactionService`) metotlarını hedeflemesidir; HTTP katmanı ve istisna eşlemeleri entegrasyon testleri (`MockMvc`) kapsamında ele alınacaktır.

- Branch Coverage: %100 ( proje geneli: %96 — 50/52 dal)
- Statement Coverage: %100 ( proje geneli komut kapsamı: %65)

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|-------|-------------|-------------|--------------|
| `createAccount` | `ownerName == null` | `createAccount_nullIsim_ilkKosulDogru` | ✔ |
| `createAccount` | `ownerName.isBlank()` | `createAccount_bosIsim_ikinciKosulDogru` | ✔ |
| `createAccount` | tür STANDARD değil **ve** PREMIUM değil | `createAccount_gecersizTur_standardDegilPremiumDegil` | ✔ |
| `createAccount` | tür PREMIUM (ikinci koşul yanlış) | `createAccount_premiumTur_ikinciKosulYanlis` | ✔ |
| `createAccount` | tür STANDARD (ilk koşul yanlış) | `createAccount_standardTur_ilkKosulYanlis` | ✔ |
| `createAccount` | `initialBalance != null` (doğru kol) | `createAccount_doluBakiye_degerKullanilir` | ✔ |
| `createAccount` | `initialBalance != null` (yanlış kol, `null`) | `createAccount_nullBakiye_sifirAtanir` | ✔ |
| `createAccount` | `ownerName.trim()` | `createAccount_isimKirpilir` | ✔ |
| `createAccount` | negatif bakiye dalı (kodda yok) | `createAccount_negatifBakiyeKontroluYok` | ✔ (H-08) |
| `createAccount` / `generateAccountNumber` | benzersizlik kontrolü (kodda yok) | `createAccount_ayniRastgeleTohum_hesapNumarasiCakisir` | ✔ (H-16) |
| `findAccount` | hesap mevcut | `findAccount_mevcutHesap_doludur` | ✔ |
| `findAccount` | hesap yok | `findAccount_olmayanHesap_bostur` | ✔ |
| `getAccount` | `orElseThrow` (hesap yok) | `getAccount_olmayanHesap_istisnaFirlatir` | ✔ |
| `getAllAccounts` | liste döndürme | `getAllAccounts_yeniHesapListedeVar` | ✔ |
| `deposit` | `amount == null` | `deposit_nullTutar_reddedilir` | ✔ |
| `deposit` | `amount < 0` | `deposit_negatifTutar_reddedilir` | ✔ |
| `deposit` | `amount == 0` (kodda `<`, olması gereken `<=`) | `deposit_sifirTutar_kosulSinirHatasi` | ✔ (H-01) |
| `deposit` → `requireActive` | hesap ACTIVE değil | `deposit_donmusHesap_requireActiveDali` | ✔ |
| `deposit` → `checkDepositLimit` | STANDARD limiti aşıldı | `deposit_standartLimitAsimi_ternaryStandartDali` | ✔ |
| `deposit` → `checkDepositLimit` | PREMIUM limiti aşıldı | `deposit_premiumLimitAsimi_ternaryPremiumDali` | ✔ |
| `deposit` → `checkDepositLimit` | PREMIUM, limit içinde | `deposit_premiumLimitIci_basarili` | ✔ |
| `deposit` → `checkDepositLimit` | STANDARD, tam limit (`amount == limit`) | `deposit_standartTamLimit_basarili` | ✔ |
| `withdraw` | `amount == null` | `withdraw_nullTutar_reddedilir` | ✔ |
| `withdraw` | `amount <= 0` | `withdraw_sifirTutar_reddedilir` | ✔ |
| `withdraw` | hesap durumu kontrolü (kodda yok) | `withdraw_donmusHesap_durumKontroluYok` | ✔ (H-02) |
| `withdraw` → `ensureSufficientBalance` | `amount > bakiye` | `withdraw_yetersizBakiye_reddedilir` | ✔ |
| `withdraw` → `ensureSufficientBalance` | `amount == bakiye` (kodda `>=`, olması gereken `>`) | `withdraw_tamBakiye_esitlikDaliHatasi` | ✔ (H-06) |
| `withdraw` → `checkDailyWithdrawalLimit` | STANDARD: `total > 5000` doğru ve yanlış kol | `withdraw_gunlukLimitKontrol_standart` | ✔ |
| `withdraw` → `checkDailyWithdrawalLimit` | PREMIUM: `total >= 20000` doğru ve yanlış kol | `withdraw_gunlukLimitKontrol_premium` | ✔ |
| `withdraw` → `checkDailyWithdrawalLimit` | PREMIUM: `total == 20000` (kodda `>=`, olması gereken `>`) | `withdraw_premiumTamLimit_esitlikDaliHatasi` | ✔ (H-07) |
| `getDailyWithdrawalTotal` | önceki günün çekimi toplama girmemeli | `withdraw_oncekiGununCekimleri_limiteSayilmamali` | ✔ (H-15) |
| `getDailyWithdrawalTotal` | `FAILED` kayıtlar toplama girmez | `withdraw_basarisizCekimKaydi_limiteSayilmaz` | ✔ |
| `getDailyWithdrawalTotal` | `TRANSFER` kayıtları toplama girmez | `withdraw_transferKaydi_limiteSayilmaz` | ✔ |
| `getDailyWithdrawalTotal` | kayıt yokken sıfır, yalnızca başarılı çekimler toplanır | `transactionService_gunlukToplam_kayitYokkenSifir`, `transactionService_gunlukToplam_yalnizBasariliCekimleriTopla` | ✔ |
| `transfer` | `amount == null` | `transfer_nullTutar_reddedilir` | ✔ |
| `transfer` | `amount <= 0` | `transfer_sifirTutar_reddedilir` | ✔ |
| `transfer` | kaynak hesap yok | `transfer_olmayanKaynak_reddedilir` | ✔ |
| `transfer` | hedef hesap yok | `transfer_olmayanHedef_reddedilir` | ✔ |
| `transfer` → `validateTransferParties` | kaynak ACTIVE değil | `transfer_kaynakDonmus_validateTransferPartiesDali` | ✔ |
| `transfer` → `validateTransferParties` | hedef ACTIVE değil (kodda yok) | `transfer_hedefDonmus_hedefKontroluYok`, `transfer_hedefKapali_hedefKontroluYok` | ✔ (H-12, H-13) |
| `transfer` | kaynak ile hedef aynı hesap (kodda yok) | `transfer_ayniHesap_kontrolDaliYok` | ✔ (H-14) |
| `transfer` | `kaynak.bakiye < amount` (doğru kol) | `transfer_yetersizBakiye_reddedilir` | ✔ |
| `transfer` | `kaynak.bakiye < amount` (yanlış kol, `amount == bakiye`) | `transfer_tamBakiye_basarili` | ✔ |
| `transfer` | iki `TRANSFER` kaydı ve `balanceAfter` değerleri | `transfer_basarili_ikiKayitVeBalanceAfter` | ✔ |
| `freezeAccount` | durum CLOSED | `freeze_kapaliHesap_reddedilir` | ✔ |
| `freezeAccount` | durum ACTIVE (başarılı) | `freeze_aktifHesap_donar` | ✔ |
| `freezeAccount` | durum FROZEN (kodda yok) | `freeze_zatenDonmusHesap_dalEksik` | ✔ (H-11) |
| `unfreezeAccount` | durum FROZEN değil | `unfreeze_aktifHesap_reddedilir` | ✔ |
| `unfreezeAccount` | durum FROZEN (başarılı) | `unfreeze_donmusHesap_aktifOlur` | ✔ |
| `closeAccount` | durum CLOSED | `close_zatenKapali_reddedilir` | ✔ |
| `closeAccount` | durum ACTIVE, bakiye 0 (başarılı) | `close_sifirBakiyeliAktif_kapanir` | ✔ |
| `closeAccount` | bakiye ≠ 0 kontrolü (kodda yok) | `close_bakiyeliHesap_bakiyeKontroluYok` | ✔ (H-09, H-10) |
| `calculateInterest` | oran seçimi: STANDARD (%3) | `calculateInterest_standartHesap_dogruFaiz` | ✔ |
| `calculateInterest` | oran seçimi: PREMIUM (%5) | `calculateInterest_premiumHesap_dogruFaiz` | ✔ |
| `calculateInterest` → `requireActive` | hesap ACTIVE değil | `calculateInterest_donmusHesap_reddedilir` | ✔ |
| `calculateInterest` | `INTEREST` kaydı oluşur | `calculateInterest_interestKaydiOlusur` | ✔ |
| `calculateInterest` | `longValue()` ile kuruş kaybı | `calculateInterest_longValueKusurKaybi` | ✔ (H-04) |
| `getTransactionHistory` | hesap yok | `getTransactionHistory_olmayanHesap_reddedilir` | ✔ |
| `getTransactionHistory` | boş liste | `getTransactionHistory_bosListe` | ✔ |
| `getTransactionHistory` | en yeni işlem ilk sırada | `getTransactionHistory_enYeniIlkSirada` | ✔ |
| `TransactionService.record` | `SUCCESS` kaydı ve `balanceAfter` | `transactionService_record_basariliKayitOlusturur` | ✔ |

---

## 4. TDD Uygulaması
(Hangi özellik için, nasıl uygulandı)

**Özellik:** Hesap özeti — `GET /api/accounts/{accountNumber}/summary`. Bir hesabın toplam yatırılan tutarını, toplam çekilen tutarını ve işlem sayısını döndürür. Mevcut kasıtlı hatalardan hiçbiri düzeltilmemiş, yalnızca yeni bir özellik eklenmiştir.

**Özelliğin kuralları:**

| Alan | Kural |
|------|-------|
| `totalDeposited` | Yalnızca `SUCCESS` durumundaki `DEPOSIT` işlemlerinin toplamı |
| `totalWithdrawn` | Yalnızca `SUCCESS` durumundaki `WITHDRAWAL` işlemlerinin toplamı |
| `transactionCount` | Hesabın tüm `SUCCESS` işlemlerinin sayısı (transfer ve faiz dahil) |
| Transfer / faiz | Yatırılan ve çekilen toplamlarına girmez, yalnızca işlem sayısına dahildir |
| Hesap yoksa | 404 Not Found (R-9.1 ve R-10.2 ile tutarlı) |
| Dondurulmuş / kapalı hesap | Sorgulanabilir (R-9.4: hesap durumu sorgulamayı engellemez) |

Yanıt örneği:

```json
{ "accountNumber": "8583593759", "totalDeposited": 1500.0, "totalWithdrawn": 200.0, "transactionCount": 3 }
```

### Kırmızı (Red)

**Test sınıfı:** `src/test/java/tr/edu/sakarya/bil002/tdd/AccountSummaryTddTest.java` (6 test, MockMvc ile). Her test yeni hesap açar, sabit hesap numarasına güvenmez.

| # | Test metodu | Doğruladığı kural |
|---|-------------|-------------------|
| 1 | `summary_islemsizHesap_sifirDegerlerDonmeli` | İşlemsiz hesapta tüm değerler 0 (R-1.7 ile uyumlu) |
| 2 | `summary_yatirmaVeCekme_toplamlarDogruDonmeli` | 1000 + 500 yatırma, 200 çekme → 1500 / 200 / 3 |
| 3 | `summary_transfer_yatirilanVeCekilenToplamaDahilOlmamali` | Transfer toplamlara girmez, sayıya girer |
| 4 | `summary_baskaHesabinIslemleri_ozeteKarismamali` | Hesaplar birbirinden izole |
| 5 | `summary_dondurulmusHesap_sorgulanabilmeli` | FROZEN hesapta özet alınabilir |
| 6 | `summary_olmayanHesap_404Donmeli` | Olmayan hesap için 404 |

Önce yalnızca test sınıfı yazıldı, uygulama koduna dokunulmadı. Endpoint henüz olmadığı için `/summary` isteği 404 döndü. 6 testten 5'i beklenen şekilde kırmızı oldu. Altıncı test (olmayan hesap → 404) endpoint olmadığında da 404 geldiği için tesadüfen geçti; yeşil adımdan sonra bu test gerçek nedenle (hesap bulunamadı) geçmektedir.

Komut: `mvn test -Dtest=AccountSummaryTddTest`

**Hata çıktısı:**

```
[ERROR] Tests run: 6, Failures: 5, Errors: 0, Skipped: 0, Time elapsed: 25.79 s <<< FAILURE! -- in tr.edu.sakarya.bil002.tdd.AccountSummaryTddTest
```

### Yeşil (Green)

Testleri geçirmek için gereken en küçük değişiklik yapıldı:

- `AccountSummary` DTO sınıfı eklendi (`dto` paketi).
- `AccountService.getSummary(accountNumber)` eklendi: hesabın varlığını doğrular (yoksa mevcut `AccountNotFoundException` → 404), işlem geçmişini gezerek `SUCCESS` işlemlerden toplamları ve sayıyı hesaplar.
- `AccountController`'a `GET /{accountNumber}/summary` eklendi.

Sonuç: `mvn test -Dtest=AccountSummaryTddTest` → 6 testin 6'sı geçti. `mvn test -DexcludedGroups=hata` ve `mvn checkstyle:check` de başarılı.

### Yeniden düzenleme (Refactor)

Toplama mantığı `AccountService` içinde olmamalıydı: işlem verisinin sahibi `TransactionService`'tir ve `AccountService` zaten hesap kurallarıyla (limit, durum) dolu. İyileştirme:

- Döngü `AccountService.getSummary` içinden `TransactionService.getSummary` metoduna taşındı.
- `AccountService.getSummary` artık yalnızca hesabın varlığını doğrulayıp çağrıyı `TransactionService`'e devrediyor.
- `AccountService`'te kullanılmaz hale gelen `TransactionStatus` import'u kaldırıldı.

Davranış değişmedi; test dosyasına hiç dokunulmadan 6 testin 6'sı yeşil kaldı. Bu, refactor'ün güvenle yapıldığını gösterir.

### İlgili commit'ler

| Adım | Commit mesajı | Hash | Değişen dosyalar |
|------|---------------|------|------------------|
| Kırmızı | `test(red): hesap özeti için başarısız test` | [`866517d`](https://github.com/Safiyeakc/bankaccount-24010903080-/commit/866517d) | `AccountSummaryTddTest.java` |
| Yeşil | `feat(green): hesap özeti endpoint'i` | [`c71c08e`](https://github.com/Safiyeakc/bankaccount-24010903080-/commit/c71c08e) | `AccountSummary.java`, `AccountService.java`, `AccountController.java` |
| Refactor | `refactor: özet hesaplamasını TransactionService'e taşı` | [`763dfb6`](https://github.com/Safiyeakc/bankaccount-24010903080-/commit/763dfb6) | `AccountService.java`, `TransactionService.java` |

---

## 5. BDD Senaryoları
(Feature dosyalarının listesi ve açıklamaları)
Senaryolar `src/test/resources/features/` altındadır; adım tanımları `tr.edu.sakarya.bil002.bdd` paketindedir. Senaryolar iş diliyle yazılmıştır, kod ayrıntısı yalnızca adım sınıflarındadır. Senaryolar arası durum `SenaryoBaglami` (`@ScenarioScope`) üzerinden paylaşılır; her senaryo yeni hesap açar. Toplam 7 feature dosyası, 56 senaryo (Scenario Outline satırlarıyla birlikte 100 çalışan örnek) vardır. 21 örnek kasıtlı bir hatayı yakaladığı için `@hata` ile etiketlidir.

BDD ile yakalanan kasıtlı hatalar (`@hata` etiketli senaryolar). Bu hataların tamamı Bölüm 9'da zaten kayıtlıdır.
| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|----------------|----------|-------|
| `para_yatirma.feature` | 8 (3 Outline) | Geçerli yatırma, limit sınırları (STANDARD 10.000 / PREMIUM 50.000), negatif ve sıfır tutar, dondurulmuş/kapalı/olmayan hesap (R-2.x, §3) | 14 ✔ / 1 ✘ (`@hata`) |
| `para_cekme.feature` | 13 (4 Outline) | Geçerli çekim, tam bakiye, bakiye aşımı, geçersiz tutar, hesap durumu, günlük limit ve önceki günlerin çekimleri (R-3.x, §3, G-6) | 15 ✔ / 5 ✘ (`@hata`) |
| `para_transferi.feature` | 11 (2 Outline) | Geçerli transfer, tam bakiye, yetersiz bakiye, geçersiz tutar, gönderen/alıcı hesap durumu, aynı hesaba transfer, transferin günlük limite dahil olmaması (R-4.x) | 10 ✔ / 3 ✘ (`@hata`) |
| `hesap_acma.feature` | 9 (3 Outline) | Geçerli açılış, varsayılan bakiye, hesap numarası biçimi, işlem kaydı oluşmaması, geçersiz ad/tür, negatif başlangıç bakiyesi (R-1.x) | 13 ✔ / 2 ✘ (`@hata`) |
| `hesap_durumu.feature` | 4 (3 Outline) | Durum geçiş tablosundaki geçerli ve geçersiz geçişler, bakiyenin korunması, FROZEN/CLOSED hesapta yasak işlemler (§4.2, §4.3, R-5.x, R-6.x, R-7.x) | 16 ✔ / 3 ✘ (`@hata`) |
| `faiz_hesaplama.feature` | 4 (2 Outline) | STANDARD/PREMIUM aylık faiz, kuruşa yuvarlama, FROZEN/CLOSED hesaba faiz uygulanmaması (R-8.x) | 5 ✔ / 4 ✘ (`@hata`) |
| `islem_gecmisi.feature` | 7 (1 Outline) | Boş geçmiş, sıralama, duruma bağlı olmayan sorgu, olmayan hesap, FAILED kayıtlar (R-9.x, §6) | 6 ✔ / 3 ✘ (`@hata`) |

---

## 6. Entegrasyon ve API Testleri
(Postman koleksiyonu özeti)

MockMvc ile yazılan JUnit entegrasyon testleri (src/test/java/tr/edu/sakarya/bil002/integration/) ve Postman koleksiyonu (docs/postman/bankaccount.postman_collection.json). Postman koleksiyonu hem yerelde (http://localhost:8080) hem canlı serviste (https://lab.mykucukkara.com/s/<TOKEN>) baseUrl ortam değişkeni değiştirilerek çalıştırılır; hesap numaraları hesapNo, hedefNo, kapatNo ortam değişkenleriyle istekler arasında taşınır. Her endpoint için en az bir başarılı ve bir hatalı istek vardır.


### 6.1. Postman Koleksiyonu (`pm.test` doğrulamalı, yerel + canlı servis)

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | POST | /api/accounts (A hesabı, 1000 TL) | 201 | 201 | ✔ |
| API-02 | POST | /api/accounts (B hesabı, PREMIUM) | 201 | 201 | ✔ |
| API-03 | POST | /api/accounts (boş ad) | 400 | 400 | ✔ |
| API-04 | GET | /api/accounts/{{hesapNo}} | 200 | 200 | ✔ |
| API-05 | GET | /api/accounts/0000000000 (olmayan hesap) | 404 | 200 | ✘ (H-17) |
| API-06 | GET | /api/accounts | 200 | 200 | ✔ |
| API-07 | POST | /api/accounts/{{hesapNo}}/deposit | 200 | 200 | ✔ |
| API-08 | POST | /api/accounts/{{hesapNo}}/deposit (10000.01) | 422 | 422 | ✔ |
| API-09 | POST | /api/accounts/{{hesapNo}}/withdraw | 200 | 200 | ✔ |
| API-10 | POST | /api/accounts/{{hesapNo}}/withdraw (yetersiz bakiye) | 422 | 422 | ✔ |
| API-11 | POST | /api/transactions/transfer | 200 | 200 | ✔ |
| API-12 | POST | /api/transactions/transfer (eksik alan) | 400 | 400 | ✔ |
| API-13 | GET | /api/accounts/{{hesapNo}}/transactions | 200 | 200 | ✔ |
| API-14 | GET | /api/transactions/{{hesapNo}} | 200 | 200 | ✔ |
| API-15 | GET | /api/accounts/0000000000/transactions | 404 | 404 | ✔ |
| API-16 | POST | /api/accounts/{{hesapNo}}/interest | 200 | 200 | ✔ |
| API-17 | POST | /api/accounts/{{hesapNo}}/freeze | 200 | 200 | ✔ |
| API-18 | POST | /api/accounts/{{hesapNo}}/deposit (dondurulmuş) | 409 | 409 | ✔ |
| API-19 | POST | /api/accounts/{{hesapNo}}/unfreeze | 200 | 200 | ✔ |
| API-20 | POST | /api/accounts/{{hesapNo}}/unfreeze (aktif hesap) | 409 | 409 | ✔ |
| API-21 | POST | /api/accounts (C hesabı, 0 TL) | 201 | 201 | ✔ |
| API-22 | POST | /api/accounts/{{kapatNo}}/close | 200 | 200 | ✔ |
| API-23 | POST | /api/accounts/{{kapatNo}}/close (zaten kapalı) | 409 | 409 | ✔ |

> Not:API-05, canlı serviste de aynı sonucu verir (aynı kod). 
> 
> Ekran Görüntüsü:
![Postman Collection Runner Sonuçları](img/postman_runner_hata.png)
---


## 7. Performans Testi Sonuçları
(JMeter raporu özeti, grafik)

**Araç:** Apache JMeter 5.6.3 · **Ortam:** Canlı servis (`https://lab.mykucukkara.com/s/<TOKEN>`) · **Test planı:** [`performans/bankaccount-yuk-testi.jmx`](../performans/bankaccount-yuk-testi.jmx) · **Sonuçlar:** [`performans/sonuclar/`](../performans/sonuclar/) (`sonuclar.csv`, `tutarlilik.txt`, HTML rapor `index.html`, ekran görüntüleri)

| Senaryo | Tanım |
|---------|-------|
| S1 | 50 eşzamanlı kullanıcı, 60 sn boyunca **aynı hesaba** 10 TL para yatırma + bakiye sorgulama (5 sn ramp-up, düşünme süresi yok) |
| S2 | 50 eşzamanlı kullanıcı, 60 sn boyunca **aynı iki hesap** (B, C; 100.000'er TL) arasında karşılıklı 1 TL transfer |
| Tutarlılık | Test sonunda tearDown grubu bakiyeleri sorgular: A = başarılı deposit × 10 TL mi? B + C = 200.000 TL mi? |

### 7.1 Ölçümler

| Senaryo | İstek | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|-------|------------------|------------------------|----------|-----------------------|--------|
| S1 - Para yatırma (POST deposit) | 9.070 | 50 | 159,60 | 168,00 | 150,77 | 0,00 |
| S1 - Bakiye sorgulama (GET) | 9.042 | 50 | 157,67 | 166,00 | 151,50 | 0,01 |
| S2 - Transfer B → C | 8.184 | 50 | 176,05 | 205,00 | 126,10 | 4,17 |
| S2 - Transfer C → B | 8.157 | 50 | 176,39 | 202,00 | 136,59 | 3,68 |
| **Toplam** | **34.458** | – | **167,10** | **194,00** | **264,13** | **1,87** |

> Toplam satırı, yalnızca bir kez çalışan hazırlık (hesap açma) ve tutarlılık kontrolü isteklerini de içerir. Bu isteklerin süreleri (183–1.629 ms) sunucunun ilk istekteki "ısınma" süresinden kaynaklanır ve yük ölçümüne dahil edilmez.
JMeter İstatistik Tablosu:

![JMeter İstatistik Tablosu](../performans/sonuclar/jmeter_istatistik.png)


JMeter Yanıt Süresi - Zaman Grafiği:

![JMeter Yanıt Süresi - Zaman Grafiği](../performans/sonuclar/jmeter_yanitsuresi.png)

JMeter Hata Tablosu:
![JMeter Hata Tablosu](../performans/sonuclar/html-rapor_hatalar.png)

### 7.2 Bakiye Tutarlılığı Kontrolü

| Kontrol | Beklenen | Gerçekleşen | Sonuç |
|---------|----------|-------------|-------|
| S1: A hesabı bakiyesi (9.070 başarılı deposit × 10 TL) | 90.700,00 TL | 69.070,00 TL | ✘ 21.630 TL (2.163 yatırma, ≈%24) kayboldu → **H-18** |
| S2: B + C toplamı (15.700 başarılı transfer) | 200.000,00 TL | 199.994,00 TL | ✘ 6 TL kayboldu → **H-19** |
| S2: Geçerli transfer isteklerinin başarısı | %100 `200 OK` | 16.341 transferin 641'i (%3,92) `500 Internal Server Error` | ✘ → **H-20** |

### 7.3 Yorum

- **Ortalama ve 90. persentil:** S1 isteklerinde ortalama yanıt süresi ≈158–160 ms, 90. persentil ≈166–168 ms; S2 transferlerinde ortalama ≈176 ms, 90. persentil ≈202–205 ms. Yanıt süresinin büyük kısmı ağ gidiş-dönüş (HTTPS) gecikmesidir; sunucunun işlem süresi küçüktür. Transferlerde en yüksek süre 12,8–14,2 sn'ye çıkmıştır: bazı transferler aynı hesap satırlarının kilidini beklerken uzun süre takılmıştır. Bu durum 99. persentilde (≈550 ms) de görülür.
- **Saniyedeki istek sayısı:** S1'de ≈302 istek/sn (istek türü başına ≈151), S2'de ≈263 istek/sn işlendi. 50 kullanıcı düşünme süresi olmadan istek gönderdiğinden bu değer kullanıcı sayısı ve ağ gecikmesiyle sınırlıdır; sunucu kapasitesinin sınırına ulaşıldığını göstermez. Transferin throughput'u, kilit beklemeleri nedeniyle para yatırmadan düşüktür.
- **Hata yüzdesi:** Toplam hata oranı %1,87'dir (34.458 istekten 643'ü). S1'de para yatırmada hiç hata yoktur; bakiye sorgulamadaki tek hata bir ağ bağlantı kopmasıdır (`Connection reset`, %0,01) ve uygulama kaynaklı değildir. Hataların 641'i S2 transfer isteklerinden gelen `500 Internal Server Error` yanıtlarıdır (B → C %4,17, C → B %3,68; transferlerin toplam %3,92'si). Kalan 1 hata tutarlılık kontrolünün bakiyeleri tutarsız bulduğu için kendini bilerek başarısız işaretlemesidir. Geçerli bir transferin `500` ile reddedilmesi kabul edilemez (H-20). Ayrıca hata yüzdesi asıl sorunu göstermez: kaybolan yatırmalar (H-18) `200 OK` döndüğü için hata sayılmamıştır, yani %0 hata görünen para yatırma aslında en kritik hatayı barındırır.
- **Darboğaz var mı?** Hız açısından belirgin bir darboğaz yok. Response Times Over Time grafiğinde yanıt süreleri test boyunca ≈150–200 ms'de yatay kalmış, yük sürdükçe artmamıştır. Tek zayıf nokta transferlerdir: aynı iki hesabı güncelleyen eşzamanlı transferler satır kilidinde birbirini bekler. Bu durum daha yüksek 90p değerine, saniyeler süren tekil beklemelere ve `500` hatalarına yol açar.
- **Eşzamanlılık bir hataya yol açtı mı? Evet.** `AccountService.deposit/transfer` bakiyeyi kilitsiz "oku → hesapla → yaz" şeklinde günceller; satır kilidi veya `@Version` ile iyimser kilitleme yoktur. Bu nedenle eşzamanlı isteklerden biri diğerinin yazdığı bakiyeyi ezer (*lost update*). Para yatırmada `200 OK` dönen işlemlerin ≈%24'ü bakiyeye yansımadı (H-18); transferde iki hesabın toplamı korunmadı, 6 TL kayboldu (H-19, G-5). Ayrıca transferlerin %3,9'u kilit çakışması (deadlock) nedeniyle `500` döndü (H-20).
- Bu üç hata tek istekle yapılan hiçbir testte (kara kutu, beyaz kutu, BDD, API) görünmedi; **yalnızca canlı servise eşzamanlı yük altında** ortaya çıktı.

## 8. CI/CD Pipeline
Pipeline, şablon repoyla gelen `.github/workflows/ci.yml` dosyasıyla GitHub Actions üzerinde çalışır.
Dosyadaki adımlar silinmemiş ve devre dışı bırakılmamıştır. `main` ve `develop` dallarına yapılan her
push'ta ve bu dallara açılan pull request'lerde otomatik çalışır. README'de pipeline durum rozeti bulunur.

Pipeline çalışması:

![GitHub Actions pipeline çalışması](img/ci_pipeline.png)

Summary sayfasındaki @hata özeti:

![Actions Summary @hata özeti](img/ci_hata_ozeti.png)

- Hatayı yakalayan testler Bölüm 4'teki kurala göre `@Tag("hata")` / `@hata` ile etiketlendiği için kasıtlı
  hatalar pipeline'ı kırmızıya çevirmez; buna karşın kaç hatanın yakalandığı Summary sayfasında görünür.
- @hata testlerinin hepsinin kırmızı olması, her birinin gerçekten bir kasıtlı hatayı yakaladığını gösterir.
  "Geçen" sayısı 0'dan büyük olsaydı, o testin hatayı artık yakalamadığı ya da yanlış etiketlendiği anlamına gelirdi.
- Push etmeden önce yerelde `mvn checkstyle:check` ve `mvn test -DexcludedGroups=hata` çalıştırılarak
  pipeline'ın kırmızıya dönmesi önlenmiştir.

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|------------------------|---------------|
| H-01 | Sıfır tutarlı (`0.0` TL) para yatırma işlemi reddedilmiyor | Denklik Sınıfı Bölümleme (EP) | Yüksek |
| H-02 | Dondurulmuş (`FROZEN`) hesaptan para çekme işlemine izin veriliyor | Denklik Sınıfı Bölümleme (EP) | Yüksek |
| H-03 | Kapalı (`CLOSED`) hesaptan çekimde durum kontrolü yerine önce yetersiz bakiye hatası veriliyor | Denklik Sınıfı Bölümleme (EP) | Orta |
| H-04 | Aylık faiz hesaplamasında ondalık (kuruş) kısmı yuvarlanmak yerine tam sayıya kesiliyor | Denklik Sınıfı Bölümleme (EP) | Kritik |
| H-05 | Reddedilen para yatırma ve para çekme denemelerinde `FAILED` işlem kaydı oluşturulmuyor | Denklik Sınıfı Bölümleme (EP) | Düşük |
| H-06 | Çekim tutarı bakiyeye eşit olduğunda (`amount == balance`) işlem reddediliyor | Sınır Değer Analizi (BVA) | Orta |
| H-07 | PREMIUM hesapta tek seferde tam 20.000 TL çekim, günlük limit gerekçesiyle reddediliyor | Sınır Değer Analizi (BVA) | Orta |
| H-08 | Negatif başlangıç bakiyesi (`-0.01` TL) ile hesap açılabiliyor | Sınır Değer Analizi (BVA) | Yüksek |
| H-09 | Bakiyesi sıfır olmayan (`100.0` TL) `ACTIVE` durumdaki hesap kapatılabiliyor | Durum Geçiş Testi (ST) | Kritik |
| H-10 | Bakiyesi sıfır olmayan (`100.0` TL) `FROZEN` durumdaki hesap kapatılabiliyor | Durum Geçiş Testi (ST) | Kritik |
| H-11 | Zaten `FROZEN` durumda olan bir hesap tekrar `freezeAccount()` ile dondurulabiliyor | Durum Geçiş Testi (ST) | Düşük |
| H-12 | Hedef hesabı `FROZEN` durumda olan transfer işlemi reddedilmiyor | Karar Tablosu Testi (KT) | Yüksek |
| H-13 | Hedef hesabı `CLOSED` durumda olan transfer işlemi reddedilmiyor (kapalı hesaba para aktarılıyor) | Karar Tablosu Testi (KT) | Kritik |
| H-14 | Kaynak ve hedef hesabın aynı olduğu (`source == target`) kendi kendine transfer işlemi reddedilmiyor | Karar Tablosu Testi (KT) | Orta |
| H-15 | Günlük çekim limiti hesaplanırken tarih filtresi uygulanmıyor; önceki günlerin başarılı çekimleri de toplanıyor, limit hiç sıfırlanmıyor | Beyaz kutu (kod incelemesi) | Yüksek |
| H-16 | Hesap numarası üretilirken benzersizlik kontrolü yapılmıyor; aynı numara iki farklı hesaba verilebiliyor | Beyaz kutu (kod incelemesi + reflection) | Yüksek |
| H-17 | Olmayan hesap sorgusunda (`GET /api/accounts/{no}`) 404 yerine `200 OK` ve boş gövde dönüyor | API / Entegrasyon testi | Orta |
| H-18 | Aynı hesaba eşzamanlı para yatırmalarda güncellemeler kayboluyor (lost update); başarılı dönen yatırmalar bakiyeye yansımıyor | Performans (JMeter, eşzamanlılık) | Kritik |
| H-19 | Aynı iki hesap arasında eşzamanlı transferlerde iki hesabın toplam bakiyesi korunmuyor (para kayboluyor ya da yoktan oluşuyor) | Performans (JMeter, eşzamanlılık) | Kritik |
| H-20 | Eşzamanlı geçerli transfer isteklerinin ≈%3,9'u veritabanı deadlock'u nedeniyle `500 Internal Server Error` ile başarısız oluyor | Performans (JMeter, eşzamanlılık) | Orta |
| H-21 | Aynı hesaptan eşzamanlı para çekimlerinde bakiye kontrolü aşılıyor; 1.000 TL bakiyeli hesaptan 2.000 TL çekilebiliyor | Canlı servis keşif testi (eşzamanlılık) | Kritik |
| H-22 | Aynı hesaptan eşzamanlı çekimlerde STANDARD günlük 5.000 TL çekim limiti aşılıyor (7.000 TL çekildi) | Canlı servis keşif testi (eşzamanlılık) | Yüksek |
### Hata Ayrıntıları

| Hata No | İhlal Edilen Gereksinim | Yeniden Üretme Adımları | Beklenen / Gerçekleşen | Yakalayan Test |
|---------|-------------------------|-------------------------|------------------------|----------------|
| H-01 | R-2.2 | 1) STANDARD hesap aç (100 TL).<br>2) `deposit(no, 0.0)` | Beklenen: `IllegalArgumentException` (400), bakiye 100.0. Gerçekleşen: istisna yok, 0 TL yatırma kabul edildi, `DEPOSIT` kaydı oluştu | `deposit_sifirMiktar_reddedilmeli` (EP-02), `deposit_sifirTL_sinirDegeri` (BVA-01) |
| H-02 | R-3.3, §4.3 | 1) STANDARD hesap aç (1000 TL).<br>2) `freezeAccount(no)`.<br>3) `withdraw(no, 100.0)` | Beklenen: `InvalidAccountStateException` (409), bakiye 1000.0. Gerçekleşen: istisna yok, çekim gerçekleşti | `withdraw_dondurulmusHesap_reddedilmeli` (EP-10); `withdraw_dondurulmusHesap_failedKaydiOlusur` (EP-29) aynı nedenle kırılıyor |
| H-03 | R-3.3, §7 (409) | 1) STANDARD hesap aç (0 TL).<br>2) `closeAccount(no)`.<br>3) `withdraw(no, 100.0)` | Beklenen: `InvalidAccountStateException` (409). Gerçekleşen: `InsufficientBalanceException` (422) | `withdraw_kapaliHesap_reddedilmeli` (EP-11) |
| H-04 | R-8.3, R-8.4 | 1) STANDARD hesap aç (1000 TL).<br>2) `calculateInterest(no)`.<br>3) Aynısını PREMIUM 1000 TL ve STANDARD 5 TL ile tekrarla | Beklenen: faiz 2.50 / 4.17 / 0.01, bakiye 1002.50 / 1004.17 / 5.01. Gerçekleşen: faiz 2.0 / 4.0 / 0.0, bakiye 1002.0 / 1004.0 / 5.0 | `interest_standard1000_1002_50` (EP-32), `interest_premium1000_1004_17` (EP-33), `interest_interestKaydiOlusur` (EP-37), `interest_kurusYuvarlama_yarimYukari` (BVA-21) |
| H-05 | R-2.7, R-3.8 | 1) STANDARD hesap aç.<br>2) Reddedilecek bir işlem yap (negatif tutarlı yatırma, dondurulmuş hesaba yatırma, limit üstü yatırma, bakiyeyi aşan çekim).<br>3) `getTransactionHistory(no)` | Beklenen: 1 adet `FAILED` kaydı. Gerçekleşen: 0 kayıt | `deposit_gecersizTutar_failedKaydiOlusur` (EP-23), `deposit_dondurulmusHesap_failedKaydiOlusur` (EP-24), `deposit_limitAsimi_failedKaydiOlusur` (EP-25), `withdraw_yetersizBakiye_failedKaydiOlusur` (EP-28); `history_successVeFailedBirlikteDoner` (EP-38) destekleyici (R-9.2) |
| H-06 | R-3.4 | 1) STANDARD hesap aç (1000 TL).<br>2) `withdraw(no, 1000.0)` | Beklenen: kabul, bakiye 0.0. Gerçekleşen: `InsufficientBalanceException` ("Yetersiz bakiye"). 999.99 TL çekimi ise başarılı (BVA-10) | `withdraw_tamBakiye_cekilebilmeli` (BVA-05) |
| H-07 | R-3.5, §3 | 1) PREMIUM hesap aç (30000 TL).<br>2) `withdraw(no, 20000.0)` | Beklenen: kabul, bakiye 10000.0. Gerçekleşen: `LimitExceededException` ("Günlük çekim limiti aşıldı: 20000.0 TL"). STANDARD'da tam 5.000 TL çekimi başarılı (BVA-13) | `withdraw_premiumGunlukLimit_20000TL` (BVA-17) |
| H-08 | R-1.4, §7 (400) | 1) `createAccount("Ali", "STANDARD", -0.01)` | Beklenen: `IllegalArgumentException` (400). Gerçekleşen: istisna yok, hesap açıldı | `createAccount_eksiBirKurusBaslangicBakiyesi_reddedilmeli` (BVA-20) |
| H-09 | R-7.2 | 1) STANDARD hesap aç (100 TL).<br>2) `closeAccount(no)` | Beklenen: `InvalidAccountStateException` (409), durum `ACTIVE` kalır. Gerçekleşen: istisna yok, bakiyeli hesap `CLOSED` durumuna geçti | `hesap_aktifHesapBakiyeliKapatma_reddedilmeli` (ST-07) |
| H-10 | R-7.2 | 1) STANDARD hesap aç (100 TL).<br>2) `freezeAccount(no)`.<br>3) `closeAccount(no)` | Beklenen: `InvalidAccountStateException` (409), durum `FROZEN` kalır. Gerçekleşen: istisna yok, bakiyeli hesap `CLOSED` durumuna geçti | `hesap_dondurulmusHesapBakiyeliKapatma_reddedilmeli` (ST-09) |
| H-11 | R-5.1 | 1) STANDARD hesap aç (100 TL).<br>2) `freezeAccount(no)`.<br>3) Tekrar `freezeAccount(no)` | Beklenen: `InvalidAccountStateException` (409). Gerçekleşen: istisna yok, işlem tekrar onaylandı | `hesap_dondurulmusHesapTekrarDondurma_reddedilmeli` (ST-08) |
| H-12 | R-4.3 | 1) Kaynak (1000 TL) ve hedef (100 TL) hesap aç.<br>2) Hedef hesabı dondur (`freezeAccount`).<br>3) `transfer(kaynak, hedef, 100.0)` | Beklenen: `InvalidAccountStateException` (409), bakiyeler değişmez. Gerçekleşen: istisna yok, dondurulmuş hesaba transfer gerçekleşti | `transfer_hedefDondurulmus_reddedilmeli` (KT-K03) |
| H-13 | R-4.3 | 1) Kaynak (1000 TL) ve hedef (0 TL) hesap aç.<br>2) Hedef hesabı kapat (`closeAccount`).<br>3) `transfer(kaynak, hedef, 10.0)` | Beklenen: `InvalidAccountStateException` (409), bakiyeler değişmez. Gerçekleşen: istisna yok, kapalı hesaba para transfer edildi | `transfer_hedefKapali_reddedilmeli` (KT-K06) |
| H-14 | R-4.4 | 1) STANDARD hesap aç (1000 TL).<br>2) `transfer(no, no, 100.0)` | Beklenen: `IllegalArgumentException` (400). Gerçekleşen: istisna yok, aynı hesaba iki adet `TRANSFER` kaydı oluşturuldu | `transfer_ayniHesap_reddedilmeli` (KT-K04) |
| H-15 | §3 (günlük çekim limiti), G-6, R-3.5 | 1) STANDARD hesap aç (10.000 TL).<br>2) `TransactionRepository` ile dünün tarihli 5.000 TL'lik `WITHDRAWAL / SUCCESS` kaydı ekle.<br>3) `withdraw(no, 100.0)` çağır | Beklenen: çekim kabul edilir, bakiye 9.900,00 (yalnızca bugünün çekimleri limite sayılır, önceki günler sayılmaz). Gerçekleşen: `LimitExceededException: Günlük çekim limiti aşıldı: 5000.0 TL`. `TransactionService.getDailyWithdrawalTotal` hesap, tip ve durum ile sorgular, tarih aralığı yoktur; bu yüzden hesabın tüm geçmişindeki çekimler toplanır ve bir hesap en fazla 5.000 TL (PREMIUM'da 20.000 TL) çekilebilir | `AccountServiceWhiteBoxTest.withdraw_oncekiGununCekimleri_limiteSayilmamali` |
| H-16 | R-1.5 | 1) `AccountService` içindeki `random` alanını yansıma ile `new Random(42)` olarak kur.<br>2) `createAccount("Ali", "STANDARD", 0.0)` çağır.<br>3) `random`'ı tekrar `new Random(42)` ile kur.<br>4) `createAccount("Veli", "STANDARD", 0.0)` çağır | Beklenen: iki hesap farklı numara alır (R-1.5: "hiçbir koşulda" aynı numara verilmez). Gerçekleşen: iki hesap da aynı numarayı aldı (`6867200891`). `generateAccountNumber` üretilen numaranın var olup olmadığını denetlemiyor ve `accountNumber` sütununda `unique` kısıtı da yok. Rastgele seçim 9 milyarlık aralıkta yapıldığı için pratikte nadirdir, fakat gereksinim eşzamanlı istekler dahil hiçbir koşulda çakışmaya izin vermez | `AccountServiceWhiteBoxTest.createAccount_ayniRastgeleTohum_hesapNumarasiCakisir` |
| H-17 | R-10.2, §7 (404) | 1) `GET /api/accounts/0000000000` (olmayan hesap numarası) | Beklenen: `404 Not Found` ve hata gövdesi. Gerçekleşen: `200 OK`, gövde boş. `AccountController.getAccount` hesabı bulamayınca `ResponseEntity.ok(null)` döndürüyor; servis katmanındaki istisna (`AccountNotFoundException`) hiç fırlatılmıyor. Hata yalnızca HTTP katmanında görünür, servis testleri yakalayamaz | `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli`; Postman `API-05` |
| H-18 | R-2.5, R-2.6 | 1) Canlı serviste hesap A aç (0 TL).<br>2) JMeter ile 50 eşzamanlı kullanıcı 60 sn boyunca `POST /api/accounts/A/deposit {"amount":10}` göndersin.<br>3) `GET /api/accounts/A` ile bakiyeyi sorgula | Beklenen: bakiye = başarılı deposit sayısı × 10 = 9.070 × 10 = 90.700 TL. Gerçekleşen: 69.070 TL; 2.163 yatırma (≈%24) `200 OK` ve `SUCCESS` kaydıyla onaylandığı hâlde bakiyeye yansımadı. `deposit` bakiyeyi kilitsiz "oku-hesapla-yaz" ile güncelliyor (`@Version`/satır kilidi yok) | `performans/bankaccount-yuk-testi.jmx` → Senaryo 1 + "Sonuç - bakiye tutarlılık kontrolü" |
| H-19 | G-5, R-4.6 | 1) Canlı serviste B ve C hesaplarını 100.000'er TL ile aç.<br>2) JMeter ile 50 eşzamanlı kullanıcı 60 sn boyunca B → C ve C → B 1 TL transfer yapsın.<br>3) İki hesabın bakiyesini sorgula | Beklenen: B + C = 200.000 TL (transfer toplam parayı değiştirmez). Gerçekleşen: B = 99.969, C = 100.025, toplam 199.994 TL (−6 TL). Eşzamanlı transferler birbirinin bakiye güncellemesini eziyor; farkın yönü ve miktarı her çalıştırmada değişiyor (önceki bir çalıştırmada +9 TL) | `performans/bankaccount-yuk-testi.jmx` → Senaryo 2 + "Sonuç - bakiye tutarlılık kontrolü" |
| H-20 | §7 (500 yalnızca beklenmeyen hata), R-4.6 | H-19 ile aynı adımlar; yanıt kodlarını incele | Beklenen: geçerli (yeterli bakiyeli, ACTIVE hesaplar arası) transferler `200 OK` döner. Gerçekleşen: 16.341 transferin 641'i (%3,92) `500 Internal Server Error`; bazı transferler 12–14 sn kilit bekledi. Yerel çalıştırmada sunucu logunda nedeni görüldü: `CannotAcquireLockException: Deadlock detected ... "ACCOUNTS"` (hesaplar ters sırada kilitleniyor, yeniden deneme yok) | `performans/bankaccount-yuk-testi.jmx` → "S2 - Transfer B -> C / C -> B" (yanıt kodu 200 doğrulaması) |
| H-21 | R-3.4, R-3.6, G-4 | 1) Canlı serviste STANDARD hesap aç (1.000 TL).<br>2) Aynı anda 20 adet `POST /api/accounts/{no}/withdraw {"amount":100}` gönder.<br>3) `GET /api/accounts/{no}` ile bakiyeyi sorgula | Beklenen: toplam en fazla 1.000 TL çekilir (en fazla 10 çekim başarılı, diğerleri 422), son bakiye = 1.000 − başarılı çekim toplamı. Gerçekleşen: 20 çekimin 20'si de `200 OK` ve `SUCCESS` kaydıyla onaylandı (2.000 TL ödendi), son bakiye 400 TL. Banka hem bakiyeden fazla para ödedi hem de ödediği paranın çoğunu bakiyeden düşmedi. `withdraw` bakiyeyi kilitsiz okuyup kontrol ediyor (satır kilidi / `@Version` yok) | `docs/canli_servis_kabul/CanliEszamanlilikKesif.java` → E-1 (`sonuclar/eszamanlilik-kesif.txt`) |
| H-22 | R-3.5, Bölüm 3 | 1) Canlı serviste STANDARD hesap aç (20.000 TL).<br>2) Aynı anda 20 adet `POST /api/accounts/{no}/withdraw {"amount":500}` gönder.<br>3) İşlem geçmişinde `WITHDRAWAL/SUCCESS` kayıtlarını say | Beklenen: aynı gün en fazla 5.000 TL çekilir (10 çekim başarılı, 10 çekim 422). Gerçekleşen: 14 çekim başarılı (7.000 TL, 14 `SUCCESS` kaydı), yalnızca 6'sı reddedildi; son bakiye 19.000 TL. Her istek günlük toplamı diğerleri kaydedilmeden okuduğu için limit kontrolünü birlikte geçiyor. Sıralı çekimlerde limit doğru çalışıyor (CK-24 … CK-26) | `docs/canli_servis_kabul/CanliEszamanlilikKesif.java` → E-2 (`sonuclar/eszamanlilik-kesif.txt`) |

## 10. Sonuç ve Değerlendirme

Toplam **22 hata** raporlandı: 7 Kritik (H-04, H-09, H-10, H-13, H-18, H-19, H-21), 7 Yüksek (H-01, H-02, H-08, H-12, H-15, H-16, H-22), 6 Orta (H-03, H-06, H-07, H-14, H-17, H-20), 2 Düşük (H-05, H-11). Kısım 1 test paketinde 295 test çalışır (JUnit 193 + Cucumber 102 örnek, şablondaki örnek feature dahil); 237'si `hata` etiketi olmadan geçiyor, `@hata` etiketli 58 testin 58'i de bir kasıtlı hatayı yakalıyor.

### 10.1 Hangi teknik hangi tür hatayı buldu?

| Teknik | Bulunan hatalar | Hata türü |
|--------|-----------------|-----------|
| Denklik sınıfı bölümleme (EP) | H-01, H-02, H-03, H-04, H-05 | Geçersiz sınıfın kabul edilmesi, eksik durum kontrolü, yanlış hata kodu, hesaplama ve kayıt eksikleri |
| Sınır değer analizi (BVA) | H-06, H-07, H-08 | Kapsayıcı sınırda `>=` / `>` karışıklığı, alt sınırın altındaki değerin kabul edilmesi |
| Durum geçiş testi | H-09, H-10, H-11 | Yasak durum geçişlerine izin verilmesi |
| Karar tablosu | H-12, H-13, H-14 | Koşul kombinasyonlarında eksik kontrol (hedef hesap durumu, aynı hesap) |
| Beyaz kutu (kod incelemesi + test) | H-15, H-16 | Zamana bağlı kural (tarih filtresi) ve rastgeleliğe bağlı benzersizlik hatası |
| BDD / Cucumber | H-01 … H-15 yeniden doğrulandı | Yeni hata bulmadı; kuralları iş diliyle ikinci kez kanıtladı |
| API / Entegrasyon (MockMvc, Postman) | H-17 | HTTP katmanında yanlış durum kodu |
| Performans (JMeter, canlı servis) | H-18, H-19, H-20 | Eşzamanlılıkta kaybolan güncelleme, atomiklik ihlali, deadlock kaynaklı 500 |
| Canlı servis keşif testi | H-21, H-22 | Eşzamanlı isteklerde bakiye ve günlük limit kontrolünün aşılması |
| Statik analiz (Checkstyle) | – | Stil ihlali yok; manuel kod incelemesi beyaz kutu testlerine yön verdi (Bölüm 1) |

### 10.2 Yalnızca belirli bir teknikle bulunabilen hatalar

- **H-15 ve H-16 yalnızca beyaz kutu bakış açısıyla** bulunabildi. Bir gün beklemek mümkün olmadığı için önceki günün çekimi depoya elle eklendi; aynı numaranın üretilmesi için `Random` başlangıç değeri yansıma ile sabitlendi. Kara kutu testleri bu durumları oluşturamaz.
- **H-17 yalnızca HTTP katmanında** görünür: servis metodu doğru istisnayı fırlatır, hatayı controller'daki `ResponseEntity.ok(null)` üretir. Servis katmanını test eden kara/beyaz kutu testleri bu hatayı göremez.
- **H-18 … H-22 yalnızca canlı servise eşzamanlı yük altında** ortaya çıktı. Aynı istekler sırayla gönderildiğinde bakiye ve limit kontrolleri doğru çalışıyor (CK-22, CK-24 … CK-26). Kök neden, bakiyenin kilitsiz "oku → kontrol et → yaz" ile güncellenmesidir.

### 10.3 Projeye yeniden başlasaydım neyi farklı yapardım?

- Eşzamanlılık testlerini en sona bırakmaz, ilk haftadan itibaren canlı servise karşı küçük ölçekli (20 istek) denemeler yapardım; en kritik hatalar bu testlerle bulundu.
- Her negatif testte bakiye ve durumun değişmediğini (G-4) ve `FAILED` kaydının oluştuğunu (R-2.7, R-3.8) baştan birlikte doğrulayan ortak bir yardımcı metot yazardım.
- Test ID ↔ test metodu eşleşmesini rapordan değil koddan (`@DisplayName`) üretirdim; böylece rapor ile kod arasında tutarsızlık oluşmazdı.
- Kapsama raporunu (JaCoCo) her bölümün sonunda değil, teslimden önceki son commit'te yeniden üretmeyi kontrol listesine eklerdim.


## KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

**Kısım 2 Repo URL:** https://github.com/Safiyeakc/bil002-kisim2-selenium-cucumber

### K2.1 Seçilen Uygulama

- **Site / uygulama:** https://automationexercise.com (otomasyon pratiği için hazırlanmış e-ticaret deneme sitesi)
- **Neden seçildi:**
  - Herkese açık, ücretsiz ve otomasyon pratiği için hazırlanmış bir site. CAPTCHA, SMS/2FA ya da gerçek ödeme gerektirmiyor.
  - Giriş/kayıt, ürün listeleme, arama, ürün detayı ve sepet gibi birbirinden farklı sayfaları olduğu için gerçekçi bir alışveriş akışı uçtan uca test edilebiliyor.
  - Sitenin herkese açık bir API'si var (`/api/createAccount`, `/api/deleteAccount`). Gerçek kişisel hesap kullanmamak için testler başlarken bu API ile sahte bir test hesabı (`bil002.ui.<zaman>@example.com`) açılıyor ve testler bitince siliniyor. Her çalıştırma temiz bir hesapla başlıyor.
- **Test edilen akışlar (en az 2):**
  1. **Giriş / kayıt sayfası (`/login`):** başarılı giriş, hatalı bilgilerle giriş, çıkış, kayıtlı e-postayla yeniden kayıt
  2. **Ürünler sayfası (`/products`) ve ürün detay sayfası (`/product_details/{id}`):** ürün arama, sonuçsuz arama, ürün adı ve fiyatı
  3. **Sepet (`/view_cart`):** seçilen adette ürün ekleme, tutar hesabı, sepetten silme

### K2.2 Senaryo Tablosu

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
|---|---|---|---|---|
| `giris.feature` | 5 senaryo (7 çalıştırma) | 2 pozitif, 3 negatif | Evet: "Sistemde olmayan bilgilerle giriş reddedilir" (3 Examples satırı) | Doğru bilgilerle giriş ve "Logged in as" kontrolü (P); kayıtlı kullanıcı yanlış şifre (N); sistemde olmayan e-posta/şifre (N, Outline); çıkış yapınca giriş sayfasına dönme (P); kayıtlı e-postayla yeniden kayıtta "Email Address already exist!" uyarısı (N) |
| `urun_arama.feature` | 3 senaryo (5 çalıştırma) | 2 pozitif, 1 negatif | Evet: "Var olan bir ürün türü arandığında ilgili ürünler listelenir" (Top / Jeans / Dress) | Aranan kelimenin ürün adlarında geçtiğinin kontrolü (P, Outline); sitede olmayan ürün arandığında hiç ürün listelenmemesi (N); ürün detay sayfasında ad ve fiyat kontrolü (P) |
| `sepet.feature` | 2 senaryo (4 çalıştırma) | 2 pozitif | Evet: "Seçilen adette ürün sepete eklenir ve tutar doğru hesaplanır" (1, 3 ve 4 adet) | Sepetteki ürün adı, adet ve toplam = birim fiyat × adet kontrolü (P, Outline); ürün silinince sepetin boş olması ve "Cart is empty!" mesajı (P) |
| **Toplam** | **10 senaryo (16 çalıştırma)** | **6 pozitif, 4 negatif** | **3 Scenario Outline** | Senaryolar `# language: tr` ile Türkçe Gherkin olarak yazıldı. Her senaryoda en az bir doğrulama (assertion) var. |

### K2.3 Page Object Model Yapısı

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
|---|---|
| `BasePage` | Tüm sayfaların ortak atası. `WebDriverWait` yardımcıları (`gorunurOlana`, `tikla`, `yaz`, `metniAl`), sitenin yoğunluk sayfasına karşı bekleme (`yogunlukGecenekadarBekle`, `sayfayiAc`) ve her sayfada bulunan üst menü eylemleri ("Logged in as" yazısı, çıkış). |
| `LoginPage` | `/login` sayfası: giriş formu (e-posta, şifre, Login butonu, hata mesajı) ve yeni kayıt formu (ad, e-posta, Signup butonu, hata mesajı). |
| `ProductsPage` | `/products` sayfası: arama kutusu ve butonu, sayfa başlığı ("All Products" / "Searched Products"), listelenen ürün adları. |
| `ProductDetailPage` | `/product_details/{id}` sayfası: ürün adı, fiyatı, adet kutusu, "Add to cart" butonu, "Added!" penceresi ve "View Cart" linki. |
| `CartPage` | `/view_cart` sayfası: sepet tablosundaki ürün adı, adet, satır toplamı, silme (X) butonu ve "Cart is empty!" mesajı. |

Yardımcı sınıflar:

| Sınıf | Görevi |
|---|---|
| `Fiyat` (pages) | "Rs. 1500" biçimindeki fiyat metnini sayıya çevirir. |
| `DriverManager` (support) | Chrome'u ayarlarıyla açar/kapatır; headless modu `-Pheadless` / `-Dheadless=true` ile açar. |
| `Hooks` (support) | `@BeforeAll` test hesabını açar, `@Before` tarayıcıyı başlatır, `@After` başarısız senaryoda ekran görüntüsü alıp tarayıcıyı kapatır, `@AfterAll` test hesabını siler. |
| `TestKullanicisi` (support) | Sahte test hesabının bilgileri; sitenin API'siyle hesabı açar ve siler. |

Adım tanımları (`GirisSteps`, `UrunSteps`, `SepetSteps`) yalnızca page sınıflarının metotlarını çağırır. İçlerinde `By`, `findElement` ya da locator yoktur. Bütün locator'lar page sınıflarında `private final By` alanları olarak tutulur.

### K2.4 Bekleme (Wait) Stratejisi

- Projede **hiç `Thread.sleep` yok**. Bütün beklemeler `WebDriverWait` + `ExpectedConditions` ile yapılıyor (üst sınır 10 sn). Hepsi `BasePage`'deki yardımcı metotlarda toplandı, böylece page sınıfları bekleme kodunu tekrar etmiyor.

| Nerede | Kullanılan koşul | Neden |
|---|---|---|
| Her alana yazma ve metin okuma (`yaz`, `metniAl`) | `visibilityOfElementLocated` | Eleman görünür olmadan yazmamak/okumamak için |
| Her tıklama (`tikla`) | `elementToBeClickable` | Görünür ama henüz tıklanamaz (animasyon, örtüşme) durumlarına karşı |
| Arama sonrası (`ProductsPage.ara`) | `urlContains("search=")` + `textToBePresentInElementLocated(başlık, "SEARCHED")` | Eski sayfanın sonuçlarını okumamak için yeni sayfanın gelmesini bekler |
| Sepete ekleme (`ProductDetailPage.sepeteEkle`) | `visibilityOfElementLocated(#cartModal)` | Ekleme AJAX ile yapılıyor; "Added!" penceresi, işlemin bittiğinin işareti |
| Sepet sayfası ve çıkış | `urlContains("/view_cart")`, `urlContains("/login")` | Sayfa geçişinin tamamlandığını doğrulamak için |
| Sepetten silme (`CartPage.ilkUrunuSil`) | `invisibilityOfElementLocated(ürün satırı)` | Satır sayfa yenilenmeden (AJAX) kaldırılıyor; kaybolmasını bekler |
| Sayfa açılışları (`sayfayiAc`, `yogunlukGecenekadarBekle`) | Özel koşullu `WebDriverWait`, 3 sn aralıkla yoklama (polling), en fazla 45 sn | Site geçici bir yoğunluk uyarısı döndürürse sayfayı yenileyip hazır olmasını bekler (bkz. K2.5) |

- Ek olarak Chrome `PageLoadStrategy.EAGER` ile çalışıyor: DOM hazır olunca devam ediliyor, reklam ve görsellerin yüklenmesi beklenmiyor.

### K2.5 Karşılaşılan Sorunlar ve Çözümler

| # | Sorun | Çözüm |
|---|---|---|
| 1 | **Sitede demo hesap yok.** PDF gerçek kişisel hesap kullanmamamızı istiyor; elle açılan bir hesap da zamanla silinebilir. | Sitenin herkese açık API'si (`/api/createAccount`, `/api/deleteAccount`) ile `@BeforeAll` kancasında `example.com` uzantılı sahte bir hesap açılıyor, `@AfterAll` kancasında siliniyor. Her çalıştırma benzersiz ve temiz bir hesapla başlıyor. |
| 2 | **Reklamlar ve çerez (consent) pencereleri.** Site Google reklamları gösteriyor; bu pencereler tıklamaları engelleyip testleri kırılgan yapabiliyor. | Chrome `--host-resolver-rules` ayarıyla reklam ve çerez sunucularının adresleri engellendi; bu pencereler hiç yüklenmiyor. |
| 3 | **Chrome'un "şifre kaydedilsin mi / şifreniz sızdırıldı" pencereleri** giriş sonrası ekranı kapatabiliyor. | `ChromeOptions` tercihleriyle şifre yöneticisi ve sızıntı uyarısı kapatıldı, tarayıcı gizli (incognito) modda açılıyor. |
| 4 | **Dinamik (AJAX) işlemler:** Sepete ekleme ve sepetten silme sayfa yenilenmeden yapılıyor. Sabit bekleme kullanılsa testler ya yavaş ya da kırılgan olurdu. | Eklemede "Added!" penceresinin görünmesi, silmede satırın kaybolması `WebDriverWait` ile bekleniyor. Silmenin kalıcı olduğunu görmek için sayfa yenilenip "Cart is empty!" mesajı doğrulanıyor. |
| 5 | **Büyük/küçük harf farkı:** "Searched Products" başlığı sayfada CSS ile büyük harfe çevriliyor; Selenium metni "SEARCHED PRODUCTS" olarak okuyor. | Karşılaştırma `toUpperCase(Locale.ROOT)` ile yapıldı; ürün adı aramaları da büyük/küçük harfe duyarsız kontrol ediliyor. |
| 6 | **Sitenin zaman zaman yavaşlaması:** Ücretsiz ve çok kullanılan bir deneme sitesi olduğu için bazen sayfa yerine geçici bir yoğunluk uyarısı dönebiliyor ya da sepete ekleme isteği cevapsız kalabiliyor; bu da zaman aşımı hatalarına yol açabilir. | `BasePage`'e `yogunlukGecenekadarBekle` eklendi: sayfa açıldıktan sonra yoğunluk uyarısı varsa sayfa yenilenip `WebDriverWait`'in yoklama mekanizmasıyla (3 sn aralık, en fazla 45 sn) beklenir. Sepete eklemede "Added!" penceresi açılmazsa sayfa yenilenip en fazla 3 kez yeniden denenir. Böylece testler hem yerelde hem GitHub Actions'ta kararlı çalışır. |
| 7 | **Windows konsolunda Türkçe karakterler** bozuk görünüyordu. | `pom.xml`'de surefire'a `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8` verildi. |

> Saygılı otomasyon: Her senaryo yalnızca birkaç sayfa açıyor, döngüyle istek atılmıyor. Yoğunluk durumundaki yeniden deneme de sınırlı (3 sn aralıkla, en fazla 45 sn / 3 deneme).

### K2.6 Çalıştırma Sonucu

**Ortam:** Windows 11, Java 17.0.21, Maven, Google Chrome, Selenium 4.54.0, Cucumber-JVM 7.34.9, JUnit 5 (JUnit Platform Suite)

**Çalıştırma komutları:**

```bash
mvn test                 # Chrome görünür açılır
mvn test -Pheadless      # Chrome penceresiz (arka planda) çalışır
```

**Sonuç:** 3 feature, 10 senaryo, 16 çalıştırma, **16/16 geçti** (Cucumber HTML raporu: `%100 (16 / 16) passed`, süre ≈ 1 dk 54 sn).

![Cucumber HTML raporu — 16/16 geçti](img/k2_cucumber_rapor.png)

#### Öneri maddeleri (bonus)

| Öneri | Durum | Nasıl |
|---|---|---|
| Başarısız senaryoda ekran görüntüsü | ✅ | `Hooks` sınıfındaki `@After` kancası, senaryo başarısızsa ekranın görüntüsünü `target/screenshots/` altına PNG olarak kaydediyor ve Cucumber HTML raporuna ekliyor. Örnek: `docs/img/hata_ekran_goruntusu.png`. |
| Headless modun parametreyle açılıp kapanması | ✅ | `pom.xml`'de `headless` özelliği ve `headless` profili: `mvn test -Pheadless` veya `mvn test -Dheadless=true` |
| GitHub Actions ile otomatik test | ✅ | `.github/workflows/ui-tests.yml`: her `main` push'unda ve PR'da Ubuntu + Java 17 + headless Chrome ile `mvn test -Pheadless`. Cucumber raporu ve varsa hata ekran görüntüleri artifact olarak saklanıyor. README'de durum rozeti var. |
| Cucumber HTML raporu | ✅ | Koşucuya `html:target/cucumber.html` eklendi; örnek rapor repoda `docs/cucumber.html` |

Ekran görüntüsü özelliğinin kanıtı. `Blue Top` yerine bilerek `Red Top` beklenen kasıtlı hatalı çalıştırma (sonra geri alındı):

![Kasıtlı hata — HTML raporda hata mesajı](img/k2_hata_raporu.png)

![Hata anında otomatik alınan ekran görüntüsü](img/k2_hata_ekrani.png)

GitHub README rozeti:



![README — UI Testleri rozeti (passing)](img/k2_readme_rozet.png)
