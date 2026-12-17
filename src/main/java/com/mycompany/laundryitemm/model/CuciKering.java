package com.mycompany.laundryitemm.model;

/** SUBCLASS 1: CuciKering (cuci + pengeringan mesin). Implements DapatDinilai. */
public class CuciKering extends Pesanan implements DapatDinilai {
    private static final long serialVersionUID = 1L;

    public static final int SUHU_MIN = 40;
    public static final int SUHU_MAKS = 90;
    public static final int DURASI_MIN = 10;
    public static final int DURASI_MAKS = 120;
    private static final double TAMBAHAN_PER_KG = 3000;
    private static final int ESTIMASI_JAM = 24;

    private int suhuPengering;
    private int durasiMenit;
    private int rating = 0;   // 0 = belum dinilai

    /**
     * @param namaPelanggan  nama pelanggan
     * @param jenisPakaian   jenis pakaian
     * @param beratKg        berat dalam kg
     * @param suhuPengering  suhu pengering (derajat Celsius)
     * @param durasiMenit    lama pengeringan (menit)
     * @throws DataTidakValidException jika isian tidak valid
     */
    public CuciKering(String namaPelanggan, String jenisPakaian, double beratKg,
                      int suhuPengering, int durasiMenit) throws DataTidakValidException {
        super(namaPelanggan, jenisPakaian, beratKg);
        setSuhuPengering(suhuPengering);
        setDurasiMenit(durasiMenit);
    }

    public int getSuhuPengering() { return suhuPengering; }
    public int getDurasiMenit() { return durasiMenit; }
    public int getRating() { return rating; }

    /**
     * @param suhu suhu pengering yang diperiksa
     * @throws DataTidakValidException jika di luar {@link #SUHU_MIN}..{@link #SUHU_MAKS}
     */
    public static void validasiSuhu(int suhu) throws DataTidakValidException {
        if (suhu < SUHU_MIN || suhu > SUHU_MAKS) {
            throw new DataTidakValidException("Suhu pengering harus " + SUHU_MIN + " - " + SUHU_MAKS + " derajat Celsius!");
        }
    }

    /**
     * @param durasi durasi pengeringan yang diperiksa
     * @throws DataTidakValidException jika di luar {@link #DURASI_MIN}..{@link #DURASI_MAKS}
     */
    public static void validasiDurasi(int durasi) throws DataTidakValidException {
        if (durasi < DURASI_MIN || durasi > DURASI_MAKS) {
            throw new DataTidakValidException("Durasi pengeringan harus " + DURASI_MIN + " - " + DURASI_MAKS + " menit!");
        }
    }

    public void setSuhuPengering(int suhuPengering) throws DataTidakValidException {
        validasiSuhu(suhuPengering);
        this.suhuPengering = suhuPengering;
    }

    public void setDurasiMenit(int durasiMenit) throws DataTidakValidException {
        validasiDurasi(durasiMenit);
        this.durasiMenit = durasiMenit;
    }

    @Override
    public JenisLayanan getJenisLayanan() {
        return JenisLayanan.KERING;
    }

    @Override
    public String getDetail() {
        return suhuPengering + " C, " + durasiMenit + " menit"
                + (rating > 0 ? ", rating " + rating : "");
    }

    @Override
    public double hitungBiaya() {
        return super.hitungBiaya() + (getBeratKg() * TAMBAHAN_PER_KG);
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Kering] Pakaian " + getJenisPakaian() + " milik " + getNamaPelanggan()
                + " dicuci, lalu dikeringkan mesin " + suhuPengering + " C selama " + durasiMenit + " menit.");
    }

    @Override
    public int getEstimasiJam() {
        return ESTIMASI_JAM;
    }

    @Override
    public void beriRating(int rating) throws DataTidakValidException {
        if (rating < RATING_MIN || rating > RATING_MAKS) {
            throw new DataTidakValidException("Rating harus " + RATING_MIN + " - " + RATING_MAKS + "!");
        }
        this.rating = rating;
    }
}
