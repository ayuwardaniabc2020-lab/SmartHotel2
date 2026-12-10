package smarthotel2;

public class KamarDelux2 extends Kamar2 implements DapatDipesan, DapatDinilai {
    private String fasilitasPremium;
    private boolean adaSarapan;
    private int rating = 0;

    public KamarDelux2(String kodeKamar, double hargaPerMalam, int kapasitas,
                       String fasilitasPremium, boolean adaSarapan) throws Exception {
        super(kodeKamar, "Deluxe", hargaPerMalam, kapasitas);
        this.fasilitasPremium = fasilitasPremium;
        this.adaSarapan = adaSarapan;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("========== KAMAR DELUXE ==========");
        super.tampilkanInfo();
        System.out.printf("Fasilitas   : %s%n", this.fasilitasPremium);
        System.out.printf("Sarapan     : %s%n", this.adaSarapan ? "Ya" : "Tidak");
        if (rating > 0) System.out.printf("Rating      : %d/5%n", this.rating);
        System.out.println("==================================");
    }

    @Override
    public double hitungTotal(int jumlahMalam) {
        double total = super.hitungTotal(jumlahMalam);
        if (this.adaSarapan) total += 75000 * jumlahMalam;
        return total;
    }

    @Override
    public void infoFasilitasKhusus() {
        System.out.println("→ Fasilitas Deluxe: " + this.fasilitasPremium +
                (adaSarapan ? " + Sarapan" : ""));
    }

    @Override
    public void lakukanReservasi(String namaTamu) {
        if (getStatus().equalsIgnoreCase("Tersedia")) {
            setStatus("Terisi");
            System.out.println("Reservasi Deluxe berhasil! Tamu: " + namaTamu + " | Kamar: " + getKodeKamar());
        } else {
            System.out.println("Maaf, kamar " + getKodeKamar() + " sudah terisi.");
        }
    }

    @Override
    public void beriRating(int rating) {
        if (rating >= 1 && rating <= 5) {
            this.rating = rating;
            System.out.println("Rating " + rating + "/5 berhasil diberikan untuk kamar " + getKodeKamar());
        } else {
            System.out.println("Rating harus antara 1-5!");
        }
    }
}