package smarthotel2;

import java.util.ArrayList;
import java.util.HashMap;

public class Hotel {

    private String namaHotel;

    private Lobi lobiUtama;

    private ArrayList<Kamar2> daftarKamar;
    private HashMap<String, Tamu> dataTamu;

    public Hotel(String namaHotel) {
        this.namaHotel = namaHotel;

        this.lobiUtama = new Lobi("Lobi Utama Smart Hotel", 100);

        this.daftarKamar = new ArrayList<>();
        this.dataTamu = new HashMap<>();
    }

    public void bukaHotel() {
        System.out.println("*** Menginisialisasi sistem " + this.namaHotel + " ***");
        lobiUtama.bukaLobi();
    }

    public void tambahKamar(Kamar2 k) {
        daftarKamar.add(k);
        System.out.println("Sukses! Kamar ditambahkan. (Total: " + daftarKamar.size() + ")");
    }

    public void lihatSemuaKamar() {
        if (daftarKamar.isEmpty()) {
            System.out.println("Belum ada kamar yang tersimpan.");
            return;
        }
        System.out.println("\n========== DAFTAR SEMUA KAMAR ==========");
        for (int i = 0; i < daftarKamar.size(); i++) {
            System.out.println("\n--- Kamar ke-" + (i + 1) + " ---");
            daftarKamar.get(i).tampilkanInfo();
            daftarKamar.get(i).infoFasilitasKhusus();
        }
        System.out.println("\nTotal kamar: " + daftarKamar.size());
    }

    public void cariKamar(String kode) throws KamarTidakDitemukanException {
        boolean ditemukan = false;
        for (Kamar2 k : daftarKamar) {
            if (k.getKodeKamar().equalsIgnoreCase(kode)) {
                k.tampilkanInfo();
                ditemukan = true;
                break;
            }
        }
        if (!ditemukan) {
            throw new KamarTidakDitemukanException("Kamar dengan kode \"" + kode + "\" tidak ditemukan!");
        }
    }

    public Kamar2 getKamarInt(int index) {
        return daftarKamar.get(index);
    }

    public int getJumlahKamar() {
        return daftarKamar.size();
    }

    public void tambahTamu(Tamu t) {
        dataTamu.put(t.getIdTamu(), t);
        System.out.println("Berhasil menambahkan tamu!");
    }

    public void cariTamu(String id) {
        if (dataTamu.containsKey(id)) {
            Tamu t = dataTamu.get(id);
            System.out.println("Ditemukan! Nama: " + t.getNama());
        } else {
            System.out.println("Tamu dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaTamu() {
        System.out.println("Total Tamu Terdaftar: " + dataTamu.size());
        for (Tamu t : dataTamu.values()) {
            System.out.println("- ID: " + t.getIdTamu() + " | Nama: " + t.getNama());
        }
    }

    public Tamu getTamu(String id) {
        return dataTamu.get(id);
    }
}
