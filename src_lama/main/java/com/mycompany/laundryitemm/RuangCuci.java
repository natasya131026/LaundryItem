package com.mycompany.laundryitemm;

import java.io.Serializable;

/**
 * KOMPONEN INTERNAL untuk relasi COMPOSITION (Modul 10).
 * Objek RuangCuci dibuat di dalam constructor class Outlet, jadi tidak bisa
 * berdiri sendiri: kalau Outlet dihapus, RuangCuci ikut hilang.
 */
public class RuangCuci implements Serializable {   // Modul 11
    private static final long serialVersionUID = 1L;

    private String namaRuangan;
    private int jumlahMesin;

    public RuangCuci(String namaRuangan, int jumlahMesin) {
        this.namaRuangan = namaRuangan;
        this.jumlahMesin = jumlahMesin;
    }

    public String getNamaRuangan() { return namaRuangan; }
    public int getJumlahMesin() { return jumlahMesin; }

    public void bukaRuangan() {
        System.out.println("[Ruang Cuci] " + namaRuangan + " dibuka dengan " + jumlahMesin + " mesin cuci.");
    }
}
