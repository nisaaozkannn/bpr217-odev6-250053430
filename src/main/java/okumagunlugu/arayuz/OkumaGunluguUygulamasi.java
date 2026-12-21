package okumagunlugu.arayuz;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import okumagunlugu.depo.CsvKitapDeposu;
import okumagunlugu.model.Durum;
import okumagunlugu.model.Kitap;
import okumagunlugu.model.OkumaOturumu;
import okumagunlugu.model.Tur;
import okumagunlugu.servis.Kitaplik;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class OkumaGunluguUygulamasi extends Application {
    private static final String TUMU = "Tümü";

    private Kitaplik kitaplik;
    private final ObservableList<Kitap> tabloVerisi = FXCollections.observableArrayList();
    private TableView<Kitap> tablo;
    private Label istatistikLabel;
    private TextArea detayAlani;

    private ComboBox<String> filtreTurKutusu;
    private ComboBox<String> filtreDurumKutusu;
    private TextField aramaKutusu;

    @Override
    public void start(Stage stage) {
        CsvKitapDeposu depo = new CsvKitapDeposu;
        kitaplik = new Kitaplik(depo);

        BorderPane kok = new BorderPane();
        kok.setPadding(new Insets(12));

        kok.setTop(ustPanelOlustur());
        kok.setCenter(tabloOlustur());
        kok.setRight(sagPanelOlustur());
        kok.setBottom(altPanelOlustur());

        tabloYenile();

        Scene sahne = new Scene(kok, 1100, 650);
        stage.setTitle("Okuma Günlüğü");
        stage.setScene(sahne);
        stage.show();
    }

    private VBox ustPanelOlustur() {
        filtreTurKutusu = new ComboBox<>();
        filtreTurKutusu.getItems().add(TUMU);
        for (Tur tur : Tur.values()) {
            filtreTurKutusu.getItems().add(tur.name());
        }
        filtreTurKutusu.setValue(TUMU);

        filtreDurumKutusu = new ComboBox<>();
        filtreDurumKutusu.getItems().add(TUMU);
        for (Durum durum : Durum.values()) {
            filtreDurumKutusu.getItems().add(durum.name());
        }
        filtreDurumKutusu.setValue(TUMU);

        aramaKutusu = new TextField();
        aramaKutusu.setPromptText;

        Button filtreleBtn = new Button("Filtrele");
        filtreleBtn.setOnAction(e -> tabloYenile());

        Button temizleBtn = new Button;
        temizleBtn.setOnAction(e -> {
            filtreTurKutusu.setValue(TUMU);
            filtreDurumKutusu.setValue(TUMU);
            aramaKutusu.clear();
            tabloYenile();
        });

        HBox satir = new HBox(8,
                new Label("Tür:"), filtreTurKutusu,
                new Label("Durum:"), filtreDurumKutusu,
                new Label("Ara:"), aramaKutusu,
                filtreleBtn, temizleBtn
        );
        satir.setPadding(new Insets(0, 0, 10, 0));

        return new VBox(satir);
    }

    @SuppressWarnings("deprecation")
    private TableView<Kitap> tabloOlustur() {
        tablo = new TableView<>(tabloVerisi);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Kitap, String> kodSutunu = new TableColumn<>;
        kodSutunu.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getKod()));

        TableColumn<Kitap, String> baslikSutunu = new TableColumn<>;
        baslikSutunu.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getBaslik()));

        TableColumn<Kitap, String> yazarSutunu = new TableColumn<>;
        yazarSutunu.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getYazar()));

        TableColumn<Kitap, String> turSutunu = new TableColumn<>;
        turSutunu.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getTur() == null ? "" : c.getValue().getTur().toString()
        ));

        TableColumn<Kitap, Integer> sayfaSutunu = new TableColumn<>;
        sayfaSutunu.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getSayfaSayisi()));

        TableColumn<Kitap, Integer> okunanSutunu = new TableColumn<>;
        okunanSutunu.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().toplamOkunanSayfa()));

        TableColumn<Kitap, String> durumSutunu = new TableColumn<>;
        durumSutunu.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getDurum() == null ? "" : c.getValue().getDurum().toString()
        ));

        TableColumn<Kitap, String> puanSutunu = new TableColumn<>;
        puanSutunu.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getPuan() == null ? "-" : String.valueOf(c.getValue().getPuan())
        ));

        tablo.getColumns().addAll(
                kodSutunu, baslikSutunu, yazarSutunu, turSutunu,
                sayfaSutunu, okunanSutunu, durumSutunu, puanSutunu
        );

        tablo.getSelectionModel().selectedItemProperty().addListener((obs, eski, yeni) -> detayGoster(yeni));
        return tablo;
    }

    private VBox sagPanelOlustur() {
        TextField kodAlan = new TextField();
        kodAlan.setPromptText;

        TextField baslikAlan = new TextField();
        baslikAlan.setPromptText;

        TextField yazarAlan = new TextField();
        yazarAlan.setPromptText;

        ComboBox<Tur> turKutusu = new ComboBox<>();
        turKutusu.getItems().addAll(Tur.values());
        turKutusu.setValue(Tur.ROMAN);

        TextField sayfaAlan = new TextField();
        sayfaAlan.setPromptText;

        Button ekleBtn = new Button;
        ekleBtn.setOnAction(e -> {
            try {
                int sayfa = Integer.parseInt(sayfaAlan.getText().trim());
                Kitap yeni = new Kitap(
                        kodAlan.getText(),
                        baslikAlan.getText(),
                        yazarAlan.getText(),
                        turKutusu.getValue(),
                        sayfa
                );
                kitaplik.kitapEkle(yeni);
                kodAlan.clear();
                baslikAlan.clear();
                yazarAlan.clear();
                sayfaAlan.clear();
                tabloYenile();
            } catch (NumberFormatException ex) {
                uyariGoster;
            } catch (IllegalArgumentException | IOException ex) {
                uyariGoster(ex.getMessage());
            }
        });

        GridPane ekleForm = new GridPane();
        ekleForm.setHgap(6);
        ekleForm.setVgap(6);
        ekleForm.add(new Label("Kod:"), 0, 0);
        ekleForm.add(kodAlan, 1, 0);
        ekleForm.add(new Label("Başlık:"), 0, 1);
        ekleForm.add(baslikAlan, 1, 1);
        ekleForm.add(new Label("Yazar:"), 0, 2);
        ekleForm.add(yazarAlan, 1, 2);
        ekleForm.add(new Label("Tür:"), 0, 3);
        ekleForm.add(turKutusu, 1, 3);
        ekleForm.add(new Label("Sayfa:"), 0, 4);
        ekleForm.add(sayfaAlan, 1, 4);
        ekleForm.add(ekleBtn, 1, 5);

        DatePicker tarihSecici = new DatePicker(LocalDate.now());
        TextField okunanAlan = new TextField();
        okunanAlan.setPromptText("Okunan sayfa");
        Button oturumBtn = new Button("Oturum Ekle");
        oturumBtn.setOnAction(e -> {
            Kitap secili = tablo.getSelectionModel().getSelectedItem();
            if (secili == null) {
                uyariGoster;
                return;
            }
            LocalDate tarih = tarihSecici.getValue();
            if (tarih == null) {
                uyariGoster;
                return;
            }
            try {
                int sayfa = Integer.parseInt(okunanAlan.getText().trim());
                kitaplik.oturumEkle(secili.getKod(), tarih, sayfa);
                okunanAlan.clear();
                tabloYenile();
                detayGoster(kitaplik.kodaGoreBul(secili.getKod()));
            } catch (NumberFormatException ex) {
                uyariGoster("Okunan sayfa geçerli bir tam sayı olmalıdır.");
            } catch (IllegalArgumentException | IOException ex) {
                uyariGoster(ex.getMessage());
            }
        });
