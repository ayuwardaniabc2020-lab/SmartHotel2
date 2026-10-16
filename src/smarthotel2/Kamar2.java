package smarthotel2;

public abstract class Kamar2 {
    private String kodeKamar;
    private String tipe;
    private double hargaPerMalam;
    private String status;
    private int kapasitas;

    public static int totalKamarDibuat = 0;

    public Kamar2(String kodeKamar, String tipe, double hargaPerMalam, int kapasitas) {
        this.kodeKamar = kodeKamar;
        this.tipe = tipe;
        this.hargaPerMalam = hargaPerMalam;
        this.kapasitas = kapasitas;
        this.status = "Tersedia";
        totalKamarDibuat++;
    }

    // Getter
    public String getKodeKamar() { return this.kodeKamar; }
    public String getTipe() { return this.tipe; }
    public double getHargaPerMalam() { return this.hargaPerMalam; }
    public String getStatus() { return this.status; }
    public int getKapasitas() { return this.kapasitas; }

    // Setter + validasi
    public void setKodeKamar(String kodeKamar) {
        if (kodeKamar != null && !kodeKamar.trim().isEmpty()) {
            this.kodeKamar = kodeKamar;
        }
    }

    public void setHargaPerMalam(double hargaPerMalam) {
        if (hargaPerMalam > 0) {
            this.hargaPerMalam = hargaPerMalam;
        } else {
            System.out.println("Harga harus lebih dari 0!");
        }
    }

    public void setStatus(String status) {
        if (status.equalsIgnoreCase("Tersedia") || status.equalsIgnoreCase("Terisi")) {
            this.status = status;
        }
    }

    public void setKapasitas(int kapasitas) {
        if (kapasitas > 0) {
            this.kapasitas = kapasitas;
        }
    }

    public void tampilkanInfo() {
        System.out.printf("Kode        : %s%n", this.kodeKamar);
        System.out.printf("Tipe        : %s%n", this.tipe);
        System.out.printf("Harga/Malam : Rp %,.0f%n", this.hargaPerMalam);
        System.out.printf("Kapasitas   : %d orang%n", this.kapasitas);
        System.out.printf("Status      : %s%n", this.status);
    }

    public double hitungTotal(int jumlahMalam) {
        return this.hargaPerMalam * jumlahMalam;
    }

    // Abstract Method (Modul 7)
    public abstract void infoFasilitasKhusus();
}