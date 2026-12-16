package smarthotel2.model;

import java.io.Serializable;

/**
 * Kelas abstrak entitas kamar hotel.
 * Menyimpan data dasar kamar dan aturan validasi domain.
 *
 * @author SmartHotel Unila
 * @version 2.0
 */
public abstract class Kamar2 implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kodeKamar;
    private String tipe;
    private double hargaPerMalam;
    private String status;
    private int kapasitas;

    public static int totalKamarDibuat = 0;

    /**
     * Membuat objek kamar baru dengan validasi domain.
     *
     * @param kodeKamar     kode unik kamar
     * @param tipe          tipe kamar (Standard/Deluxe/Suite)
     * @param hargaPerMalam harga per malam (harus &gt; 0)
     * @param kapasitas     kapasitas orang (harus &gt; 0)
     * @throws Exception jika data tidak valid
     */
    public Kamar2(String kodeKamar, String tipe, double hargaPerMalam, int kapasitas) throws Exception {
        if (kodeKamar == null || kodeKamar.trim().isEmpty()) {
            throw new Exception("Kode kamar tidak boleh kosong!");
        }
        if (hargaPerMalam <= 0) {
            throw new Exception("Harga per malam harus lebih dari 0!");
        }
        if (kapasitas <= 0) {
            throw new Exception("Kapasitas harus lebih dari 0!");
        }
        this.kodeKamar = kodeKamar.trim();
        this.tipe = tipe;
        this.hargaPerMalam = hargaPerMalam;
        this.kapasitas = kapasitas;
        this.status = "Tersedia";
        totalKamarDibuat++;
    }

    public String getKodeKamar() { return kodeKamar; }
    public String getTipe() { return tipe; }
    public double getHargaPerMalam() { return hargaPerMalam; }
    public String getStatus() { return status; }
    public int getKapasitas() { return kapasitas; }

    public void setStatus(String status) {
        if (status != null && (status.equalsIgnoreCase("Tersedia") || status.equalsIgnoreCase("Terisi"))) {
            this.status = status;
        }
    }

    public void setHargaPerMalam(double hargaPerMalam) {
        if (hargaPerMalam > 0) {
            this.hargaPerMalam = hargaPerMalam;
        }
    }

    public double hitungTotal(int jumlahMalam) {
        if (jumlahMalam <= 0) {
            return 0;
        }
        return hargaPerMalam * jumlahMalam;
    }

    public void tampilkanInfo() {
        System.out.println("Kode Kamar   : " + kodeKamar);
        System.out.println("Tipe         : " + tipe);
        System.out.println("Harga/Malam  : Rp " + hargaPerMalam);
        System.out.println("Kapasitas    : " + kapasitas + " orang");
        System.out.println("Status       : " + status);
    }

    /** Informasi fasilitas khusus tiap subclass. */
    public abstract void infoFasilitasKhusus();
}