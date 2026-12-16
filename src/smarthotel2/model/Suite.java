package smarthotel2.model;

public class Suite extends Kamar2 implements DapatDipesan, DapatDinilai {
    private String fasilitasVIP;
    private boolean adaButler;
    private int luasKamar;
    private int rating = 0;

    public Suite(String kodeKamar, double hargaPerMalam, int kapasitas,
                 String fasilitasVIP, boolean adaButler, int luasKamar) throws Exception {
        super(kodeKamar, "Suite", hargaPerMalam, kapasitas);
        this.fasilitasVIP = fasilitasVIP;
        this.adaButler = adaButler;
        this.luasKamar = luasKamar;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("============= SUITE =============");
        super.tampilkanInfo();
        System.out.printf("Fasilitas   : %s%n", this.fasilitasVIP);
        System.out.printf("Butler      : %s%n", this.adaButler ? "Ya" : "Tidak");
        System.out.printf("Luas Kamar  : %d m²%n", this.luasKamar);
        if (rating > 0) System.out.printf("Rating      : %d/5%n", this.rating);
        System.out.println("=================================");
    }

    @Override
    public double hitungTotal(int jumlahMalam) {
        double total = super.hitungTotal(jumlahMalam);
        if (this.adaButler) total += 150000 * jumlahMalam;
        return total;
    }

    @Override
    public void infoFasilitasKhusus() {
        System.out.println("→ Fasilitas Suite: " + this.fasilitasVIP +
                " | Luas: " + luasKamar + "m²" +
                (adaButler ? " + Butler" : ""));
    }

    @Override
    public void lakukanReservasi(String namaTamu) {
        if (getStatus().equalsIgnoreCase("Tersedia")) {
            setStatus("Terisi");
            System.out.println("Reservasi Suite berhasil! Tamu: " + namaTamu + " | Kamar: " + getKodeKamar());
        } else {
            System.out.println("Maaf, Suite " + getKodeKamar() + " sudah terisi.");
        }
    }

    @Override
    public void beriRating(int rating) {
        if (rating >= 1 && rating <= 5) {
            this.rating = rating;
            System.out.println("Rating " + rating + "/5 berhasil diberikan untuk Suite " + getKodeKamar());
        } else {
            System.out.println("Rating harus antara 1-5!");
        }
    }
}