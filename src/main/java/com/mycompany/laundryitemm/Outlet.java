package com.mycompany.laundryitemm;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * CLASS INDUK PENGELOLA SISTEM (Modul 10).
 *
 * COMPOSITION : ruangCuci dibuat (new) di dalam constructor Outlet.
 * AGGREGATION : daftarPesanan (ArrayList) dan dataPelanggan (HashMap) menampung objek
 *               yang dibuat DI LUAR Outlet, lalu dimasukkan lewat method tambahPesanan()
 *               dan tambahPelanggan(). Objek itu tetap bisa hidup walau Outlet dihapus.
 */
public class Outlet {
    private String namaOutlet;
    private RuangCuci ruangCuci;                        // COMPOSITION
    private ArrayList<Pesanan> daftarPesanan;           // AGGREGATION
    private HashMap<String, Pelanggan> dataPelanggan;   // AGGREGATION

    public Outlet(String namaOutlet) {
        this.namaOutlet = namaOutlet;
        // COMPOSITION: komponen dibuat secara internal, Main tidak tahu cara membuatnya
        this.ruangCuci = new RuangCuci("Ruang Cuci Utama", 8);
        this.daftarPesanan = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    // ================= GETTER =================
    public String getNamaOutlet() { return namaOutlet; }
    public RuangCuci getRuangCuci() { return ruangCuci; }
    public int getJumlahPesanan() { return daftarPesanan.size(); }
    public int getJumlahPelanggan() { return dataPelanggan.size(); }
    public Pesanan getPesanan(int index) { return daftarPesanan.get(index); }

    // ================= BUKA OUTLET + INFO (Composition) =================
    public void bukaOutlet() {
        System.out.println("\n=====================================");
        System.out.println("  OUTLET " + namaOutlet.toUpperCase() + " DIBUKA");
        System.out.println("=====================================");
        ruangCuci.bukaRuangan();
    }

    public void infoOutlet() {
        System.out.println("\n--- Informasi Outlet ---");
        System.out.println("Nama outlet            : " + namaOutlet);
        System.out.println("Komponen (Composition) : " + ruangCuci.getNamaRuangan()
                + " (" + ruangCuci.getJumlahMesin() + " mesin cuci), dibuat di dalam constructor Outlet");
        System.out.println("Order (Aggregation)    : " + daftarPesanan.size() + " order di ArrayList");
        System.out.println("Pelanggan (Aggregation): " + dataPelanggan.size() + " pelanggan di HashMap");
    }

    // ================= AGGREGATION: PESANAN (ArrayList) =================
    // Objek Pesanan dibuat di luar (Main), lalu disuntikkan ke sini
    public void tambahPesanan(Pesanan pesanan) throws DataTidakValidException {
        if (pesanan == null) {
            throw new DataTidakValidException("Pesanan tidak boleh kosong!");
        }
        daftarPesanan.add(pesanan);
    }

    public void lihatSemuaPesanan() {
        if (daftarPesanan.isEmpty()) {
            System.out.println("Belum ada data order.");
            return;
        }
        cetakHeader();
        for (int i = 0; i < daftarPesanan.size(); i++) {
            // DYNAMIC BINDING: yang dijalankan adalah method milik wujud asli objek
            daftarPesanan.get(i).tampilkanInfo();
        }
        cetakGaris();
        System.out.println("Jumlah order di ArrayList : " + daftarPesanan.size());
        System.out.println("Total order tercatat (static counter): " + Pesanan.getTotalOrder());
    }

    // OVERLOADING #1: cari berdasarkan nama
    public void cariPesanan(String nama) throws DataTidakDitemukanException {
        boolean ketemu = false;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getNamaPelanggan().toLowerCase().contains(nama.toLowerCase())) {
                if (!ketemu) cetakHeader();
                daftarPesanan.get(i).tampilkanInfo();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new DataTidakDitemukanException("Order atas nama \"" + nama + "\" tidak ditemukan!");
        }
        cetakGaris();
    }

    // OVERLOADING #2: cari berdasarkan ID order
    public void cariPesanan(int id) throws DataTidakDitemukanException {
        Pesanan item = cariPesananById(id);
        cetakHeader();
        item.tampilkanInfo();
        cetakGaris();
    }

    public Pesanan cariPesananById(int id) throws DataTidakDitemukanException {
        for (int i = 0; i < daftarPesanan.size(); i++) {
            if (daftarPesanan.get(i).getIdOrder() == id) return daftarPesanan.get(i);
        }
        throw new DataTidakDitemukanException("Order dengan ID " + id + " tidak ditemukan!");
    }

    public double hitungTotalPendapatan() {
        double total = 0;
        for (int i = 0; i < daftarPesanan.size(); i++) {
            total += daftarPesanan.get(i).hitungBiaya();
        }
        return total;
    }

    // ================= AGGREGATION: PELANGGAN (HashMap) =================
    // Objek Pelanggan dibuat di luar (Main), lalu disuntikkan ke sini
    public void tambahPelanggan(Pelanggan pelanggan) throws DataTidakValidException {
        if (pelanggan == null) {
            throw new DataTidakValidException("Pelanggan tidak boleh kosong!");
        }
        if (dataPelanggan.containsKey(pelanggan.getIdPelanggan())) {
            throw new DataTidakValidException("ID pelanggan " + pelanggan.getIdPelanggan() + " sudah terdaftar!");
        }
        dataPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
    }

    public Pelanggan cariPelanggan(String id) throws DataTidakDitemukanException {
        String kunci = id.trim().toUpperCase();
        if (dataPelanggan.containsKey(kunci)) {
            return dataPelanggan.get(kunci);
        }
        throw new DataTidakDitemukanException("Pelanggan dengan ID \"" + kunci + "\" tidak ditemukan!");
    }

    public void tampilkanPelanggan(Pelanggan pelanggan) {
        cetakHeaderPelanggan();
        pelanggan.tampilkanInfo();
        cetakGarisPelanggan();
    }

    public void lihatSemuaPelanggan() {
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
    }

    // ================= CETAK TABEL =================
    private void cetakHeader() {
        cetakGaris();
        System.out.printf("| %-3s | %-12s | %-16s | %-10s | %6s | %-12s | %-28s |%n",
                "ID", "Pelanggan", "Layanan", "Pakaian", "Berat", "Biaya", "Detail");
        cetakGaris();
    }

    private void cetakGaris() {
        System.out.println("+-----+--------------+------------------+------------+--------+--------------+------------------------------+");
    }

    private void cetakHeaderPelanggan() {
        cetakGarisPelanggan();
        System.out.printf("| %-6s | %-14s | %-15s |%n", "ID", "Nama", "No HP");
        cetakGarisPelanggan();
    }

    private void cetakGarisPelanggan() {
        System.out.println("+--------+----------------+-----------------+");
    }
}
