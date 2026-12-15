package smarthotel2;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiReservasi {

    public static void prosesReservasi(Tamu tamu, Kamar2 kamar) {
        System.out.println("\n===== STRUK RESERVASI =====");
        System.out.println("Tamu   : " + tamu.getNama() + " (" + tamu.getIdTamu() + ")");
        System.out.println("Kamar  : " + kamar.getKodeKamar() + " - " + kamar.getTipe());
        System.out.println("Status : Berhasil dicatat di sistem.");

        if (kamar instanceof DapatDipesan) {
            ((DapatDipesan) kamar).lakukanReservasi(tamu.getNama());
        }
        System.out.println("============================");

       
        try {
            FileWriter pipaTulis = new FileWriter("log_reservasi.txt", true);
            String log = "Reservasi: Tamu=" + tamu.getNama()
                    + " | Kamar=" + kamar.getKodeKamar()
                    + " | Tipe=" + kamar.getTipe() + "\n";
            pipaTulis.write(log);
            pipaTulis.close();
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log. " + e.getMessage());
        }
    }
}
