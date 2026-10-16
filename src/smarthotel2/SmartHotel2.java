package smarthotel2;

import java.util.Scanner;

public class SmartHotel2 {

    static Kamar2[] daftarKamar = new Kamar2[20];
    static int jumlahKamar = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;

        // Data awal
        daftarKamar[jumlahKamar++] = new KamarStandar2("STD-101", 350000, 2, "AC, TV, WiFi");
        daftarKamar[jumlahKamar++] = new KamarStandar2("STD-102", 375000, 2, "AC, TV, WiFi, Meja Kerja");
        daftarKamar[jumlahKamar++] = new KamarDelux2("DLX-201", 650000, 3, "AC, TV 55\", Mini Bar, Bathtub", true);
        daftarKamar[jumlahKamar++] = new KamarDelux2("DLX-202", 700000, 3, "AC, Smart TV, Mini Bar, Jacuzzi", true);
        daftarKamar[jumlahKamar++] = new Suite("STE-301", 1500000, 4, "Living Room, Jacuzzi, Private Balcony", true, 85);

        System.out.println("==========================================");
        System.out.println("     SELAMAT DATANG DI SMART HOTEL");
        System.out.println("==========================================");

        while (isRunning) {
            System.out.println("\n========== MENU UTAMA ==========");
            System.out.println("1. Tambah Kamar Baru");
            System.out.println("2. Tampilkan Semua Kamar");
            System.out.println("3. Cari Kamar / Hitung Total Biaya");
            System.out.println("4. Simulasi Proses (Dynamic Binding)");
            System.out.println("5. Reservasi & Rating (Interface)");
            System.out.println("6. Keluar");
            System.out.print("Pilih menu: ");

            int pilihan = scanner.nextInt();
            scanner.nextLine();

            switch (pilihan) {
                case 1 -> tambahKamar(scanner);
                case 2 -> tampilkanSemuaKamar();
                case 3 -> menuPencarian(scanner);
                case 4 -> simulasiProses(scanner);
                case 5 -> menuInterface(scanner);
                case 6 -> {
                    isRunning = false;
                    System.out.println("\nTerima kasih telah menggunakan Smart Hotel!");
                    System.out.println("Total kamar yang pernah dibuat: " + Kamar2.totalKamarDibuat);
                }
                default -> System.out.println("Pilihan tidak valid!");
            }
        }
        scanner.close();
    }

    // Dynamic Binding (Modul 6)
    public static void prosesKamar(Kamar2 kamar) {
        System.out.println("\n--- Proses Dynamic Binding ---");
        kamar.tampilkanInfo();
        kamar.infoFasilitasKhusus();
        System.out.printf("Estimasi 2 malam : Rp %,.0f%n", kamar.hitungTotal(2));
    }

    public static void simulasiProses(Scanner scanner) {
        if (jumlahKamar == 0) {
            System.out.println("Belum ada kamar.");
            return;
        }
        System.out.print("Masukkan nomor kamar (1-" + jumlahKamar + "): ");
        int idx = scanner.nextInt() - 1;
        scanner.nextLine();

        if (idx >= 0 && idx < jumlahKamar) {
            prosesKamar(daftarKamar[idx]);
        } else {
            System.out.println("Nomor tidak valid.");
        }
    }

    // Interface + instanceof (Modul 7)
    public static void menuInterface(Scanner scanner) {
        System.out.println("\n--- Menu Interface ---");
        System.out.println("1. Lakukan Reservasi");
        System.out.println("2. Beri Rating");
        System.out.print("Pilihan: ");
        int pilih = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Masukkan nomor kamar (1-" + jumlahKamar + "): ");
        int idx = scanner.nextInt() - 1;
        scanner.nextLine();

        if (idx < 0 || idx >= jumlahKamar) {
            System.out.println("Nomor tidak valid.");
            return;
        }

        Kamar2 k = daftarKamar[idx];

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

    // Method Overloading
    public static void cariKamar(String kode) {
        boolean ditemukan = false;
        for (int i = 0; i < jumlahKamar; i++) {
            if (daftarKamar[i].getKodeKamar().equalsIgnoreCase(kode)) {
                daftarKamar[i].tampilkanInfo();
                ditemukan = true;
                break;
            }
        }
        if (!ditemukan) System.out.println("Kamar tidak ditemukan.");
    }

    public static void cariKamar(String tipe, boolean tampilkanSemua) {
        System.out.println("\n--- Kamar Tipe: " + tipe + " ---");
        boolean ada = false;
        for (int i = 0; i < jumlahKamar; i++) {
            if (daftarKamar[i].getTipe().equalsIgnoreCase(tipe)) {
                daftarKamar[i].tampilkanInfo();
                System.out.println();
                ada = true;
            }
        }
        if (!ada) System.out.println("Tidak ada kamar bertipe " + tipe);
    }

    public static void tambahKamar(Scanner scanner) {
        if (jumlahKamar >= daftarKamar.length) {
            System.out.println("Kapasitas penuh!");
            return;
        }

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
                daftarKamar[jumlahKamar++] = new KamarStandar2(kode, harga, kapasitas, fas);
            }
            case 2 -> {
                System.out.print("Fasilitas Premium : ");
                String fas = scanner.nextLine();
                System.out.print("Ada Sarapan? (true/false): ");
                boolean sarapan = scanner.nextBoolean();
                scanner.nextLine();
                daftarKamar[jumlahKamar++] = new KamarDelux2(kode, harga, kapasitas, fas, sarapan);
            }
            case 3 -> {
                System.out.print("Fasilitas VIP   : ");
                String fas = scanner.nextLine();
                System.out.print("Ada Butler? (true/false): ");
                boolean butler = scanner.nextBoolean();
                System.out.print("Luas Kamar (m2) : ");
                int luas = scanner.nextInt();
                scanner.nextLine();
                daftarKamar[jumlahKamar++] = new Suite(kode, harga, kapasitas, fas, butler, luas);
            }
            default -> System.out.println("Tipe tidak valid!");
        }
        System.out.println("Kamar berhasil ditambahkan!");
    }

    public static void tampilkanSemuaKamar() {
        if (jumlahKamar == 0) {
            System.out.println("Belum ada kamar.");
            return;
        }
        System.out.println("\n========== DAFTAR SEMUA KAMAR ==========");
        for (int i = 0; i < jumlahKamar; i++) {
            System.out.println("\n--- Kamar ke-" + (i + 1) + " ---");
            daftarKamar[i].tampilkanInfo();
            daftarKamar[i].infoFasilitasKhusus();
        }
        System.out.println("\nTotal kamar: " + jumlahKamar);
    }

    public static void menuPencarian(Scanner scanner) {
        System.out.println("\n1. Cari Kode  2. Cari Tipe  3. Hitung Biaya");
        System.out.print("Pilihan: ");
        int pilih = scanner.nextInt();
        scanner.nextLine();

        switch (pilih) {
            case 1 -> {
                System.out.print("Kode Kamar: ");
                cariKamar(scanner.nextLine());
            }
            case 2 -> {
                System.out.print("Tipe (Standard/Deluxe/Suite): ");
                cariKamar(scanner.nextLine(), true);
            }
            case 3 -> {
                System.out.print("Kode Kamar: ");
                String kode = scanner.nextLine();
                System.out.print("Jumlah Malam: ");
                int malam = scanner.nextInt();
                scanner.nextLine();
                for (int i = 0; i < jumlahKamar; i++) {
                    if (daftarKamar[i].getKodeKamar().equalsIgnoreCase(kode)) {
                        System.out.printf("Total Biaya: Rp %,.0f%n", daftarKamar[i].hitungTotal(malam));
                        return;
                    }
                }
                System.out.println("Kamar tidak ditemukan.");
            }
        }
    }
}