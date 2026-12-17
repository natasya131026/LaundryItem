package com.mycompany.laundryitemm.model;

/** Kontrak: layanan yang bisa diberi rating oleh pelanggan. */
public interface DapatDinilai {
    /** Rating terendah yang diterima. */
    int RATING_MIN = 1;
    /** Rating tertinggi yang diterima. */
    int RATING_MAKS = 5;

    /**
     * Memberi rating pada layanan ini.
     *
     * @param rating nilai rating antara {@link #RATING_MIN} dan {@link #RATING_MAKS}
     * @throws DataTidakValidException jika rating di luar rentang
     */
    void beriRating(int rating) throws DataTidakValidException;
}
