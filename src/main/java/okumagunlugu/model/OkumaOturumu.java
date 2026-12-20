package okumagunlugu.model;

import java.time.LocalDate;

public class OkumaOturumu {
    private final LocalDate tarih;
    private final int okunanSayfa;

    public OkumaOturumu(LocalDate tarih, int okunanSayfa) {
        if (tarih == null) {
            throw new IllegalArgumentException;
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException;
        }
        this.tarih = tarih;
        this.okunanSayfa = okunanSayfa;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public int getOkunanSayfa() {
        return okunanSayfa;
    }
}
