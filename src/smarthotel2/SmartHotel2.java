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
        daftarKamar[jumlahKamar++] = new KamarDelux2("DLX-201", 650000, 3, "AC, TV 55 inch, Mini Bar, Bathtub", true);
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
            System.out.println("4. Keluar");
            System.out.print("Pilih menu: ");

            int pilihan = scanner.nextInt();
            scanner.nextLine();

            switch (pilihan) {
                case 1:
                    tambahKamar(scanner);
                    break;
                case 2:
                    tampilkanSemuaKamar();
                    break;
                case 3:
                    menuPencarian(scanner);
                    break;
                case 4:
                    isRunning = false;
                    System.out.println("\nTerima kasih telah menggunakan Smart Hotel!");
                    System.out.println("Total kamar yang pernah dibuat: " + Kamar2.totalKamarDibuat);
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
        scanner.close();
    }

    public static void tambahKamar(Scanner scanner) {
        if (jumlahKamar >= daftarKamar.length) {
            System.out.println("Kapasitas hotel penuh!");
            return;
        }

        System.out.println("\n--- Pilih Tipe Kamar ---");
        System.out.println("1. Kamar Standard");
        System.out.println("2. Kamar Deluxe");
        System.out.println("3. Suite");
        System.out.print("Pilihan: ");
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
            case 1:
                System.out.print("Fasilitas Dasar : ");
                String fasStandard = scanner.nextLine();
                daftarKamar[jumlahKamar++] = new KamarStandar2(kode, harga, kapasitas, fasStandard);
                System.out.println("Kamar Standard berhasil ditambahkan!");
                break;
            case 2:
                System.out.print("Fasilitas Premium : ");
                String fasDeluxe = scanner.nextLine();
                System.out.print("Ada Sarapan? (true/false): ");
                boolean sarapan = scanner.nextBoolean();
                scanner.nextLine();
                daftarKamar[jumlahKamar++] = new KamarDelux2(kode, harga, kapasitas, fasDeluxe, sarapan);
                System.out.println("Kamar Deluxe berhasil ditambahkan!");
                break;
            case 3:
                System.out.print("Fasilitas VIP   : ");
                String fasSuite = scanner.nextLine();
                System.out.print("Ada Butler? (true/false): ");
                boolean butler = scanner.nextBoolean();
                System.out.print("Luas Kamar (m2) : ");
                int luas = scanner.nextInt();
                scanner.nextLine();
                daftarKamar[jumlahKamar++] = new Suite(kode, harga, kapasitas, fasSuite, butler, luas);
                System.out.println("Suite berhasil ditambahkan!");
                break;
            default:
                System.out.println("Tipe tidak valid!");
        }
    }

    public static void tampilkanSemuaKamar() {
        if (jumlahKamar == 0) {
            System.out.println("Belum ada kamar terdaftar.");
            return;
        }

        System.out.println("\n========== DAFTAR SEMUA KAMAR ==========");
        for (int i = 0; i < jumlahKamar; i++) {
            System.out.println("\n--- Kamar ke-" + (i + 1) + " ---");
            daftarKamar[i].tampilkanInfo();
        }
        System.out.println("\nTotal kamar terdaftar: " + jumlahKamar);
    }

    public static void cariKamar(String kode) {
        boolean ditemukan = false;
        for (int i = 0; i < jumlahKamar; i++) {
            if (daftarKamar[i].getKodeKamar().equalsIgnoreCase(kode)) {
                System.out.println("\n--- Hasil Pencarian ---");
                daftarKamar[i].tampilkanInfo();
                ditemukan = true;
                break;
            }
        }
        if (!ditemukan) {
            System.out.println("Kamar dengan kode " + kode + " tidak ditemukan.");
        }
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
        if (!ada) {
            System.out.println("Tidak ada kamar bertipe " + tipe);
        }
    }

    public static void menuPencarian(Scanner scanner) {
        System.out.println("\n--- Menu Pencarian / Aksi ---");
        System.out.println("1. Cari berdasarkan Kode Kamar");
        System.out.println("2. Cari berdasarkan Tipe Kamar");
        System.out.println("3. Hitung Total Biaya Menginap");
        System.out.print("Pilihan: ");
        int pilih = scanner.nextInt();
        scanner.nextLine();

        switch (pilih) {
            case 1:
                System.out.print("Masukkan Kode Kamar: ");
                String kode = scanner.nextLine();
                cariKamar(kode);
                break;
            case 2:
                System.out.print("Masukkan Tipe (Standard/Deluxe/Suite): ");
                String tipe = scanner.nextLine();
                cariKamar(tipe, true);
                break;
            case 3:
                System.out.print("Masukkan Kode Kamar: ");
                String kodeHitung = scanner.nextLine();
                System.out.print("Jumlah Malam: ");
                int malam = scanner.nextInt();
                scanner.nextLine();

                boolean ketemu = false;
                for (int i = 0; i < jumlahKamar; i++) {
                    if (daftarKamar[i].getKodeKamar().equalsIgnoreCase(kodeHitung)) {
                        double total = daftarKamar[i].hitungTotal(malam);
                        System.out.println("\n--- Perhitungan Biaya ---");
                        daftarKamar[i].tampilkanInfo();
                        System.out.printf("Jumlah Malam : %d%n", malam);
                        System.out.printf("Total Biaya  : Rp %,.0f%n", total);
                        ketemu = true;
                        break;
                    }
                }
                if (!ketemu) {
                    System.out.println("Kamar tidak ditemukan.");
                }
                break;
            default:
                System.out.println("Pilihan tidak valid!");
        }
    }
}