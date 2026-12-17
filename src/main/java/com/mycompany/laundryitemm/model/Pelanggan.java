package com.mycompany.laundryitemm.model;

import java.io.Serializable;

/**
 * Data pelanggan laundry (Modul 9), entitas pendukung yang disimpan di HashMap pada Outlet.
 * Seluruh aturan format (ID, nama, HP, email) ada di class ini sebagai Single Source of Truth.
 */
public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Format ID: huruf P diikuti 3 angka, misalnya P004. */
    public static final String REGEX_ID = "P\\d{3}";
    public static final String REGEX_HP = "\\d{8,15}";
    public static final String REGEX_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    public static final int NAMA_MIN = 3;
    public static final int NAMA_MAKS = 30;

    private String idPelanggan;
    private String nama;
    private String noHp;
    private String email = "";

    /**
     * @param idPelanggan ID pelanggan, format P + 3 angka
     * @param nama        nama pelanggan
     * @param noHp        nomor HP (digit)
     * @throws DataTidakValidException jika ada isian yang tidak valid
     */
    public Pelanggan(String idPelanggan, String nama, String noHp) throws DataTidakValidException {
        setIdPelanggan(idPelanggan);
        setNama(nama);
        setNoHp(noHp);
    }

    /**
     * @param idPelanggan ID pelanggan, format P + 3 angka
     * @param nama        nama pelanggan
     * @param noHp        nomor HP (digit)
     * @param email       alamat email
     * @throws DataTidakValidException jika ada isian yang tidak valid
     */
    public Pelanggan(String idPelanggan, String nama, String noHp, String email) throws DataTidakValidException {
        this(idPelanggan, nama, noHp);
        setEmail(email);
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
    public String getEmail() { return email == null ? "" : email; }

    // ===== VALIDASI DOMAIN =====

    /**
     * @param id ID yang diperiksa (huruf besar/kecil tidak dibedakan)
     * @throws DataTidakValidException jika kosong atau tidak sesuai {@link #REGEX_ID}
     */
    public static void validasiId(String id) throws DataTidakValidException {
        if (id == null || id.trim().isEmpty()) {
            throw new DataTidakValidException("ID pelanggan tidak boleh kosong!");
        }
        if (!id.trim().toUpperCase().matches(REGEX_ID)) {
            throw new DataTidakValidException("Format ID harus P diikuti 3 angka (contoh: P004)!");
        }
    }

    /**
     * @param nama nama yang diperiksa
     * @throws DataTidakValidException jika kosong atau panjangnya di luar {@link #NAMA_MIN}..{@link #NAMA_MAKS}
     */
    public static void validasiNama(String nama) throws DataTidakValidException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataTidakValidException("Nama pelanggan tidak boleh kosong!");
        }
        int panjang = nama.trim().length();
        if (panjang < NAMA_MIN || panjang > NAMA_MAKS) {
            throw new DataTidakValidException("Nama harus " + NAMA_MIN + "-" + NAMA_MAKS + " karakter!");
        }
    }

    /**
     * @param noHp nomor HP yang diperiksa
     * @throws DataTidakValidException jika bukan 8-15 digit angka
     */
    public static void validasiNoHp(String noHp) throws DataTidakValidException {
        if (noHp == null || !noHp.trim().matches(REGEX_HP)) {
            throw new DataTidakValidException("No HP harus berupa angka 8 - 15 digit!");
        }
    }

    /**
     * @param email email yang diperiksa
     * @throws DataTidakValidException jika formatnya salah
     */
    public static void validasiEmail(String email) throws DataTidakValidException {
        if (email == null || !email.trim().matches(REGEX_EMAIL)) {
            throw new DataTidakValidException("Format email tidak valid!");
        }
    }

    // ===== SETTER dengan VALIDASI =====
    public void setIdPelanggan(String idPelanggan) throws DataTidakValidException {
        validasiId(idPelanggan);
        this.idPelanggan = idPelanggan.trim().toUpperCase();
    }

    public void setNama(String nama) throws DataTidakValidException {
        validasiNama(nama);
        this.nama = nama.trim();
    }

    public void setNoHp(String noHp) throws DataTidakValidException {
        validasiNoHp(noHp);
        this.noHp = noHp.trim();
    }

    public void setEmail(String email) throws DataTidakValidException {
        validasiEmail(email);
        this.email = email.trim();
    }

    /** @return info pelanggan dalam satu baris teks (untuk ListView) */
    public String getInfoTeks() {
        return idPelanggan + "  |  " + nama + "  |  " + noHp + (getEmail().isEmpty() ? "" : "  |  " + getEmail());
    }
}
