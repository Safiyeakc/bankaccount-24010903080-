# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Safiye Akçay
**Öğrenci No:** 24010903080
**Tarih:** 05.12.2026
**Repo URL:** https://github.com/Safiyeakc/bankaccount-24010903080-.git

---

## 1. Statik Test Sonuçları
(SonarQube / Checkstyle bulguları)

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | Checkstyle | Proje geneli | `mvn checkstyle:check` çalıştırıldı, stil/format ihlali bulunmadı (`BUILD SUCCESS`). | Bilgi | Mevcut kaynak ve test dosyaları proje Checkstyle kurallarına uygundur. |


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
(JaCoCo ekran görüntüsü ve açıklama)

- Branch Coverage: %
- Statement Coverage: %

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|-------|-------------|-------------|--------------|
| | | | |

---

## 4. TDD Uygulaması
(Hangi özellik için, nasıl uygulandı)

- **Özellik:**
- **Kırmızı (Red):** Yazılan başarısız test ve hata çıktısı
- **Yeşil (Green):** Testi geçiren en küçük kod değişikliği
- **Yeniden düzenleme (Refactor):** Yapılan iyileştirme
- **İlgili commit'ler:**

---

## 5. BDD Senaryoları
(Feature dosyalarının listesi ve açıklamaları)

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|----------------|----------|-------|
| | | | |

---

## 6. Entegrasyon ve API Testleri
(Postman koleksiyonu özeti)

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | | | | | ✔ / ✘ |

---

## 7. Performans Testi Sonuçları
(JMeter raporu özeti, grafik)

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|------------------------|----------|-----------------------|--------|
| | | | | | |

---

## 8. CI/CD Pipeline
(GitHub Actions ekran görüntüsü)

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

### Hata Ayrıntıları

