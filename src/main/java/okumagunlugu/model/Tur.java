package okumagunlugu.model;

public enum Tur {
    ROMAN("Roman"),
    BILIM("Bilim"),
    TARIH("Tarih"),
    FELSEFE("Felsefe"),
    KISISEL_GELISIM("Kişisel Gelişim"),
    DIGER("Diğer");

    private final String etiket;

    Tur(String etiket) {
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