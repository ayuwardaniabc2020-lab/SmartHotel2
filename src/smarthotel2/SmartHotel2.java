package smarthotel2;

import smarthotel2.model.Suite;
import smarthotel2.model.Kamar2;
import smarthotel2.model.KamarStandar2;
import smarthotel2.model.Hotel;
import smarthotel2.model.TransaksiReservasi;
import smarthotel2.model.KamarTidakDitemukanException;
import smarthotel2.model.Tamu;
import smarthotel2.model.KamarDelux2;

import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartHotel2 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;

        Hotel hotel = new Hotel("Smart Hotel Unila");
        hotel.bukaHotel();

        try {
            hotel.muatDataDariFile();
        } catch (Exception e) {
            System.out.println("Peringatan muat data: " + e.getMessage());
        }

        if (hotel.getJumlahKamar() == 0) {
            try {
                hotel.tambahKamar(new KamarStandar2("STD-101", 350000, 2, "AC, TV, WiFi"));
                hotel.tambahKamar(new KamarStandar2("STD-102", 375000, 2, "AC, TV, WiFi, Meja Kerja"));
                hotel.tambahKamar(new KamarDelux2("DLX-201", 650000, 3, "AC, TV 55\", Mini Bar, Bathtub", true));
                hotel.tambahKamar(new KamarDelux2("DLX-202", 700000, 3, "AC, Smart TV, Mini Bar, Jacuzzi", true));
                hotel.tambahKamar(new Suite("STE-301", 1500000, 4, "Living Room, Jacuzzi, Private Balcony", true, 85));
            } catch (Exception e) {
                System.out.println("Gagal membuat data awal: " + e.getMessage());
            }
            try {
                hotel.tambahTamu(new Tamu("T001", "Budi Santoso"));
                hotel.tambahTamu(new Tamu("T002", "Siti Aminah"));
                hotel.tambahTamu(new Tamu("T003", "Andi Wijaya"));
            } catch (Exception e) {
                System.out.println("Gagal menambah tamu awal: " + e.getMessage());
            }
        }

        System.out.println("\n==========================================");
        System.out.println("     SELAMAT DATANG DI SMART HOTEL");
        System.out.println("==========================================");

        while (isRunning) {
            System.out.println("\n========== MENU UTAMA ==========");
            System.out.println("1. Tambah Kamar Baru");
            System.out.println("2. Tampilkan Semua Kamar");
            System.out.println("3. Cari Kamar");
            System.out.println("4. Kelola Data Tamu");
            System.out.println("5. Reservasi");
            System.out.println("6. Baca Log Reservasi (File I/O Teks)");
            System.out.println("7. Simpan & Keluar");
            System.out.print("Pilih menu: ");

            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1 -> tambahKamar(scanner, hotel);
                    case 2 -> hotel.lihatSemuaKamar();
                    case 3 -> {
                        System.out.print("Masukkan Kode Kamar: ");
                        String kode = scanner.nextLine();
                        try {
                            hotel.cariKamar(kode);
                        } catch (KamarTidakDitemukanException e) {
                            System.out.println("Peringatan: " + e.getMessage());
                        }
                    }
                    case 4 -> kelolaTamu(scanner, hotel);
                    case 5 -> {
                        System.out.println("\n--- Sistem Reservasi ---");
                        System.out.print("Masukkan ID Tamu: ");
                        String idTamu = scanner.nextLine();
                        Tamu pemesan = hotel.getTamu(idTamu);

                        if (pemesan == null) {
                            System.out.println("Gagal: Tamu belum terdaftar!");
                        } else if (hotel.getJumlahKamar() == 0) {
                            System.out.println("Gagal: Belum ada kamar.");
                        } else {
                            hotel.lihatSemuaKamar();
                            System.out.print("Pilih Nomor Kamar: ");
                            int noKamar = scanner.nextInt() - 1;
                            scanner.nextLine();

                            if (noKamar >= 0 && noKamar < hotel.getJumlahKamar()) {
                                Kamar2 itemPesan = hotel.getKamarInt(noKamar);
                                TransaksiReservasi.prosesReservasi(pemesan, itemPesan);
                            } else {
                                System.out.println("Nomor kamar tidak valid!");
                            }
                        }
                    }
                    case 6 -> hotel.bacaLogReservasi();
                    case 7 -> {
                        System.out.println("Menyimpan data...");
                        try {
                            hotel.simpanDataKeFile();
                        } catch (Exception e) {
                            System.out.println("Gagal menyimpan: " + e.getMessage());
                        }
                        System.out.println("Terima kasih telah menggunakan Smart Hotel!");
                        isRunning = false;
                    }
                    default -> System.out.println("Pilihan tidak valid!");
                }

            } catch (InputMismatchException e) {
                System.out.println("[FATAL ERROR] Input tidak valid! Harus angka.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("[ERROR SISTEM] " + e.getMessage());
            }
        }
        scanner.close();
    }

    public static void tambahKamar(Scanner scanner, Hotel hotel) {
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
                    hotel.tambahKamar(new KamarStandar2(kode, harga, kapasitas, scanner.nextLine()));
                }
                case 2 -> {
                    System.out.print("Fasilitas Premium : ");
                    String fas = scanner.nextLine();
                    System.out.print("Ada Sarapan? (true/false): ");
                    boolean sarapan = scanner.nextBoolean();
                    scanner.nextLine();
                    hotel.tambahKamar(new KamarDelux2(kode, harga, kapasitas, fas, sarapan));
                }
                case 3 -> {
                    System.out.print("Fasilitas VIP   : ");
                    String fas = scanner.nextLine();
                    System.out.print("Ada Butler? (true/false): ");
                    boolean butler = scanner.nextBoolean();
                    System.out.print("Luas Kamar (m2) : ");
                    int luas = scanner.nextInt();
                    scanner.nextLine();
                    hotel.tambahKamar(new Suite(kode, harga, kapasitas, fas, butler, luas));
                }
                default -> System.out.println("Tipe tidak valid!");
            }
        } catch (InputMismatchException e) {
            System.out.println("[ERROR] Input tidak sesuai format!");
            scanner.nextLine();
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public static void kelolaTamu(Scanner scanner, Hotel hotel) {
        System.out.println("\n--- Kelola Data Tamu ---");
        System.out.println("1. Tambah Tamu");
        System.out.println("2. Cari Tamu");
        System.out.println("3. Lihat Semua");
        System.out.print("Pilih: ");
        int menu = scanner.nextInt();
        scanner.nextLine();

        if (menu == 1) {
            System.out.print("Masukkan ID Tamu: ");
            String id = scanner.nextLine();
            System.out.print("Masukkan Nama  : ");
            String nama = scanner.nextLine();
            try {
                hotel.tambahTamu(new Tamu(id, nama));
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        } else if (menu == 2) {
            System.out.print("Masukkan ID yang dicari: ");
            hotel.cariTamu(scanner.nextLine());
        } else if (menu == 3) {
            hotel.lihatSemuaTamu();
        }
    }
}