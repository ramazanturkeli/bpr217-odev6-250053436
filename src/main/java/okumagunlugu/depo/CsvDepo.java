package okumagunlugu.depo;

import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaDurumu;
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
import java.util.List;

public class CsvDepo {
    private final Path kitapDosyasi;
    private final Path oturumDosyasi;

    public CsvDepo(Path kitapDosyasi, Path oturumDosyasi) {
        this.kitapDosyasi = kitapDosyasi;
        this.oturumDosyasi = oturumDosyasi;
    }

    public List<Kitap> kitaplariYukle() {
        List<Kitap> kitaplar = new ArrayList<>();
        if (kitapDosyasi == null || !Files.exists(kitapDosyasi)) {
            return kitaplar;
        }

        int yuklenen = 0;
        int atlanan = 0;

        try (BufferedReader br = Files.newBufferedReader(kitapDosyasi, StandardCharsets.UTF_8)) {
            String satir;
            int satirNo = 0;
            while ((satir = br.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                if (satirNo == 1 && satir.toLowerCase().contains("kitapkodu")) {
                    continue;
                }

                String[] parcalar = satir.split(";", -1);
                if (parcalar.length < 7) {
                    atlanan++;
                    System.out.println("Uyarı: kitaplar.csv " + satirNo + ". satır atlandı: eksik sütun.");
                    continue;
                }

                try {
                    String kod = parcalar[0].trim();
                    String baslik = parcalar[1].trim();
                    String yazar = parcalar[2].trim();
                    Tur tur = Tur.valueOf(parcalar[3].trim().toUpperCase());
                    int sayfaSayisi = Integer.parseInt(parcalar[4].trim());
                    OkumaDurumu durum = OkumaDurumu.valueOf(parcalar[5].trim().toUpperCase());
                    int puan = Integer.parseInt(parcalar[6].trim());

                    Kitap kitap = new Kitap(kod, baslik, yazar, tur, sayfaSayisi, durum, puan);
                    kitaplar.add(kitap);
                    yuklenen++;
                } catch (IllegalArgumentException e) {
                    atlanan++;
                    System.out.println("Uyarı: kitaplar.csv " + satirNo + ". satır atlandı: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Uyarı: kitaplar.csv okunamadı: " + e.getMessage());
        }

        System.out.println("Kitap yükleme tamamlandı. Yüklendi: " + yuklenen + ", Atlandı: " + atlanan);
        return kitaplar;
    }

    public void kitaplariKaydet(List<Kitap> kitaplar) {
        if (kitapDosyasi == null) {
            return;
        }
        try {
            if (kitapDosyasi.getParent() != null) {
                Files.createDirectories(kitapDosyasi.getParent());
            }
            try (BufferedWriter bw = Files.newBufferedWriter(kitapDosyasi, StandardCharsets.UTF_8)) {
                bw.write("kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan");
                bw.newLine();
                for (Kitap k : kitaplar) {
                    bw.write(String.join(";",
                            k.getKitapKodu(),
                            k.getBaslik(),
                            k.getYazar(),
                            k.getTur().name(),
                            String.valueOf(k.getSayfaSayisi()),
                            k.getDurum().name(),
                            String.valueOf(k.getPuan())));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Uyarı: kitaplar.csv yazılamadı: " + e.getMessage());
        }
    }

    public List<OkumaOturumu> oturumlariYukle() {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        if (oturumDosyasi == null || !Files.exists(oturumDosyasi)) {
            return oturumlar;
        }

        try (BufferedReader br = Files.newBufferedReader(oturumDosyasi, StandardCharsets.UTF_8)) {
            String satir;
            int satirNo = 0;
            while ((satir = br.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                if (satirNo == 1 && satir.toLowerCase().contains("kitapkodu")) {
                    continue;
                }

                String[] parcalar = satir.split(";", -1);
                if (parcalar.length < 3) {
                    System.out.println("Uyarı: oturumlar.csv " + satirNo + ". satır atlandı: eksik sütun.");
                    continue;
                }

                try {
                    String kod = parcalar[0].trim();
                    LocalDate tarih = LocalDate.parse(parcalar[1].trim());
                    int sayfa = Integer.parseInt(parcalar[2].trim());
                    String not = (parcalar.length >= 4) ? parcalar[3].trim() : "";
                    oturumlar.add(new OkumaOturumu(kod, tarih, sayfa, not));
                } catch (IllegalArgumentException e) {
                    System.out.println("Uyarı: oturumlar.csv " + satirNo + ". satır atlandı: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Uyarı: oturumlar.csv okunamadı: " + e.getMessage());
        }
        return oturumlar;
    }

    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) {
        if (oturumDosyasi == null) {
            return;
        }
        try {
            if (oturumDosyasi.getParent() != null) {
                Files.createDirectories(oturumDosyasi.getParent());
            }
            try (BufferedWriter bw = Files.newBufferedWriter(oturumDosyasi, StandardCharsets.UTF_8)) {
                bw.write("kitapKodu;tarih;okunanSayfa;not");
                bw.newLine();
                for (OkumaOturumu o : oturumlar) {
                    bw.write(String.join(";",
                            o.getKitapKodu(),
                            o.getTarih().toString(),
                            String.valueOf(o.getOkunanSayfa()),
                            o.getNot()));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Uyarı: oturumlar.csv yazılamadı: " + e.getMessage());
        }
    }
}