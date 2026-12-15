package com.mycompany.laundryitemm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * SMART LAUNDRY - Tugas Gabungan LKP 2-9
 *
 * Tambahan Modul 9:
 *   - Exception Handling: custom exception (DataTidakValidException, DataTidakDitemukanException),
 *     throw / throws, try-catch-finally
 *   - Collection Framework: ArrayList<Pesanan> menggantikan array biasa,
 *     HashMap<String, Pelanggan> untuk data pelanggan (menu 8)
 */
public class LaundryItemm {
    // ARRAYLIST bertipe SUPERCLASS: ukuran dinamis, menampung semua jenis subclass
    private static ArrayList<Pesanan> daftar = new ArrayList<>();
    // HASHMAP: Key = ID pelanggan (unik), Value = objek Pelanggan
    private static HashMap<String, Pelanggan> dataPelanggan = new HashMap<>();
    private static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        isiDataAwal();

        int pilihan = -1;
        try {
            do {
                // Semua logika (mulai dari input pilihan) berada di dalam blok try
                try {
                    tampilkanMenu();
                    pilihan = bacaInt("Pilih menu: ");

                    switch (pilihan) {
                        case 1: tambahOrder(); break;
                        case 2: tampilkanSemua(); break;
                        case 3: menuCari(); break;
                        case 4: tampilkanTotalPendapatan(); break;
                        case 5: simulasiProses(); break;
                        case 6: menuLayananTambahan(); break;
                        case 7: menuStruk(); break;
                        case 8: menuPelanggan(); break;
                        case 0: System.out.println("\nTerima kasih telah menggunakan Smart Laundry!"); break;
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

    // ================= DATA AWAL (6 order di ArrayList + 3 pelanggan di HashMap) =================
    private static void isiDataAwal() {
        try {
            // UPCASTING: objek subclass disimpan di ArrayList bertipe superclass
            daftar.add(new CuciReguler("Budi", "Kaos", 3.5));
            daftar.add(new CuciKering("Siti", "Jeans", 4.0, 60, 45));
            daftar.add(new CuciSetrika("Andi", "Kemeja", 2.5, "Lavender", true));
            daftar.add(new CuciSetrika("Dewi", "Seragam", 5.0, "Mawar", false));
            daftar.add(new CuciKering("Rina", "Handuk", 3.0, 70, 60));
            daftar.add(new CuciExpress("Tono", "Jas", 2.0, 6));

            // HashMap: put(key, value)
            Pelanggan p1 = new Pelanggan("P001", "Budi", "081234567890");
            Pelanggan p2 = new Pelanggan("P002", "Siti", "082345678901");
            Pelanggan p3 = new Pelanggan("P003", "Andi", "083456789012");
            dataPelanggan.put(p1.getIdPelanggan(), p1);
            dataPelanggan.put(p2.getIdPelanggan(), p2);
            dataPelanggan.put(p3.getIdPelanggan(), p3);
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
        System.out.println("8. Kelola Pelanggan (HashMap)");
        System.out.println("0. Keluar");
        System.out.println("-------------------------------------");
    }

    // ================= 1. TAMBAH ORDER =================
    // "throws": error validasi dari constructor tidak ditangani di sini,
    // tetapi dilempar ke method pemanggil (main) yang memakai try-catch.
    private static void tambahOrder() throws DataTidakValidException {
        System.out.println("\n--- Pilih Jenis Layanan ---");
        System.out.println("1. Cuci Reguler");
        System.out.println("2. Cuci Kering");
        System.out.println("3. Cuci Setrika");
        System.out.println("4. Cuci Express");
        int jenis = bacaInt("Pilih jenis (1-4): ");

        if (jenis < 1 || jenis > 4) {
            // "throw": melempar exception buatan sendiri secara sengaja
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

        daftar.add(baru);   // ArrayList: ukuran bertambah otomatis
        System.out.println("Order berhasil ditambahkan! ID Order: " + baru.getIdOrder());
    }

    // ================= 2. TAMPILKAN SEMUA (dynamic binding) =================
    private static void tampilkanSemua() {
        if (daftar.isEmpty()) {
            System.out.println("Belum ada data order.");
            return;
        }
        cetakHeader();
        for (int i = 0; i < daftar.size(); i++) {
            // DYNAMIC BINDING: tipe referensi Pesanan, tapi yang dijalankan
            // adalah getJenisLayanan(), getDetail(), hitungBiaya() milik wujud asli objek
            daftar.get(i).tampilkanInfo();
        }
        cetakGaris();
        System.out.println("Jumlah order di ArrayList : " + daftar.size());
        System.out.println("Total order tercatat (static counter): " + Pesanan.getTotalOrder());
    }

    // ================= 3. PENCARIAN (overloading + try-catch-finally) =================
    private static void menuCari() {
        System.out.println("\n1. Cari berdasarkan Nama");
        System.out.println("2. Cari berdasarkan ID Order");
        int mode = bacaInt("Pilih: ");

        try {
            if (mode == 1) {
                cariOrder(bacaString("Masukkan nama pelanggan: "));   // memanggil versi String
            } else if (mode == 2) {
                cariOrder(bacaInt("Masukkan ID order: "));            // memanggil versi int
            } else {
                System.out.println("Pilihan tidak valid.");
            }
        } catch (DataTidakDitemukanException e) {
            // Menangkap custom exception, program tetap berjalan
            System.out.println("[Pencarian Gagal] " + e.getMessage());
        } finally {
            // Selalu dieksekusi, data ditemukan ataupun tidak
            System.out.println("[finally] Proses pencarian order selesai.");
        }
    }

    // OVERLOADING #1: parameter String
    private static void cariOrder(String nama) throws DataTidakDitemukanException {
        boolean ketemu = false;
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getNamaPelanggan().toLowerCase().contains(nama.toLowerCase())) {
                if (!ketemu) cetakHeader();
                daftar.get(i).tampilkanInfo();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new DataTidakDitemukanException("Order atas nama \"" + nama + "\" tidak ditemukan!");
        }
        cetakGaris();
    }

    // OVERLOADING #2: parameter int
    private static void cariOrder(int id) throws DataTidakDitemukanException {
        Pesanan item = cariById(id);   // melempar exception jika tidak ada
        cetakHeader();
        item.tampilkanInfo();
        cetakGaris();
    }

    // ================= 4. TOTAL PENDAPATAN =================
    private static void tampilkanTotalPendapatan() {
        double total = 0;
        for (int i = 0; i < daftar.size(); i++) {
            total += daftar.get(i).hitungBiaya();
        }
        System.out.printf("%nTotal pendapatan dari %d order: Rp %,.0f%n", daftar.size(), total);
    }

    // ================= 5. SIMULASI PROSES (Modul 6: upcasting parameter) =================
    private static void simulasiProses() throws DataTidakDitemukanException {
        System.out.println("\n--- Simulasi Proses Order ---");
        System.out.println("1. Proses SEMUA order (looping ArrayList superclass)");
        System.out.println("2. Proses satu order berdasarkan ID");
        int mode = bacaInt("Pilih: ");

        if (mode == 1) {
            for (int i = 0; i < daftar.size(); i++) {
                prosesOrder(daftar.get(i));
            }
        } else if (mode == 2) {
            prosesOrder(cariById(bacaInt("Masukkan ID order: ")));
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }

    /**
     * Parameter bertipe SUPERCLASS: menerima objek subclass mana pun (UPCASTING).
     * item.prosesLayanan() dipilih saat RUNTIME sesuai wujud asli objek (DYNAMIC BINDING).
     */
    private static void prosesOrder(Pesanan item) {
        System.out.println("\nOrder #" + item.getIdOrder() + " - " + item.getJenisLayanan());
        item.prosesLayanan();   // abstract method yang sudah di-override
        System.out.printf("   Estimasi selesai: %d jam | Biaya: Rp %,.0f%n",
                item.getEstimasiJam(), item.hitungBiaya());
    }

    // ================= 6. LAYANAN TAMBAHAN (Modul 7: interface + instanceof) =================
    private static void menuLayananTambahan() throws DataTidakDitemukanException {
        System.out.println("\n--- Layanan Tambahan ---");
        System.out.println("1. Antar ke rumah");
        System.out.println("2. Beri rating");
        int mode = bacaInt("Pilih: ");
        if (mode != 1 && mode != 2) {
            System.out.println("Pilihan tidak valid.");
            return;
        }

        Pesanan item = cariById(bacaInt("Masukkan ID order: "));

        try {
            if (mode == 1) {
                // INSTANCEOF: cek dulu apakah objek menyetujui kontrak DapatDiantar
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
        Pesanan item = cariById(bacaInt("Masukkan ID order: "));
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

    // OVERLOADING (compile-time polymorphism) #1: tanpa diskon
    private static void cetakStruk(Pesanan item) {
        System.out.println("\n========== STRUK #" + item.getIdOrder() + " ==========");
        System.out.println("Pelanggan : " + item.getNamaPelanggan());
        System.out.println("Layanan   : " + item.getJenisLayanan());
        System.out.printf("Berat     : %.1f kg%n", item.getBeratKg());
        System.out.printf("Total     : Rp %,.0f%n", item.hitungBiaya());
        System.out.println("=================================");
    }

    // OVERLOADING (compile-time polymorphism) #2: dengan diskon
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

    // ================= 8. KELOLA PELANGGAN (HashMap) =================
    private static void menuPelanggan() throws DataTidakValidException, DataTidakDitemukanException {
        System.out.println("\n--- Kelola Pelanggan (HashMap) ---");
        System.out.println("1. Tambah Pelanggan Baru");
        System.out.println("2. Cari Pelanggan (berdasarkan ID)");
        System.out.println("3. Tampilkan Semua Pelanggan");
        int opsi = bacaInt("Pilih: ");

        if (opsi == 1) {
            String id = bacaString("ID pelanggan (contoh P004): ");
            String nama = bacaString("Nama pelanggan          : ");
            String noHp = bacaString("No HP                    : ");

            Pelanggan baru = new Pelanggan(id, nama, noHp);   // bisa melempar DataTidakValidException
            if (dataPelanggan.containsKey(baru.getIdPelanggan())) {
                throw new DataTidakValidException("ID pelanggan " + baru.getIdPelanggan() + " sudah terdaftar!");
            }
            dataPelanggan.put(baru.getIdPelanggan(), baru);
            System.out.println("Pelanggan berhasil ditambahkan! Total pelanggan: " + dataPelanggan.size());
        } else if (opsi == 2) {
            String id = bacaString("Masukkan ID pelanggan: ").trim().toUpperCase();
            if (dataPelanggan.containsKey(id)) {
                Pelanggan p = dataPelanggan.get(id);
                cetakHeaderPelanggan();
                p.tampilkanInfo();
                cetakGarisPelanggan();
            } else {
                throw new DataTidakDitemukanException("Pelanggan dengan ID \"" + id + "\" tidak ditemukan!");
            }
        } else if (opsi == 3) {
            if (dataPelanggan.isEmpty()) {
                System.out.println("Belum ada data pelanggan.");
                return;
            }
            System.out.println("Jumlah pelanggan terdaftar: " + dataPelanggan.size());
            cetakHeaderPelanggan();
            for (String kunci : dataPelanggan.keySet()) {
                dataPelanggan.get(kunci).tampilkanInfo();
            }
            cetakGarisPelanggan();
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }

    // ================= HELPER =================
    // Melempar exception jika order tidak ditemukan (bukan mengembalikan null)
    private static Pesanan cariById(int id) throws DataTidakDitemukanException {
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getIdOrder() == id) return daftar.get(i);
        }
        throw new DataTidakDitemukanException("Order dengan ID " + id + " tidak ditemukan!");
    }

    private static void cetakHeader() {
        cetakGaris();
        System.out.printf("| %-3s | %-12s | %-16s | %-10s | %6s | %-12s | %-28s |%n",
                "ID", "Pelanggan", "Layanan", "Pakaian", "Berat", "Biaya", "Detail");
        cetakGaris();
    }

    private static void cetakGaris() {
        System.out.println("+-----+--------------+------------------+------------+--------+--------------+------------------------------+");
    }

    private static void cetakHeaderPelanggan() {
        cetakGarisPelanggan();
        System.out.printf("| %-6s | %-14s | %-15s |%n", "ID", "Nama", "No HP");
        cetakGarisPelanggan();
    }

    private static void cetakGarisPelanggan() {
        System.out.println("+--------+----------------+-----------------+");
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
