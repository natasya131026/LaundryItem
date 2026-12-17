package com.mycompany.laundryitemm;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * SMART LAUNDRY - Tugas Gabungan LKP 2-10
 *
 * Tambahan Modul 10 (Relasi Antar-Object):
 *   - Composition : Outlet membuat RuangCuci di dalam constructor-nya
 *   - Aggregation : ArrayList<Pesanan> dan HashMap<String, Pelanggan> dikelola class Outlet,
 *                   objeknya dibuat di sini (di luar Outlet) lalu dimasukkan lewat method
 *   - Association : TransaksiLaundry.prosesTransaksi(Pelanggan, Pesanan)
 */
public class LaundryItemm {
    // Class main tidak lagi menyimpan ArrayList/HashMap sendiri:
    // semua data didelegasikan ke objek Outlet
    private static Outlet outlet = new Outlet("Smart Laundry Pusat");
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        outlet.bukaOutlet();   // menampilkan komponen Composition (RuangCuci)

        // Modul 11: otomatis muat data dari file saat program dijalankan.
        // Kalau file belum ada (pertama kali), pakai data awal.
        if (!outlet.muatDataDariFile()) {
            isiDataAwal();
        }

        int pilihan = -1;
        try {
            do {
                // Semua logika (mulai dari input pilihan) berada di dalam blok try
                try {
                    tampilkanMenu();
                    pilihan = bacaInt("Pilih menu: ");

                    switch (pilihan) {
                        case 1: tambahOrder(); break;
                        case 2: outlet.lihatSemuaPesanan(); break;
                        case 3: menuCari(); break;
                        case 4: tampilkanTotalPendapatan(); break;
                        case 5: simulasiProses(); break;
                        case 6: menuLayananTambahan(); break;
                        case 7: menuStruk(); break;
                        case 8: menuPelanggan(); break;
                        case 9: outlet.infoOutlet(); break;
                        case 10: menuTransaksi(); break;
                        case 11: outlet.simpanDataKeFile(); break;
                        case 12: outlet.muatDataDariFile(); break;
                        case 13: outlet.bacaLogTransaksi(); break;
                        case 0:
                            // Modul 11: otomatis simpan sebelum keluar
                            outlet.simpanDataKeFile();
                            System.out.println("\nTerima kasih telah menggunakan Smart Laundry!");
                            break;
                        default: System.out.println("Pilihan tidak valid, coba lagi.");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("[Error Input] " + e.getMessage());
                } catch (DataTidakValidException e) {
                    System.out.println("[Error Validasi] " + e.getMessage());
                } catch (DataTidakDitemukanException e) {
                    System.out.println("[Error Pencarian] " + e.getMessage());
                }
            } while (pilihan != 0);
        } finally {
            // Selalu dijalankan, baik program selesai normal maupun karena error
            System.out.println("[finally] Scanner ditutup, program selesai.");
            input.close();
        }
    }

    // ================= DATA AWAL (6 order + 3 pelanggan) =================
    // AGGREGATION: objek dibuat DI LUAR Outlet, lalu dimasukkan lewat method Outlet
    private static void isiDataAwal() {
        try {
            outlet.tambahPesanan(new CuciReguler("Budi", "Kaos", 3.5));
            outlet.tambahPesanan(new CuciKering("Siti", "Jeans", 4.0, 60, 45));
            outlet.tambahPesanan(new CuciSetrika("Andi", "Kemeja", 2.5, "Lavender", true));
            outlet.tambahPesanan(new CuciSetrika("Dewi", "Seragam", 5.0, "Mawar", false));
            outlet.tambahPesanan(new CuciKering("Rina", "Handuk", 3.0, 70, 60));
            outlet.tambahPesanan(new CuciExpress("Tono", "Jas", 2.0, 6));

            outlet.tambahPelanggan(new Pelanggan("P001", "Budi", "081234567890"));
            outlet.tambahPelanggan(new Pelanggan("P002", "Siti", "082345678901"));
            outlet.tambahPelanggan(new Pelanggan("P003", "Andi", "083456789012"));
        } catch (DataTidakValidException e) {
            System.out.println("Gagal memuat data awal: " + e.getMessage());
        }
    }

    // ================= MENU =================
    private static void tampilkanMenu() {
        System.out.println("\n=====================================");
        System.out.println("        SMART LAUNDRY SYSTEM");
        System.out.println("=====================================");
        System.out.println("1. Tambah Order Baru");
        System.out.println("2. Tampilkan Semua Order");
        System.out.println("3. Cari Order");
        System.out.println("4. Total Pendapatan");
        System.out.println("5. Simulasi Proses Order (Dynamic Binding)");
        System.out.println("6. Layanan Tambahan (Antar / Rating)");
        System.out.println("7. Cetak Struk (Overloading)");
        System.out.println("8. Kelola Pelanggan");
        System.out.println("9. Info Outlet dan Ruang Cuci (Composition)");
        System.out.println("10. Proses Transaksi (Association)");
        System.out.println("11. Simpan Data ke File (Serialization)");
        System.out.println("12. Muat Data dari File (Deserialization)");
        System.out.println("13. Lihat Log Transaksi (File Teks)");
        System.out.println("0. Keluar");
        System.out.println("-------------------------------------");
    }

