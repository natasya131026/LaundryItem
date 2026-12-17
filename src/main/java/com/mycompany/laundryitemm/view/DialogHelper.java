package com.mycompany.laundryitemm.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Region;

/**
 * Bagian VIEW: utilitas reusable untuk semua variasi Alert dan Dialog.
 * Dipakai bersama oleh Controller dan bootstrapper (SmartLaundry). Tidak berisi logika bisnis.
 */
public final class DialogHelper {

    private DialogHelper() { }

    private static Optional<ButtonType> tampil(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);   // null = tanpa sub-judul
        alert.setContentText(pesan);
        // Agar teks panjang tidak terpotong "..." (masalah umum JavaFX di beberapa OS)
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alert.showAndWait();    // modal: menunggu respons pengguna
    }

    /**
     * AlertType.INFORMATION: keberhasilan / info netral.
     *
     * @param judul judul jendela
     * @param pesan isi pesan
     */
    public static void info(String judul, String pesan) {
        tampil(AlertType.INFORMATION, judul, null, pesan);
    }

    /**
     * AlertType.WARNING: peringatan non-fatal (misalnya validasi gagal).
     *
     * @param judul judul jendela
     * @param pesan isi pesan
     */
    public static void warning(String judul, String pesan) {
        tampil(AlertType.WARNING, judul, null, pesan);
    }

    /**
     * AlertType.ERROR: kegagalan dari blok catch.
     *
     * @param judul judul jendela
     * @param pesan isi pesan
     */
    public static void error(String judul, String pesan) {
        tampil(AlertType.ERROR, judul, null, pesan);
    }

    /**
     * AlertType.CONFIRMATION: meminta persetujuan pengguna.
     *
     * @param judul  judul jendela
     * @param header sub-judul
     * @param pesan  isi pesan
     * @return true hanya jika pengguna menekan OK (bukan Cancel / tombol X)
     */
    public static boolean konfirmasi(String judul, String header, String pesan) {
        Optional<ButtonType> hasil = tampil(AlertType.CONFIRMATION, judul, header, pesan);
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    /**
     * TextInputDialog: meminta satu masukan teks.
     *
     * @param judul      judul jendela
     * @param header     sub-judul
     * @param label      label kolom isian
     * @param nilaiAwal  teks awal di kolom isian
     * @return teks yang diketik, atau Optional kosong jika dibatalkan
     */
    public static Optional<String> inputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    /**
     * ChoiceDialog: meminta pengguna memilih satu opsi.
     *
     * @param <T>     tipe pilihan
     * @param judul   judul jendela
     * @param header  sub-judul
     * @param label   label pilihan
     * @param bawaan  pilihan awal
     * @param pilihan seluruh pilihan
     * @return pilihan pengguna, atau Optional kosong jika dibatalkan
     */
    public static <T> Optional<T> pilih(String judul, String header, String label, T bawaan, List<T> pilihan) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(bawaan, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}
