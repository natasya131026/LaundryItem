package com.mycompany.laundryitemm.test;

import com.mycompany.laundryitemm.model.CuciExpress;
import com.mycompany.laundryitemm.model.CuciKering;
import com.mycompany.laundryitemm.model.CuciReguler;
import com.mycompany.laundryitemm.model.CuciSetrika;
import com.mycompany.laundryitemm.model.DataTidakDitemukanException;
import com.mycompany.laundryitemm.model.DataTidakValidException;
import com.mycompany.laundryitemm.model.JenisLayanan;
import com.mycompany.laundryitemm.model.Outlet;
import com.mycompany.laundryitemm.model.Pelanggan;
import com.mycompany.laundryitemm.model.Pesanan;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

/**
 * PENGUJIAN LAPISAN MODEL (tanpa JavaFX, tanpa GUI).
 *
 * <p>Dijalankan dengan opsi VM {@code -ea} agar {@code assert} aktif. Contoh:
 * {@code java -ea -cp target/classes:target/test-classes com.mycompany.laundryitemm.test.ModelTest}</p>
 *
 * <p>Pengujian File I/O memakai berkas sementara, sehingga data_laundry.dat dan log_transaksi.txt
 * asli tidak tersentuh.</p>
 */
public class ModelTest {

    /** Satu kasus uji yang boleh melempar exception apa pun. */
    private interface Kasus {
        void jalankan() throws Exception;
    }

    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) {
        cekAssertAktif();

        System.out.println("=== POSITIVE TEST ===");
        uji("TC-01 Biaya Cuci Reguler 3.5 kg = Rp 17.500", ModelTest::tc01BiayaReguler);
        uji("TC-02 Biaya tiap layanan (polimorfisme hitungBiaya)", ModelTest::tc02BiayaPolimorfik);
        uji("TC-03 Tambah dan cari pelanggan serta order", ModelTest::tc03TambahDanCari);
        uji("TC-04 Hapus order", ModelTest::tc04HapusOrder);
        uji("TC-05 Rating dan filter pencarian", ModelTest::tc05RatingDanFilter);
        uji("TC-06 Login petugas benar dan salah", ModelTest::tc06Login);
        uji("TC-07 Data awal: 3 pelanggan, 6 order", ModelTest::tc07DataAwal);

        System.out.println("\n=== NEGATIVE TEST ===");
        uji("TC-08 Berat 0 dan 51 kg ditolak", ModelTest::tc08BeratDitolak);
        uji("TC-09 Nama pelanggan dan pakaian kosong ditolak", ModelTest::tc09NamaKosongDitolak);
        uji("TC-10 Suhu, durasi, target jam di luar rentang ditolak", ModelTest::tc10RentangLayananDitolak);
        uji("TC-11 Tanggal masuk di masa depan ditolak", ModelTest::tc11TanggalMasaDepan);
        uji("TC-12 Format ID, HP, email, nama pelanggan ditolak", ModelTest::tc12FormatPelangganDitolak);
        uji("TC-13 ID pelanggan ganda ditolak", ModelTest::tc13IdGandaDitolak);
        uji("TC-14 Order dan pelanggan tidak ditemukan", ModelTest::tc14TidakDitemukan);
        uji("TC-15 Rating 0 dan 6 ditolak", ModelTest::tc15RatingDitolak);
        uji("TC-16 Transaksi order milik orang lain ditolak", ModelTest::tc16TransaksiBukanMilik);
        uji("TC-17 Diskon di luar 0-100 ditolak", ModelTest::tc17DiskonDitolak);

        System.out.println("\n=== ENKAPSULASI ===");
        uji("TC-18 getDaftarPesanan() read-only", ModelTest::tc18DaftarPesananReadOnly);
        uji("TC-19 getDaftarPelanggan() read-only", ModelTest::tc19DaftarPelangganReadOnly);

        System.out.println("\n=== INTEGRATION TEST (FILE I/O) ===");
        uji("TC-20 Serialization lalu Deserialization", ModelTest::tc20SimpanDanMuat);
        uji("TC-21 Counter ID dipulihkan setelah muat", ModelTest::tc21CounterDipulihkan);
        uji("TC-22 Muat saat berkas belum ada = false", ModelTest::tc22MuatTanpaBerkas);
        uji("TC-23 Berkas rusak melempar IOException", ModelTest::tc23BerkasRusak);
        uji("TC-24 Log: tulis (append) lalu baca", ModelTest::tc24LogTulisBaca);
        uji("TC-25 Log belum ada = pesan, bukan crash", ModelTest::tc25LogBelumAda);
        uji("TC-26 Transaksi tercatat di log", ModelTest::tc26TransaksiTercatat);
        uji("TC-27 Berkas tak terbaca dicadangkan, bukan ditimpa", ModelTest::tc27CadangkanBerkas);

        System.out.println("\n----------------------------------------");
        System.out.println("HASIL: " + lulus + " lulus, " + gagal + " gagal, total " + (lulus + gagal));
        if (gagal > 0) {
            System.exit(1);
        }
    }

    // =====================================================================
    //  KERANGKA
    // =====================================================================
    private static void cekAssertAktif() {
        boolean aktif = false;
        assert aktif = true;   // efek samping disengaja: hanya dijalankan jika -ea aktif
        if (!aktif) {
            System.out.println("[STOP] assert belum aktif. Jalankan dengan opsi VM: -ea");
            System.exit(2);
        }
    }

    private static void uji(String nama, Kasus kasus) {
        try {
            kasus.jalankan();
            lulus++;
            System.out.println("[PASS] " + nama);
        } catch (Throwable e) {
            gagal++;
            System.out.println("[FAIL] " + nama + "  -> " + e);
        }
    }

    /** Memastikan blok kode melempar exception bertipe tertentu. */
    private static void harapDitolak(Class<? extends Exception> tipe, Kasus kode) throws Exception {
        try {
            kode.jalankan();
        } catch (Exception e) {
            if (tipe.isInstance(e)) {
                return;
            }
            throw new AssertionError("Exception salah: diharapkan " + tipe.getSimpleName() + ", muncul " + e);
        }
        throw new AssertionError("Seharusnya melempar " + tipe.getSimpleName() + " tetapi tidak ada exception");
    }

    private static Outlet outletBersih(File dir) {
        return new Outlet("Uji", new File(dir, "data.dat").getPath(), new File(dir, "log.txt").getPath());
    }

    private static File dirSementara() throws IOException {
        File dir = Files.createTempDirectory("laundry-test").toFile();
        dir.deleteOnExit();
        return dir;
    }

    // =====================================================================
    //  POSITIVE
    // =====================================================================
    private static void tc01BiayaReguler() throws Exception {
        Pesanan p = new CuciReguler("Budi", "Kaos", 3.5);
        assert p.hitungBiaya() == 17500 : "biaya = " + p.hitungBiaya();
        assert p.getJenisLayanan() == JenisLayanan.REGULER;
    }

    private static void tc02BiayaPolimorfik() throws Exception {
        Pesanan[] semua = {
            new CuciReguler("A", "Kaos", 2),                    // 2 x 5000          = 10.000
            new CuciKering("A", "Kaos", 2, 60, 30),              // 2 x (5000+3000)   = 16.000
            new CuciSetrika("A", "Kaos", 2, "Mawar", true),      // 2 x (5000+4000)   = 18.000
            new CuciExpress("A", "Kaos", 2, 6)                   // 2 x (5000+6000)   = 22.000
        };
        double[] harapan = {10000, 16000, 18000, 22000};
        for (int i = 0; i < semua.length; i++) {
            assert semua[i].hitungBiaya() == harapan[i] : semua[i].getJenisLayanan() + " = " + semua[i].hitungBiaya();
        }
        assert semua[2].hitungBiaya(10) == 16200 : "diskon 10% dari 18.000";
    }

    private static void tc03TambahDanCari() throws Exception {
        Outlet o = outletBersih(dirSementara());
        o.tambahPelanggan(new Pelanggan("p010", "Wati", "081234567890", "wati@mail.com"));
        Pesanan p = new CuciReguler("Wati", "Rok", 1);
        o.tambahPesanan(p);
        assert o.getJumlahPelanggan() == 1 && o.getJumlahPesanan() == 1;
        assert o.cariPelanggan(" p010 ").getNama().equals("Wati") : "ID dinormalkan ke huruf besar";
        assert o.cariPesananById(p.getIdOrder()) == p;
        assert o.hitungTotalPendapatan() == 5000;
    }

    private static void tc04HapusOrder() throws Exception {
        Outlet o = outletBersih(dirSementara());
        Pesanan p = new CuciReguler("Wati", "Rok", 1);
        o.tambahPesanan(p);
        o.hapusPesanan(p.getIdOrder());
        assert o.getJumlahPesanan() == 0;
    }

    private static void tc05RatingDanFilter() throws Exception {
        Outlet o = outletBersih(dirSementara());
        CuciKering k = new CuciKering("Siti", "Jeans", 4, 60, 45);
        o.tambahPesanan(k);
        o.tambahPesanan(new CuciExpress("Tono", "Jas", 2, 6));
        k.beriRating(5);
        assert k.getRating() == 5 && k.getDetail().contains("rating 5");
        assert o.filterPesanan("siti").size() == 1;
        assert o.filterPesanan("express").size() == 1 : "filter berdasarkan nama layanan";
        assert o.filterPesanan("").size() == 2 : "kata kosong = semua";
    }

    private static void tc06Login() {
        Outlet o = new Outlet("Uji");
        assert o.verifikasiLogin("admin", "admin123");
        assert !o.verifikasiLogin("admin", "salah1234");
        assert !o.verifikasiLogin("budi", "admin123");
    }

    private static void tc07DataAwal() throws Exception {
        Outlet o = outletBersih(dirSementara());
        o.isiDataAwal();
        assert o.getJumlahPelanggan() == 3 : "pelanggan = " + o.getJumlahPelanggan();
        assert o.getJumlahPesanan() == 6 : "order = " + o.getJumlahPesanan();
    }

    // =====================================================================
    //  NEGATIVE
    // =====================================================================
    private static void tc08BeratDitolak() throws Exception {
        harapDitolak(DataTidakValidException.class, () -> new CuciReguler("Budi", "Kaos", 0));
        harapDitolak(DataTidakValidException.class, () -> new CuciReguler("Budi", "Kaos", -2));
        harapDitolak(DataTidakValidException.class, () -> new CuciReguler("Budi", "Kaos", 51));
        new CuciReguler("Budi", "Kaos", 50);   // batas atas masih boleh
    }

    private static void tc09NamaKosongDitolak() throws Exception {
        harapDitolak(DataTidakValidException.class, () -> new CuciReguler("  ", "Kaos", 1));
        harapDitolak(DataTidakValidException.class, () -> new CuciReguler(null, "Kaos", 1));
        harapDitolak(DataTidakValidException.class, () -> new CuciReguler("Budi", "", 1));
        harapDitolak(DataTidakValidException.class,
                () -> new CuciReguler("Budi", "123456789012345678901234567890X", 1));   // 31 karakter
    }

    private static void tc10RentangLayananDitolak() throws Exception {
        harapDitolak(DataTidakValidException.class, () -> new CuciKering("A", "B", 1, 39, 30));
        harapDitolak(DataTidakValidException.class, () -> new CuciKering("A", "B", 1, 91, 30));
        harapDitolak(DataTidakValidException.class, () -> new CuciKering("A", "B", 1, 60, 9));
        harapDitolak(DataTidakValidException.class, () -> new CuciKering("A", "B", 1, 60, 121));
        harapDitolak(DataTidakValidException.class, () -> new CuciExpress("A", "B", 1, 2));
        harapDitolak(DataTidakValidException.class, () -> new CuciExpress("A", "B", 1, 13));
        harapDitolak(DataTidakValidException.class, () -> new CuciSetrika("A", "B", 1, "  ", true));
    }

    private static void tc11TanggalMasaDepan() throws Exception {
        Pesanan p = new CuciReguler("Budi", "Kaos", 1);
        harapDitolak(DataTidakValidException.class, () -> p.setTanggalMasuk(LocalDate.now().plusDays(1)));
        harapDitolak(DataTidakValidException.class, () -> p.setTanggalMasuk(null));
        p.setTanggalMasuk(LocalDate.now());   // hari ini boleh
    }

    private static void tc12FormatPelangganDitolak() throws Exception {
        harapDitolak(DataTidakValidException.class, () -> new Pelanggan("X001", "Budi", "081234567890"));
        harapDitolak(DataTidakValidException.class, () -> new Pelanggan("P01", "Budi", "081234567890"));
        harapDitolak(DataTidakValidException.class, () -> new Pelanggan("", "Budi", "081234567890"));
        harapDitolak(DataTidakValidException.class, () -> new Pelanggan("P001", "Al", "081234567890"));
        harapDitolak(DataTidakValidException.class, () -> new Pelanggan("P001", "Budi", "0812abc"));
        harapDitolak(DataTidakValidException.class, () -> new Pelanggan("P001", "Budi", "1234567"));
        harapDitolak(DataTidakValidException.class, () -> new Pelanggan("P001", "Budi", "081234567890", "bukan-email"));
    }

    private static void tc13IdGandaDitolak() throws Exception {
        Outlet o = outletBersih(dirSementara());
        o.tambahPelanggan(new Pelanggan("P001", "Budi", "081234567890"));
        harapDitolak(DataTidakValidException.class,
                () -> o.tambahPelanggan(new Pelanggan("p001", "Budi Lain", "089999999999")));
        harapDitolak(DataTidakValidException.class, () -> o.validasiIdUnik("P001"));
        harapDitolak(DataTidakValidException.class, () -> o.tambahPelanggan(null));
        Pesanan p = new CuciReguler("Budi", "Kaos", 1);
        o.tambahPesanan(p);
        harapDitolak(DataTidakValidException.class, () -> o.tambahPesanan(p));   // ID order sama
        harapDitolak(DataTidakValidException.class, () -> o.tambahPesanan(null));
        assert o.getJumlahPelanggan() == 1 && o.getJumlahPesanan() == 1 : "data tidak bertambah saat ditolak";
    }

    private static void tc14TidakDitemukan() throws Exception {
        Outlet o = outletBersih(dirSementara());
        harapDitolak(DataTidakDitemukanException.class, () -> o.cariPesananById(9999));
        harapDitolak(DataTidakDitemukanException.class, () -> o.hapusPesanan(9999));
        harapDitolak(DataTidakDitemukanException.class, () -> o.cariPelanggan("P999"));
    }

    private static void tc15RatingDitolak() throws Exception {
        CuciKering k = new CuciKering("Siti", "Jeans", 4, 60, 45);
        harapDitolak(DataTidakValidException.class, () -> k.beriRating(0));
        harapDitolak(DataTidakValidException.class, () -> k.beriRating(6));
        assert k.getRating() == 0 : "rating tidak berubah saat ditolak";
    }

    private static void tc16TransaksiBukanMilik() throws Exception {
        Outlet o = outletBersih(dirSementara());
        Pelanggan budi = new Pelanggan("P001", "Budi", "081234567890");
        Pesanan milikSiti = new CuciReguler("Siti", "Kaos", 1);
        harapDitolak(DataTidakValidException.class, () -> o.prosesTransaksi(budi, milikSiti));
        assert o.bacaLogTeks().equals(Outlet.PESAN_LOG_BELUM_ADA) : "transaksi ditolak tidak boleh tercatat di log";
    }

    private static void tc17DiskonDitolak() throws Exception {
        Pesanan p = new CuciReguler("Budi", "Kaos", 1);
        harapDitolak(DataTidakValidException.class, () -> p.hitungBiaya(-1));
        harapDitolak(DataTidakValidException.class, () -> p.hitungBiaya(101));
    }

    // =====================================================================
    //  ENKAPSULASI
    // =====================================================================
    private static void tc18DaftarPesananReadOnly() throws Exception {
        Outlet o = outletBersih(dirSementara());
        o.tambahPesanan(new CuciReguler("Budi", "Kaos", 1));
        List<Pesanan> daftar = o.getDaftarPesanan();
        harapDitolak(UnsupportedOperationException.class, () -> daftar.add(new CuciReguler("X", "Y", 1)));
        harapDitolak(UnsupportedOperationException.class, daftar::clear);
        assert o.getJumlahPesanan() == 1 : "isi Outlet tidak boleh berubah dari luar";
    }

    private static void tc19DaftarPelangganReadOnly() throws Exception {
        Outlet o = outletBersih(dirSementara());
        o.tambahPelanggan(new Pelanggan("P001", "Budi", "081234567890"));
        List<Pelanggan> daftar = o.getDaftarPelanggan();
        harapDitolak(UnsupportedOperationException.class, daftar::clear);
        harapDitolak(UnsupportedOperationException.class, () -> daftar.remove(0));
        assert o.getJumlahPelanggan() == 1;
    }

    // =====================================================================
    //  INTEGRATION (FILE I/O)
    // =====================================================================
    private static void tc20SimpanDanMuat() throws Exception {
        File dir = dirSementara();
        Outlet asal = outletBersih(dir);
        asal.isiDataAwal();
        CuciKering k = (CuciKering) asal.getDaftarPesanan().get(1);
        k.beriRating(4);
        asal.getDaftarPesanan().get(0).setCatatan("jangan diperas");
        asal.simpanDataKeFile();
        assert new File(dir, "data.dat").length() > 0;

        Outlet tujuan = outletBersih(dir);
        assert tujuan.muatDataDariFile() : "berkas ada, harus true";
        assert tujuan.getJumlahPesanan() == 6 && tujuan.getJumlahPelanggan() == 3;
        assert tujuan.hitungTotalPendapatan() == asal.hitungTotalPendapatan();
        assert tujuan.getDaftarPesanan().get(0).getCatatan().equals("jangan diperas");
        assert ((CuciKering) tujuan.getDaftarPesanan().get(1)).getRating() == 4 : "rating ikut tersimpan";
        assert tujuan.cariPelanggan("P002").getEmail().equals("siti@mail.com");
        assert tujuan.getDaftarPesanan().get(5) instanceof CuciExpress : "tipe subclass tetap terjaga";
    }

    private static void tc21CounterDipulihkan() throws Exception {
        File dir = dirSementara();
        Outlet asal = outletBersih(dir);
        asal.isiDataAwal();
        asal.simpanDataKeFile();
        int idTerbesarAsal = asal.getDaftarPesanan().get(5).getIdOrder();

        Outlet tujuan = outletBersih(dir);
        tujuan.muatDataDariFile();
        Pesanan baru = new CuciReguler("Baru", "Kaos", 1);
        assert baru.getIdOrder() > idTerbesarAsal : "ID baru " + baru.getIdOrder() + " harus > " + idTerbesarAsal;
        tujuan.tambahPesanan(baru);   // tidak boleh bentrok
    }

    private static void tc22MuatTanpaBerkas() throws Exception {
        Outlet o = outletBersih(dirSementara());
        assert !o.muatDataDariFile();
        assert o.getJumlahPesanan() == 0;
    }

    private static void tc23BerkasRusak() throws Exception {
        File dir = dirSementara();
        Files.write(new File(dir, "data.dat").toPath(), "ini bukan objek serialization".getBytes());
        Outlet o = outletBersih(dir);
        o.tambahPelanggan(new Pelanggan("P001", "Budi", "081234567890"));
        harapDitolak(IOException.class, o::muatDataDariFile);
        assert o.getJumlahPelanggan() == 1 : "data di memori tidak rusak saat muat gagal";
    }

    private static void tc24LogTulisBaca() throws Exception {
        Outlet o = outletBersih(dirSementara());
        o.catatLog("AKTIVITAS SATU");
        o.catatLog("AKTIVITAS DUA");
        String isi = o.bacaLogTeks();
        assert isi.contains("1. [") && isi.contains("AKTIVITAS SATU") : isi;
        assert isi.contains("2. [") && isi.contains("AKTIVITAS DUA") : "mode append, baris lama tidak hilang";
    }

    private static void tc25LogBelumAda() throws Exception {
        Outlet o = outletBersih(dirSementara());
        assert o.bacaLogTeks().equals(Outlet.PESAN_LOG_BELUM_ADA);
    }

    private static void tc26TransaksiTercatat() throws Exception {
        Outlet o = outletBersih(dirSementara());
        Pelanggan budi = new Pelanggan("P001", "Budi", "081234567890");
        Pesanan p = new CuciSetrika("Budi", "Kemeja", 2.5, "Lavender", true);
        String ringkasan = o.prosesTransaksi(budi, p);
        // pemisah ribuan mengikuti locale (22.500 di Indonesia, 22,500 di US), jadi dicek dengan regex
        assert ringkasan.contains("Budi") && ringkasan.matches("(?s).*Rp 22[.,]500.*") && ringkasan.contains("antar ke rumah") : ringkasan;
        String log = o.bacaLogTeks();
        assert log.contains("TRANSAKSI") && log.contains("Order #" + p.getIdOrder()) : log;
    }

    private static void tc27CadangkanBerkas() throws Exception {
        File dir = dirSementara();
        File data = new File(dir, "data.dat");
        Files.write(data.toPath(), "rusak".getBytes());
        Outlet o = outletBersih(dir);
        harapDitolak(IOException.class, o::muatDataDariFile);
        String cadangan = o.cadangkanBerkasData();
        assert cadangan != null && new File(cadangan).exists() : "berkas .bak harus ada";
        assert !data.exists() : "berkas asli dipindah, sehingga simpan berikutnya tidak menimpa isi lama";
        assert outletBersih(dir).cadangkanBerkasData() == null : "tanpa berkas data, tidak ada yang dicadangkan";
    }
}
