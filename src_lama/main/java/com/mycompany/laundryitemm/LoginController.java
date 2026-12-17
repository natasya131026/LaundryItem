package com.mycompany.laundryitemm.controller;

import com.mycompany.laundryitemm.model.Outlet;
import com.mycompany.laundryitemm.view.DialogHelper;
import java.io.IOException;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * CONTROLLER untuk LoginView.fxml.
 * Hanya menangani event dan umpan balik tampilan; pengecekan akun dilakukan oleh Model
 * ({@link Outlet#verifikasiLogin(String, String)}). Model disuntikkan oleh SmartLaundry.
 */
public class LoginController {

    private static final String STYLE_ERROR = "-fx-border-color: red;";
    private static final String JUDUL_LOGIN_BELUM_LENGKAP = "Login Belum Lengkap";
    private static final String JUDUL_LOGIN_GAGAL = "Login Gagal";
    private static final String JUDUL_ERROR_FILE = "Kesalahan File";

    @FXML private TextField tfUser;
    @FXML private PasswordField pfPass;
    @FXML private Label lblErrUser;
    @FXML private Label lblErrPass;

    private Outlet outlet;
    private Consumer<String> aksiLoginBerhasil;
    private Runnable aksiKeluar;

    /**
     * Dependency Injection: menerima objek Model dari SmartLaundry.
     *
     * @param outlet model utama aplikasi
     */
    public void setModel(Outlet outlet) {
        this.outlet = outlet;
    }

    /**
     * @param aksiLoginBerhasil dipanggil dengan username saat login berhasil
     */
    public void setAksiLoginBerhasil(Consumer<String> aksiLoginBerhasil) {
        this.aksiLoginBerhasil = aksiLoginBerhasil;
    }

    /**
     * @param aksiKeluar dipanggil saat tombol Keluar ditekan
     */
    public void setAksiKeluar(Runnable aksiKeluar) {
        this.aksiKeluar = aksiKeluar;
    }

    /** ActionEvent: tombol Masuk dan tombol Enter pada kolom password memakai satu handler. */
    @FXML
    private void handleMasuk() {
        bersihkanError();
        String user = tfUser.getText().trim();
        String pass = pfPass.getText();

        if (!formValid(user, pass)) {
            DialogHelper.warning(JUDUL_LOGIN_BELUM_LENGKAP, "Periksa kembali isian yang bertanda merah.");
            return;
        }
        if (outlet.verifikasiLogin(user, pass)) {
            catatLogin(user);
            aksiLoginBerhasil.accept(user);
        } else {
            pfPass.clear();
            pfPass.setStyle(STYLE_ERROR);
            DialogHelper.error(JUDUL_LOGIN_GAGAL, "Username atau password salah.");
        }
    }

    /** Shortcut ESC (didaftarkan SmartLaundry): mengosongkan form login. */
    public void handleShortcutReset() {
        tfUser.clear();
        pfPass.clear();
        bersihkanError();
        tfUser.requestFocus();
    }

    @FXML
    private void handleKeluar() {
        aksiKeluar.run();
    }

    /** Validasi form: keberadaan, lalu panjang password. */
    private boolean formValid(String user, String pass) {
        boolean valid = true;
        if (user.isEmpty()) {
            tandaiError(lblErrUser, tfUser, "Username wajib diisi.");
            valid = false;
        }
        if (pass.isEmpty()) {
            tandaiError(lblErrPass, pfPass, "Password wajib diisi.");
            valid = false;
        } else if (pass.length() < Outlet.PASSWORD_MIN) {
            tandaiError(lblErrPass, pfPass, "Password minimal " + Outlet.PASSWORD_MIN + " karakter.");
            valid = false;
        }
        return valid;
    }

    private void catatLogin(String user) {
        try {
            outlet.catatLog("LOGIN | petugas " + user);
        } catch (IOException e) {
            DialogHelper.error(JUDUL_ERROR_FILE, "Gagal menulis log: " + e.getMessage());
        }
    }

    private void tandaiError(Label label, javafx.scene.Node kontrol, String pesan) {
        label.setText(pesan);
        kontrol.setStyle(STYLE_ERROR);
    }

    private void bersihkanError() {
        lblErrUser.setText("");
        lblErrPass.setText("");
        tfUser.setStyle("");
        pfPass.setStyle("");
    }
}
