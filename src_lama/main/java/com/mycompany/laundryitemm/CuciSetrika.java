package com.mycompany.laundryitemm.model;

/** SUBCLASS 2: CuciSetrika. MULTIPLE IMPLEMENTS: DapatDiantar dan DapatDinilai. */
public class CuciSetrika extends Pesanan implements DapatDiantar, DapatDinilai {
    private static final long serialVersionUID = 1L;
    private static final double TAMBAHAN_PER_KG = 4000;
    private static final int ESTIMASI_JAM = 36;

    private String jenisPewangi;
    private boolean lipatRapi;
    private int rating = 0;

    /**
     * @param namaPelanggan nama pelanggan
     * @param jenisPakaian  jenis pakaian
     * @param beratKg       berat dalam kg
     * @param jenisPewangi  nama pewangi
     * @param lipatRapi     true jika dilipat rapi, false jika digantung
     * @throws DataTidakValidException jika isian tidak valid
     */
    public CuciSetrika(String namaPelanggan, String jenisPakaian, double beratKg,
                       String jenisPewangi, boolean lipatRapi) throws DataTidakValidException {
        super(namaPelanggan, jenisPakaian, beratKg);
        setJenisPewangi(jenisPewangi);
        this.lipatRapi = lipatRapi;
    }

    public String getJenisPewangi() { return jenisPewangi; }
    public boolean isLipatRapi() { return lipatRapi; }
    public int getRating() { return rating; }
    public void setLipatRapi(boolean lipatRapi) { this.lipatRapi = lipatRapi; }

    /**
     * @param pewangi nama pewangi yang diperiksa
     * @throws DataTidakValidException jika kosong
     */
    public static void validasiPewangi(String pewangi) throws DataTidakValidException {
        if (pewangi == null || pewangi.trim().isEmpty()) {
            throw new DataTidakValidException("Jenis pewangi tidak boleh kosong!");
        }
    }

    public void setJenisPewangi(String jenisPewangi) throws DataTidakValidException {
        validasiPewangi(jenisPewangi);
        this.jenisPewangi = jenisPewangi.trim();
    }

    @Override
    public JenisLayanan getJenisLayanan() {
        return JenisLayanan.SETRIKA;
    }

    @Override
    public String getDetail() {
        return "Pewangi " + jenisPewangi + (lipatRapi ? ", dilipat" : ", digantung")
                + (rating > 0 ? ", rating " + rating : "");
    }

    @Override
    public double hitungBiaya() {
        return super.hitungBiaya() + (getBeratKg() * TAMBAHAN_PER_KG);
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Setrika] Pakaian " + getJenisPakaian() + " milik " + getNamaPelanggan()
                + " dicuci, disetrika, diberi pewangi " + jenisPewangi
                + (lipatRapi ? " dan dilipat rapi." : " dan digantung."));
    }

    @Override
    public int getEstimasiJam() {
        return ESTIMASI_JAM;
    }

    @Override
    public void antarKeRumah() {
        System.out.println("[Antar] Kurir mengantar pakaian " + getJenisPakaian()
                + " (Cuci Setrika) ke rumah " + getNamaPelanggan() + ".");
    }

    @Override
    public void beriRating(int rating) throws DataTidakValidException {
        if (rating < RATING_MIN || rating > RATING_MAKS) {
            throw new DataTidakValidException("Rating harus " + RATING_MIN + " - " + RATING_MAKS + "!");
        }
        this.rating = rating;
    }
}
