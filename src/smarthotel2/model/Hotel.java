package smarthotel2.model;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Manager Model hotel: mengelola koleksi kamar, data tamu,
 * aturan bisnis, serta persistensi File I/O (.dat dan .txt).
 *
 * @author SmartHotel Unila
 * @version 2.0
 */
public class Hotel {
    private static final String FILE_DATABASE = "data_hotel.dat";
    private static final String FILE_LOG = "log_reservasi.txt";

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

    public String getNamaHotel() {
        return namaHotel;
    }

    // ========== KAMAR ==========

    /**
     * Menambah kamar dengan pencegahan kode duplikat.
     *
     * @param k objek kamar
     * @throws IllegalArgumentException jika kode sudah ada
     */
    public void tambahKamar(Kamar2 k) {
        for (Kamar2 existing : daftarKamar) {
            if (existing.getKodeKamar().equalsIgnoreCase(k.getKodeKamar())) {
                throw new IllegalArgumentException("Kode kamar " + k.getKodeKamar() + " sudah terdaftar!");
            }
        }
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

    /**
     * Mencari kamar berdasarkan kode.
     *
     * @param kode kode kamar
     * @throws KamarTidakDitemukanException jika tidak ditemukan
     */
    public void cariKamar(String kode) throws KamarTidakDitemukanException {
        for (Kamar2 k : daftarKamar) {
            if (k.getKodeKamar().equalsIgnoreCase(kode)) {
                k.tampilkanInfo();
                return;
            }
        }
        throw new KamarTidakDitemukanException("Kamar dengan kode \"" + kode + "\" tidak ditemukan!");
    }

    public Kamar2 getKamarInt(int index) {
        return daftarKamar.get(index);
    }

    public int getJumlahKamar() {
        return daftarKamar.size();
    }

    /**
     * Mengembalikan daftar kamar yang bersifat read-only.
     *
     * @return list kamar yang tidak bisa dimodifikasi dari luar
     */
    public List<Kamar2> getDaftarKamar() {
        return Collections.unmodifiableList(daftarKamar);
    }

    // ========== TAMU ==========

    /**
     * Menambah tamu dengan pencegahan ID duplikat.
     *
     * @param t objek tamu
     * @throws IllegalArgumentException jika ID sudah ada
     */
    public void tambahTamu(Tamu t) {
        if (dataTamu.containsKey(t.getIdTamu())) {
            throw new IllegalArgumentException("ID tamu " + t.getIdTamu() + " sudah terdaftar!");
        }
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

    public int getJumlahTamu() {
        return dataTamu.size();
    }

    /**
     * Mengembalikan koleksi tamu read-only.
     */
    public java.util.Collection<Tamu> getSemuaTamu() {
        return Collections.unmodifiableCollection(dataTamu.values());
    }

    // ========== SERIALIZATION ==========

    /**
     * Menyimpan data kamar dan tamu ke file .dat.
     *
     * @throws IOException jika gagal menulis file
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_DATABASE))) {
            oos.writeObject(this.daftarKamar);
            oos.writeObject(this.dataTamu);
        }
        System.out.println("→ [SYSTEM LOG] Data berhasil disimpan (Serialization)!");
    }

    /**
     * Memuat data dari file .dat.
     *
     * @throws IOException            jika gagal membaca file
     * @throws ClassNotFoundException jika class tidak ditemukan
     */
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File cekFile = new File(FILE_DATABASE);
        if (!cekFile.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(cekFile))) {
            this.daftarKamar = (ArrayList<Kamar2>) ois.readObject();
            this.dataTamu = (HashMap<String, Tamu>) ois.readObject();
            Kamar2.totalKamarDibuat = this.daftarKamar.size();
        }
        System.out.println("→ [SYSTEM LOG] Data berhasil dimuat dari file.");
    }

    /**
     * Membaca isi log reservasi dari file teks.
     */
    public void bacaLogReservasi() {
        System.out.println("\n--- Riwayat Log Reservasi ---");
        File fileLog = new File(FILE_LOG);
        if (!fileLog.exists()) {
            System.out.println("Belum ada log reservasi.");
            return;
        }
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }

    /**
     * Mengembalikan isi log sebagai String (untuk GUI).
     */
    public String bacaLogSebagaiTeks() {
        File fileLog = new File(FILE_LOG);
        if (!fileLog.exists()) {
            return "Belum ada log reservasi.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(fileLog)) {
            while (sc.hasNextLine()) {
                sb.append(sc.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca log.";
        }
        return sb.toString();
    }
}