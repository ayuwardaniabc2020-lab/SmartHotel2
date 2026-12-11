package smarthotel2;

public class Lobi {

    private String namaLobi;
    private int kapasitasTamu;

    public Lobi(String namaLobi, int kapasitasTamu) {
        this.namaLobi = namaLobi;
        this.kapasitasTamu = kapasitasTamu;
    }

    public void bukaLobi() {
        System.out.println("→ Lobi \"" + namaLobi + "\" dibuka. Kapasitas: " + kapasitasTamu + " orang.");
    }
}
