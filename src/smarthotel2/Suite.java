package smarthotel2;

public class Suite extends Kamar2 {
    private String fasilitasVIP;
    private boolean adaButler;
    private int luasKamar;

    public Suite(String kodeKamar, double hargaPerMalam, int kapasitas,
                 String fasilitasVIP, boolean adaButler, int luasKamar) {
        super(kodeKamar, "Suite", hargaPerMalam, kapasitas);
        this.fasilitasVIP = fasilitasVIP;
        this.adaButler = adaButler;
        this.luasKamar = luasKamar;
    }

    public String getFasilitasVIP() {
        return this.fasilitasVIP;
    }

    public boolean isAdaButler() {
        return this.adaButler;
    }

    public int getLuasKamar() {
        return this.luasKamar;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("============= SUITE =============");
        super.tampilkanInfo();
        System.out.printf("Fasilitas   : %s%n", this.fasilitasVIP);
        System.out.printf("Butler      : %s%n", this.adaButler ? "Ya" : "Tidak");
        System.out.printf("Luas Kamar  : %d m2%n", this.luasKamar);
        System.out.println("=================================");
    }

    @Override
    public double hitungTotal(int jumlahMalam) {
        double total = super.hitungTotal(jumlahMalam);
        if (this.adaButler) {
            total += 150000 * jumlahMalam;
        }
        return total;
    }
}