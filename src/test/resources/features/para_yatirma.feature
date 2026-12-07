# Para yatırma kuralları: R-2.1 ... R-2.7 ve Bölüm 3 (tek seferlik yatırma limitleri)
# @hata etiketli senaryolar kasıtlı bir hatayı yakalar; CI'da ayrı adımda çalışır ve kırmızı olması beklenir.

Feature: Para Yatırma
  Müşteri hesabına para yatırmak istiyor; geçersiz tutarlar, hesap durumu ve limitler kontrol ediliyor

  Scenario: Geçerli tutarda para yatırılır ve işlem kaydı oluşur
    Given aktif bir hesap mevcut ve bakiyesi 100 TL
    When hesaba 500 TL yatırılır
    Then bakiye 600 TL olmalı
    And işlem geçmişinde DEPOSIT kaydı bulunmalı

  Scenario Outline: Limit sınırındaki ve altındaki tutarlar kabul edilir
    Given "<tur>" türünde aktif bir hesap mevcut ve bakiyesi 0 TL
    When hesaba <tutar> TL yatırılır
    Then bakiye <tutar> TL olmalı

    Examples:
      | tur      | tutar    |
      | STANDARD | 0.01     |
      | STANDARD | 9999.99  |
      | STANDARD | 10000    |
      | PREMIUM  | 10000.01 |
      | PREMIUM  | 50000    |

  Scenario Outline: Tek seferlik yatırma limitini aşan tutarlar reddedilir
    Given "<tur>" türünde aktif bir hesap mevcut ve bakiyesi 0 TL
    When hesaba <tutar> TL yatırılmaya çalışılır
    Then işlem "limit aşımı" nedeniyle reddedilmeli
    And bakiye değişmemeli

    Examples:
      | tur      | tutar    |
      | STANDARD | 10000.01 |
      | STANDARD | 50000    |
      | PREMIUM  | 50000.01 |

  Scenario Outline: Negatif tutarlar reddedilir
    Given aktif bir hesap mevcut ve bakiyesi 100 TL
    When hesaba <tutar> TL yatırılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And bakiye değişmemeli

    Examples:
      | tutar |
      | -0.01 |
      | -50   |

  @hata
  Scenario: Sıfır tutarlı para yatırma reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 100 TL
    When hesaba 0 TL yatırılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And bakiye değişmemeli

  Scenario: Dondurulmuş hesaba para yatırma girişimi
    Given dondurulmuş bir hesap mevcut
    When hesaba 100 TL yatırılmaya çalışılır
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiye değişmemeli

  Scenario: Kapatılmış hesaba para yatırma girişimi
    Given kapatılmış bir hesap mevcut
    When hesaba 100 TL yatırılmaya çalışılır
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiye değişmemeli

  Scenario: Sistemde olmayan hesaba para yatırma girişimi
    When sistemde olmayan bir hesaba 100 TL yatırılmaya çalışılır
    Then işlem "hesap bulunamadı" nedeniyle reddedilmeli
