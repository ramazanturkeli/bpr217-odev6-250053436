package okumagunlugu.model;

public class Kitap {
    private final String kitapKodu;
    private String baslik;
    private String yazar;
    private Tur tur;
    private int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi, OkumaDurumu durum, int puan) {
        if (kitapKodu == null || kitapKodu.isBlank()) {
            throw new IllegalArgumentException("Kitap kodu boş olamaz.");
        }
        if (baslik == null || baslik.isBlank()) {
            throw new IllegalArgumentException("Kitap başlığı boş olamaz.");
        }
        if (yazar == null || yazar.isBlank()) {
            throw new IllegalArgumentException("Yazar adı boş olamaz.");
        }
        if (sayfaSayisi <= 0) {
            throw new IllegalArgumentException("Sayfa sayısı 0'dan büyük olmalıdır.");
        }
        if (puan < 0 || puan > 5) {
            throw new IllegalArgumentException("Puan 0 ile 5 arasında olmalıdır.");
        }

        this.kitapKodu = kitapKodu.trim();
        this.baslik = baslik.trim();
        this.yazar = yazar.trim();
        this.tur = (tur != null) ? tur : Tur.DIGER;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = (durum != null) ? durum : OkumaDurumu.OKUNACAK;
        this.puan = puan;
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        if (baslik == null || baslik.isBlank()) {
            throw new IllegalArgumentException("Kitap başlığı boş olamaz.");
        }
        this.baslik = baslik.trim();
    }

    public String getYazar() {
        return yazar;
    }

    public void setYazar(String yazar) {
        if (yazar == null || yazar.isBlank()) {
            throw new IllegalArgumentException("Yazar adı boş olamaz.");
        }
        this.yazar = yazar.trim();
    }

    public Tur getTur() {
        return tur;
    }

    public void setTur(Tur tur) {
        this.tur = (tur != null) ? tur : Tur.DIGER;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public void setSayfaSayisi(int sayfaSayisi) {
        if (sayfaSayisi <= 0) {
            throw new IllegalArgumentException("Sayfa sayısı 0'dan büyük olmalıdır.");
        }
        this.sayfaSayisi = sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public void setDurum(OkumaDurumu durum) {
        this.durum = (durum != null) ? durum : OkumaDurumu.OKUNACAK;
    }

    public int getPuan() {
        return puan;
    }

    public void setPuan(int puan) {
        if (puan < 0 || puan > 5) {
            throw new IllegalArgumentException("Puan 0 ile 5 arasında olmalıdır.");
        }
        this.puan = puan;
    }

    @Override
    public String toString() {
        return kitapKodu + " - " + baslik + " (" + yazar + ")";
    }
}