# Hesap durumları ve geçişleri: GEREKSINIMLER §4 (tablo 4.2 ve 4.3), R-5.x, R-6.x, R-7.x
# Reddedilen durum geçişleri 409 Conflict karşılığı olan InvalidAccountStateException ile sonuçlanmalıdır.
# @hata etiketli örnekler kasıtlı bir hatayı yakalar; CI'da ayrı adımda çalışır ve kırmızı olması beklenir.

Feature: Hesap Durumu Yönetimi
  Hesaplar dondurulabilir, dondurması kaldırılabilir ve kapatılabilir; kapalı hesap tekrar açılamaz

  Scenario Outline: Durum geçiş tablosuna uygun geçişler
    Given hesap "<baslangic>" durumunda ve bakiyesi <bakiye> TL
    When hesap için "<olay>" işlemi istenir
    Then işlem sonucu "<sonuc>" olmalı
    And hesap durumu "<son_durum>" olmalı
    And bakiye değişmemeli

    Examples:
      | baslangic   | bakiye | olay                | sonuc      | son_durum   |
      | aktif       | 0      | dondurma            | başarılı   | dondurulmuş |
      | aktif       | 100    | dondurma            | başarılı   | dondurulmuş |
      | aktif       | 0      | dondurmayı kaldırma | reddedilir | aktif       |
      | aktif       | 0      | kapatma             | başarılı   | kapalı      |
      | dondurulmuş | 0      | dondurmayı kaldırma | başarılı   | aktif       |
      | dondurulmuş | 0      | kapatma             | başarılı   | kapalı      |
      | kapalı      | 0      | dondurma            | reddedilir | kapalı      |
      | kapalı      | 0      | dondurmayı kaldırma | reddedilir | kapalı      |
      | kapalı      | 0      | kapatma             | reddedilir | kapalı      |

  @hata
  Scenario Outline: Kuralı ihlal eden geçişler reddedilmeli
    Given hesap "<baslangic>" durumunda ve bakiyesi <bakiye> TL
    When hesap için "<olay>" işlemi istenir
    Then işlem sonucu "<sonuc>" olmalı
    And hesap durumu "<son_durum>" olmalı
    And bakiye değişmemeli

    Examples:
      | baslangic   | bakiye | olay     | sonuc      | son_durum   |
      | aktif       | 100    | kapatma  | reddedilir | aktif       |
      | dondurulmuş | 0      | dondurma | reddedilir | dondurulmuş |
      | dondurulmuş | 100    | kapatma  | reddedilir | dondurulmuş |

  Scenario: Dondurma ve çözme işlemleri bakiyeyi değiştirmez
    Given aktif bir hesap mevcut ve bakiyesi 750 TL
    When hesap için "dondurma" işlemi istenir
    And hesap için "dondurmayı kaldırma" işlemi istenir
    Then işlem sonucu "başarılı" olmalı
    And hesap durumu "aktif" olmalı
    And bakiye 750 TL olmalı

  Scenario Outline: Dondurulmuş veya kapalı hesapta yasak işlemler reddedilir
    Given hesap "<durum>" durumunda ve bakiyesi <bakiye> TL
    When hesapta "<islem>" işlemi denenir
    Then işlem "hesap durumu" nedeniyle reddedilmeli
    And bakiye değişmemeli

    Examples:
      | durum       | bakiye | islem             |
      | dondurulmuş | 500    | para yatırma      |
      | dondurulmuş | 500    | faiz uygulama     |
      | dondurulmuş | 500    | transfer gönderme |
      | kapalı      | 0      | para yatırma      |
      | kapalı      | 0      | faiz uygulama     |
      | kapalı      | 0      | transfer gönderme |
