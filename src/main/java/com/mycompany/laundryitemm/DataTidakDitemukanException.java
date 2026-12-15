package com.mycompany.laundryitemm;

/**
 * CUSTOM EXCEPTION (Modul 9): dilempar saat pencarian order atau pelanggan
 * tidak menemukan data yang dicari.
 * Turunan class Exception (CHECKED exception).
 */
public class DataTidakDitemukanException extends Exception {

    public DataTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
