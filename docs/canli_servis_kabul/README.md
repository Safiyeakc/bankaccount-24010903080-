# Canlı Servis Kabul ve Keşif Testi (Bölüm 5.9)

Bu klasör canlı servise (`https://lab.mykucukkara.com/s/<TOKEN>`) yalnızca API üzerinden yapılan
eşzamanlılık keşif testini içerir. Sıralı kabul testi Postman koleksiyonundadır:
[`docs/canli_servis_kabul/canli-kabul.postman_collection.json`](../postman/canli-kabul.postman_collection.json).

## 1. Kabul testi (Postman)

- Koleksiyon: `BIL002 - Canlı Servis Kabul Testi (5.9)`, 64 test (CK-01 … CK-64), 8 klasör
  (hesap açma, sorgulama, yatırma, çekme, transfer, durumlar, faiz, işlem geçmişi).
- Her klasör kendi yeni hesaplarını açar; hesap numaraları koleksiyon değişkenlerinde taşınır.
- Ortam: `BIL002-Canli`, değişken `baseUrl = https://lab.mykucukkara.com/s/<TOKEN>`.
- Çalıştırma: sağ üstte ortam `BIL002-Canli` seçilir → koleksiyon **⋯ → Run collection** → **Run**.
- Son canlı çalıştırma: 130 doğrulamadan 107 geçti, 23 kaldı: 
[ekran görüntüsü](docs/img/canli_servis-kabul.png)


## 2. Eşzamanlılık keşif testi (Java, derleme gerekmez)

```powershell
cd docs/canli_servis_kabul
java CanliEszamanlilikKesif.java "https://lab.mykucukkara.com/s/<TOKEN>"
```

| Senaryo | Ne yapar? | Kural |
|---------|-----------|-------|
| E-1 | 1.000 TL hesaptan aynı anda 20 × 100 TL çekim | R-3.4, R-3.6 |
| E-2 | 20.000 TL STANDARD hesaptan aynı anda 20 × 500 TL çekim (günlük limit 5.000 TL) | R-3.5 |
| E-3 | Aynı anda 20 hesap açma, numaralar benzersiz mi? | R-1.5 |
| E-4 | Aynı anda 20 × 10 TL yatırma, bakiye ve `balanceAfter` tutarlı mı? | R-2.5, R-2.6, Bölüm 6 |

Sonuç [`sonuclar/eszamanlilik-kesif.txt`](sonuclar/eszamanlilik-kesif.txt) dosyasına yazılır (adresteki token `<TOKEN>` olarak maskelenir).
