package okumagunlugu.arayuz;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import okumagunlugu.depo.CsvDepo;
import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaDurumu;
import okumagunlugu.model.Tur;
import okumagunlugu.servis.OkumaServisi;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class OkumaGunluguUygulamasi extends Application {
    private static final String OGRENCI_BILGISI = "Ramazan Faruk Türkeli (250053436)";

    private OkumaServisi servis;
    private final ObservableList<Kitap> gorunenKitaplar = FXCollections.observableArrayList();

    private TableView<Kitap> kitapTablosu;
    private ComboBox<String> filtreSecimi;
    private TextField yazarAramaAlani;
    private ComboBox<Integer> puanSecimi;
    private Label durumCubuguEtiketi;

    @Override
    public void start(Stage stage) {
        CsvDepo depo = new CsvDepo(
                Path.of("veri", "kitaplar.csv"),
                Path.of("veri", "oturumlar.csv")
        );
        servis = new OkumaServisi(depo);

        BorderPane anaDuzen = new BorderPane();
        anaDuzen.setPadding(new Insets(12));
        anaDuzen.setTop(ustBolumuOlustur());
        anaDuzen.setCenter(ortaTabloyuOlustur());
        anaDuzen.setRight(sagEklemeFormunuOlustur());
        anaDuzen.setBottom(altIslemVeDurumBolumunuOlustur());

        tabloyuYenile(servis.getKitaplar());
        durumCubugunuGuncelle();

        Scene sahne = new Scene(anaDuzen, 1140, 640);
        stage.setTitle("BPR 217 - Okuma Günlüğü | " + OGRENCI_BILGISI);
        stage.setScene(sahne);
        stage.show();

        int atlanan = servis.getAtlananSatirSayisi();
        if (atlanan > 0) {
            bilgiGoster("Açılışta " + atlanan + " bozuk CSV satırı atlandı.");
        }
    }

    private VBox ustBolumuOlustur() {
        Label baslikEtiketi = new Label("Kişisel Okuma Günlüğü");
        baslikEtiketi.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label hazirlayanEtiketi = new Label("Hazırlayan: " + OGRENCI_BILGISI);

        filtreSecimi = new ComboBox<>(FXCollections.observableArrayList(
                "Tümü",
                "Bitenler",
                "Okunanlar",
                "300 sayfadan uzunlar"
        ));
        filtreSecimi.getSelectionModel().selectFirst();

        yazarAramaAlani = new TextField();
        yazarAramaAlani.setPromptText("Yazar ara...");

        Button filtreleDugmesi = new Button("Filtrele");
        filtreleDugmesi.setOnAction(e -> filtreUygula());

        Button sifirlaDugmesi = new Button("Sıfırla");
        sifirlaDugmesi.setOnAction(e -> {
            filtreSecimi.getSelectionModel().selectFirst();
            yazarAramaAlani.clear();
            tabloyuYenile(servis.getKitaplar());
        });

        HBox filtreSatiri = new HBox(8,
                new Label("Filtre:"),
                filtreSecimi,
                yazarAramaAlani,
                filtreleDugmesi,
                sifirlaDugmesi
        );
        filtreSatiri.setPadding(new Insets(6, 0, 0, 0));

        VBox ustKutu = new VBox(4, baslikEtiketi, hazirlayanEtiketi, filtreSatiri);
        ustKutu.setPadding(new Insets(0, 0, 10, 0));
        return ustKutu;
    }

    private TableView<Kitap> ortaTabloyuOlustur() {
        kitapTablosu = new TableView<>(gorunenKitaplar);

        TableColumn<Kitap, String> kodSutunu = new TableColumn<>("Kod");
        kodSutunu.setCellValueFactory(hucre -> new ReadOnlyObjectWrapper<>(hucre.getValue().getKitapKodu()));

        TableColumn<Kitap, String> baslikSutunu = new TableColumn<>("Başlık");
        baslikSutunu.setCellValueFactory(hucre -> new ReadOnlyObjectWrapper<>(hucre.getValue().getBaslik()));

        TableColumn<Kitap, String> yazarSutunu = new TableColumn<>("Yazar");
        yazarSutunu.setCellValueFactory(hucre -> new ReadOnlyObjectWrapper<>(hucre.getValue().getYazar()));

        TableColumn<Kitap, String> turSutunu = new TableColumn<>("Tür");
        turSutunu.setCellValueFactory(hucre -> new ReadOnlyObjectWrapper<>(hucre.getValue().getTur().toString()));

        TableColumn<Kitap, Integer> sayfaSutunu = new TableColumn<>("Sayfa");
        sayfaSutunu.setCellValueFactory(hucre -> new ReadOnlyObjectWrapper<>(hucre.getValue().getSayfaSayisi()));

        TableColumn<Kitap, String> durumSutunu = new TableColumn<>("Durum");
        durumSutunu.setCellValueFactory(hucre -> new ReadOnlyObjectWrapper<>(hucre.getValue().getDurum().getEtiket()));

        TableColumn<Kitap, Integer> puanSutunu = new TableColumn<>("Puan");
        puanSutunu.setCellValueFactory(hucre -> new ReadOnlyObjectWrapper<>(hucre.getValue().getPuan()));

        kitapTablosu.getColumns().addAll(
                kodSutunu, baslikSutunu, yazarSutunu, turSutunu, sayfaSutunu, durumSutunu, puanSutunu
        );
        return kitapTablosu;
    }

    private VBox sagEklemeFormunuOlustur() {
        Label formBasligi = new Label("Yeni Kitap Ekle");
        formBasligi.setStyle("-fx-font-weight: bold;");

        TextField kodAlani = new TextField();
        kodAlani.setPromptText("Örn: KT-007");

        TextField baslikAlani = new TextField();
        baslikAlani.setPromptText("Kitap başlığı");

        TextField yazarAlani = new TextField();
        yazarAlani.setPromptText("Yazar adı");

        ComboBox<Tur> turSecimi = new ComboBox<>(FXCollections.observableArrayList(Tur.values()));
        turSecimi.getSelectionModel().select(Tur.ROMAN);

        TextField sayfaAlani = new TextField();
        sayfaAlani.setPromptText("Sayfa sayısı");

        Button kitapEkleDugmesi = new Button("Kitap Ekle");
        kitapEkleDugmesi.setOnAction(e -> {
            try {
                int sayfaSayisi = Integer.parseInt(sayfaAlani.getText().trim());
                Kitap yeniKitap = new Kitap(
                        kodAlani.getText().trim(),
                        baslikAlani.getText().trim(),
                        yazarAlani.getText().trim(),
                        turSecimi.getValue(),
                        sayfaSayisi,
                        OkumaDurumu.OKUNACAK,
                        0
                );
                servis.kitapEkle(yeniKitap);
                filtreUygula();
                durumCubugunuGuncelle();
                kodAlani.clear();
                baslikAlani.clear();
                yazarAlani.clear();
                sayfaAlani.clear();
                bilgiGoster("Kitap eklendi ve kaydedildi.");
            } catch (NumberFormatException ex) {
                hataGoster("Sayfa sayısı geçerli bir tam sayı olmalıdır.");
            } catch (Exception ex) {
                hataGoster(ex.getMessage());
            }
        });

        GridPane formIzgarasi = new GridPane();
        formIzgarasi.setHgap(6);
        formIzgarasi.setVgap(8);
        formIzgarasi.add(new Label("Kod:"), 0, 0);
        formIzgarasi.add(kodAlani, 1, 0);
        formIzgarasi.add(new Label("Başlık:"), 0, 1);
        formIzgarasi.add(baslikAlani, 1, 1);
        formIzgarasi.add(new Label("Yazar:"), 0, 2);
        formIzgarasi.add(yazarAlani, 1, 2);
        formIzgarasi.add(new Label("Tür:"), 0, 3);
        formIzgarasi.add(turSecimi, 1, 3);
        formIzgarasi.add(new Label("Sayfa:"), 0, 4);
        formIzgarasi.add(sayfaAlani, 1, 4);
        formIzgarasi.add(kitapEkleDugmesi, 1, 5);

        VBox sagKutu = new VBox(8, formBasligi, formIzgarasi);
        sagKutu.setPadding(new Insets(0, 0, 0, 12));
        sagKutu.setPrefWidth(270);
        return sagKutu;
    }

    private VBox altIslemVeDurumBolumunuOlustur() {
        DatePicker tarihSecici = new DatePicker(LocalDate.now());
        TextField okunanSayfaAlani = new TextField();
        okunanSayfaAlani.setPromptText("Okunan sayfa");
        okunanSayfaAlani.setPrefWidth(110);

        Button oturumEkleDugmesi = new Button("Oturum Ekle");
        oturumEkleDugmesi.setOnAction(e -> {
            Kitap secili = seciliKitabiAl();
            if (secili == null) {
                return;
            }
            try {
                int okunanSayfa = Integer.parseInt(okunanSayfaAlani.getText().trim());
                servis.oturumEkle(secili.getKitapKodu(), tarihSecici.getValue(), okunanSayfa, "");
                filtreUygula();
                durumCubugunuGuncelle();
                okunanSayfaAlani.clear();
                bilgiGoster("Okuma oturumu eklendi.");
            } catch (NumberFormatException ex) {
                hataGoster("Okunan sayfa geçerli bir tam sayı olmalıdır.");
            } catch (Exception ex) {
                hataGoster(ex.getMessage());
            }
        });

        puanSecimi = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        puanSecimi.getSelectionModel().selectFirst();

        Button puanVerDugmesi = new Button("Puan Ver");
        puanVerDugmesi.setOnAction(e -> {
            Kitap secili = seciliKitabiAl();
            if (secili == null) {
                return;
            }
            try {
                servis.puanVer(secili.getKitapKodu(), puanSecimi.getValue());
                filtreUygula();
                durumCubugunuGuncelle();
                bilgiGoster("Puan güncellendi.");
            } catch (Exception ex) {
                hataGoster(ex.getMessage());
            }
        });

        Button silDugmesi = new Button("Sil");
        silDugmesi.setOnAction(e -> {
            Kitap secili = seciliKitabiAl();
            if (secili == null) {
                return;
            }
            Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
            onay.setTitle("Silme Onayı");
            onay.setHeaderText(null);
            onay.setContentText(secili.getBaslik() + " kitabını silmek istediğinize emin misiniz?");
            Optional<ButtonType> sonuc = onay.showAndWait();
            if (sonuc.isPresent() && sonuc.get() == ButtonType.OK) {
                try {
                    servis.kitapSil(secili.getKitapKodu());
                    filtreUygula();
                    durumCubugunuGuncelle();
                } catch (Exception ex) {
                    hataGoster(ex.getMessage());
                }
            }
        });

        Button kaydetDugmesi = new Button("Kaydet");
        kaydetDugmesi.setOnAction(e -> {
            try {
                servis.kaydet();
                bilgiGoster("Veriler CSV dosyalarına kaydedildi.");
            } catch (IOException ex) {
                hataGoster("Dosya kaydedilemedi: " + ex.getMessage());
            }
        });

        HBox islemSatiri = new HBox(8,
                tarihSecici,
                okunanSayfaAlani,
                oturumEkleDugmesi,
                new Label("Puan:"),
                puanSecimi,
                puanVerDugmesi,
                silDugmesi,
                kaydetDugmesi
        );

        durumCubuguEtiketi = new Label();
        VBox altKutu = new VBox(8, islemSatiri, durumCubuguEtiketi);
        altKutu.setPadding(new Insets(10, 0, 0, 0));
        return altKutu;
    }

    private void filtreUygula() {
        String secim = filtreSecimi.getValue();
        String yazarArama = yazarAramaAlani.getText() == null
                ? ""
                : yazarAramaAlani.getText().trim().toLowerCase();

        Predicate<Kitap> kosul = kitap -> {
            boolean filtreUygun = switch (secim) {
                case "Bitenler" -> kitap.getDurum() == OkumaDurumu.BITTI;
                case "Okunanlar" -> kitap.getDurum() == OkumaDurumu.OKUNUYOR;
                case "300 sayfadan uzunlar" -> kitap.getSayfaSayisi() > 300;
                default -> true;
            };
            boolean yazarUygun = yazarArama.isEmpty()
                    || kitap.getYazar().toLowerCase().contains(yazarArama);
            return filtreUygun && yazarUygun;
        };

        List<Kitap> filtrelenmis = servis.filtrele(kosul);
        tabloyuYenile(filtrelenmis);
    }

    private Kitap seciliKitabiAl() {
        Kitap secili = kitapTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            hataGoster("Lütfen tablodan bir kitap seçin.");
            return null;
        }
        return secili;
    }

    private void tabloyuYenile(List<Kitap> kitaplar) {
        gorunenKitaplar.setAll(kitaplar);
    }

    private void durumCubugunuGuncelle() {
        long toplamKitap = servis.getKitaplar().size();
        long bitenKitap = servis.durumSayisi(OkumaDurumu.BITTI);
        int toplamSayfa = servis.toplamOkunanSayfa();
        durumCubuguEtiketi.setText(
                "Toplam Kitap: " + toplamKitap
                        + " | Biten: " + bitenKitap
                        + " | Toplam Okunan Sayfa: " + toplamSayfa
        );
    }

    private void bilgiGoster(String mesaj) {
        Alert uyari = new Alert(Alert.AlertType.INFORMATION);
        uyari.setTitle("Bilgi");
        uyari.setHeaderText(null);
        uyari.setContentText(mesaj);
        uyari.showAndWait();
    }

    private void hataGoster(String mesaj) {
        Alert uyari = new Alert(Alert.AlertType.ERROR);
        uyari.setTitle("Hata");
        uyari.setHeaderText(null);
        uyari.setContentText(mesaj);
        uyari.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}