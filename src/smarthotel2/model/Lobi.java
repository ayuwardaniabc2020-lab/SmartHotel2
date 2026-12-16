package smarthotel2.model;

import java.io.Serializable;

/**
 * Komponen lobi hotel (Composition dari Hotel).
 */
public class Lobi implements Serializable {
    private static final long serialVersionUID = 1L;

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