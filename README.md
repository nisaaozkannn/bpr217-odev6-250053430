# Okuma Günlüğü (JavaFX + Maven)

BPR 217 Nesne Yönelimli Programlama dersi kapsamında geliştirilen, CSV tabanlı kalıcılık kullanan masaüstü okuma günlüğü uygulaması.

## Paket ve Klasör Yapısı

```text
├── pom.xml
├── .gitignore
├── README.md
├── veri/
│   ├── kitaplar.csv
│   └── oturumlar.csv
└── src/main/java/okumagunlugu/
    ├── model/
    │   ├── Durum.java
    │   ├── Tur.java
    │   ├── Kitap.java
    │   └── OkumaOturumu.java
    ├── depo/
    │   └── CsvKitapDeposu.java
    ├── servis/
    │   └── Kitaplik.java
    └── arayuz/
        ├── Baslat.java
        └── OkumaGunluguUygulamasi.java
```

## Gereksinimler

- JDK 21 (veya projede ayarladığın sürüm)
- Maven
- JavaFX (Maven bağımlılıkları üzerinden)

## Çalıştırma

```bash
mvn clean compile
mvn javafx:run
```

## Veri Dosyaları

- `veri/kitaplar.csv`: Kitap kayıtları
- `veri/oturumlar.csv`: Okuma oturumu kayıtları
