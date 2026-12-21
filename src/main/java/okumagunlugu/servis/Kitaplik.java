package okumagunlugu.servis;

import okumagunlugu.depo.CsvKitapDeposu;
import okumagunlugu.model.Durum;
import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaOturumu;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Kitaplik {
    private final CsvKitapDeposu depo;
    private final List<Kitap> kitaplar = new ArrayList<>();

    public Kitaplik(CsvKitapDeposu depo) {
        if (depo == null) {
            throw new IllegalArgumentException;
        }
        this.depo = depo;
        yukle();
    }

    public void yukle() {
        kitaplar.clear();
        kitaplar.addAll(depo.yukle());
    }

    public void kaydet() throws IOException {
        depo.kaydet(kitaplar);
    }

    public int getAtlananSatirSayisi() {
        return depo.getAtlananSatirSayisi();
    }

    public List<Kitap> getKitaplar() {
        return Collections.unmodifiableList(kitaplar);
    }

    public Kitap kodaGoreBul(String kod) {
        if (kod == null) {
            return null;
        }
        String aranan = kod.trim();
        for (Kitap kitap : kitaplar) {
            if (kitap.getKod().equalsIgnoreCase(aranan)) {
                return kitap;
            }
        }
        return null;
    }

    public void kitapEkle(Kitap kitap) throws IOException {
        if (kitap == null) {
            throw new IllegalArgumentException;
        }
        if (kodaGoreBul(kitap.getKod()) != null) {
            throw new IllegalArgumentException;
        }
        kitaplar.add(kitap);
        kaydet();
    }

    public void oturumEkle(String kod, LocalDate tarih, int okunanSayfa) throws IOException {
        Kitap kitap = kodaGoreBul(kod);
        if (kitap == null) {
            throw new IllegalArgumentException;
        }
        kitap.oturumEkle(new OkumaOturumu(tarih, okunanSayfa));
        kaydet();
    }

    public void puanVer(String kod, int puan) throws IOException {
        Kitap kitap = kodaGoreBul(kod);
        if (kitap == null) {
            throw new IllegalArgumentException;
        }
        kitap.puanVer(puan);
        kaydet();
    }

    public List<Kitap> filtrele(Tur tur, Durum durum, String arama) {
        String aranan = (arama == null) ? "" : arama.trim().toLowerCase();
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar) {
            if (tur != null && kitap.getTur() != tur) {
                continue;
            }
            if (durum != null && kitap.getDurum() != durum) {
                continue;
            }
            if (!aranan.isEmpty()) {
                boolean baslikEslesiyor = kitap.getBaslik().toLowerCase().contains(aranan);
                boolean yazarEslesiyor = kitap.getYazar().toLowerCase().contains(aranan);
                boolean kodEslesiyor = kitap.getKod().toLowerCase().contains(aranan);
                if (!baslikEslesiyor && !yazarEslesiyor && !kodEslesiyor) {
                    continue;
                }
            }
            sonuc.add(kitap);
        }
        return sonuc;
    }

    public int toplamKitapSayisi() {
        return kitaplar.size();
    }

    public int bitenKitapSayisi() {
        int sayac = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.getDurum() == Durum.BITTI) {
                sayac++;
            }
        }
        return sayac;
    }

    public int toplamOkunanSayfa() {
        int toplam = 0;
        for (Kitap kitap : kitaplar) {
            toplam += kitap.toplamOkunanSayfa();
        }
        return toplam;
    }

    public double ortalamaPuan() {
        int toplam = 0;
        int adet = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.getPuan() != null) {
                toplam += kitap.getPuan();
                adet++;
            }
        }
        return (adet == 0) ? 0.0 : (double) toplam / adet;
    }

    private class Tur {
    }
}
