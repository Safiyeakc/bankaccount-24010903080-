# İşlem geçmişi kuralları: R-9.1 ... R-9.4 ve GEREKSINIMLER Bölüm 6 (hangi durumda kayıt oluşur)
# @hata etiketli senaryolar kasıtlı bir hatayı yakalar; CI'da ayrı adımda çalışır ve kırmızı olması beklenir.

Feature: İşlem Geçmişi
  Müşteri hesabındaki işlemleri en yeniden en eskiye doğru görmek istiyor

  Scenario: Hiç işlem yapılmamış hesabın geçmişi boştur
    Given aktif bir hesap mevcut ve bakiyesi 100 TL
    When işlem geçmişi sorgulanır
    Then işlem başarılı olmalı
    And işlem geçmişinde 0 kayıt bulunmalı

  Scenario: İşlemler en yeniden en eskiye doğru sıralanır
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaba 100 TL yatırılır
    And hesaptan 50 TL çekilir
    Then işlem geçmişinde 2 kayıt bulunmalı
    And en yeni kayıt WITHDRAWAL tipinde olmalı
    And en eski kayıt DEPOSIT tipinde olmalı

  Scenario Outline: Hesap durumu işlem geçmişi sorgulamayı engellemez
    Given hesap "<durum>" durumunda ve bakiyesi 0 TL
    When işlem geçmişi sorgulanır
    Then işlem başarılı olmalı
    And işlem geçmişinde 0 kayıt bulunmalı

    Examples:
      | durum       |
      | aktif       |
      | dondurulmuş |
      | kapalı      |

  Scenario: Sistemde olmayan hesabın işlem geçmişi sorgulanamaz
    When sistemde olmayan bir hesabın işlem geçmişi sorgulanır
    Then işlem "hesap bulunamadı" nedeniyle reddedilmeli

  @hata
  Scenario: Reddedilen para yatırma denemesi başarısız işlem olarak kaydedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 100 TL
    When hesaba 10000.01 TL yatırılmaya çalışılır
    Then işlem "limit aşımı" nedeniyle reddedilmeli
    And işlem geçmişinde başarısız DEPOSIT kaydı bulunmalı

  @hata
  Scenario: Reddedilen para çekme denemesi başarısız işlem olarak kaydedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 100 TL
    When hesaptan 150 TL çekilmeye çalışılır
    Then işlem "yetersiz bakiye" nedeniyle reddedilmeli
    And işlem geçmişinde başarısız WITHDRAWAL kaydı bulunmalı

  @hata
  Scenario: Geçmiş hem başarılı hem başarısız işlemleri birlikte döndürmeli
    Given aktif bir hesap mevcut ve bakiyesi 100 TL
    When hesaba 50 TL yatırılır
    And hesaptan 500 TL çekilmeye çalışılır
    Then işlem geçmişinde 2 kayıt bulunmalı
    And işlem geçmişinde başarısız WITHDRAWAL kaydı bulunmalı
