package com.mycompany.laundryitemm.model;

/**
 * CUSTOM EXCEPTION (Modul 9): dilempar saat pencarian order atau pelanggan
 * tidak menemukan data yang dicari.
 * Turunan class Exception (CHECKED exception).
 */
public class DataTidakDitemukanException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param pesan penjelasan data apa yang tidak ditemukan
     */
    public DataTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
