package smarthotel2;

public class KamarStandar2 extends Kamar2 {
    private String fasilitasDasar;

    public KamarStandar2(String kodeKamar, double hargaPerMalam, int kapasitas, String fasilitasDasar) {
        super(kodeKamar, "Standard", hargaPerMalam, kapasitas);
        this.fasilitasDasar = fasilitasDasar;
    }

    public String getFasilitasDasar() {
        return this.fasilitasDasar;
    }

    public void setFasilitasDasar(String fasilitasDasar) {
        this.fasilitasDasar = fasilitasDasar;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("========== KAMAR STANDARD ==========");
        super.tampilkanInfo();
        System.out.printf("Fasilitas   : %s%n", this.fasilitasDasar);
        System.out.println("====================================");
    }

    @Override
    public double hitungTotal(int jumlahMalam) {
        double total = super.hitungTotal(jumlahMalam);
        if (jumlahMalam >= 3) {
            total *= 0.95;
        }
        return total;
    }
}