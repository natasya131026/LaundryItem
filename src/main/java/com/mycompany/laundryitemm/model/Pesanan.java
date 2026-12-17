package com.mycompany.laundryitemm.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * SUPERCLASS (ABSTRACT): Pesanan.
 * Mewakili satu order laundry. Tidak bisa di-instansiasi langsung (Modul 7),
 * harus lewat salah satu subclass: CuciReguler, CuciKering, CuciSetrika, CuciExpress.
 *
 * <p>Seluruh aturan validasi domain ada di class ini (Single Source of Truth). Controller
 * tidak menulis ulang aturan tersebut, melainkan memanggil method validasi statis di sini
 * lalu menampilkan pesan exception-nya. Class ini 100% bebas dari javafx.*.</p>
 */
public abstract class Pesanan implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Harga dasar cuci per kilogram (Rupiah). */
    public static final double HARGA_PER_KG = 5000;
    /** Berat maksimal satu order (kg). Berat harus lebih dari 0. */
    public static final double BERAT_MAKS = 50;
    /** Panjang maksimal nama jenis pakaian. */
    public static final int PAKAIAN_MAKS_KARAKTER = 30;
    /** Batas diskon (persen). */
    public static final double DISKON_MIN = 0;
    public static final double DISKON_MAKS = 100;

    // STATIC tidak ikut diserialisasi, sehingga dipulihkan lewat pulihkanCounter()
    private static int totalOrder = 0;

    private int idOrder;
    private String namaPelanggan;
    private String jenisPakaian;
    private double beratKg;
    // Bernilai null pada data lama hasil serialization Modul 11, jadi getter harus aman
    private LocalDate tanggalMasuk = LocalDate.now();
    private String catatan = "";

    /**
     * @param namaPelanggan nama pelanggan pemilik order
     * @param jenisPakaian  jenis pakaian yang dicuci
     * @param beratKg       berat cucian dalam kg
     * @throws DataTidakValidException jika salah satu isian melanggar aturan validasi
     */
    protected Pesanan(String namaPelanggan, String jenisPakaian, double beratKg)
            throws DataTidakValidException {
        setNamaPelanggan(namaPelanggan);
        setJenisPakaian(jenisPakaian);
        setBeratKg(beratKg);
        totalOrder++;
        this.idOrder = totalOrder;
    }

    // ===== GETTER =====
    public int getIdOrder() { return idOrder; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getJenisPakaian() { return jenisPakaian; }
    public double getBeratKg() { return beratKg; }
    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public String getCatatan() { return catatan == null ? "" : catatan; }

    /** @return jumlah order yang pernah dibuat (counter static, dipakai untuk ID berikutnya) */
    public static int getTotalOrder() { return totalOrder; }

    /**
     * Field static tidak ikut diserialisasi. Setelah data dimuat dari file, counter dipulihkan
     * agar ID order baru tidak bentrok dengan ID yang sudah ada.
     *
     * @param idTerbesar ID order terbesar yang ada pada data hasil muat
     */
    public static void pulihkanCounter(int idTerbesar) {
        if (idTerbesar > totalOrder) {
            totalOrder = idTerbesar;
        }
    }

    // ===== VALIDASI DOMAIN (static agar bisa dipakai Controller untuk umpan balik per-kolom) =====

    /**
     * @param nama nama pelanggan yang diperiksa
     * @throws DataTidakValidException jika kosong
     */
    public static void validasiNamaPelanggan(String nama) throws DataTidakValidException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataTidakValidException("Nama pelanggan tidak boleh kosong!");
        }
    }

    /**
     * @param pakaian jenis pakaian yang diperiksa
     * @throws DataTidakValidException jika kosong atau lebih panjang dari {@link #PAKAIAN_MAKS_KARAKTER}
     */
    public static void validasiJenisPakaian(String pakaian) throws DataTidakValidException {
        if (pakaian == null || pakaian.trim().isEmpty()) {
            throw new DataTidakValidException("Jenis pakaian tidak boleh kosong!");
        }
        if (pakaian.trim().length() > PAKAIAN_MAKS_KARAKTER) {
            throw new DataTidakValidException("Jenis pakaian maksimal " + PAKAIAN_MAKS_KARAKTER + " karakter!");
        }
    }

    /**
     * @param berat berat dalam kg
     * @throws DataTidakValidException jika tidak lebih dari 0 atau melebihi {@link #BERAT_MAKS}
     */
    public static void validasiBerat(double berat) throws DataTidakValidException {
        if (berat <= 0 || berat > BERAT_MAKS) {
            throw new DataTidakValidException("Berat harus lebih dari 0 dan maksimal " + (int) BERAT_MAKS + " kg!");
        }
    }

    /**
     * @param tanggal tanggal masuk order
     * @throws DataTidakValidException jika null atau melewati hari ini
     */
    public static void validasiTanggal(LocalDate tanggal) throws DataTidakValidException {
        if (tanggal == null) {
            throw new DataTidakValidException("Tanggal masuk wajib dipilih!");
        }
        if (tanggal.isAfter(LocalDate.now())) {
            throw new DataTidakValidException("Tanggal masuk tidak boleh melewati hari ini!");
        }
    }

    // ===== SETTER dengan VALIDASI =====
    public void setNamaPelanggan(String namaPelanggan) throws DataTidakValidException {
        validasiNamaPelanggan(namaPelanggan);
        this.namaPelanggan = namaPelanggan.trim();
    }

    public void setJenisPakaian(String jenisPakaian) throws DataTidakValidException {
        validasiJenisPakaian(jenisPakaian);
        this.jenisPakaian = jenisPakaian.trim();
    }

    public void setBeratKg(double beratKg) throws DataTidakValidException {
        validasiBerat(beratKg);
        this.beratKg = beratKg;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) throws DataTidakValidException {
        validasiTanggal(tanggalMasuk);
        this.tanggalMasuk = tanggalMasuk;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan == null ? "" : catatan.trim();
    }

    // ===== ABSTRACT METHOD (Modul 7): WAJIB di-override semua subclass =====
    /** Menjalankan proses khusus layanan ini (mencetak keterangan ke konsol). */
    public abstract void prosesLayanan();

    /** @return estimasi lama pengerjaan dalam jam */
    public abstract int getEstimasiJam();

    /** @return jenis layanan order ini; di-override tiap subclass (polimorfisme) */
    public abstract JenisLayanan getJenisLayanan();

    // ===== METHOD YANG DI-OVERRIDE SUBCLASS =====
    /** @return keterangan tambahan khusus layanan; "-" jika tidak ada */
    public String getDetail() {
        return "-";
    }

    /** @return biaya order dalam Rupiah (di-override subclass untuk biaya tambahan) */
    public double hitungBiaya() {
        return beratKg * HARGA_PER_KG;
    }

    /**
     * OVERLOADING / compile-time polymorphism: biaya setelah diskon.
     *
     * @param diskonPersen besar diskon, 0 sampai 100
     * @return biaya setelah dikurangi diskon
     * @throws DataTidakValidException jika diskon di luar rentang
     */
    public double hitungBiaya(double diskonPersen) throws DataTidakValidException {
        if (diskonPersen < DISKON_MIN || diskonPersen > DISKON_MAKS) {
            throw new DataTidakValidException("Diskon harus " + (int) DISKON_MIN + " - " + (int) DISKON_MAKS + " persen!");
        }
        return hitungBiaya() * (1 - diskonPersen / 100);
    }

    /** @return info lengkap satu order dalam bentuk teks (untuk TextArea / Alert) */
    public String getInfoTeks() {
        return String.format("Order #%d - %s%nPelanggan : %s%nPakaian   : %s%nBerat     : %.1f kg%nTanggal   : %s%nBiaya     : Rp %,.0f%nDetail    : %s%nCatatan   : %s",
                idOrder, getJenisLayanan().getLabel(), namaPelanggan, jenisPakaian, beratKg,
                tanggalMasuk == null ? "-" : tanggalMasuk.toString(),
                hitungBiaya(), getDetail(), getCatatan().isEmpty() ? "-" : getCatatan());
    }

    /** @return ringkasan satu baris untuk ditampilkan di ListView */
    public String getRingkasan() {
        return String.format("#%d  %s  |  %s  |  %s, %.1f kg  |  Rp %,.0f",
                idOrder, getJenisLayanan().getLabel(), namaPelanggan, jenisPakaian, beratKg, hitungBiaya());
    }
}
