package okumagunlugu.depo;

import okumagunlugu.model.Durum;
import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaOturumu;
import okumagunlugu.model.Tur;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CsvKitapDeposu {
    private final Path kitaplarYolu;
    private final Path oturumlarYolu;
    private int atlananSatirSayisi;

    public CsvKitapDeposu(String kitaplarDosyasi, String oturumlarDosyasi) {
        this.kitaplarYolu = Path.of(kitaplarDosyasi);
        this.oturumlarYolu = Path.of(oturumlarDosyasi);
    }

    public int getAtlananSatirSayisi() {
        return atlananSatirSayisi;
    }

    private String enumAdi(Object deger, String varsayilan) {
        if (deger == null) {
            return varsayilan;
        }
        if (deger instanceof Enum<?> e) {
            return e.name();
        }
        return deger.toString();
    }

    public List<Kitap> yukle() {
        atlananSatirSayisi = 0;
        Map<String, Kitap> kitapHaritasi = new LinkedHashMap<>();

        if (Files.exists(kitaplarYolu)) {
            try (BufferedReader okuyucu = Files.newBufferedReader(kitaplarYolu, StandardCharsets.UTF_8)) {
                String satir;
                boolean ilkSatir = true;
                while ((satir = okuyucu.readLine()) != null) {
                    if (ilkSatir) {
                        ilkSatir = false;
                        if (satir.startsWith("kod,")) {
                            continue;
                        }
                    }
                    if (satir.isBlank()) {
                        continue;
                    }
                    String[] parcalar = satir.split(",");
                    if (parcalar.length < 7) {
                        atlananSatirSayisi++;
                        continue;
                    }
                    try {
                        String kod = parcalar[0].trim();
                        String baslik = parcalar[1].trim();
                        String yazar = parcalar[2].trim();
                        Tur tur = Tur.valueOf(parcalar[3].trim());
                        int sayfa = Integer.parseInt(parcalar[4].trim());
                        Durum durum = Durum.valueOf(parcalar[5].trim());
                        String puanMetni = parcalar[6].trim();
                        Integer puan = (puanMetni.isEmpty() || "0".equals(puanMetni))
                                ? null
                                : Integer.parseInt(puanMetni);

                        Kitap kitap = new Kitap(kod, baslik, yazar, tur, sayfa);
                        kitap.durumVePuanYukle(durum, puan);
                        kitapHaritasi.put(kod, kitap);
                    } catch (RuntimeException ex) {
                        atlananSatirSayisi++;
                    }
                }
            } catch (IOException ex) {
                atlananSatirSayisi++;
            }
        }

        if (Files.exists(oturumlarYolu)) {
            try (BufferedReader okuyucu = Files.newBufferedReader(oturumlarYolu, StandardCharsets.UTF_8)) {
                String satir;
                boolean ilkSatir = true;
                while ((satir = okuyucu.readLine()) != null) {
                    if (ilkSatir) {
                        ilkSatir = false;
                        if (satir.startsWith("kitapKod,")) {
                            continue;
                        }
                    }
                    if (satir.isBlank()) {
                        continue;
                    }
                    String[] parcalar = satir.split(",");
                    if (parcalar.length < 3) {
                        atlananSatirSayisi++;
                        continue;
                    }
                    try {
                        String kod = parcalar[0].trim();
                        LocalDate tarih = LocalDate.parse(parcalar[1].trim());
                        int okunanSayfa = Integer.parseInt(parcalar[2].trim());
                        Kitap kitap = kitapHaritasi.get(kod);
                        if (kitap != null) {
                            kitap.oturumEkle(new OkumaOturumu(tarih, okunanSayfa));
                        }
                    } catch (RuntimeException ex) {
                        atlananSatirSayisi++;
                    }
                }
            } catch (IOException ex) {
                atlananSatirSayisi++;
            }
        }

        return new ArrayList<>(kitapHaritasi.values());
    }

    public void kaydet(List<Kitap> kitaplar) throws IOException {
        if (kitaplarYolu.getParent() != null) {
            Files.createDirectories(kitaplarYolu.getParent());
        }
        try (BufferedWriter yazici = Files.newBufferedWriter(kitaplarYolu, StandardCharsets.UTF_8)) {
            yazici.write;
            yazici.newLine();
            for (Kitap kitap : kitaplar) {
                String puanMetni = (kitap.getPuan() == null) ? "0" : String.valueOf(kitap.getPuan());
                yazici.write(String.join(",",
                        kitap.getKod(),
                        kitap.getBaslik(),
                        kitap.getYazar(),
                        enumAdi(kitap.getTur(), "DIGER"),
                        String.valueOf(kitap.getSayfaSayisi()),
                        enumAdi(kitap.getDurum(), "OKUNMADI"),
                        puanMetni
                ));
                yazici.newLine();
            }
        }

        if (oturumlarYolu.getParent() != null) {
            Files.createDirectories(oturumlarYolu.getParent());
        }
        try (BufferedWriter yazici = Files.newBufferedWriter(oturumlarYolu, StandardCharsets.UTF_8)) {
            yazici.write("kitapKod,tarih,okunanSayfa");
            yazici.newLine();
            for (Kitap kitap : kitaplar) {
                for (OkumaOturumu oturum : kitap.getOturumlar()) {
                    yazici.write(String.join(",",
                            kitap.getKod(),
                            oturum.getTarih().toString(),
                            String.valueOf(oturum.getOkunanSayfa())
                    ));
                    yazici.newLine();
                }
            }
        }
    }
}
