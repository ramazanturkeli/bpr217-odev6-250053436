package okumagunlugu.model;

import java.time.LocalDate;

public class OkumaOturumu {
    private final String kitapKodu;
    private final LocalDate tarih;
    private final int okunanSayfa;
    private final String not;

    public OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa, String not) {
        if (kitapKodu == null || kitapKodu.isBlank()) {
            throw new IllegalArgumentException("Kitap kodu boş olamaz.");
        }
        if (tarih == null) {
            throw new IllegalArgumentException("Tarih boş olamaz.");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı 0'dan büyük olmalıdır.");
        }

        this.kitapKodu = kitapKodu.trim();
        this.tarih = tarih;
        this.okunanSayfa = okunanSayfa;
        this.not = (not != null) ? not.trim() : "";
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public int getOkunanSayfa() {
        return okunanSayfa;
    }

    public String getNot() {
        return not;
    }

    @Override
    public String toString() {
        return tarih + " | " + kitapKodu + " | " + okunanSayfa + " sayfa";
    }
}