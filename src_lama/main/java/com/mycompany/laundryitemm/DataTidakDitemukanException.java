package com.mycompany.laundryitemm;

/**
 * CUSTOM EXCEPTION (Modul 9): dilempar saat pencarian order atau pelanggan
 * tidak menemukan data yang dicari.
 * Turunan class Exception (CHECKED exception).
 */
public class DataTidakDitemukanException extends Exception {
    private static final long serialVersionUID = 1L;

    public DataTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
