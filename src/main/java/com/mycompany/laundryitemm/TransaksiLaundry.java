package com.mycompany.laundryitemm;

/**
 * CLASS TRANSAKSI untuk relasi ASSOCIATION (Modul 10).
 * Pelanggan dan Pesanan adalah dua objek yang mandiri; keduanya hanya
 * berinteraksi sementara lewat parameter method prosesTransaksi().
 * TransaksiLaundry tidak menyimpan (memiliki) kedua objek tersebut.
 */
public class TransaksiLaundry {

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
        System.out.println("=======================================");
    }
}
