package smarthotel2.model;

import java.io.FileWriter;
import java.io.IOException;

/**
 * Kelas Association: menghubungkan Tamu dan Kamar untuk reservasi,
 * sekaligus menulis log ke file teks.
 */
public class TransaksiReservasi {

    private static final String FILE_LOG = "log_reservasi.txt";

    /**
     * Memproses reservasi dan mencatat log.
     *
     * @param tamu  objek tamu
     * @param kamar objek kamar
     */
    public static void prosesReservasi(Tamu tamu, Kamar2 kamar) {
        System.out.println("\n===== STRUK RESERVASI =====");
        System.out.println("Tamu   : " + tamu.getNama() + " (" + tamu.getIdTamu() + ")");
        System.out.println("Kamar  : " + kamar.getKodeKamar() + " - " + kamar.getTipe());
        System.out.println("Status : Berhasil dicatat di sistem.");

        if (kamar instanceof DapatDipesan) {
            ((DapatDipesan) kamar).lakukanReservasi(tamu.getNama());
        }
        System.out.println("============================");

        try (FileWriter pipaTulis = new FileWriter(FILE_LOG, true)) {
            String log = "Reservasi: Tamu=" + tamu.getNama()
                    + " | Kamar=" + kamar.getKodeKamar()
                    + " | Tipe=" + kamar.getTipe() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log. " + e.getMessage());
        }
    }
}