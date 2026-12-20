package okumagunlugu.model;

public enum Durum {
    OKUNMADI,
    OKUNUYOR,
    BITTI;

    private final String gorunenAd;

    Durum(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
