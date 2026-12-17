package com.mycompany.laundryitemm;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * SUPERCLASS (ABSTRACT): Pesanan
 * Mewakili satu order laundry. Tidak bisa di-instansiasi langsung (Modul 7),
 * harus lewat salah satu subclass: CuciReguler, CuciKering, CuciSetrika, CuciExpress.
 */
public abstract class Pesanan implements Serializable {   // Modul 11: izin untuk disimpan ke file

    // Versi "cetak biru" class; dipakai Java saat deserialization untuk mencocokkan class
    private static final long serialVersionUID = 1L;

    // STATIC: pencatat total objek yang berhasil dibuat (Modul 4)
    private static int totalOrder = 0;
    private static final double HARGA_PER_KG = 5000;

    // ENCAPSULATION: semua field private
    private int idOrder;
    private String namaPelanggan;
    private String jenisPakaian;
    private double beratKg;

    // Modul 14: metadata tambahan dari form (DatePicker & TextArea).
    // Bernilai null pada data lama hasil serialization Modul 11, jadi getter harus aman.
    private LocalDate tanggalMasuk = LocalDate.now();
    private String catatan = "";

    public Pesanan(String namaPelanggan, String jenisPakaian, double beratKg) throws DataTidakValidException {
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
    public static int getTotalOrder() { return totalOrder; }

    /**
     * Modul 11: field static TIDAK ikut diserialisasi. Setelah data dimuat dari file,
     * counter dipulihkan agar ID order baru tidak bentrok dengan ID yang sudah ada.
     */
    public static void pulihkanCounter(int idTerbesar) {
        if (idTerbesar > totalOrder) {
            totalOrder = idTerbesar;
        }
    }
    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public String getCatatan() { return catatan == null ? "" : catatan; }
    public void setTanggalMasuk(LocalDate tanggalMasuk) { this.tanggalMasuk = tanggalMasuk; }
    public void setCatatan(String catatan) { this.catatan = catatan == null ? "" : catatan.trim(); }

    protected static double getHargaPerKg() { return HARGA_PER_KG; }

    // ===== SETTER dengan VALIDASI =====
    public void setNamaPelanggan(String namaPelanggan) throws DataTidakValidException {
        if (namaPelanggan == null || namaPelanggan.trim().isEmpty()) {
            throw new DataTidakValidException("Nama pelanggan tidak boleh kosong!");
        }
        this.namaPelanggan = namaPelanggan.trim();
    }

    public void setJenisPakaian(String jenisPakaian) throws DataTidakValidException {
        if (jenisPakaian == null || jenisPakaian.trim().isEmpty()) {
            throw new DataTidakValidException("Jenis pakaian tidak boleh kosong!");
        }
        this.jenisPakaian = jenisPakaian.trim();
    }

    public void setBeratKg(double beratKg) throws DataTidakValidException {
        if (beratKg <= 0 || beratKg > 50) {
            throw new DataTidakValidException("Berat harus lebih dari 0 dan maksimal 50 kg!");
        }
        this.beratKg = beratKg;
    }

    // ===== ABSTRACT METHOD (Modul 7): WAJIB di-override semua subclass =====
    /** Menjalankan proses khusus layanan ini (mencetak keterangan ke layar). */
    public abstract void prosesLayanan();

    /** Estimasi lama pengerjaan dalam jam. */
    public abstract int getEstimasiJam();

    // ===== METHOD YANG DI-OVERRIDE SUBCLASS (Modul 5) =====
    public String getJenisLayanan() {
        return "Cuci Reguler";
    }

    public String getDetail() {
        return "-";
    }

    public double hitungBiaya() {
        return beratKg * HARGA_PER_KG;
    }

    /** METHOD OVERLOADING / compile-time polymorphism (Modul 4 & 6) */
    public double hitungBiaya(double diskonPersen) {
        if (diskonPersen < 0 || diskonPersen > 100) {
            throw new IllegalArgumentException("Diskon harus 0 - 100 persen!");
        }
        return hitungBiaya() * (1 - diskonPersen / 100);
    }

    // ===== MODUL 13: method pengembali String untuk GUI JavaFX =====
    /** Info lengkap satu order dalam bentuk teks (dipakai TextArea). Polimorfik: getJenisLayanan() & getDetail() di-override subclass. */
    public String getInfoTeks() {
        return String.format("Order #%d - %s%nPelanggan : %s%nPakaian   : %s%nBerat     : %.1f kg%nTanggal   : %s%nBiaya     : Rp %,.0f%nDetail    : %s%nCatatan   : %s",
                idOrder, getJenisLayanan(), namaPelanggan, jenisPakaian, beratKg,
                tanggalMasuk == null ? "-" : tanggalMasuk.toString(),
                hitungBiaya(), getDetail(), getCatatan().isEmpty() ? "-" : getCatatan());
    }

    /** Ringkasan satu baris untuk ditampilkan di ListView. */
    public String getRingkasan() {
        return String.format("#%d  %s  |  %s  |  %s, %.1f kg  |  Rp %,.0f",
                idOrder, getJenisLayanan(), namaPelanggan, jenisPakaian, beratKg, hitungBiaya());
    }

    public void tampilkanInfo() {
        System.out.printf("| %-3d | %-12s | %-16s | %-10s | %6.1f | Rp %,9.0f | %-28s |%n",
                idOrder, namaPelanggan, getJenisLayanan(), jenisPakaian,
                beratKg, hitungBiaya(), getDetail());
    }
}