    // ================= 1. TAMBAH ORDER =================
    private static void tambahOrder() throws DataTidakValidException {
        System.out.println("\n--- Pilih Jenis Layanan ---");
        System.out.println("1. Cuci Reguler");
        System.out.println("2. Cuci Kering");
        System.out.println("3. Cuci Setrika");
        System.out.println("4. Cuci Express");
        int jenis = bacaInt("Pilih jenis (1-4): ");

        if (jenis < 1 || jenis > 4) {
            throw new DataTidakValidException("Jenis layanan harus 1 - 4!");
        }

        String nama = bacaString("Nama pelanggan : ");
        String pakaian = bacaString("Jenis pakaian  : ");
        double berat = bacaDouble("Berat (kg)     : ");

        Pesanan baru;   // referensi superclass
        switch (jenis) {
            case 2:
                int suhu = bacaInt("Suhu pengering (40-90 C)   : ");
                int durasi = bacaInt("Durasi pengering (10-120 mnt): ");
                baru = new CuciKering(nama, pakaian, berat, suhu, durasi);
                break;
            case 3:
                String pewangi = bacaString("Jenis pewangi : ");
                String lipat = bacaString("Dilipat rapi? (y/n): ");
                baru = new CuciSetrika(nama, pakaian, berat, pewangi, lipat.equalsIgnoreCase("y"));
                break;
            case 4:
                int target = bacaInt("Target selesai (3-12 jam): ");
                baru = new CuciExpress(nama, pakaian, berat, target);
                break;
            default:
                baru = new CuciReguler(nama, pakaian, berat);
        }

        outlet.tambahPesanan(baru);   // objek dibuat di sini, lalu dimasukkan ke Outlet
        System.out.println("Order berhasil ditambahkan! ID Order: " + baru.getIdOrder());
        TransaksiLaundry.catatLog("ORDER BARU | #" + baru.getIdOrder() + " " + baru.getJenisLayanan()
                + " | " + baru.getNamaPelanggan() + " | " + baru.getBeratKg() + " kg");
    }

    // ================= 3. PENCARIAN (overloading + try-catch-finally) =================
    private static void menuCari() {
        System.out.println("\n1. Cari berdasarkan Nama");
        System.out.println("2. Cari berdasarkan ID Order");
        int mode = bacaInt("Pilih: ");

        try {
            if (mode == 1) {
                outlet.cariPesanan(bacaString("Masukkan nama pelanggan: "));   // versi String
            } else if (mode == 2) {
                outlet.cariPesanan(bacaInt("Masukkan ID order: "));            // versi int
            } else {
                System.out.println("Pilihan tidak valid.");
            }
        } catch (DataTidakDitemukanException e) {
            System.out.println("[Pencarian Gagal] " + e.getMessage());
        } finally {
            System.out.println("[finally] Proses pencarian order selesai.");
        }
    }

    // ================= 4. TOTAL PENDAPATAN =================
    private static void tampilkanTotalPendapatan() {
        System.out.printf("%nTotal pendapatan dari %d order: Rp %,.0f%n",
                outlet.getJumlahPesanan(), outlet.hitungTotalPendapatan());
    }