| Hata No | İhlal Edilen Gereksinim | Yeniden Üretme Adımları | Beklenen / Gerçekleşen | Yakalayan Test |
|---------|-------------------------|-------------------------|------------------------|----------------|
| H-01 | R-2.2 | 1) STANDARD hesap aç (100 TL). 2) `deposit(no, 0.0)` | Beklenen: `IllegalArgumentException` (400), bakiye 100.0. Gerçekleşen: istisna yok, 0 TL yatırma kabul edildi, `DEPOSIT` kaydı oluştu | `deposit_sifirMiktar_reddedilmeli` (EP-02), `deposit_sifirTL_sinirDegeri` (BVA-01) |
| H-02 | R-3.3, §4.3 | 1) STANDARD hesap aç (1000 TL). 2) `freezeAccount(no)`. 3) `withdraw(no, 100.0)` | Beklenen: `InvalidAccountStateException` (409), bakiye 1000.0. Gerçekleşen: istisna yok, çekim gerçekleşti | `withdraw_dondurulmusHesap_reddedilmeli` (EP-10); `withdraw_dondurulmusHesap_failedKaydiOlusur` (EP-29) aynı nedenle kırılıyor |
| H-03 | R-3.3, §7 (409) | 1) STANDARD hesap aç (0 TL). 2) `closeAccount(no)`. 3) `withdraw(no, 100.0)` | Beklenen: `InvalidAccountStateException` (409). Gerçekleşen: `InsufficientBalanceException` (422) | `withdraw_kapaliHesap_reddedilmeli` (EP-11) |
| H-04 | R-8.3, R-8.4 | 1) STANDARD hesap aç (1000 TL). 2) `calculateInterest(no)`. Aynısını PREMIUM 1000 TL ve STANDARD 5 TL ile tekrarla | Beklenen: faiz 2.50 / 4.17 / 0.01, bakiye 1002.50 / 1004.17 / 5.01. Gerçekleşen: faiz 2.0 / 4.0 / 0.0, bakiye 1002.0 / 1004.0 / 5.0 | `interest_standard1000_1002_50` (EP-32), `interest_premium1000_1004_17` (EP-33), `interest_interestKaydiOlusur` (EP-37), `interest_kurusYuvarlama_yarimYukari` (BVA-21) |
| H-05 | R-2.7, R-3.8 | 1) STANDARD hesap aç. 2) Reddedilecek bir işlem yap (negatif tutarlı yatırma, dondurulmuş hesaba yatırma, limit üstü yatırma, bakiyeyi aşan çekim). 3) `getTransactionHistory(no)` | Beklenen: 1 adet `FAILED` kaydı. Gerçekleşen: 0 kayıt | `deposit_gecersizTutar_failedKaydiOlusur` (EP-23), `deposit_dondurulmusHesap_failedKaydiOlusur` (EP-24), `deposit_limitAsimi_failedKaydiOlusur` (EP-25), `withdraw_yetersizBakiye_failedKaydiOlusur` (EP-28); `history_successVeFailedBirlikteDoner` (EP-38) destekleyici (R-9.2) |
| H-06 | R-3.4 | 1) STANDARD hesap aç (1000 TL). 2) `withdraw(no, 1000.0)` | Beklenen: kabul, bakiye 0.0. Gerçekleşen: `InsufficientBalanceException` ("Yetersiz bakiye"). 999.99 TL çekimi ise başarılı (BVA-10) | `withdraw_tamBakiye_cekilebilmeli` (BVA-05) |
| H-07 | R-3.5, §3 | 1) PREMIUM hesap aç (30000 TL). 2) `withdraw(no, 20000.0)` | Beklenen: kabul, bakiye 10000.0. Gerçekleşen: `LimitExceededException` ("Günlük çekim limiti aşıldı: 20000.0 TL"). STANDARD'da tam 5.000 TL çekimi başarılı (BVA-13) | `withdraw_premiumGunlukLimit_20000TL` (BVA-17) |
| H-08 | R-1.4, §7 (400) | `createAccount("Ali", "STANDARD", -0.01)` | Beklenen: `IllegalArgumentException` (400). Gerçekleşen: istisna yok, hesap açıldı | `createAccount_eksiBirKurusBaslangicBakiyesi_reddedilmeli` (BVA-20) |
| H-09 | R-7.2 | 1) STANDARD hesap aç (100 TL). 2) `closeAccount(no)` | Beklenen: `InvalidAccountStateException` (409), durum `ACTIVE` kalır. Gerçekleşen: istisna yok, bakiyeli hesap `CLOSED` durumuna geçti | `hesap_aktifHesapBakiyeliKapatma_reddedilmeli` (ST-07) |
| H-10 | R-7.2 | 1) STANDARD hesap aç (100 TL). 2) `freezeAccount(no)`. 3) `closeAccount(no)` | Beklenen: `InvalidAccountStateException` (409), durum `FROZEN` kalır. Gerçekleşen: istisna yok, bakiyeli hesap `CLOSED` durumuna geçti | `hesap_dondurulmusHesapBakiyeliKapatma_reddedilmeli` (ST-09) |
| H-11 | R-5.1 | 1) STANDARD hesap aç (100 TL). 2) `freezeAccount(no)`. 3) Tekrar `freezeAccount(no)` | Beklenen: `InvalidAccountStateException` (409). Gerçekleşen: istisna yok, işlem tekrar onaylandı | `hesap_dondurulmusHesapTekrarDondurma_reddedilmeli` (ST-08) |
| H-12 | R-4.3 | 1) Kaynak (1000 TL) ve hedef (100 TL) hesap aç. 2) Hedef hesabı dondur (`freezeAccount`). 3) `transfer(kaynak, hedef, 100.0)` | Beklenen: `InvalidAccountStateException` (409), bakiyeler değişmez. Gerçekleşen: istisna yok, dondurulmuş hesaba transfer gerçekleşti | `transfer_hedefDondurulmus_reddedilmeli` (KT-K03) |
| H-13 | R-4.3 | 1) Kaynak (1000 TL) ve hedef (0 TL) hesap aç. 2) Hedef hesabı kapat (`closeAccount`). 3) `transfer(kaynak, hedef, 10.0)` | Beklenen: `InvalidAccountStateException` (409), bakiyeler değişmez. Gerçekleşen: istisna yok, kapalı hesaba para transfer edildi | `transfer_hedefKapali_reddedilmeli` (KT-K06) |
| H-14 | R-4.4 | 1) STANDARD hesap aç (1000 TL). 2) `transfer(no, no, 100.0)` | Beklenen: `IllegalArgumentException` (400). Gerçekleşen: istisna yok, aynı hesaba iki adet `TRANSFER` kaydı oluşturuldu | `transfer_ayniHesap_reddedilmeli` (KT-K04) |

---

## 10. Sonuç ve Değerlendirme
