package com.mycompany.laundryitemm;

import java.io.Serializable;

/**
 * Data pelanggan laundry (Modul 9).
 * Disimpan di HashMap dengan idPelanggan sebagai KEY dan objek Pelanggan sebagai VALUE.
 */
public class Pelanggan implements Serializable {   // Modul 11
    private static final long serialVersionUID = 1L;

    private String idPelanggan;
    private String nama;
    private String noHp;

    // "throws": constructor ini bisa melempar DataTidakValidException
    public Pelanggan(String idPelanggan, String nama, String noHp) throws DataTidakValidException {
        setIdPelanggan(idPelanggan);
        setNama(nama);
        setNoHp(noHp);
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }

    public void setIdPelanggan(String idPelanggan) throws DataTidakValidException {
        if (idPelanggan == null || idPelanggan.trim().isEmpty()) {
            throw new DataTidakValidException("ID pelanggan tidak boleh kosong!");
        }
        this.idPelanggan = idPelanggan.trim().toUpperCase();
    }

    public void setNama(String nama) throws DataTidakValidException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataTidakValidException("Nama pelanggan tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    public void setNoHp(String noHp) throws DataTidakValidException {
        if (noHp == null || !noHp.trim().matches("\\d{8,15}")) {
            throw new DataTidakValidException("No HP harus berupa angka 8 - 15 digit!");
        }
        this.noHp = noHp.trim();
    }

    /** Modul 13: info pelanggan sebagai String untuk GUI. */
    public String getInfoTeks() {
        return idPelanggan + "  |  " + nama + "  |  " + noHp;
    }

    public void tampilkanInfo() {
        System.out.printf("| %-6s | %-14s | %-15s |%n", idPelanggan, nama, noHp);
    }
}
