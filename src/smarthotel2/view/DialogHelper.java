package smarthotel2.view;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

public class DialogHelper {

    private static void tampil(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void info(String judul, String pesan) {
        tampil(AlertType.INFORMATION, judul, pesan);
    }

    public static void warning(String judul, String pesan) {
        tampil(AlertType.WARNING, judul, pesan);
    }

    public static void error(String judul, String pesan) {
        tampil(AlertType.ERROR, judul, pesan);
    }

    // true hanya kalau pengguna menekan OK (Cancel / tombol X = false)
    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> inputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}