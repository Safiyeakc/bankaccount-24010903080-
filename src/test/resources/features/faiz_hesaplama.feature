# Faiz kuralları: R-8.1 ... R-8.5 ve GEREKSINIMLER §5.8 örnek tablosu
# aylık_faiz = bakiye x yıllık_oran / 12, kuruşa yuvarlanır (yarım yukarı); STANDARD %3, PREMIUM %5
# @hata etiketli senaryolar kasıtlı bir hatayı yakalar; CI'da ayrı adımda çalışır ve kırmızı olması beklenir.

Feature: Aylık Faiz Hesaplama
  Aktif hesaplara hesap türüne göre aylık faiz uygulanıyor; faiz bakiyeye eklenir ve işlem kaydı oluşur

  Scenario Outline: Faizi kuruşa tam oturan bakiyelerde doğru faiz uygulanır
    Given "<tur>" türünde aktif bir hesap mevcut ve bakiyesi <bakiye> TL
    When hesaba aylık faiz uygulanması istenir
    Then işlem başarılı olmalı
    And faiz kaydının tutarı <faiz> TL olmalı
    And bakiye <yeni_bakiye> TL olmalı
    And işlem geçmişinde INTEREST kaydı bulunmalı

    Examples:
      | tur      | bakiye | faiz | yeni_bakiye |
      | STANDARD | 12000  | 30   | 12030       |
      | PREMIUM  | 12000  | 50   | 12050       |
      | STANDARD | 0      | 0    | 0           |

  @hata
  Scenario Outline: Faiz kuruşa yuvarlanarak hesaplanmalı
    Given "<tur>" türünde aktif bir hesap mevcut ve bakiyesi <bakiye> TL
    When hesaba aylık faiz uygulanması istenir
    Then işlem başarılı olmalı
    And faiz kaydının tutarı <faiz> TL olmalı
    And bakiye <yeni_bakiye> TL olmalı

    Examples:
      | tur      | bakiye | faiz  | yeni_bakiye |
      | STANDARD | 1000   | 2.5   | 1002.5      |
      | PREMIUM  | 1000   | 4.17  | 1004.17     |
      | PREMIUM  | 2500.5 | 10.42 | 2510.92     |
      | STANDARD | 5      | 0.01  | 5.01        |

  Scenario: Dondurulmuş hesaba faiz uygulanmaz
    Given bakiyesi 1000 TL olan dondurulmuş bir hesap mevcut
    When hesaba aylık faiz uygulanması istenir
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiye değişmemeli

  Scenario: Kapatılmış hesaba faiz uygulanmaz
    Given kapatılmış bir hesap mevcut
    When hesaba aylık faiz uygulanması istenir
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiye değişmemeli
