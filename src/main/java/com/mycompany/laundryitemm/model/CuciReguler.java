package com.mycompany.laundryitemm.model;

/** SUBCLASS 0: CuciReguler (layanan dasar). Serializable diwarisi dari Pesanan. */
public class CuciReguler extends Pesanan {
    private static final long serialVersionUID = 1L;
    private static final int ESTIMASI_JAM = 48;

    /**
     * @param namaPelanggan nama pelanggan
     * @param jenisPakaian  jenis pakaian
     * @param beratKg       berat dalam kg
     * @throws DataTidakValidException jika isian tidak valid
     */
    public CuciReguler(String namaPelanggan, String jenisPakaian, double beratKg)
            throws DataTidakValidException {
        super(namaPelanggan, jenisPakaian, beratKg);
    }

    @Override
    public JenisLayanan getJenisLayanan() {
        return JenisLayanan.REGULER;
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Reguler] Pakaian " + getJenisPakaian() + " milik " + getNamaPelanggan()
                + " dicuci biasa lalu dijemur di bawah sinar matahari.");
    }

    @Override
    public int getEstimasiJam() {
        return ESTIMASI_JAM;
    }
}
