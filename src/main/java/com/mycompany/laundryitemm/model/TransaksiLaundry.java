package com.mycompany.laundryitemm.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * CLASS TRANSAKSI untuk relasi ASSOCIATION (Modul 10).
 * Pelanggan dan Pesanan adalah dua objek yang mandiri; keduanya hanya berinteraksi
 * sementara lewat parameter method. TransaksiLaundry tidak menyimpan (memiliki) kedua objek tersebut.
 * Class ini juga menulis log aktivitas ke file teks (Modul 11).
 */
public final class TransaksiLaundry {

    /** Nama berkas log bawaan. */
    public static final String FILE_LOG = "log_transaksi.txt";
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private TransaksiLaundry() { }

    /**
     * FILE I/O TEKS (menulis): menambahkan satu baris ke berkas log.
     * Mode append (true) sehingga catatan lama tidak terhapus; berkas ditutup otomatis (try-with-resources).
     *
     * @param fileLog   nama/path berkas log
     * @param aktivitas teks aktivitas yang dicatat
     * @throws IOException jika berkas tidak dapat ditulis
     */
    public static void catatLog(String fileLog, String aktivitas) throws IOException {
        String waktu = LocalDateTime.now().format(FORMAT_WAKTU);
        try (FileWriter penulis = new FileWriter(fileLog, true)) {
            penulis.write("[" + waktu + "] " + aktivitas + System.lineSeparator());
        }
    }

    /**
     * Memvalidasi kepemilikan order lalu menyusun ringkasan transaksi.
     *
     * @param pelanggan pelanggan yang bertransaksi
     * @param pesanan   order yang ditransaksikan
     * @return ringkasan transaksi dalam bentuk teks
     * @throws DataTidakValidException jika order bukan atas nama pelanggan tersebut
     */
    public static String buatTransaksiTeks(Pelanggan pelanggan, Pesanan pesanan)
            throws DataTidakValidException {
        if (!pesanan.getNamaPelanggan().equalsIgnoreCase(pelanggan.getNama())) {
            throw new DataTidakValidException("Order #" + pesanan.getIdOrder() + " atas nama "
                    + pesanan.getNamaPelanggan() + ", bukan milik " + pelanggan.getNama() + "!");
        }
        return "Pelanggan : " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan() + ")\n"
                + "Order     : #" + pesanan.getIdOrder() + " - " + pesanan.getJenisLayanan().getLabel() + "\n"
                + String.format("Biaya     : Rp %,.0f%n", pesanan.hitungBiaya())
                + "Pengantaran: " + (pesanan instanceof DapatDiantar
                        ? "tersedia antar ke rumah" : "ambil sendiri di outlet");
    }

    /**
     * @param pelanggan pelanggan yang bertransaksi
     * @param pesanan   order yang ditransaksikan
     * @return satu baris teks untuk dicatat di berkas log
     */
    public static String buatBarisLog(Pelanggan pelanggan, Pesanan pesanan) {
        return "TRANSAKSI | Pelanggan " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan()
                + ") | Order #" + pesanan.getIdOrder() + " " + pesanan.getJenisLayanan().getLabel()
                + String.format(" | Rp %,.0f", pesanan.hitungBiaya());
    }
}