    // ================= 5. SIMULASI PROSES (upcasting parameter) =================
    private static void simulasiProses() throws DataTidakDitemukanException {
        System.out.println("\n--- Simulasi Proses Order ---");
        System.out.println("1. Proses SEMUA order");
        System.out.println("2. Proses satu order berdasarkan ID");
        int mode = bacaInt("Pilih: ");

        if (mode == 1) {
            for (int i = 0; i < outlet.getJumlahPesanan(); i++) {
                prosesOrder(outlet.getPesanan(i));
            }
        } else if (mode == 2) {
            prosesOrder(outlet.cariPesananById(bacaInt("Masukkan ID order: ")));
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }

    private static void prosesOrder(Pesanan item) {
        System.out.println("\nOrder #" + item.getIdOrder() + " - " + item.getJenisLayanan());
        item.prosesLayanan();   // abstract method yang sudah di-override
        System.out.printf("   Estimasi selesai: %d jam | Biaya: Rp %,.0f%n",
                item.getEstimasiJam(), item.hitungBiaya());
    }

    // ================= 6. LAYANAN TAMBAHAN (interface + instanceof) =================
    private static void menuLayananTambahan() throws DataTidakDitemukanException {
        System.out.println("\n--- Layanan Tambahan ---");
        System.out.println("1. Antar ke rumah");
        System.out.println("2. Beri rating");
        int mode = bacaInt("Pilih: ");
        if (mode != 1 && mode != 2) {
            System.out.println("Pilihan tidak valid.");
            return;
        }

        Pesanan item = outlet.cariPesananById(bacaInt("Masukkan ID order: "));

        try {
            if (mode == 1) {
                if (item instanceof DapatDiantar) {
                    DapatDiantar pengantar = (DapatDiantar) item;   // downcasting
                    pengantar.antarKeRumah();
                } else {
                    System.out.println("Layanan " + item.getJenisLayanan()
                            + " tidak mendukung antar ke rumah (ambil sendiri di outlet).");
                }
            } else {
                if (item instanceof DapatDinilai) {
                    int nilai = bacaInt("Rating (1-5): ");
                    ((DapatDinilai) item).beriRating(nilai);
                } else {
                    System.out.println("Layanan " + item.getJenisLayanan()
                            + " belum mendukung pemberian rating.");
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }

    // ================= 7. STRUK (overloading cetakStruk) =================
    private static void menuStruk() throws DataTidakDitemukanException {
        Pesanan item = outlet.cariPesananById(bacaInt("Masukkan ID order: "));
        String pakaiDiskon = bacaString("Pakai diskon? (y/n): ");
        if (pakaiDiskon.equalsIgnoreCase("y")) {
            double diskon = bacaDouble("Diskon (%): ");
            try {
                cetakStruk(item, diskon);
            } catch (IllegalArgumentException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        } else {
            cetakStruk(item);
        }
    }

    private static void cetakStruk(Pesanan item) {
        System.out.println("\n========== STRUK #" + item.getIdOrder() + " ==========");
        System.out.println("Pelanggan : " + item.getNamaPelanggan());
        System.out.println("Layanan   : " + item.getJenisLayanan());
        System.out.printf("Berat     : %.1f kg%n", item.getBeratKg());
        System.out.printf("Total     : Rp %,.0f%n", item.hitungBiaya());
        System.out.println("=================================");
    }

    private static void cetakStruk(Pesanan item, double diskonPersen) {
        System.out.println("\n========== STRUK #" + item.getIdOrder() + " ==========");
        System.out.println("Pelanggan : " + item.getNamaPelanggan());
        System.out.println("Layanan   : " + item.getJenisLayanan());
        System.out.printf("Berat     : %.1f kg%n", item.getBeratKg());
        System.out.printf("Subtotal  : Rp %,.0f%n", item.hitungBiaya());
        System.out.printf("Diskon    : %.0f%%%n", diskonPersen);
        System.out.printf("Total     : Rp %,.0f%n", item.hitungBiaya(diskonPersen));
        System.out.println("=================================");
    }

    // ================= 8. KELOLA PELANGGAN (didelegasikan ke Outlet) =================
    private static void menuPelanggan() throws DataTidakValidException, DataTidakDitemukanException {
        System.out.println("\n--- Kelola Pelanggan ---");
        System.out.println("1. Tambah Pelanggan Baru");
        System.out.println("2. Cari Pelanggan");
        System.out.println("3. Tampilkan Semua Pelanggan");
        int opsi = bacaInt("Pilih: ");

        if (opsi == 1) {
            String id = bacaString("ID pelanggan (contoh P004): ");
            String nama = bacaString("Nama pelanggan          : ");
            String noHp = bacaString("No HP                    : ");
            outlet.tambahPelanggan(new Pelanggan(id, nama, noHp));
            System.out.println("Pelanggan berhasil ditambahkan! Total pelanggan: " + outlet.getJumlahPelanggan());
        } else if (opsi == 2) {
            Pelanggan p = outlet.cariPelanggan(bacaString("Masukkan ID pelanggan: "));
            outlet.tampilkanPelanggan(p);
        } else if (opsi == 3) {
            outlet.lihatSemuaPelanggan();
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }

    // ================= 10. TRANSAKSI (Association) =================
    private static void menuTransaksi() throws DataTidakValidException, DataTidakDitemukanException {
        System.out.println("\n--- Proses Transaksi Laundry ---");
        Pelanggan pelanggan = outlet.cariPelanggan(bacaString("Masukkan ID pelanggan: "));
        outlet.lihatSemuaPesanan();
        Pesanan pesanan = outlet.cariPesananById(bacaInt("Pilih ID order yang ditransaksikan: "));

        // ASSOCIATION: dua objek mandiri berinteraksi lewat parameter method
        TransaksiLaundry.prosesTransaksi(pelanggan, pesanan);
    }

    // ================= HELPER INPUT =================
    private static String bacaString(String pesan) {
        System.out.print(pesan);
        return input.nextLine();
    }

    // Input bukan angka: melempar InputMismatchException (ditangkap di main)
    private static int bacaInt(String pesan) {
        System.out.print(pesan);
        try {
            return Integer.parseInt(input.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new InputMismatchException("Input harus berupa angka bulat!");
        }
    }

    private static double bacaDouble(String pesan) {
        System.out.print(pesan);
        try {
            return Double.parseDouble(input.nextLine().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new InputMismatchException("Input harus berupa angka!");
        }
    }
}
