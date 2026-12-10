package smarthotel2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartHotel2 {

    static ArrayList<Kamar2> daftarKamar = new ArrayList<>();
    static HashMap<String, String> dataTamu = new HashMap<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;

        // Data awal ArrayList (5 kamar)
        try {
            daftarKamar.add(new KamarStandar2("STD-101", 350000, 2, "AC, TV, WiFi"));
            daftarKamar.add(new KamarStandar2("STD-102", 375000, 2, "AC, TV, WiFi, Meja Kerja"));
            daftarKamar.add(new KamarDelux2("DLX-201", 650000, 3, "AC, TV 55\", Mini Bar, Bathtub", true));
            daftarKamar.add(new KamarDelux2("DLX-202", 700000, 3, "AC, Smart TV, Mini Bar, Jacuzzi", true));
            daftarKamar.add(new Suite("STE-301", 1500000, 4, "Living Room, Jacuzzi, Private Balcony", true, 85));
        } catch (Exception e) {
            System.out.println("Gagal membuat data awal: " + e.getMessage());
        }

        // Data awal HashMap (3 tamu)
        dataTamu.put("T001", "Budi Santoso");
        dataTamu.put("T002", "Siti Aminah");
        dataTamu.put("T003", "Andi Wijaya");

        System.out.println("==========================================");
        System.out.println("     SELAMAT DATANG DI SMART HOTEL");
        System.out.println("==========================================");

        while (isRunning) {
            System.out.println("\n========== MENU UTAMA ==========");
            System.out.println("1. Tambah Kamar Baru");
            System.out.println("2. Tampilkan Semua Kamar");
            System.out.println("3. Cari Kamar (Custom Exception)");
            System.out.println("4. Kelola Data Tamu (HashMap)");
            System.out.println("5. Simulasi Proses (Dynamic Binding)");
            System.out.println("6. Reservasi & Rating (Interface)");
            System.out.println("7. Keluar");
            System.out.print("Pilih menu: ");

            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1 -> tambahKamar(scanner);
                    case 2 -> tampilkanSemuaKamar();
                    case 3 -> {
                        System.out.print("Masukkan Kode Kamar: ");
                        String kode = scanner.nextLine();
                        try {
                            cariKamar(kode);
                        } catch (KamarTidakDitemukanException e) {
                            System.out.println("Peringatan: " + e.getMessage());
                        } finally {
                            System.out.println("→ Sesi pencarian selesai dieksekusi.");
                        }
                    }
                    case 4 -> kelolaTamu(scanner);
                    case 5 -> simulasiProses(scanner);
                    case 6 -> menuInterface(scanner);
                    case 7 -> {
                        isRunning = false;
                        System.out.println("\nTerima kasih telah menggunakan Smart Hotel!");
                        System.out.println("Total kamar yang pernah dibuat: " + Kamar2.totalKamarDibuat);
                    }
                    default -> System.out.println("Pilihan tidak valid!");
                }

            } catch (InputMismatchException e) {
                System.out.println("[FATAL ERROR] Input tidak valid! Anda harus memasukkan angka.");
                scanner.nextLine(); // buang input salah
            } catch (Exception e) {
                System.out.println("[ERROR SISTEM] Terjadi kesalahan: " + e.getMessage());
            }
        }
        scanner.close();
    }

    // ========== METHOD CARI KAMAR (throw Custom Exception) ==========
    public static void cariKamar(String kode) throws KamarTidakDitemukanException {
        boolean ditemukan = false;
        for (int i = 0; i < daftarKamar.size(); i++) {
            if (daftarKamar.get(i).getKodeKamar().equalsIgnoreCase(kode)) {
                daftarKamar.get(i).tampilkanInfo();
                ditemukan = true;
                break;
            }
        }
        if (!ditemukan) {
            throw new KamarTidakDitemukanException("Kamar dengan kode \"" + kode + "\" tidak ditemukan di sistem!");
        }
    }

    // ========== KELOLA TAMU (HashMap) ==========
    public static void kelolaTamu(Scanner scanner) {
        System.out.println("\n--- Kelola Data Tamu (HashMap) ---");
        System.out.println("1. Tambah Tamu Baru");
        System.out.println("2. Cari Tamu via ID");
        System.out.println("3. Tampilkan Semua Tamu");
        System.out.print("Pilih: ");
        int menuTamu = scanner.nextInt();
        scanner.nextLine();

        if (menuTamu == 1) {
            System.out.print("Masukkan ID Tamu (sebagai Key): ");
            String id = scanner.nextLine();
            System.out.print("Masukkan Nama Lengkap (sebagai Value): ");
            String nama = scanner.nextLine();
            dataTamu.put(id, nama);
            System.out.println("Berhasil menambahkan tamu!");
        } else if (menuTamu == 2) {
            System.out.print("Masukkan ID Tamu yang dicari: ");
            String searchId = scanner.nextLine();
            if (dataTamu.containsKey(searchId)) {
                System.out.println("Ditemukan! Nama: " + dataTamu.get(searchId));
            } else {
                System.out.println("Tamu dengan ID tersebut tidak terdaftar.");
            }
        } else if (menuTamu == 3) {
            System.out.println("Total Tamu Terdaftar: " + dataTamu.size());
            for (String keyId : dataTamu.keySet()) {
                System.out.println("- ID: " + keyId + " | Nama: " + dataTamu.get(keyId));
            }
        }
    }

    // ========== DYNAMIC BINDING ==========
    public static void prosesKamar(Kamar2 kamar) {
        System.out.println("\n--- Proses Dynamic Binding ---");
        kamar.tampilkanInfo();
        kamar.infoFasilitasKhusus();
        System.out.printf("Estimasi 2 malam : Rp %,.0f%n", kamar.hitungTotal(2));
    }

    public static void simulasiProses(Scanner scanner) {
        if (daftarKamar.isEmpty()) {
            System.out.println("Belum ada kamar.");
            return;
        }
        System.out.print("Masukkan nomor kamar (1-" + daftarKamar.size() + "): ");
        int idx = scanner.nextInt() - 1;
        scanner.nextLine();

        if (idx >= 0 && idx < daftarKamar.size()) {
            prosesKamar(daftarKamar.get(idx));
        } else {
            System.out.println("Nomor tidak valid.");
        }
    }

    // ========== INTERFACE + instanceof ==========
    public static void menuInterface(Scanner scanner) {
        System.out.println("\n--- Menu Interface ---");
        System.out.println("1. Lakukan Reservasi");
        System.out.println("2. Beri Rating");
        System.out.print("Pilihan: ");
        int pilih = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Masukkan nomor kamar (1-" + daftarKamar.size() + "): ");
        int idx = scanner.nextInt() - 1;
        scanner.nextLine();

        if (idx < 0 || idx >= daftarKamar.size()) {
            System.out.println("Nomor tidak valid.");
            return;
        }

        Kamar2 k = daftarKamar.get(idx);

        if (pilih == 1) {
            if (k instanceof DapatDipesan) {
                System.out.print("Nama Tamu: ");
                String nama = scanner.nextLine();
                ((DapatDipesan) k).lakukanReservasi(nama);
            } else {
                System.out.println("Kamar ini tidak bisa dipesan.");
            }
        } else if (pilih == 2) {
            if (k instanceof DapatDinilai) {
                System.out.print("Masukkan rating (1-5): ");
                int rating = scanner.nextInt();
                scanner.nextLine();
                ((DapatDinilai) k).beriRating(rating);
            } else {
                System.out.println("Kamar ini tidak mendukung rating (hanya Deluxe & Suite).");
            }
        }
    }

    // ========== TAMBAH KAMAR ==========
    public static void tambahKamar(Scanner scanner) {
        try {
            System.out.println("\n1. Standard  2. Deluxe  3. Suite");
            System.out.print("Pilih tipe: ");
            int tipe = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Kode Kamar      : ");
            String kode = scanner.nextLine();
            System.out.print("Harga per Malam : ");
            double harga = scanner.nextDouble();
            System.out.print("Kapasitas       : ");
            int kapasitas = scanner.nextInt();
            scanner.nextLine();

            switch (tipe) {
                case 1 -> {
                    System.out.print("Fasilitas Dasar : ");
                    String fas = scanner.nextLine();
                    daftarKamar.add(new KamarStandar2(kode, harga, kapasitas, fas));
                }
                case 2 -> {
                    System.out.print("Fasilitas Premium : ");
                    String fas = scanner.nextLine();
                    System.out.print("Ada Sarapan? (true/false): ");
                    boolean sarapan = scanner.nextBoolean();
                    scanner.nextLine();
                    daftarKamar.add(new KamarDelux2(kode, harga, kapasitas, fas, sarapan));
                }
                case 3 -> {
                    System.out.print("Fasilitas VIP   : ");
                    String fas = scanner.nextLine();
                    System.out.print("Ada Butler? (true/false): ");
                    boolean butler = scanner.nextBoolean();
                    System.out.print("Luas Kamar (m2) : ");
                    int luas = scanner.nextInt();
                    scanner.nextLine();
                    daftarKamar.add(new Suite(kode, harga, kapasitas, fas, butler, luas));
                }
                default -> System.out.println("Tipe tidak valid!");
            }
            System.out.println("Kamar berhasil ditambahkan! (Total: " + daftarKamar.size() + ")");
        } catch (InputMismatchException e) {
            System.out.println("[ERROR] Input tidak sesuai format!");
            scanner.nextLine();
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // ========== TAMPILKAN SEMUA KAMAR ==========
    public static void tampilkanSemuaKamar() {
        if (daftarKamar.isEmpty()) {
            System.out.println("Belum ada kamar.");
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
}