package okumagunlugu.servis;

import okumagunlugu.depo.CsvDepo;
import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaDurumu;
import okumagunlugu.model.OkumaOturumu;
import okumagunlugu.model.Tur;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class OkumaServisi {
    private final CsvDepo depo;
    private final List<Kitap> kitaplar;
    private final List<OkumaOturumu> oturumlar;

    public OkumaServisi(CsvDepo depo) {
        this.depo = depo;
        this.kitaplar = new ArrayList<>(depo.kitaplariYukle());
        this.oturumlar = new ArrayList<>(depo.oturumlariYukle());
    }

    public int getAtlananSatirSayisi() {
        return depo.getAtlananSatirSayisi();
    }

    public List<Kitap> getKitaplar() {
        return List.copyOf(kitaplar);
    }

    public List<OkumaOturumu> getOturumlar() {
        return List.copyOf(oturumlar);
    }

    public Optional<Kitap> kitapBul(String kitapKodu) {
        if (kitapKodu == null) {
            return Optional.empty();
        }
        String aranan = kitapKodu.trim();
        return kitaplar.stream()
                .filter(k -> k.getKitapKodu().equalsIgnoreCase(aranan))
                .findFirst();
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        if (kosul == null) {
            return getKitaplar();
        }
        return kitaplar.stream()
                .filter(kosul)
                .collect(Collectors.toList());
    }

    public void kitapEkle(Kitap yeniKitap) throws IOException {
        if (yeniKitap == null) {
            throw new IllegalArgumentException("Kitap boş olamaz.");
        }
        if (yeniKitap.getKitapKodu() == null || yeniKitap.getKitapKodu().isBlank()) {
            throw new IllegalArgumentException("Kitap kodu boş olamaz.");
        }
        if (yeniKitap.getBaslik() == null || yeniKitap.getBaslik().isBlank()) {
            throw new IllegalArgumentException("Kitap başlığı boş olamaz.");
        }
        if (kitapBul(yeniKitap.getKitapKodu()).isPresent()) {
            throw new IllegalArgumentException("Bu kitap kodu zaten mevcut: " + yeniKitap.getKitapKodu());
        }
        kitaplar.add(yeniKitap);
        kaydet();
    }

    public void kitapSil(String kitapKodu) throws IOException {
        boolean silindi = kitaplar.removeIf(k -> k.getKitapKodu().equalsIgnoreCase(kitapKodu));
        if (!silindi) {
            throw new IllegalArgumentException("Silinecek kitap bulunamadı: " + kitapKodu);
        }
        kaydet();
    }

    public void puanVer(String kitapKodu, int puan) throws IOException {
        Kitap kitap = kitapBul(kitapKodu)
                .orElseThrow(() -> new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu));

        if (kitap.getDurum() != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca bitmiş kitaplara puan verilebilir.");
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Puan 1 ile 5 arasında olmalıdır.");
        }

        kitap.setPuan(puan);
        kaydet();
    }

    public void durumVePuanGuncelle(String kitapKodu, OkumaDurumu yeniDurum, int puan) throws IOException {
        Kitap kitap = kitapBul(kitapKodu)
                .orElseThrow(() -> new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu));
        if (puan > 0 && yeniDurum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca bitmiş kitaplara puan verilebilir.");
        }
        kitap.setDurum(yeniDurum);
        kitap.setPuan(puan);
        kaydet();
    }

    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa, String not) throws IOException {
        Kitap kitap = kitapBul(kitapKodu)
                .orElseThrow(() -> new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu));
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı pozitif olmalıdır.");
        }

        LocalDate gecerliTarih = (tarih != null) ? tarih : LocalDate.now();
        OkumaOturumu oturum = new OkumaOturumu(kitap.getKitapKodu(), gecerliTarih, okunanSayfa, not);
        oturumlar.add(oturum);

        if (kitap.getDurum() == OkumaDurumu.OKUNACAK) {
            kitap.setDurum(OkumaDurumu.OKUNUYOR);
        }
        kaydet();
    }

    public void kaydet() throws IOException {
        depo.kitaplariKaydet(kitaplar);
        depo.oturumlariKaydet(oturumlar);
    }

    public int toplamOkunanSayfa() {
        return oturumlar.stream()
                .mapToInt(OkumaOturumu::getOkunanSayfa)
                .sum();
    }

    public long durumSayisi(OkumaDurumu durum) {
        return kitaplar.stream()
                .filter(k -> k.getDurum() == durum)
                .count();
    }

    public Map<Tur, Long> turDagilimi() {
        Map<Tur, Long> dagilim = new EnumMap<>(Tur.class);
        for (Tur tur : Tur.values()) {
            dagilim.put(tur, 0L);
        }
        for (Kitap kitap : kitaplar) {
            dagilim.computeIfPresent(kitap.getTur(), (k, v) -> v + 1);
        }
        return dagilim;
    }

    public double ortalamaPuan() {
        return kitaplar.stream()
                .filter(k -> k.getPuan() > 0)
                .mapToInt(Kitap::getPuan)
                .average()
                .orElse(0.0);
    }
}