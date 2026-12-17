package com.mycompany.laundryitemm;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

/**
 * Modul 14: utilitas reusable untuk semua variasi Alert dan Dialog.
 * Dipakai bersama oleh kode Java murni (SmartLaundry) dan Controller FXML (DashboardController).
 */
public class DialogHelper {

    private DialogHelper() { }

    // Alert dasar (dipakai semua method di bawah)
    private static Optional<ButtonType> tampil(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);   // null = tanpa sub-judul
        alert.setContentText(pesan);
        // Agar teks panjang tidak terpotong "..." (masalah umum JavaFX di beberapa OS)
        alert.getDialogPane().setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        return alert.showAndWait();    // modal: menunggu respons pengguna
    }

    /** AlertType.INFORMATION: keberhasilan / info netral. */
    public static void info(String judul, String pesan) {
        tampil(AlertType.INFORMATION, judul, null, pesan);
    }

    /** AlertType.WARNING: peringatan non-fatal (misalnya validasi gagal). */
    public static void warning(String judul, String pesan) {
        tampil(AlertType.WARNING, judul, null, pesan);
    }

    /** AlertType.ERROR: kegagalan dari blok catch. */
    public static void error(String judul, String pesan) {
        tampil(AlertType.ERROR, judul, null, pesan);
    }

    /** AlertType.CONFIRMATION: true hanya jika pengguna menekan OK (bukan Cancel / tombol X). */
    public static boolean konfirmasi(String judul, String header, String pesan) {
        Optional<ButtonType> hasil = tampil(AlertType.CONFIRMATION, judul, header, pesan);
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    /** TextInputDialog: meminta satu masukan teks. Optional kosong jika dibatalkan. */
    public static Optional<String> inputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    /** ChoiceDialog&lt;T&gt;: meminta pengguna memilih satu opsi. Optional kosong jika dibatalkan. */
    public static <T> Optional<T> pilih(String judul, String header, String label, T bawaan, List<T> pilihan) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(bawaan, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}
