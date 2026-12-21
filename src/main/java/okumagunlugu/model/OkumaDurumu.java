package okumagunlugu.model;

public enum OkumaDurumu {
    OKUNACAK("Okunacak"),
    OKUNUYOR("Okunuyor"),
    BITTI("Bitti");

    private final String etiket;

    OkumaDurumu(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }

    @Override
    public String toString() {
        return etiket;
    }
}