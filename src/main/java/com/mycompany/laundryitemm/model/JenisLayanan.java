package com.mycompany.laundryitemm.model;

/**
 * Daftar jenis layanan laundry. Menggantikan "magic string" ("Cuci Kering", dst.)
 * yang sebelumnya tersebar di Controller dan subclass Pesanan (Refactoring: Introduce Constant).
 */
public enum JenisLayanan {
    REGULER("Cuci Reguler"),
    KERING("Cuci Kering"),
    SETRIKA("Cuci Setrika"),
    EXPRESS("Cuci Express");

    private final String label;

    JenisLayanan(String label) {
        this.label = label;
    }

    /**
     * @return nama layanan yang ditampilkan ke pengguna, misalnya "Cuci Kering"
     */
    public String getLabel() {
        return label;
    }

    /**
     * Mencari jenis layanan dari label tampilannya.
     *
     * @param label teks layanan, misalnya "Cuci Express"
     * @return JenisLayanan yang cocok
     * @throws DataTidakValidException jika label tidak dikenal
     */
    public static JenisLayanan dariLabel(String label) throws DataTidakValidException {
        for (JenisLayanan jenis : values()) {
            if (jenis.label.equals(label)) {
                return jenis;
            }
        }
        throw new DataTidakValidException("Jenis layanan tidak dikenal: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
