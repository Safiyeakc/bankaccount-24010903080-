# Hesap açma kuralları: R-1.1 ... R-1.7
# @hata etiketli senaryolar kasıtlı bir hatayı yakalar; CI'da ayrı adımda çalışır ve kırmızı olması beklenir.

Feature: Hesap Açma
  Müşteri için yeni hesap açılıyor; ad, hesap türü ve başlangıç bakiyesi kontrol ediliyor

  Scenario Outline: Geçerli bilgilerle aktif hesap açılır
    When "Ayşe Yılmaz" adıyla "<tur>" türünde <bakiye> TL bakiyeli hesap açılmaya çalışılır
    Then hesap açılmış olmalı
    And hesap durumu "aktif" olmalı
    And hesap türü "<tur>" olmalı
    And bakiye <bakiye> TL olmalı

    Examples:
      | tur      | bakiye |
      | STANDARD | 0      |
      | STANDARD | 100    |
      | PREMIUM  | 2500.5 |

  Scenario: Başlangıç bakiyesi belirtilmezse bakiye sıfır olur
    When "Ayşe Yılmaz" adıyla "STANDARD" türünde başlangıç bakiyesi belirtilmeden hesap açılmaya çalışılır
    Then hesap açılmış olmalı
    And bakiye 0 TL olmalı

  Scenario: Açılan hesabın numarası 10 haneli olur ve sıfırla başlamaz
    When "Ali Veli" adıyla "STANDARD" türünde 100 TL bakiyeli hesap açılmaya çalışılır
    Then hesap açılmış olmalı
    And hesap numarası 10 haneli olmalı ve sıfırla başlamamalı

  Scenario: Hesap açılışı için işlem kaydı oluşturulmaz
    When "Ali Veli" adıyla "STANDARD" türünde 100 TL bakiyeli hesap açılmaya çalışılır
    Then hesap açılmış olmalı
    And işlem geçmişinde 0 kayıt bulunmalı

  Scenario: Boş hesap sahibi adıyla hesap açılamaz
    When "" adıyla "STANDARD" türünde 100 TL bakiyeli hesap açılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And yeni hesap oluşturulmamış olmalı

  Scenario: Yalnızca boşluklardan oluşan hesap sahibi adıyla hesap açılamaz
    When "   " adıyla "STANDARD" türünde 100 TL bakiyeli hesap açılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And yeni hesap oluşturulmamış olmalı

  Scenario: Hesap sahibi adı belirtilmeden hesap açılamaz
    When hesap sahibi adı belirtilmeden "STANDARD" türünde hesap açılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And yeni hesap oluşturulmamış olmalı

  Scenario Outline: Geçersiz hesap türüyle hesap açılamaz
    When "Ayşe Yılmaz" adıyla "<tur>" türünde 100 TL bakiyeli hesap açılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And yeni hesap oluşturulmamış olmalı

    Examples:
      | tur      |
      | GOLD     |
      | standard |
      | premium  |
      | VIP      |

  @hata
  Scenario Outline: Negatif başlangıç bakiyesiyle hesap açılamamalı
    When "Ayşe Yılmaz" adıyla "STANDARD" türünde <bakiye> TL bakiyeli hesap açılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And yeni hesap oluşturulmamış olmalı

    Examples:
      | bakiye |
      | -0.01  |
      | -100   |
