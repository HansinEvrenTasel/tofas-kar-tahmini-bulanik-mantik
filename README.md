# Tofaş Yıllık Net Kâr Tahmini: Bulanık Mantık Modeli

Bulanık Mantık ve Yapay Sinir Ağlarına Giriş / 1. Ödev

## Projenin Amacı

Tofaş Bursa fabrikasının yıllık net kârını üretim, çalışan sayısı ve pazar büyüklüğüne göre tahmin eden bir **bulanık karar destek modelidir**.

"Düşük üretim", "fazla kadro" veya "daralan pazar" gibi kavramların keskin sınırları yoktur. Bulanık mantık bu kavramları üyelik dereceleriyle ifade eder ve uzman bilgisini EĞER–İSE kurallarına dönüştürür. Böylece farklı senaryolarda kârın nasıl değişeceği önceden görülebilir.

## Kullanılan Teknolojiler

| Alan | Teknoloji | Projedeki kullanımı |
|---|---|---|
| Dil | Java 17+ | Konsol uygulaması |
| Bulanık mantık | jFuzzyLogic | Çıkarım, durulama ve grafikler |
| Model tanımı | FCL (Fuzzy Control Language, IEC 61131-7) | Değişkenler, üyelik fonksiyonları ve kurallar |
| Geliştirme ortamı | Eclipse | Proje yapısı |

## Model

Mamdani tipi çıkarım: üç girdi, bir çıktı, 27 kural (3 × 3 × 3, tüm kombinasyonlar).

| Değişken | Tür | Terimler (tepe noktaları) |
|---|---|---|
| Üretim (adet/yıl) | Girdi | düşük 131.645 · normal 277.200 · yüksek 420.000 |
| Çalışan (kişi) | Girdi | az 4.608 · orta 7.895 · çok 11.120 |
| Türkiye otomotiv pazarı (adet/yıl) | Girdi | daralan 491.947 · normal 951.450 · genişleyen 1.413.898 |
| Net kâr (milyar TL) | Çıktı | zarar −6,03 · düşük 0 · orta 8,35 · yüksek 23,64 |

Değerler Tofaş'ın 2025 faaliyet raporu ile Otomotiv Sanayii Derneği (OSD) verilerinden alınmış veya hesaplanmıştır.

- **VE işlemi ve aktivasyon:** minimum
- **Birleştirme:** maksimum
- **Durulama:** MOM (maksimumların ortalaması)

![Üyelik fonksiyonları](images/uyelik_fonksiyonlari.png)

## Program Ne Yapar?

1. Kullanıcıdan üretim, çalışan ve pazar değerlerini alır.
2. Girdilerin üyelik derecelerini ve çalışan kuralları listeler.
3. Tahmini net kârı ve sözel karşılığını yazar.
4. COG, COA, MOM, LM ve RM durulama yöntemlerini karşılaştırır.
5. Üyelik fonksiyonlarını ve çıktı kümesinin taralı alanını çizer.

## Örnek Sonuçlar

| Senaryo | Üretim | Çalışan | Pazar | MOM (milyar TL) | COG (milyar TL) |
|---|---:|---:|---:|---:|---:|
| 2025 gerçekleşen | 131.645 | 4.608 | 1.413.898 | 8,36 | 10,66 |
| Artan üretim | 330.000 | 9.000 | 1.100.000 | 9,64* | 11,78 |
| Orta ölçek | 200.000 | 6.000 | 800.000 | 9,98* | 8,14 |
| Aşırı kadro, daralan pazar | 100.000 | 11.000 | 500.000 | −5,93* | −3,28 |
| Tam kapasite | 420.000 | 11.120 | 1.413.898 | 23,61 | 18,53 |

2025 verileri girildiğinde model, gerçekleşen net kâra (8,35 milyar TL) çok yakın sonuç verir.

**\* Bilinen sorun:** Repodaki jFuzzyLogic sürümünün MOM sınıfı (`DefuzzifierMeanMax`), çıktı kümesinin tepesi düzlük olduğunda hatalı değer döndürür. Bu yüzden program yıldızlı satırlarda sırasıyla 0,05, 0,04 ve −0,73 yazar. Tablodaki değerler, MOM'un aynı çıktı kümesinden doğru hesaplanmış halidir. Düzeltme, projenin devamı olan [yapay sinir ağı projesindeki](https://github.com/HansinEvrenTasel/tofas-kar-tahmini-yapay-sinir-agi) `BulanikModel` sınıfında yer alır.

## Dosyalar

```
├── src/TofasKar.java    # Uygulama
├── tofas.fcl            # Bulanık model (değişkenler ve 27 kural)
├── jFuzzyLogic.jar      # Kütüphane
└── images/              # README görseli
```

## Çalıştırma

**Komut satırı** (proje klasöründe):

```bash
javac -encoding UTF-8 -cp jFuzzyLogic.jar -d bin src/TofasKar.java

# Windows
java -cp "bin;jFuzzyLogic.jar" TofasKar

# Linux / macOS
java -cp "bin:jFuzzyLogic.jar" TofasKar
```

**Eclipse:** `File > Import > General > Existing Projects into Workspace` ile klasörü seçin, ardından `TofasKar.java` dosyasını çalıştırın. JRE hatası çıkarsa projeye sağ tıklayıp `Build Path > Configure Build Path > Libraries` sekmesinden kendi JDK'nızı seçin.

## Sınırlar

- Brüt kâr marjı net kâra uygulanmış, yerli ve ithal araçlar için tek bir ortalama marj kullanılmıştır.
- MOM yalnızca en yüksek üyelikli bölgeye bakar; bu yüzden orta ölçek senaryosuna artan üretimden biraz daha yüksek kâr verir. COG bu iki senaryoyu doğru sıralar.
- Model eğitim amaçlıdır, yatırım kararı için kullanılmamalıdır.

## Projeyi Geliştirenler

- Hansın Evren Taşel
- Atalay Muhsin Baysal
