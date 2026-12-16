package smarthotel2;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.util.StringConverter;

public class FormReservasiController {

    private static final String FILE_LOG = "log_reservasi.txt";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final double BIAYA_SARAPAN = 50000;
    private static final String STYLE_ERROR = "-fx-border-color: red;";

    // Nama variabel WAJIB sama persis dengan fx:id di FormReservasi.fxml
    @FXML private TextField tfIdTamu;
    @FXML private TextField tfNama;
    @FXML private TextField tfEmail;
    @FXML private ComboBox<Kamar2> cbKamar;
    @FXML private DatePicker dpCheckIn;
    @FXML private TextField tfMalam;
    @FXML private ToggleGroup tgBayar;
    @FXML private RadioButton rbTunai;
    @FXML private RadioButton rbTransfer;
    @FXML private RadioButton rbKartu;
    @FXML private CheckBox chkSarapan;
    @FXML private TextArea taCatatan;
    @FXML private Label lblErrId;
    @FXML private Label lblErrNama;
    @FXML private Label lblErrEmail;
    @FXML private Label lblErrKamar;
    @FXML private Label lblErrTanggal;
    @FXML private Label lblErrMalam;
    @FXML private Label lblTotal;
    @FXML private Label lblStatus;
    @FXML private ListView<String> lvRiwayat;

    private Hotel hotel;
    private Runnable onDataBerubah;
    private double diskonPersen = 0;
    private final ObservableList<String> riwayat = FXCollections.observableArrayList();

