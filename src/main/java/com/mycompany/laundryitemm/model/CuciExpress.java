package com.mycompany.laundryitemm.model;

/** SUBCLASS 3: CuciExpress (selesai cepat, biaya prioritas). Implements DapatDiantar. */
public class CuciExpress extends Pesanan implements DapatDiantar {
    private static final long serialVersionUID = 1L;

    public static final int TARGET_MIN = 3;
    public static final int TARGET_MAKS = 12;
    private static final double TAMBAHAN_PER_KG = 6000;

    private int targetJam;

    /**
     * @param namaPelanggan nama pelanggan
     * @param jenisPakaian  jenis pakaian
     * @param beratKg       berat dalam kg
     * @param targetJam     target selesai (jam)
     * @throws DataTidakValidException jika isian tidak valid
     */
    public CuciExpress(String namaPelanggan, String jenisPakaian, double beratKg, int targetJam)
            throws DataTidakValidException {
        super(namaPelanggan, jenisPakaian, beratKg);
        setTargetJam(targetJam);
    }

    public int getTargetJam() { return targetJam; }

    /**
     * @param target target selesai yang diperiksa
     * @throws DataTidakValidException jika di luar {@link #TARGET_MIN}..{@link #TARGET_MAKS}
     */
    public static void validasiTargetJam(int target) throws DataTidakValidException {
        if (target < TARGET_MIN || target > TARGET_MAKS) {
            throw new DataTidakValidException("Target selesai harus " + TARGET_MIN + " - " + TARGET_MAKS + " jam!");
        }
    }

    public void setTargetJam(int targetJam) throws DataTidakValidException {
        validasiTargetJam(targetJam);
        this.targetJam = targetJam;
    }

    @Override
    public JenisLayanan getJenisLayanan() {
        return JenisLayanan.EXPRESS;
    }

    @Override
    public String getDetail() {
        return "Selesai dalam " + targetJam + " jam";
    }

    @Override
    public double hitungBiaya() {
        return super.hitungBiaya() + (getBeratKg() * TAMBAHAN_PER_KG);
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Express] Pakaian " + getJenisPakaian() + " milik " + getNamaPelanggan()
                + " diproses PRIORITAS, ditargetkan selesai dalam " + targetJam + " jam.");
    }

    @Override
    public int getEstimasiJam() {
        return targetJam;
    }

    @Override
    public void antarKeRumah() {
        System.out.println("[Antar] Kurir motor mengantar pakaian " + getJenisPakaian()
                + " (Cuci Express) langsung ke " + getNamaPelanggan() + ".");
    }
}
