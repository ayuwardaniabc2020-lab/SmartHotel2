package smarthotel2;

import java.io.Serializable;

public abstract class Kamar2 implements Serializable {

    private static final long serialVersionUID = 1L;

    private String kodeKamar;
    private String tipe;
    private double hargaPerMalam;
    private String status;
    private int kapasitas;

    public static int totalKamarDibuat = 0;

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
        this.kodeKamar = kodeKamar;
        this.tipe = tipe;
        this.hargaPerMalam = hargaPerMalam;
        this.kapasitas = kapasitas;
        this.status = "Tersedia";
        totalKamarDibuat++;
    }

    public String getKodeKamar() {
        return kodeKamar;
    }

    public String getTipe() {
        return tipe;
    }

    public double getHargaPerMalam() {
        return hargaPerMalam;
    }

    public String getStatus() {
        return status;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setHargaPerMalam(double hargaPerMalam) {
        this.hargaPerMalam = hargaPerMalam;
    }

    public double hitungTotal(int jumlahMalam) {
        return hargaPerMalam * jumlahMalam;
    }

    public void tampilkanInfo() {
        System.out.println("Kode Kamar   : " + kodeKamar);
        System.out.println("Tipe         : " + tipe);
        System.out.println("Harga/Malam  : Rp " + hargaPerMalam);
        System.out.println("Kapasitas    : " + kapasitas + " orang");
        System.out.println("Status       : " + status);
    }

    public abstract void infoFasilitasKhusus();
}
