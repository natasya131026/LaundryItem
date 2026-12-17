package com.mycompany.laundryitemm.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * CLASS INDUK PENGELOLA SISTEM = lapisan MODEL utama (Modul 10, 11, 15).
 *
 * <ul>
 *   <li>COMPOSITION : {@code ruangCuci} dibuat (new) di dalam constructor Outlet.</li>
 *   <li>AGGREGATION : {@code daftarPesanan} (ArrayList) dan {@code dataPelanggan} (HashMap) menampung
 *       objek yang dibuat di luar Outlet lalu dimasukkan lewat {@link #tambahPesanan(Pesanan)} dan
 *       {@link #tambahPelanggan(Pelanggan)}.</li>
 *   <li>PERSISTENSI : Serialization ke berkas .dat dan log teks .txt. Exception I/O dilempar ke
 *       pemanggil (Controller) agar dapat ditampilkan lewat Alert.</li>
 * </ul>
 *
 * <p>Class ini 100% bebas dari javafx.*. Controller hanya memanggil method di sini.</p>
 */
public class Outlet {

    /** Nama berkas data Serialization bawaan. */
    public static final String FILE_DATA = "data_laundry.dat";
    /** Panjang minimal password login. */
    public static final int PASSWORD_MIN = 8;
    /** Pesan bila berkas log belum dibuat. */
    public static final String PESAN_LOG_BELUM_ADA = "Belum ada file log. Tambah order dulu.";
    /** Pesan bila berkas log ada tetapi kosong. */
    public static final String PESAN_LOG_KOSONG = "(log masih kosong)";

    private static final String USERNAME_PETUGAS = "admin";
    private static final String PASSWORD_PETUGAS = "admin123";
    private static final String RUANG_CUCI_UTAMA = "Ruang Cuci Utama";
    private static final int JUMLAH_MESIN_UTAMA = 8;

    private final String namaOutlet;
    private final RuangCuci ruangCuci;                  // COMPOSITION
    private final String fileData;
    private final String fileLog;
    private List<Pesanan> daftarPesanan;                // AGGREGATION
    private Map<String, Pelanggan> dataPelanggan;       // AGGREGATION

    /**
     * Membuat outlet dengan berkas data dan log bawaan.
     *
     * @param namaOutlet nama outlet
     */
    public Outlet(String namaOutlet) {
        this(namaOutlet, FILE_DATA, TransaksiLaundry.FILE_LOG);
    }

    /**
     * Membuat outlet dengan lokasi berkas sendiri (dipakai pengujian agar tidak menimpa data asli).
     *
     * @param namaOutlet nama outlet
     * @param fileData   path berkas .dat untuk Serialization
     * @param fileLog    path berkas log teks
     */
    public Outlet(String namaOutlet, String fileData, String fileLog) {
        this.namaOutlet = namaOutlet;
        this.fileData = fileData;
        this.fileLog = fileLog;
        // COMPOSITION: komponen dibuat secara internal di dalam constructor
        this.ruangCuci = new RuangCuci(RUANG_CUCI_UTAMA, JUMLAH_MESIN_UTAMA);
        this.daftarPesanan = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    // ================= GETTER =================
    /** @return nama outlet */
    public String getNamaOutlet() { return namaOutlet; }

    /** @return ruang cuci milik outlet (Composition) */
    public RuangCuci getRuangCuci() { return ruangCuci; }

    /** @return jumlah order yang tersimpan */
    public int getJumlahPesanan() { return daftarPesanan.size(); }

    /** @return jumlah pelanggan yang tersimpan */
    public int getJumlahPelanggan() { return dataPelanggan.size(); }

    /**
     * ENKAPSULASI: daftar dikembalikan sebagai view read-only.
     *
     * @return daftar order yang tidak dapat dimodifikasi (add/remove melempar UnsupportedOperationException)
     */
    public List<Pesanan> getDaftarPesanan() {
        return Collections.unmodifiableList(daftarPesanan);
    }

    /**
     * ENKAPSULASI: daftar dikembalikan sebagai view read-only, terurut berdasarkan ID pelanggan.
     *
     * @return daftar pelanggan yang tidak dapat dimodifikasi
     */
    public List<Pelanggan> getDaftarPelanggan() {
        List<Pelanggan> hasil = new ArrayList<>(dataPelanggan.values());
        hasil.sort((a, b) -> a.getIdPelanggan().compareTo(b.getIdPelanggan()));
        return Collections.unmodifiableList(hasil);
    }

    // ================= AUTENTIKASI =================
    /**
     * @param username username yang dimasukkan
     * @param password password yang dimasukkan
     * @return true jika cocok dengan akun petugas
     */
    public boolean verifikasiLogin(String username, String password) {
        return USERNAME_PETUGAS.equals(username) && PASSWORD_PETUGAS.equals(password);
    }

    // ================= AGGREGATION: PESANAN (ArrayList) =================
    /**
     * Menambah order. Keunikan ID order ditegakkan di sini.
     *
     * @param pesanan order yang dibuat di luar Outlet
     * @throws DataTidakValidException jika null atau ID order sudah ada
     */
    public void tambahPesanan(Pesanan pesanan) throws DataTidakValidException {
        if (pesanan == null) {
            throw new DataTidakValidException("Pesanan tidak boleh kosong!");
        }
        for (Pesanan p : daftarPesanan) {
            if (p.getIdOrder() == pesanan.getIdOrder()) {
                throw new DataTidakValidException("Order dengan ID " + pesanan.getIdOrder() + " sudah ada!");
            }
        }
        daftarPesanan.add(pesanan);
    }

    /**
     * @param id ID order
     * @return order yang cocok
     * @throws DataTidakDitemukanException jika tidak ada order dengan ID tersebut
     */
    public Pesanan cariPesananById(int id) throws DataTidakDitemukanException {
        for (Pesanan p : daftarPesanan) {
            if (p.getIdOrder() == id) {
                return p;
            }
        }
        throw new DataTidakDitemukanException("Order dengan ID " + id + " tidak ditemukan!");
    }

    /**
     * Menghapus order.
     *
     * @param id ID order
     * @throws DataTidakDitemukanException jika tidak ada order dengan ID tersebut
     */
    public void hapusPesanan(int id) throws DataTidakDitemukanException {
        daftarPesanan.remove(cariPesananById(id));
    }

    /**
     * Filter order berdasarkan nama pelanggan, layanan, atau jenis pakaian (untuk live search).
     *
     * @param kata kata kunci; kosong berarti semua order
     * @return daftar order yang cocok (read-only)
     */
    public List<Pesanan> filterPesanan(String kata) {
        String kunci = kata == null ? "" : kata.trim().toLowerCase();
        List<Pesanan> hasil = new ArrayList<>();
        for (Pesanan p : daftarPesanan) {
            if (kunci.isEmpty()
                    || p.getNamaPelanggan().toLowerCase().contains(kunci)
                    || p.getJenisLayanan().getLabel().toLowerCase().contains(kunci)
                    || p.getJenisPakaian().toLowerCase().contains(kunci)) {
                hasil.add(p);
            }
        }
        return Collections.unmodifiableList(hasil);
    }

    /** @return total biaya seluruh order (Rupiah) */
    public double hitungTotalPendapatan() {
        double total = 0;
        for (Pesanan p : daftarPesanan) {
            total += p.hitungBiaya();
        }
        return total;
    }

    // ================= AGGREGATION: PELANGGAN (HashMap) =================
    /**
     * Memeriksa keunikan ID pelanggan (aturan bisnis). Dipakai juga oleh Controller untuk umpan balik per-kolom.
     *
     * @param id ID pelanggan (huruf besar/kecil tidak dibedakan)
     * @throws DataTidakValidException jika ID sudah terdaftar
     */
    public void validasiIdUnik(String id) throws DataTidakValidException {
        String kunci = id == null ? "" : id.trim().toUpperCase();
        if (dataPelanggan.containsKey(kunci)) {
            throw new DataTidakValidException("ID pelanggan " + kunci + " sudah terdaftar!");
        }
    }

    /**
     * Menambah pelanggan. Keunikan ID ditegakkan di sini (Single Source of Truth).
     *
     * @param pelanggan pelanggan yang dibuat di luar Outlet
     * @throws DataTidakValidException jika null atau ID sudah terdaftar
     */
    public void tambahPelanggan(Pelanggan pelanggan) throws DataTidakValidException {
        if (pelanggan == null) {
            throw new DataTidakValidException("Pelanggan tidak boleh kosong!");
        }
        validasiIdUnik(pelanggan.getIdPelanggan());
        dataPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
    }

    /**
     * @param id ID pelanggan
     * @return pelanggan yang cocok
     * @throws DataTidakDitemukanException jika tidak ada pelanggan dengan ID tersebut
     */
    public Pelanggan cariPelanggan(String id) throws DataTidakDitemukanException {
        String kunci = id == null ? "" : id.trim().toUpperCase();
        Pelanggan pelanggan = dataPelanggan.get(kunci);
        if (pelanggan == null) {
            throw new DataTidakDitemukanException("Pelanggan dengan ID \"" + kunci + "\" tidak ditemukan!");
        }
        return pelanggan;
    }

    // ================= ASSOCIATION: TRANSAKSI =================
    /**
     * Memproses transaksi satu pelanggan atas satu order, lalu mencatatnya ke log.
     *
     * @param pelanggan pelanggan yang bertransaksi
     * @param pesanan   order yang ditransaksikan
     * @return ringkasan transaksi
     * @throws DataTidakValidException jika order bukan milik pelanggan tersebut
     * @throws IOException             jika log gagal ditulis
     */
    public String prosesTransaksi(Pelanggan pelanggan, Pesanan pesanan)
            throws DataTidakValidException, IOException {
        String ringkasan = TransaksiLaundry.buatTransaksiTeks(pelanggan, pesanan);
        catatLog(TransaksiLaundry.buatBarisLog(pelanggan, pesanan));
        return ringkasan;
    }

    // ================= FILE I/O TEKS (LOG) =================
    /**
     * Mencatat satu aktivitas ke berkas log.
     *
     * @param aktivitas teks aktivitas
     * @throws IOException jika berkas log tidak dapat ditulis
     */
    public void catatLog(String aktivitas) throws IOException {
        TransaksiLaundry.catatLog(fileLog, aktivitas);
    }

    /**
     * Membaca seluruh log dengan File dan Scanner (try-with-resources).
     *
     * @return isi log bernomor, {@link #PESAN_LOG_BELUM_ADA}, atau {@link #PESAN_LOG_KOSONG}
     * @throws IOException jika berkas ada tetapi tidak dapat dibaca
     */
    public String bacaLogTeks() throws IOException {
        File berkas = new File(fileLog);
        if (!berkas.exists()) {
            return PESAN_LOG_BELUM_ADA;
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 0;
        try (Scanner mesinBaca = new Scanner(berkas)) {
            while (mesinBaca.hasNextLine()) {
                nomor++;
                sb.append(nomor).append(". ").append(mesinBaca.nextLine()).append("\n");
            }
        }
        return nomor == 0 ? PESAN_LOG_KOSONG : sb.toString();
    }

    // ================= SERIALIZATION & DESERIALIZATION =================
    /**
     * SERIALIZATION: menyimpan ArrayList order dan HashMap pelanggan ke berkas biner.
     * Stream ditutup otomatis oleh try-with-resources.
     *
     * @throws IOException jika berkas tidak dapat ditulis
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream keluar = new ObjectOutputStream(new FileOutputStream(fileData))) {
            keluar.writeObject(daftarPesanan);
            keluar.writeObject(dataPelanggan);
        }
    }

    /**
     * DESERIALIZATION: memuat order dan pelanggan dari berkas biner. Data lama hanya diganti
     * jika kedua objek berhasil dibaca, sehingga kegagalan tidak merusak data di memori.
     *
     * @return true jika data dimuat; false jika berkas belum ada
     * @throws IOException            jika berkas rusak atau tidak dapat dibaca
     * @throws ClassNotFoundException jika class dalam berkas tidak dikenali (mis. berkas versi lama)
     */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() throws IOException, ClassNotFoundException {
        File berkas = new File(fileData);
        if (!berkas.exists()) {
            return false;
        }
        try (ObjectInputStream masuk = new ObjectInputStream(new FileInputStream(berkas))) {
            List<Pesanan> pesananDimuat = (List<Pesanan>) masuk.readObject();
            Map<String, Pelanggan> pelangganDimuat = (Map<String, Pelanggan>) masuk.readObject();
            this.daftarPesanan = pesananDimuat;
            this.dataPelanggan = pelangganDimuat;
        }
        pulihkanCounterOrder();
        return true;
    }

    /**
     * Memindahkan berkas data yang tidak bisa dimuat menjadi berkas cadangan (".bak") supaya tidak
     * tertimpa saat aplikasi menyimpan data baru. Tanpa langkah ini, data lama hilang diam-diam.
     *
     * @return path berkas cadangan, atau null jika berkas data memang tidak ada
     * @throws IOException jika berkas tidak dapat dipindahkan
     */
    public String cadangkanBerkasData() throws IOException {
        File berkas = new File(fileData);
        if (!berkas.exists()) {
            return null;
        }
        File cadangan = new File(fileData + ".bak");
        Files.move(berkas.toPath(), cadangan.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return cadangan.getPath();
    }

    private void pulihkanCounterOrder() {
        int idTerbesar = 0;
        for (Pesanan p : daftarPesanan) {
            idTerbesar = Math.max(idTerbesar, p.getIdOrder());
        }
        Pesanan.pulihkanCounter(idTerbesar);
    }

    // ================= DATA AWAL =================
    /**
     * Mengisi 3 pelanggan dan 6 order contoh (dipakai saat berkas data belum ada).
     *
     * @throws DataTidakValidException jika salah satu data awal melanggar aturan validasi
     */
    public void isiDataAwal() throws DataTidakValidException {
        tambahPelanggan(new Pelanggan("P001", "Budi", "081234567890", "budi@mail.com"));
        tambahPelanggan(new Pelanggan("P002", "Siti", "082345678901", "siti@mail.com"));
        tambahPelanggan(new Pelanggan("P003", "Andi", "083456789012", "andi@mail.com"));

        tambahPesanan(new CuciReguler("Budi", "Kaos", 3.5));
        tambahPesanan(new CuciKering("Siti", "Jeans", 4.0, 60, 45));
        tambahPesanan(new CuciSetrika("Andi", "Kemeja", 2.5, "Lavender", true));
        tambahPesanan(new CuciSetrika("Dewi", "Seragam", 5.0, "Mawar", false));
        tambahPesanan(new CuciKering("Rina", "Handuk", 3.0, 70, 60));
        tambahPesanan(new CuciExpress("Tono", "Jas", 2.0, 6));
    }
}
