package com.mycompany.laundryitemm;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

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

    // ================= MODUL 11: FILE I/O & SERIALIZATION =================
    public static final String FILE_DATA = "data_laundry.dat";

    /** SERIALIZATION: simpan ArrayList order dan HashMap pelanggan ke file biner. */
    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream(FILE_DATA);            // pipa luar (ke file)
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);      // pipa dalam (objek -> byte)
            mesinPembeku.writeObject(daftarPesanan);
            mesinPembeku.writeObject(dataPelanggan);
            mesinPembeku.close();
            System.out.println("[Simpan] Berhasil menyimpan " + daftarPesanan.size() + " order dan "
                    + dataPelanggan.size() + " pelanggan ke file " + FILE_DATA);
        } catch (IOException e) {
            System.out.println("[Error File] Gagal menyimpan data: " + e.getMessage());
        }
    }

    /** DESERIALIZATION: muat kembali data dari file biner. Mengembalikan true jika berhasil. */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        File file = new File(FILE_DATA);
        if (!file.exists()) {
            System.out.println("[Muat] File " + FILE_DATA + " belum ada (program baru pertama kali dijalankan).");
            return false;
        }
        try {
            FileInputStream fileMasuk = new FileInputStream(file);                    // pipa luar (dari file)
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);     // pipa dalam (byte -> objek)
            ArrayList<Pesanan> pesananDimuat = (ArrayList<Pesanan>) mesinPembangkit.readObject();
            HashMap<String, Pelanggan> pelangganDimuat = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();
            mesinPembangkit.close();

            this.daftarPesanan = pesananDimuat;
            this.dataPelanggan = pelangganDimuat;

            // field static tidak ikut tersimpan: pulihkan counter dari ID order terbesar
            int idTerbesar = 0;
            for (Pesanan p : daftarPesanan) {
                if (p.getIdOrder() > idTerbesar) idTerbesar = p.getIdOrder();
            }
            Pesanan.pulihkanCounter(idTerbesar);

            System.out.println("[Muat] Berhasil memuat " + daftarPesanan.size() + " order dan "
                    + dataPelanggan.size() + " pelanggan dari file " + FILE_DATA);
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[Error File] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }

    /** FILE I/O TEKS (membaca): tampilkan isi log_transaksi.txt memakai File dan Scanner. */
    public void bacaLogTransaksi() {
        try {
            File fileYangDibaca = new File(TransaksiLaundry.FILE_LOG);
            Scanner mesinBaca = new Scanner(fileYangDibaca);
            System.out.println("\n--- Isi " + TransaksiLaundry.FILE_LOG + " ---");
            int nomor = 0;
            while (mesinBaca.hasNextLine()) {
                nomor++;
                System.out.println(nomor + ". " + mesinBaca.nextLine());
            }
            mesinBaca.close();
            if (nomor == 0) System.out.println("(log masih kosong)");
        } catch (FileNotFoundException e) {
            System.out.println("[Log] Belum ada file log. Lakukan transaksi atau tambah order dulu.");
        }
    }

    // ================= MODUL 13: HELPER GUI (pengembali String / List) =================
    public ArrayList<Pesanan> getDaftarPesanan() { return daftarPesanan; }

    /** Filter order berdasarkan nama pelanggan / layanan / jenis pakaian (untuk live search). */
    public ArrayList<Pesanan> filterPesanan(String kata) {
        ArrayList<Pesanan> hasil = new ArrayList<>();
        String kunci = kata == null ? "" : kata.trim().toLowerCase();
        for (Pesanan p : daftarPesanan) {
            if (kunci.isEmpty()
                    || p.getNamaPelanggan().toLowerCase().contains(kunci)
                    || p.getJenisLayanan().toLowerCase().contains(kunci)
                    || p.getJenisPakaian().toLowerCase().contains(kunci)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public String getSemuaPelangganTeks() {
        if (dataPelanggan.isEmpty()) return "Belum ada data pelanggan.";
        StringBuilder sb = new StringBuilder("Jumlah pelanggan terdaftar: " + dataPelanggan.size() + "\n\n");
        for (String kunci : dataPelanggan.keySet()) {
            sb.append(dataPelanggan.get(kunci).getInfoTeks()).append("\n");
        }
        return sb.toString();
    }

    public String getInfoOutletTeks() {
        return "Outlet     : " + namaOutlet
                + "\nRuang Cuci : " + ruangCuci.getNamaRuangan() + " (" + ruangCuci.getJumlahMesin() + " mesin)"
                + "\nOrder      : " + daftarPesanan.size()
                + "\nPelanggan  : " + dataPelanggan.size()
                + String.format("%nPendapatan : Rp %,.0f", hitungTotalPendapatan());
    }

    /** Versi String dari bacaLogTransaksi() (membaca file teks dengan Scanner). */
    public String bacaLogTeks() {
        try {
            Scanner mesinBaca = new Scanner(new File(TransaksiLaundry.FILE_LOG));
            StringBuilder sb = new StringBuilder();
            int nomor = 0;
            while (mesinBaca.hasNextLine()) {
                nomor++;
                sb.append(nomor).append(". ").append(mesinBaca.nextLine()).append("\n");
            }
            mesinBaca.close();
            return nomor == 0 ? "(log masih kosong)" : sb.toString();
        } catch (FileNotFoundException e) {
            return "Belum ada file log. Tambah order dulu.";
        }
    }

    // ================= MODUL 14: HELPER FORM, HAPUS, DAFTAR =================
    public ArrayList<Pelanggan> getDaftarPelanggan() {
        ArrayList<Pelanggan> hasil = new ArrayList<>(dataPelanggan.values());
        hasil.sort((a, b) -> a.getIdPelanggan().compareTo(b.getIdPelanggan()));
        return hasil;
    }

    /** Validasi aturan bisnis: apakah ID pelanggan sudah terdaftar di HashMap? */
    public boolean idPelangganSudahAda(String id) {
        return id != null && dataPelanggan.containsKey(id.trim().toUpperCase());
    }

    public void hapusPesanan(int id) throws DataTidakDitemukanException {
        Pesanan item = cariPesananById(id);
        daftarPesanan.remove(item);
    }
}
