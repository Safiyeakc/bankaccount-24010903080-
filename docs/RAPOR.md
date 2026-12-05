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
| BVA-01 | | | | | | ✔ / ✘ |

### 2.3 Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | ... |
|---------------|----|----|----|----|-----|
| **Koşul:** | | | | | |
| **Eylem:** | | | | | |
| Test ID | | | | | |
| Sonuç | | | | | |

### 2.4 Durum Geçiş Tablosu

| Test ID | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---------|------------------|------|----------------|-------------------|-------|
| ST-01 | | | | | ✔ / ✘ |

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

> Her hata için: ilgili gereksinim kodu (örn. R-3.4), hatayı yakalayan test metodu ve
> beklenen / gerçekleşen davranışı belirtin.

---

## 10. Sonuç ve Değerlendirme
