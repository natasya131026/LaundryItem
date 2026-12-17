package com.mycompany.laundryitemm;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * CLASS TRANSAKSI untuk relasi ASSOCIATION (Modul 10).
 * Pelanggan dan Pesanan adalah dua objek yang mandiri; keduanya hanya
 * berinteraksi sementara lewat parameter method prosesTransaksi().
 * TransaksiLaundry tidak menyimpan (memiliki) kedua objek tersebut.
 */
public class TransaksiLaundry {

    // Modul 11: nama file teks untuk riwayat aktivitas
    public static final String FILE_LOG = "log_transaksi.txt";

    /**
     * FILE I/O TEKS (menulis): menambahkan satu baris ke log_transaksi.txt.
     * FileWriter mode append (true) -> catatan lama tidak terhapus.
     */
    public static void catatLog(String aktivitas) {
        try {
            FileWriter pipaTulis = new FileWriter(FILE_LOG, true);
            String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            pipaTulis.write("[" + waktu + "] " + aktivitas + "\n");
            pipaTulis.close();   // wajib ditutup agar data tersimpan
        } catch (IOException e) {
            System.out.println("[Error File] Gagal menulis log: " + e.getMessage());
        }
    }

    public static void prosesTransaksi(Pelanggan pelanggan, Pesanan pesanan)
            throws DataTidakValidException {

        // Validasi: order harus atas nama pelanggan yang bertransaksi
        if (!pesanan.getNamaPelanggan().equalsIgnoreCase(pelanggan.getNama())) {
            throw new DataTidakValidException("Order #" + pesanan.getIdOrder() + " atas nama "
                    + pesanan.getNamaPelanggan() + ", bukan milik " + pelanggan.getNama() + "!");
        }

        System.out.println("\n========== TRANSAKSI LAUNDRY ==========");
        System.out.println("[1] Pelanggan : " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan()
                + "), HP " + pelanggan.getNoHp());
        System.out.println("[2] Order     : #" + pesanan.getIdOrder() + " - " + pesanan.getJenisLayanan()
                + ", " + pesanan.getJenisPakaian() + ", " + pesanan.getBeratKg() + " kg");

        System.out.print("[3] Proses    : ");
        pesanan.prosesLayanan();                       // abstract method yang di-override

        int estimasi = pesanan.getEstimasiJam();
        System.out.println("[4] Estimasi  : selesai dalam " + estimasi + " jam");
        System.out.printf("[5] Biaya     : Rp %,.0f%n", pesanan.hitungBiaya());

        // INSTANCEOF: cek apakah layanan ini mendukung antar ke rumah
        if (pesanan instanceof DapatDiantar) {
            System.out.print("[6] Pengantaran: ");
            ((DapatDiantar) pesanan).antarKeRumah();
        } else {
            System.out.println("[6] Pengantaran: " + pesanan.getJenisLayanan()
                    + " tidak mendukung antar, pelanggan mengambil sendiri di outlet.");
        }

        System.out.println("Status        : TRANSAKSI BERHASIL");
        catatLog("TRANSAKSI | Pelanggan " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan()
                + ") | Order #" + pesanan.getIdOrder() + " " + pesanan.getJenisLayanan()
                + " | Rp " + String.format("%,.0f", pesanan.hitungBiaya()));
        System.out.println("=======================================");
    }

    /**
     * Modul 14: versi String dari prosesTransaksi() agar hasilnya bisa ditampilkan
     * di Alert GUI. Memakai validasi dan pencatatan log yang sama.
     */
    public static String buatTransaksiTeks(Pelanggan pelanggan, Pesanan pesanan)
            throws DataTidakValidException {
        if (!pesanan.getNamaPelanggan().equalsIgnoreCase(pelanggan.getNama())) {
            throw new DataTidakValidException("Order #" + pesanan.getIdOrder() + " atas nama "
                    + pesanan.getNamaPelanggan() + ", bukan milik " + pelanggan.getNama() + "!");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Pelanggan : ").append(pelanggan.getNama()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        sb.append("Order     : #").append(pesanan.getIdOrder()).append(" - ").append(pesanan.getJenisLayanan()).append("\n");
        sb.append(String.format("Biaya     : Rp %,.0f%n", pesanan.hitungBiaya()));
        sb.append("Pengantaran: ").append(pesanan instanceof DapatDiantar
                ? "tersedia antar ke rumah" : "ambil sendiri di outlet");
        catatLog("TRANSAKSI | Pelanggan " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan()
                + ") | Order #" + pesanan.getIdOrder() + " " + pesanan.getJenisLayanan()
                + " | Rp " + String.format("%,.0f", pesanan.hitungBiaya()));
        return sb.toString();
    }
}
