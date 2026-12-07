# Transfer kuralları: R-4.1 ... R-4.8, G-4 (reddedilen işlemde bakiye değişmez), G-5 (atomiklik)
# "Birinci hesap" gönderen, "ikinci hesap" alıcıdır.
# @hata etiketli senaryolar kasıtlı bir hatayı yakalar; CI'da ayrı adımda çalışır ve kırmızı olması beklenir.

Feature: Hesaplar Arası Para Transferi
  Müşteri bir hesabından başka bir hesaba para aktarmak istiyor; hesap durumları, bakiye ve tutar kontrol ediliyor

  Scenario: Geçerli transfer iki hesabın bakiyesini günceller
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And bakiyesi 100 TL olan ikinci bir hesap mevcut
    When birinci hesaptan ikinci hesaba 250 TL aktarılır
    Then birinci hesabın bakiyesi 750 TL olmalı
    And ikinci hesabın bakiyesi 350 TL olmalı
    And her iki hesapta da TRANSFER kaydı bulunmalı

  Scenario: Bakiyenin tamamı transfer edilebilir
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And bakiyesi 0 TL olan ikinci bir hesap mevcut
    When birinci hesaptan ikinci hesaba 1000 TL aktarılır
    Then birinci hesabın bakiyesi 0 TL olmalı
    And ikinci hesabın bakiyesi 1000 TL olmalı

  Scenario: Transfer günlük para çekme limitine dahil edilmez
    Given aktif bir hesap mevcut ve bakiyesi 20000 TL
    And bakiyesi 0 TL olan ikinci bir hesap mevcut
    When birinci hesaptan ikinci hesaba 15000 TL aktarılır
    Then birinci hesabın bakiyesi 5000 TL olmalı
    And ikinci hesabın bakiyesi 15000 TL olmalı

  Scenario: Günlük çekim limiti dolmuş hesaptan da transfer yapılabilir
    Given aktif bir hesap mevcut ve bakiyesi 10000 TL
    And bugün hesaptan 5000 TL çekilmiş
    And bakiyesi 0 TL olan ikinci bir hesap mevcut
    When birinci hesaptan ikinci hesaba 1000 TL aktarılır
    Then birinci hesabın bakiyesi 4000 TL olmalı
    And ikinci hesabın bakiyesi 1000 TL olmalı

  Scenario Outline: Gönderen hesabın bakiyesini aşan transfer reddedilir
    Given aktif bir hesap mevcut ve bakiyesi <bakiye> TL
    And bakiyesi 100 TL olan ikinci bir hesap mevcut
    When birinci hesaptan ikinci hesaba <tutar> TL aktarılmaya çalışılır
    Then işlem "yetersiz bakiye" nedeniyle reddedilmeli
    And bakiyeler değişmemeli

    Examples:
      | bakiye | tutar   |
      | 1000   | 1000.01 |
      | 50     | 50.01   |

  Scenario Outline: Sıfır veya negatif tutarlı transfer reddedilir
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And bakiyesi 100 TL olan ikinci bir hesap mevcut
    When birinci hesaptan ikinci hesaba <tutar> TL aktarılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And bakiyeler değişmemeli

    Examples:
      | tutar |
      | 0     |
      | -50   |

  Scenario: Gönderen hesap dondurulmuşsa transfer reddedilir
    Given bakiyesi 500 TL olan dondurulmuş bir hesap mevcut
    And bakiyesi 100 TL olan ikinci bir hesap mevcut
    When birinci hesaptan ikinci hesaba 100 TL aktarılmaya çalışılır
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiyeler değişmemeli

  Scenario: Alıcı hesap sistemde yoksa transfer reddedilir
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When birinci hesaptan sistemde olmayan bir hesaba 100 TL aktarılmaya çalışılır
    Then işlem "hesap bulunamadı" nedeniyle reddedilmeli
    And bakiyeler değişmemeli

  @hata
  Scenario: Alıcı hesap dondurulmuşsa transfer reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And bakiyesi 100 TL olan ikinci bir hesap mevcut
    And ikinci hesap dondurulmuş
    When birinci hesaptan ikinci hesaba 100 TL aktarılmaya çalışılır
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiyeler değişmemeli

  @hata
  Scenario: Alıcı hesap kapalıysa transfer reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And bakiyesi 0 TL olan ikinci bir hesap mevcut
    And ikinci hesap kapatılmış
    When birinci hesaptan ikinci hesaba 10 TL aktarılmaya çalışılır
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiyeler değişmemeli

  @hata
  Scenario: Bir hesaptan aynı hesaba transfer reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When birinci hesaptan kendi hesabına 100 TL aktarılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And bakiyeler değişmemeli
