package smarthotel2;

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
    }
}
