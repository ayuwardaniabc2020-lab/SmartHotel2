package smarthotel2;

public class KamarDelux2 extends Kamar2 {
    private String fasilitasPremium;
    private boolean adaSarapan;

    public KamarDelux2(String kodeKamar, double hargaPerMalam, int kapasitas,
                       String fasilitasPremium, boolean adaSarapan) {
        super(kodeKamar, "Deluxe", hargaPerMalam, kapasitas);
        this.fasilitasPremium = fasilitasPremium;
        this.adaSarapan = adaSarapan;
    }

    public String getFasilitasPremium() {
        return this.fasilitasPremium;
    }

    public boolean isAdaSarapan() {
        return this.adaSarapan;
    }

    public void setFasilitasPremium(String fasilitasPremium) {
        this.fasilitasPremium = fasilitasPremium;
    }

    public void setAdaSarapan(boolean adaSarapan) {
        this.adaSarapan = adaSarapan;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("========== KAMAR DELUXE ==========");
        super.tampilkanInfo();
        System.out.printf("Fasilitas   : %s%n", this.fasilitasPremium);
        System.out.printf("Sarapan     : %s%n", this.adaSarapan ? "Ya" : "Tidak");
        System.out.println("==================================");
    }

    @Override
    public double hitungTotal(int jumlahMalam) {
        double total = super.hitungTotal(jumlahMalam);
        if (this.adaSarapan) {
            total += 75000 * jumlahMalam;
        }
        return total;
    }
}