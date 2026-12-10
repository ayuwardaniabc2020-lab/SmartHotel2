package smarthotel2;

public class KamarStandar2 extends Kamar2 implements DapatDipesan {
    private String fasilitasDasar;

    public KamarStandar2(String kodeKamar, double hargaPerMalam, int kapasitas, String fasilitasDasar) throws Exception {
        super(kodeKamar, "Standard", hargaPerMalam, kapasitas);
        this.fasilitasDasar = fasilitasDasar;
    }

    public String getFasilitasDasar() { return this.fasilitasDasar; }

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
        if (jumlahMalam >= 3) total *= 0.95;
        return total;
    }

    @Override
    public void infoFasilitasKhusus() {
        System.out.println("→ Fasilitas Standard: " + this.fasilitasDasar);
    }

    @Override
    public void lakukanReservasi(String namaTamu) {
        if (getStatus().equalsIgnoreCase("Tersedia")) {
            setStatus("Terisi");
            System.out.println("Reservasi berhasil! Tamu: " + namaTamu + " | Kamar: " + getKodeKamar());
        } else {
            System.out.println("Maaf, kamar " + getKodeKamar() + " sudah terisi.");
        }
    }
}