    // Dipanggil otomatis oleh FXMLLoader setelah injeksi @FXML selesai
    @FXML
    public void initialize() {
        cbKamar.setPromptText("Pilih kamar tersedia");
        cbKamar.setConverter(new StringConverter<Kamar2>() {
            @Override
            public String toString(Kamar2 k) {
                return k == null ? "" : k.getKodeKamar() + " - " + k.getTipe() + " (" + rupiah(k.getHargaPerMalam()) + ")";
            }

            @Override
            public Kamar2 fromString(String s) {
                return null;
            }
        });

        dpCheckIn.setEditable(false);
        dpCheckIn.setValue(LocalDate.now());
        dpCheckIn.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate tgl, boolean kosong) {
                super.updateItem(tgl, kosong);
                setDisable(kosong || tgl.isBefore(LocalDate.now()));
            }
        });

        lvRiwayat.setItems(riwayat);

        // Total harga dihitung ulang otomatis saat input berubah
        tfMalam.textProperty().addListener((obs, lama, baru) -> hitungTotal());
        cbKamar.valueProperty().addListener((obs, lama, baru) -> hitungTotal());
        chkSarapan.selectedProperty().addListener((obs, lama, baru) -> hitungTotal());

        // Label error yang kosong tidak memakan ruang
        Label[] labelError = {lblErrId, lblErrNama, lblErrEmail, lblErrKamar, lblErrTanggal, lblErrMalam};
        for (Label l : labelError) {
            l.managedProperty().bind(l.textProperty().isNotEmpty());
        }
    }

    // Menerima data dari SmartHotelGUI
    public void setData(Hotel hotel, Runnable onDataBerubah) {
        this.hotel = hotel;
        this.onDataBerubah = onDataBerubah;
        muatKamarTersedia();
    }

    private void muatKamarTersedia() {
        cbKamar.getItems().clear();
        for (int i = 0; i < hotel.getJumlahKamar(); i++) {
            Kamar2 k = hotel.getKamarInt(i);
            if ("Tersedia".equalsIgnoreCase(k.getStatus())) {
                cbKamar.getItems().add(k);
            }
        }
        if (cbKamar.getItems().isEmpty()) {
            lblStatus.setText("Tidak ada kamar yang tersedia saat ini.");
        }
    }

    // ==================== EVENT HANDLING ====================

    // ActionEvent: satu handler untuk beberapa tombol, dibedakan lewat event.getSource()
    @FXML
    private void handleTombol(ActionEvent event) {
        Node sumber = (Node) event.getSource();
        String id = sumber.getId();

        if ("btnSimpan".equals(id)) {
            simpan();
        } else if ("btnReset".equals(id)) {
            if (!formTerisi() || DialogHelper.konfirmasi("Reset Formulir", "Kosongkan semua isian formulir?")) {
                resetForm();
                lblStatus.setText("Formulir dikosongkan.");
            }
        } else if ("btnTutup".equals(id)) {
            if (!formTerisi() || DialogHelper.konfirmasi("Tutup Formulir", "Isian belum disimpan dan akan hilang. Tutup jendela?")) {
                ((Stage) sumber.getScene().getWindow()).close();
            }
        }
    }

    // KeyEvent: tekan Enter di kolom jumlah malam = simpan
    @FXML
    private void handleEnterMalam(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            simpan();
        }
    }

    // KeyEvent: pintasan Ctrl+S dari mana saja di dalam form
    @FXML
    private void handleShortcut(KeyEvent event) {
        if (event.isControlDown() && event.getCode() == KeyCode.S) {
            simpan();
            event.consume();
        }
    }

    // MouseEvent: double-click item riwayat untuk melihat detail
    @FXML
    private void handleKlikRiwayat(MouseEvent event) {
        if (event.getClickCount() == 2) {
            String item = lvRiwayat.getSelectionModel().getSelectedItem();
            if (item != null) {
                DialogHelper.info("Detail Reservasi", item.replace(" | ", "\n"));
            }
        }
    }

    // WindowEvent: dipasang dari SmartHotelGUI lewat stage.setOnCloseRequest
    public void handleTutupJendela(WindowEvent event) {
        if (formTerisi() && !DialogHelper.konfirmasi("Tutup Formulir", "Isian belum disimpan dan akan hilang. Tutup jendela?")) {
            event.consume(); // batalkan penutupan jendela
        }
    }

    // TextInputDialog: kode promo
    @FXML
    private void handlePromo() {
        Optional<String> hasil = DialogHelper.inputTeks("Kode Promo", "Gunakan kode promo", "Kode:", "");
        hasil.ifPresent(mentah -> {
            String kode = mentah.trim().toUpperCase();
            if (kode.isEmpty()) {
                DialogHelper.warning("Kode Kosong", "Kode promo tidak boleh kosong.");
            } else if (kode.equals("UNILA10")) {
                diskonPersen = 10;
                hitungTotal();
                lblStatus.setText("Promo UNILA10 aktif: diskon 10%.");
                DialogHelper.info("Promo Berhasil", "Diskon 10% diterapkan pada total reservasi.");
            } else {
                DialogHelper.warning("Kode Tidak Dikenal", "Kode promo \"" + kode + "\" tidak berlaku.");
            }
        });
    }

    // ==================== VALIDASI ====================
    private boolean validasi() {
        bersihkanError();
        boolean valid = true;

        // 1. ID Tamu: wajib diisi, format Regex, dan unik
        String id = tfIdTamu.getText().trim();
        if (id.isEmpty()) {
            tandaiError(tfIdTamu, lblErrId, "ID tamu wajib diisi.");
            valid = false;
        } else if (!id.matches("T\\d{3}")) {
            tandaiError(tfIdTamu, lblErrId, "Format ID: huruf T diikuti 3 angka (contoh: T004).");
            valid = false;
        } else if (hotel != null && hotel.getTamu(id) != null) {
            tandaiError(tfIdTamu, lblErrId, "ID " + id + " sudah terdaftar.");
            valid = false;
        }

        // 2. Nama: wajib dan hanya huruf
        String nama = tfNama.getText().trim();
        if (nama.isEmpty()) {
            tandaiError(tfNama, lblErrNama, "Nama wajib diisi.");
            valid = false;
        } else if (!nama.matches("[A-Za-z .'-]{3,50}")) {
            tandaiError(tfNama, lblErrNama, "Nama 3-50 karakter, hanya huruf (tanpa angka).");
            valid = false;
        }

        // 3. Email: format Regex
        String email = tfEmail.getText().trim();
        if (email.isEmpty()) {
            tandaiError(tfEmail, lblErrEmail, "Email wajib diisi.");
            valid = false;
        } else if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            tandaiError(tfEmail, lblErrEmail, "Format email tidak valid (contoh: nama@unila.ac.id).");
            valid = false;
        }

        // 4. Kamar: ComboBox tidak boleh null
        if (cbKamar.getValue() == null) {
            tandaiError(cbKamar, lblErrKamar, "Pilih salah satu kamar.");
            valid = false;
        }

        // 5. Tanggal: tidak boleh kosong atau sebelum hari ini
        LocalDate tgl = dpCheckIn.getValue();
        if (tgl == null) {
            tandaiError(dpCheckIn, lblErrTanggal, "Tanggal check-in wajib dipilih.");
            valid = false;
        } else if (tgl.isBefore(LocalDate.now())) {
            tandaiError(dpCheckIn, lblErrTanggal, "Tanggal tidak boleh sebelum hari ini.");
            valid = false;
        }

        // 6. Jumlah malam: tipe data angka dan rentang 1-30
        String teksMalam = tfMalam.getText().trim();
        if (teksMalam.isEmpty()) {
            tandaiError(tfMalam, lblErrMalam, "Jumlah malam wajib diisi.");
            valid = false;
        } else {
            try {
                int malam = Integer.parseInt(teksMalam);
                if (malam < 1 || malam > 30) {
                    tandaiError(tfMalam, lblErrMalam, "Jumlah malam harus antara 1 sampai 30.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                tandaiError(tfMalam, lblErrMalam, "Jumlah malam harus berupa angka bulat.");
                valid = false;
            }
        }

        return valid;
    }

    private void tandaiError(Control kolom, Label label, String pesan) {
        label.setText(pesan);
        kolom.setStyle(STYLE_ERROR);
    }

    private void bersihkanError() {
        Label[] labels = {lblErrId, lblErrNama, lblErrEmail, lblErrKamar, lblErrTanggal, lblErrMalam};
        for (Label l : labels) {
            l.setText("");
        }
        Control[] kolom = {tfIdTamu, tfNama, tfEmail, cbKamar, dpCheckIn, tfMalam};
        for (Control c : kolom) {
            c.setStyle("");
        }
    }

    // ==================== SIMPAN + ERROR HANDLING ====================
    private void simpan() {
        try {
            if (!validasi()) {
                DialogHelper.warning("Validasi Gagal", "Ada isian yang belum benar. Periksa kolom bertanda merah.");
                lblStatus.setText("Validasi gagal.");
                return;
            }

            String id = tfIdTamu.getText().trim();
            String nama = tfNama.getText().trim();
            String email = tfEmail.getText().trim();
            Kamar2 k = cbKamar.getValue();
            LocalDate tgl = dpCheckIn.getValue();
            int malam = Integer.parseInt(tfMalam.getText().trim());
            double total = hitungHarga(k, malam);
            Toggle pilihan = tgBayar.getSelectedToggle();
            String bayar = pilihan == null ? "-" : ((RadioButton) pilihan).getText();

            String ringkasan = "Tamu        : " + nama + " (" + id + ")"
                    + "\nKamar       : " + k.getKodeKamar() + " - " + k.getTipe()
                    + "\nCheck-in    : " + tgl
                    + "\nLama        : " + malam + " malam"
                    + "\nPembayaran  : " + bayar
                    + "\nTotal       : " + rupiah(total)
                    + "\n\nLanjutkan reservasi?";
            if (!DialogHelper.konfirmasi("Konfirmasi Reservasi", ringkasan)) {
                lblStatus.setText("Reservasi dibatalkan.");
                return;
            }

            // Aturan bisnis: pastikan kamar masih tersedia
            if (!"Tersedia".equalsIgnoreCase(k.getStatus())) {
                throw new IllegalStateException("Kamar " + k.getKodeKamar() + " sudah tidak tersedia.");
            }

            hotel.tambahTamu(new Tamu(id, nama, email));
            k.setStatus("Terisi");

            String catatan = taCatatan.getText().trim();
            tulisLog("RESERVASI | " + k.getKodeKamar() + " | " + nama + " | " + malam + " malam | Total "
                    + rupiah(total) + " | Bayar " + bayar + " | Check-in " + tgl
                    + (catatan.isEmpty() ? "" : " | Catatan: " + catatan.replace('\n', ' ')));

            riwayat.add(0, id + " | " + nama + " | " + k.getKodeKamar() + " | " + malam + " malam | " + rupiah(total));

            if (onDataBerubah != null) {
                onDataBerubah.run();
            }
            resetForm();
            lblStatus.setText("Reservasi " + k.getKodeKamar() + " atas nama " + nama + " berhasil disimpan.");
            DialogHelper.info("Berhasil", "Reservasi atas nama " + nama + " berhasil disimpan.\nTotal: " + rupiah(total));

        } catch (NumberFormatException e) {
            DialogHelper.error("Kesalahan Input", "Jumlah malam bukan angka yang valid.");
        } catch (IllegalStateException e) {
            DialogHelper.error("Reservasi Gagal", e.getMessage());
            muatKamarTersedia();
        } catch (Exception e) {
            e.printStackTrace();
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga: " + e.getMessage());
        }
    }

    // ==================== BANTU ====================
    private double hitungHarga(Kamar2 k, int malam) {
        double total = k.hitungTotal(malam);
        if (chkSarapan.isSelected()) {
            total += BIAYA_SARAPAN * malam;
        }
        total -= total * diskonPersen / 100.0;
        return total;
    }

    private void hitungTotal() {
        Kamar2 k = cbKamar.getValue();
        if (k == null) {
            lblTotal.setText("Total: -");
            return;
        }
        try {
            int malam = Integer.parseInt(tfMalam.getText().trim());
            if (malam < 1) {
                lblTotal.setText("Total: -");
                return;
            }
            String info = diskonPersen > 0 ? "  (diskon " + (int) diskonPersen + "%)" : "";
            lblTotal.setText("Total: " + rupiah(hitungHarga(k, malam)) + info);
        } catch (NumberFormatException e) {
            lblTotal.setText("Total: -");
        }
    }

    private boolean formTerisi() {
        return !tfIdTamu.getText().trim().isEmpty()
                || !tfNama.getText().trim().isEmpty()
                || !tfEmail.getText().trim().isEmpty()
                || !tfMalam.getText().trim().isEmpty()
                || !taCatatan.getText().trim().isEmpty()
                || cbKamar.getValue() != null;
    }

    private void resetForm() {
        tfIdTamu.clear();
        tfNama.clear();
        tfEmail.clear();
        tfMalam.clear();
        taCatatan.clear();
        chkSarapan.setSelected(false);
        rbTunai.setSelected(true);
        dpCheckIn.setValue(LocalDate.now());
        diskonPersen = 0;
        bersihkanError();
        if (hotel != null) {
            muatKamarTersedia();
        }
        lblTotal.setText("Total: -");
    }

    private void tulisLog(String baris) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_LOG, true))) {
            pw.println(LocalDateTime.now().format(FMT) + " | " + baris);
        } catch (Exception e) {
            lblStatus.setText("Gagal menulis log: " + e.getMessage());
        }
    }

    private String rupiah(double v) {
        return "Rp " + String.format(Locale.US, "%,.0f", v).replace(',', '.');
    }
}