package smarthotel2;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class SmartHotelGUI extends Application {

    private static final String FILE_LOG = "log_reservasi.txt";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Hotel hotel;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private boolean belumDisimpan = false;

    // Login
    private TextField fieldUser;
    private PasswordField fieldPass;
    private Label pesanError;

    // Dashboard
    private BorderPane rootDash;
    private VBox kamarView, tamuView, logView;
    private TableView<Kamar2> tabelKamar;
    private ObservableList<Kamar2> dataKamar = FXCollections.observableArrayList();
    private FilteredList<Kamar2> kamarTersaring;
    private TableView<Tamu> tabelTamu;
    private ObservableList<Tamu> listTamu = FXCollections.observableArrayList();
    private TextField fieldCari;
    private ComboBox<String> comboFilter;
    private TextArea areaLog;
    private Label labelStatus;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.hotel = new Hotel("Smart Hotel Unila");
        hotel.bukaHotel();
        hotel.muatDataDariFile();

        if (hotel.getJumlahKamar() == 0) {
            try {
                hotel.tambahKamar(new KamarStandar2("STD-101", 350000, 2, "AC, TV, WiFi"));
                hotel.tambahKamar(new KamarStandar2("STD-102", 375000, 2, "AC, TV, WiFi, Meja Kerja"));
                hotel.tambahKamar(new KamarDelux2("DLX-201", 650000, 3, "AC, TV 55\", Mini Bar, Bathtub", true));
                hotel.tambahKamar(new KamarDelux2("DLX-202", 700000, 3, "AC, Smart TV, Mini Bar, Jacuzzi", true));
                hotel.tambahKamar(new Suite("STE-301", 1500000, 4, "Living Room, Jacuzzi, Private Balcony", true, 85));
            } catch (Exception e) {
                System.out.println("Gagal membuat data awal: " + e.getMessage());
            }
        }
        if (hotel.getSemuaTamu().isEmpty()) {
            hotel.tambahTamu(new Tamu("T001", "Budi Santoso"));
            hotel.tambahTamu(new Tamu("T002", "Siti Aminah"));
            hotel.tambahTamu(new Tamu("T003", "Andi Wijaya"));
        }

        buatSceneLogin();
        buatSceneDashboard();

        primaryStage.setTitle("Smart Hotel - Login");
        primaryStage.setScene(sceneLogin);
        primaryStage.setMinWidth(450);
        primaryStage.setMinHeight(350);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();

        // Tanya dulu kalau ada perubahan yang belum disimpan
        primaryStage.setOnCloseRequest(e -> {
            if (belumDisimpan) {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION);
                a.setTitle("Keluar");
                a.setHeaderText("Ada perubahan yang belum disimpan.");
                a.setContentText("Simpan data sebelum keluar?");
                ButtonType simpan = new ButtonType("Simpan");
                ButtonType tidak = new ButtonType("Jangan Simpan");
                a.getButtonTypes().setAll(simpan, tidak, ButtonType.CANCEL);
                Optional<ButtonType> hasil = a.showAndWait();
                if (hasil.isPresent() && hasil.get() == simpan) {
                    hotel.simpanDataKeFile();
                } else if (!hasil.isPresent() || hasil.get() == ButtonType.CANCEL) {
                    e.consume();
                }
            }
        });

        primaryStage.show();
    }

    // ==================== SCENE 1: LOGIN ====================
    private void buatSceneLogin() {
        Label judul = new Label("SMART HOTEL UNILA");
        judul.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label subJudul = new Label("Silakan Login Petugas");
        subJudul.setStyle("-fx-font-size: 13px;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);

        fieldUser = new TextField();
        fieldUser.setPromptText("Masukkan username");
        fieldPass = new PasswordField();
        fieldPass.setPromptText("Masukkan password");

        form.add(new Label("Username:"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(new Label("Password:"), 0, 1);
        form.add(fieldPass, 1, 1);

        Button btnLogin = new Button("Masuk");
        btnLogin.setPrefWidth(120);
        btnLogin.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white;");

        pesanError = new Label();
        pesanError.setStyle("-fx-text-fill: red;");

        // ActionEvent
        btnLogin.setOnAction(e -> {
            if (fieldUser.getText().trim().equalsIgnoreCase("admin") && fieldPass.getText().equals("123")) {
                pesanError.setText("");
                fieldPass.clear();
                primaryStage.setTitle("Smart Hotel - Dashboard");
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(850);
                primaryStage.setMinHeight(550);
                primaryStage.setScene(sceneDashboard);
                primaryStage.setWidth(950);
                primaryStage.setHeight(640);
                primaryStage.centerOnScreen();
                rootDash.setCenter(kamarView);
                muatUlangData();
            } else {
                pesanError.setText("Username / Password salah!");
                fieldPass.clear();
            }
        });

        // KeyEvent: Enter di kolom password juga login
        fieldPass.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                btnLogin.fire();
            }
        });

        // MouseEvent: hover tombol
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle("-fx-background-color: #1B4F72; -fx-text-fill: white;"));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle("-fx-background-color: #2E86AB; -fx-text-fill: white;"));

        VBox rootLogin = new VBox(15, judul, subJudul, form, btnLogin, pesanError);
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setPadding(new Insets(30));
        rootLogin.setStyle("-fx-background-color: #F4F6F7;");

        sceneLogin = new Scene(rootLogin, 450, 350);
    }

    // ==================== SCENE 2: DASHBOARD ====================
    private void buatSceneDashboard() {
        labelStatus = new Label("Siap.");

        // ===== TOP =====
        Label judulDash = new Label("Dashboard Smart Hotel");
        judulDash.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label lblPetugas = new Label("Petugas: admin");
        lblPetugas.setStyle("-fx-text-fill: white;");
        Button btnLogout = new Button("Logout");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(15, judulDash, spacer, lblPetugas, btnLogout);
        topBar.setPadding(new Insets(12));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #2E86AB;");

        btnLogout.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Yakin ingin logout?", ButtonType.YES, ButtonType.NO);
            a.setTitle("Logout");
            a.setHeaderText(null);
            Optional<ButtonType> hasil = a.showAndWait();
            if (hasil.isPresent() && hasil.get() == ButtonType.YES) {
                primaryStage.setTitle("Smart Hotel - Login");
                primaryStage.setResizable(false);
                primaryStage.setMinWidth(0);
                primaryStage.setMinHeight(0);
                primaryStage.setScene(sceneLogin);
                primaryStage.sizeToScene();
                primaryStage.centerOnScreen();
            }
        });

        // ===== LEFT (sidebar) =====
        Button btnKamar = new Button("Daftar Kamar");
        Button btnTamu = new Button("Data Tamu");
        Button btnLog = new Button("Log Reservasi");
        Button btnTambahKamar = new Button("Tambah Kamar");
        Button btnTambahTamu = new Button("Tambah Tamu");
        Button btnReservasi = new Button("Reservasi");
        Button btnCheckout = new Button("Check-out");
        Button btnSimpan = new Button("Simpan Data");
        Button btnFormFxml = new Button("Form Registrasi (FXML)");

        Button[] semua = {btnKamar, btnTamu, btnLog, btnTambahKamar, btnTambahTamu, btnReservasi, btnCheckout, btnSimpan, btnFormFxml};
        for (Button b : semua) {
            b.setMaxWidth(Double.MAX_VALUE);
        }
        btnReservasi.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white;");
        btnCheckout.setStyle("-fx-background-color: #E67E22; -fx-text-fill: white;");
        btnFormFxml.setStyle("-fx-background-color: #8E44AD; -fx-text-fill: white;");

        Label lblMenu = new Label("MENU");
        lblMenu.setStyle("-fx-font-weight: bold;");
        Label lblAksi = new Label("AKSI");
        lblAksi.setStyle("-fx-font-weight: bold;");

        VBox sidebar = new VBox(8, lblMenu, btnKamar, btnTamu, btnLog, new Separator(),
                lblAksi, btnTambahKamar, btnTambahTamu, btnReservasi, btnFormFxml, btnCheckout, btnSimpan);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(190);
        sidebar.setStyle("-fx-background-color: #D5DBDB;");

        // ===== VIEW 1: KAMAR =====
        buatTabelKamar();

        fieldCari = new TextField();
        fieldCari.setPromptText("Cari kode / tipe (live search)");
        fieldCari.setPrefWidth(240);

        comboFilter = new ComboBox<>();
        comboFilter.getItems().addAll("Semua", "Tersedia", "Terisi");
        comboFilter.setValue("Semua");

        // KeyEvent: live search
        fieldCari.setOnKeyReleased(e -> terapkanFilter());
        comboFilter.setOnAction(e -> terapkanFilter());

        HBox barFilter = new HBox(10, new Label("Cari:"), fieldCari, new Label("Status:"), comboFilter);
        barFilter.setAlignment(Pos.CENTER_LEFT);

        kamarView = new VBox(8, barFilter, tabelKamar);
        kamarView.setPadding(new Insets(10));
        VBox.setVgrow(tabelKamar, Priority.ALWAYS);

        // ===== VIEW 2: TAMU =====
        buatTabelTamu();
        Label lblTamu = new Label("Data Tamu Terdaftar");
        lblTamu.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        tamuView = new VBox(8, lblTamu, tabelTamu);
        tamuView.setPadding(new Insets(10));
        VBox.setVgrow(tabelTamu, Priority.ALWAYS);

        // ===== VIEW 3: LOG =====
        areaLog = new TextArea();
        areaLog.setEditable(false);
        areaLog.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        Label lblLog = new Label("Log Reservasi");
        lblLog.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        logView = new VBox(8, lblLog, areaLog);
        logView.setPadding(new Insets(10));
        VBox.setVgrow(areaLog, Priority.ALWAYS);

        // ===== BOTTOM =====
        HBox statusBar = new HBox(labelStatus);
        statusBar.setPadding(new Insets(8));
        statusBar.setStyle("-fx-background-color: #EAECEE;");

        // ===== BORDERPANE =====
        rootDash = new BorderPane();
        rootDash.setTop(topBar);
        rootDash.setLeft(sidebar);
        rootDash.setCenter(kamarView);
        rootDash.setBottom(statusBar);

        // ===== Event sidebar =====
        btnKamar.setOnAction(e -> {
            rootDash.setCenter(kamarView);
            terapkanFilter();
        });
        btnTamu.setOnAction(e -> {
            rootDash.setCenter(tamuView);
            labelStatus.setText("Total tamu: " + listTamu.size());
        });
        btnLog.setOnAction(e -> {
            bacaLog();
            rootDash.setCenter(logView);
            labelStatus.setText("Menampilkan log reservasi.");
        });
        btnTambahKamar.setOnAction(e -> dialogTambahKamar());
        btnTambahTamu.setOnAction(e -> dialogTambahTamu());
        btnReservasi.setOnAction(e -> dialogReservasi());
        btnCheckout.setOnAction(e -> prosesCheckout());
        btnSimpan.setOnAction(e -> simpanData());
        btnFormFxml.setOnAction(e -> bukaFormFxml());

        sceneDashboard = new Scene(rootDash, 950, 640);
    }

    // ==================== TABEL ====================
    private void buatTabelKamar() {
        tabelKamar = new TableView<>();
        kamarTersaring = new FilteredList<>(dataKamar, k -> true);
        tabelKamar.setItems(kamarTersaring);
        tabelKamar.setPlaceholder(new Label("Tidak ada kamar yang cocok."));

        TableColumn<Kamar2, String> kolKode = new TableColumn<>("Kode");
        kolKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKodeKamar()));
        kolKode.setPrefWidth(110);

        TableColumn<Kamar2, String> kolTipe = new TableColumn<>("Tipe");
        kolTipe.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipe()));
        kolTipe.setPrefWidth(110);

        TableColumn<Kamar2, String> kolHarga = new TableColumn<>("Harga / Malam");
        kolHarga.setCellValueFactory(d -> new SimpleStringProperty(rupiah(d.getValue().getHargaPerMalam())));
        kolHarga.setPrefWidth(150);

        TableColumn<Kamar2, String> kolKap = new TableColumn<>("Kapasitas");
        kolKap.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKapasitas() + " orang"));
        kolKap.setPrefWidth(110);

        TableColumn<Kamar2, String> kolStatus = new TableColumn<>("Status");
        kolStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        kolStatus.setPrefWidth(110);
        kolStatus.setCellFactory(col -> new TableCell<Kamar2, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("Tersedia".equalsIgnoreCase(item)
                            ? "-fx-text-fill: #1E8449; -fx-font-weight: bold;"
                            : "-fx-text-fill: #C0392B; -fx-font-weight: bold;");
                }
            }
        });

        tabelKamar.getColumns().add(kolKode);
        tabelKamar.getColumns().add(kolTipe);
        tabelKamar.getColumns().add(kolHarga);
        tabelKamar.getColumns().add(kolKap);
        tabelKamar.getColumns().add(kolStatus);

        // MouseEvent: double-click baris untuk lihat detail
        tabelKamar.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Kamar2 k = tabelKamar.getSelectionModel().getSelectedItem();
                if (k != null) {
                    tampilDetail(k);
                }
            }
        });
    }

    private void buatTabelTamu() {
        tabelTamu = new TableView<>();
        tabelTamu.setItems(listTamu);
        tabelTamu.setPlaceholder(new Label("Belum ada tamu terdaftar."));

        TableColumn<Tamu, String> kolId = new TableColumn<>("ID Tamu");
        kolId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdTamu()));
        kolId.setPrefWidth(140);

        TableColumn<Tamu, String> kolNama = new TableColumn<>("Nama");
        kolNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNama()));
        kolNama.setPrefWidth(300);

        TableColumn<Tamu, String> kolEmail = new TableColumn<>("Email");
        kolEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        kolEmail.setPrefWidth(250);

        tabelTamu.getColumns().add(kolId);
        tabelTamu.getColumns().add(kolNama);
        tabelTamu.getColumns().add(kolEmail);
    }

    // ==================== DATA & FILTER ====================
    private void muatUlangData() {
        dataKamar.clear();
        for (int i = 0; i < hotel.getJumlahKamar(); i++) {
            dataKamar.add(hotel.getKamarInt(i));
        }
        listTamu.setAll(hotel.getSemuaTamu());
        terapkanFilter();
        tabelKamar.refresh();
    }

    private void terapkanFilter() {
        String kw = fieldCari.getText().trim().toLowerCase();
        String st = comboFilter.getValue();
        kamarTersaring.setPredicate(k -> {
            boolean cocokKata = kw.isEmpty()
                    || k.getKodeKamar().toLowerCase().contains(kw)
                    || k.getTipe().toLowerCase().contains(kw);
            boolean cocokStatus = st == null || st.equals("Semua") || k.getStatus().equalsIgnoreCase(st);
            return cocokKata && cocokStatus;
        });
        labelStatus.setText("Menampilkan " + kamarTersaring.size() + " dari " + hotel.getJumlahKamar() + " kamar");
    }

    private void tampilDetail(Kamar2 k) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Detail Kamar");
        a.setHeaderText("Kamar " + k.getKodeKamar());
        a.setContentText("Tipe        : " + k.getTipe()
                + "\nHarga       : " + rupiah(k.getHargaPerMalam()) + " / malam"
                + "\nKapasitas   : " + k.getKapasitas() + " orang"
                + "\nStatus      : " + k.getStatus());
        a.showAndWait();
        labelStatus.setText("Double-click: detail kamar " + k.getKodeKamar());
    }

    // ==================== DIALOG: TAMBAH KAMAR ====================
    private void dialogTambahKamar() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Tambah Kamar Baru");
        dialog.setHeaderText("Isi data kamar");

        TextField fKode = new TextField();
        TextField fHarga = new TextField();
        TextField fKapasitas = new TextField();
        ComboBox<String> comboTipe = new ComboBox<>();
        comboTipe.getItems().addAll("Standard", "Deluxe", "Suite");
        comboTipe.setValue("Standard");
        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: red;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.add(new Label("Kode:"), 0, 0);
        grid.add(fKode, 1, 0);
        grid.add(new Label("Tipe:"), 0, 1);
        grid.add(comboTipe, 1, 1);
        grid.add(new Label("Harga / malam:"), 0, 2);
        grid.add(fHarga, 1, 2);
        grid.add(new Label("Kapasitas:"), 0, 3);
        grid.add(fKapasitas, 1, 3);
        grid.add(lblError, 0, 4, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            String kode = fKode.getText().trim();
            if (kode.isEmpty()) {
                lblError.setText("Kode kamar tidak boleh kosong.");
                ev.consume();
                return;
            }
            if (kodeSudahAda(kode)) {
                lblError.setText("Kode " + kode + " sudah dipakai kamar lain.");
                ev.consume();
                return;
            }
            double harga;
            int kap;
            try {
                harga = Double.parseDouble(fHarga.getText().trim());
            } catch (NumberFormatException ex) {
                lblError.setText("Harga harus berupa angka (contoh: 400000).");
                ev.consume();
                return;
            }
            try {
                kap = Integer.parseInt(fKapasitas.getText().trim());
            } catch (NumberFormatException ex) {
                lblError.setText("Kapasitas harus berupa angka bulat.");
                ev.consume();
                return;
            }
            try {
                String tipe = comboTipe.getValue();
                if (tipe.equals("Standard")) {
                    hotel.tambahKamar(new KamarStandar2(kode, harga, kap, "AC, TV, WiFi"));
                } else if (tipe.equals("Deluxe")) {
                    hotel.tambahKamar(new KamarDelux2(kode, harga, kap, "AC, TV, Mini Bar, Bathtub", true));
                } else {
                    hotel.tambahKamar(new Suite(kode, harga, kap, "Living Room, Butler", true, 80));
                }
            } catch (Exception ex) {
                lblError.setText(ex.getMessage());
                ev.consume();
                return;
            }
            belumDisimpan = true;
            muatUlangData();
            labelStatus.setText("Kamar " + kode + " berhasil ditambahkan.");
        });

        dialog.showAndWait();
    }

    private boolean kodeSudahAda(String kode) {
        for (int i = 0; i < hotel.getJumlahKamar(); i++) {
            if (hotel.getKamarInt(i).getKodeKamar().equalsIgnoreCase(kode)) {
                return true;
            }
        }
        return false;
    }

    // ==================== DIALOG: TAMBAH TAMU ====================
    private void dialogTambahTamu() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Tambah Tamu");
        dialog.setHeaderText("Isi data tamu");

        TextField fId = new TextField();
        fId.setPromptText("contoh: T004");
        TextField fNama = new TextField();
        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: red;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.add(new Label("ID Tamu:"), 0, 0);
        grid.add(fId, 1, 0);
        grid.add(new Label("Nama:"), 0, 1);
        grid.add(fNama, 1, 1);
        grid.add(lblError, 0, 2, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            String id = fId.getText().trim();
            String nama = fNama.getText().trim();
            if (id.isEmpty() || nama.isEmpty()) {
                lblError.setText("ID dan nama tidak boleh kosong.");
                ev.consume();
                return;
            }
            if (hotel.getTamu(id) != null) {
                lblError.setText("ID " + id + " sudah terdaftar.");
                ev.consume();
                return;
            }
            hotel.tambahTamu(new Tamu(id, nama));
            belumDisimpan = true;
            muatUlangData();
            labelStatus.setText("Tamu " + nama + " berhasil ditambahkan.");
        });

        dialog.showAndWait();
    }

    // ==================== RESERVASI & CHECK-OUT ====================
    private void dialogReservasi() {
        Kamar2 k = tabelKamar.getSelectionModel().getSelectedItem();
        if (k == null) {
            peringatan("Pilih kamar dulu", "Buka Daftar Kamar, klik salah satu kamar di tabel, lalu tekan Reservasi.");
            return;
        }
        if (!"Tersedia".equalsIgnoreCase(k.getStatus())) {
            peringatan("Kamar tidak tersedia", "Kamar " + k.getKodeKamar() + " sedang " + k.getStatus() + ".");
            return;
        }
        if (listTamu.isEmpty()) {
            peringatan("Belum ada tamu", "Tambahkan tamu dulu lewat tombol Tambah Tamu.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reservasi Kamar");
        dialog.setHeaderText("Kamar " + k.getKodeKamar() + " (" + k.getTipe() + ") - " + rupiah(k.getHargaPerMalam()) + " / malam");

        ComboBox<Tamu> comboTamu = new ComboBox<>(listTamu);
        comboTamu.setConverter(new StringConverter<Tamu>() {
            @Override
            public String toString(Tamu t) {
                return t == null ? "" : t.getIdTamu() + " - " + t.getNama();
            }

            @Override
            public Tamu fromString(String s) {
                return null;
            }
        });
        comboTamu.getSelectionModel().selectFirst();

        TextField fMalam = new TextField("1");
        Label lblTotal = new Label("Total: " + rupiah(k.hitungTotal(1)));
        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: red;");

        fMalam.textProperty().addListener((obs, lama, baru) -> {
            try {
                int n = Integer.parseInt(baru.trim());
                lblTotal.setText(n > 0 ? "Total: " + rupiah(k.hitungTotal(n)) : "Total: -");
            } catch (NumberFormatException ex) {
                lblTotal.setText("Total: -");
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.add(new Label("Tamu:"), 0, 0);
        grid.add(comboTamu, 1, 0);
        grid.add(new Label("Jumlah malam:"), 0, 1);
        grid.add(fMalam, 1, 1);
        grid.add(lblTotal, 0, 2, 2, 1);
        grid.add(lblError, 0, 3, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            Tamu t = comboTamu.getValue();
            if (t == null) {
                lblError.setText("Pilih tamu terlebih dahulu.");
                ev.consume();
                return;
            }
            int malam;
            try {
                malam = Integer.parseInt(fMalam.getText().trim());
            } catch (NumberFormatException ex) {
                lblError.setText("Jumlah malam harus berupa angka bulat.");
                ev.consume();
                return;
            }
            if (malam <= 0) {
                lblError.setText("Jumlah malam minimal 1.");
                ev.consume();
                return;
            }
            double total = k.hitungTotal(malam);
            k.setStatus("Terisi");
            tulisLog("RESERVASI | " + k.getKodeKamar() + " | " + t.getNama() + " | " + malam + " malam | Total " + rupiah(total));
            belumDisimpan = true;
            muatUlangData();
            labelStatus.setText("Reservasi " + k.getKodeKamar() + " atas nama " + t.getNama() + " berhasil. Total " + rupiah(total));
        });

        dialog.showAndWait();
    }

    private void prosesCheckout() {
        Kamar2 k = tabelKamar.getSelectionModel().getSelectedItem();
        if (k == null) {
            peringatan("Pilih kamar dulu", "Klik kamar yang akan di-check-out di tabel Daftar Kamar.");
            return;
        }
        if (!"Terisi".equalsIgnoreCase(k.getStatus())) {
            peringatan("Tidak bisa check-out", "Kamar " + k.getKodeKamar() + " tidak sedang terisi.");
            return;
        }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Check-out kamar " + k.getKodeKamar() + "?", ButtonType.YES, ButtonType.NO);
        a.setTitle("Check-out");
        a.setHeaderText(null);
        Optional<ButtonType> hasil = a.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.YES) {
            k.setStatus("Tersedia");
            tulisLog("CHECK-OUT | " + k.getKodeKamar());
            belumDisimpan = true;
            muatUlangData();
            labelStatus.setText("Kamar " + k.getKodeKamar() + " kembali tersedia.");
        }
    }

    // ==================== FORM FXML (MODUL 14) ====================
    private void bukaFormFxml() {
        try {
            java.net.URL lokasi = getClass().getResource("FormReservasi.fxml");
            if (lokasi == null) {
                throw new IllegalStateException("File FormReservasi.fxml tidak ditemukan di package smarthotel2.");
            }
            FXMLLoader loader = new FXMLLoader(lokasi);
            Parent root = loader.load();
            FormReservasiController ctrl = loader.getController();
            ctrl.setData(hotel, () -> {
                belumDisimpan = true;
                muatUlangData();
            });

            Stage stage = new Stage();
            stage.setTitle("Form Registrasi Tamu & Reservasi");
            stage.initOwner(primaryStage);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setScene(new Scene(root));
            stage.setOnCloseRequest(ctrl::handleTutupJendela);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
            DialogHelper.error("Gagal Membuka Form", "Form FXML tidak dapat dimuat:\n" + ex.getMessage());
        }
    }

    // ==================== SIMPAN & LOG ====================
    private void simpanData() {
        hotel.simpanDataKeFile();
        belumDisimpan = false;
        labelStatus.setText("Data disimpan ke data_hotel.dat");
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Simpan Data");
        a.setHeaderText(null);
        a.setContentText("Perintah simpan dijalankan (Serialization).\nCek tab Output kalau ada pesan SYSTEM ERROR.");
        a.showAndWait();
    }

    private void tulisLog(String baris) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_LOG, true))) {
            pw.println(LocalDateTime.now().format(FMT) + " | " + baris);
        } catch (Exception e) {
            labelStatus.setText("Gagal menulis log: " + e.getMessage());
        }
    }

    private void bacaLog() {
        File f = new File(FILE_LOG);
        if (!f.exists()) {
            areaLog.setText("Belum ada log reservasi.");
            return;
        }
        try (Scanner sc = new Scanner(f)) {
            StringBuilder sb = new StringBuilder();
            while (sc.hasNextLine()) {
                sb.append(sc.nextLine()).append("\n");
            }
            areaLog.setText(sb.toString());
        } catch (Exception e) {
            areaLog.setText("Gagal membaca log.");
        }
    }

    // ==================== BANTU ====================
    private String rupiah(double v) {
        return "Rp " + String.format(Locale.US, "%,.0f", v).replace(',', '.');
    }

    private void peringatan(String judul, String pesan) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(judul);
        a.setHeaderText(null);
        a.setContentText(pesan);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}