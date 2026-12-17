package com.mycompany.laundryitemm.model;

/**
 * CUSTOM EXCEPTION (Modul 9): dilempar saat data yang dimasukkan tidak valid
 * (nama kosong, berat di luar batas, suhu tidak sesuai, ID pelanggan ganda, dst).
 * Turunan class Exception, jadi termasuk CHECKED exception:
 * method yang melemparnya wajib memakai "throws" atau try-catch.
 */
public class DataTidakValidException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param pesan alasan data ditolak, langsung ditampilkan ke pengguna oleh Controller
     */
    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}
