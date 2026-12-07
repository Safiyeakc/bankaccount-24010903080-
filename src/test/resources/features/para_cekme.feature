# Para çekme kuralları: R-3.1 ... R-3.8 ve Bölüm 3 (günlük çekim limitleri, G-6 "gün" tanımı)
# @hata etiketli senaryolar kasıtlı bir hatayı yakalar; CI'da ayrı adımda çalışır ve kırmızı olması beklenir.

Feature: Para Çekme
  Müşteri hesabından para çekmek istiyor; bakiye, hesap durumu ve günlük limit kuralları kontrol ediliyor

  Scenario: Geçerli tutarda para çekilir ve işlem kaydı oluşur
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan 300 TL çekilir
    Then bakiye 700 TL olmalı
    And işlem geçmişinde WITHDRAWAL kaydı bulunmalı

  @hata
  Scenario: Bakiyenin tamamı çekilebilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan 1000 TL çekilir
    Then bakiye 0 TL olmalı

  Scenario: Bakiyenin bir kuruş eksiği çekilebilir
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan 999.99 TL çekilir
    Then bakiye 0.01 TL olmalı

  Scenario Outline: Bakiyeyi aşan tutar reddedilir
    Given aktif bir hesap mevcut ve bakiyesi <bakiye> TL
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then işlem "yetersiz bakiye" nedeniyle reddedilmeli
    And bakiye değişmemeli

    Examples:
      | bakiye | tutar   |
      | 1000   | 1000.01 |
      | 100    | 100.01  |
      | 0.01   | 0.02    |

  Scenario Outline: Sıfır veya negatif tutar reddedilir
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And bakiye değişmemeli

    Examples:
      | tutar |
      | 0     |
      | -0.01 |
      | -10   |

  @hata
  Scenario: Dondurulmuş hesaptan para çekme reddedilmeli
    Given bakiyesi 1000 TL olan dondurulmuş bir hesap mevcut
    When hesaptan 100 TL çekilmeye çalışılır
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiye değişmemeli

  @hata
  Scenario: Kapatılmış hesaptan çekimde hesap durumu hatası verilmeli
    Given kapatılmış bir hesap mevcut
    When hesaptan 100 TL çekilmeye çalışılır
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiye değişmemeli

  Scenario Outline: Tek çekimde günlük limitin altındaki ve tam limit tutarı çekilebilir
    Given "<tur>" türünde aktif bir hesap mevcut ve bakiyesi <bakiye> TL
    When hesaptan <tutar> TL çekilir
    Then bakiye <kalan> TL olmalı

    Examples:
      | tur      | bakiye | tutar    | kalan    |
      | STANDARD | 10000  | 4999.99  | 5000.01  |
      | STANDARD | 10000  | 5000     | 5000     |
      | PREMIUM  | 30000  | 19999.99 | 10000.01 |

  @hata
  Scenario: PREMIUM hesaptan günlük limit olan 20000 TL tek seferde çekilebilmeli
    Given "PREMIUM" türünde aktif bir hesap mevcut ve bakiyesi 30000 TL
    When hesaptan 20000 TL çekilir
    Then bakiye 10000 TL olmalı

  Scenario Outline: Tek çekimde günlük limiti aşan tutar reddedilir
    Given "<tur>" türünde aktif bir hesap mevcut ve bakiyesi <bakiye> TL
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then işlem "limit aşımı" nedeniyle reddedilmeli
    And bakiye değişmemeli

    Examples:
      | tur      | bakiye | tutar    |
      | STANDARD | 10000  | 5000.01  |
      | PREMIUM  | 30000  | 20000.01 |

  Scenario: Gün içindeki çekimlerin toplamı tam limite ulaşabilir
    Given aktif bir hesap mevcut ve bakiyesi 10000 TL
    And bugün hesaptan 3000 TL çekilmiş
    When hesaptan 2000 TL çekilir
    Then bakiye 5000 TL olmalı

  Scenario: Gün içindeki çekimlerin toplamı günlük limiti aşarsa reddedilir
    Given aktif bir hesap mevcut ve bakiyesi 10000 TL
    And bugün hesaptan 3000 TL çekilmiş
    When hesaptan 2000.01 TL çekilmeye çalışılır
    Then işlem "limit aşımı" nedeniyle reddedilmeli
    And bakiye değişmemeli

  @hata
  Scenario: Önceki günlerin çekimleri bugünkü limite sayılmamalı
    Given aktif bir hesap mevcut ve bakiyesi 10000 TL
    And hesapta dün 5000 TL çekim yapılmış
    When hesaptan 100 TL çekilir
    Then bakiye 9900 TL olmalı
