package com.mycompany.laundryitemm.model;

/**
 * KOMPONEN INTERNAL untuk relasi COMPOSITION (Modul 10).
 * Objek RuangCuci dibuat di dalam constructor class Outlet, jadi tidak bisa
 * berdiri sendiri: kalau Outlet dihapus, RuangCuci ikut hilang.
 */
public class RuangCuci {
    private final String namaRuangan;
    private final int jumlahMesin;

    /**
     * @param namaRuangan nama ruang cuci
     * @param jumlahMesin jumlah mesin cuci yang tersedia
     */
    public RuangCuci(String namaRuangan, int jumlahMesin) {
        this.namaRuangan = namaRuangan;
        this.jumlahMesin = jumlahMesin;
    }

    /** @return nama ruang cuci */
    public String getNamaRuangan() { return namaRuangan; }

    /** @return jumlah mesin cuci */
    public int getJumlahMesin() { return jumlahMesin; }
}
