package smarthotel2;

import java.io.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Scanner;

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

    public Collection<Tamu> getSemuaTamu() {
        return dataTamu.values();
    }

    public Tamu getTamu(String id) {
        return dataTamu.get(id);
    }

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_hotel.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarKamar);
            mesinPembeku.writeObject(this.dataTamu);

            mesinPembeku.close();
            System.out.println("→ [SYSTEM LOG] Data berhasil disimpan (Serialization)!");
        } catch (Exception e) {
            System.out.println("→ [SYSTEM ERROR] Gagal menyimpan: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_hotel.dat");
            if (!cekFile.exists()) {
                return;
            }

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarKamar = (ArrayList<Kamar2>) mesinPembangkit.readObject();
            this.dataTamu = (HashMap<String, Tamu>) mesinPembangkit.readObject();

            Kamar2.totalKamarDibuat = this.daftarKamar.size();

            mesinPembangkit.close();
            System.out.println("→ [SYSTEM LOG] Data berhasil dimuat dari file.");
        } catch (Exception e) {
            System.out.println("→ [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    // ========== FILE I/O READ ==========
    public void bacaLogReservasi() {
        System.out.println("\n--- Riwayat Log Reservasi ---");
        try {
            File fileLog = new File("log_reservasi.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log reservasi.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }
}
