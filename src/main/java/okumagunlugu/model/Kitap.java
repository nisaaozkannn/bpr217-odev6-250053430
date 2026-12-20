package okumagunlugu.model;

import model.Tur;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Kitap {
    private final String kod;
    private final String baslik;
    private final String yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private final List<OkumaOturumu> oturumlar = new ArrayList<>();
    private Durum durum;
    private Integer puan;

    public Kitap(String kod, String baslik, String yazar, okumagunlugu.model.Tur tur, int sayfaSayisi) {
        if (kod == null || kod.isBlank()) {
            throw new IllegalArgumentException;
        }
        if (baslik == null || baslik.isBlank()) {
            throw new IllegalArgumentException;
        }
        if (yazar == null || yazar.isBlank()) {
            throw new IllegalArgumentException;
        }
        if (tur == null) {
            throw new IllegalArgumentException;
        }
        if (sayfaSayisi <= 0) {
            throw new IllegalArgumentException;
        }
        this.kod = kod.trim();
        this.baslik = baslik.trim();
        this.yazar = yazar.trim();
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = Durum.OKUNMADI;
    }

    public String getKod() {
        return kod;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public Durum getDurum() {
        return durum;
    }

    public void setDurum(Durum durum) {
        this.durum = durum;
    }

    public Integer getPuan() {
        return puan;
    }

    public List<OkumaOturumu> getOturumlar() {
        return Collections.unmodifiableList(oturumlar);
    }

    public int toplamOkunanSayfa() {
        int toplam = 0;
        for (OkumaOturumu oturum : oturumlar) {
            toplam += oturum.getOkunanSayfa();
        }
        return toplam;
    }

    public void oturumEkle(OkumaOturumu oturum) {
        if (oturum == null) {
            throw new IllegalArgumentException;
        }
        oturumlar.add(oturum);
        if (toplamOkunanSayfa() >= sayfaSayisi) {
            durum = Durum.BITTI;
        } else {
            durum = Durum.OKUNUYOR;
        }
    }

    public void puanVer(int yeniPuan) {
        if (durum != Durum.BITTI) {
            throw new IllegalStateException;
        }
        if (yeniPuan < 1 || yeniPuan > 5) {
            throw new IllegalArgumentException;
        }
        this.puan = yeniPuan;
    }

    public void durumVePuanYukle(Durum durum, Integer puan) {
        if (durum != null) {
            this.durum = durum;
        }
        this.puan = puan;
    }
}
