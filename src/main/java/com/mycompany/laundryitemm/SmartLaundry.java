package com.mycompany.laundryitemm;

import com.mycompany.laundryitemm.controller.DashboardController;
import com.mycompany.laundryitemm.controller.LoginController;
import com.mycompany.laundryitemm.model.DataTidakValidException;
import com.mycompany.laundryitemm.model.Outlet;
import com.mycompany.laundryitemm.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * BOOTSTRAPPER (titik awal dan penghubung MVC).
 *
 * <ol>
 *   <li>Membuat satu objek Model ({@link Outlet}) dan memuat datanya dari berkas .dat.</li>
 *   <li>Memuat tiap halaman dengan {@code new FXMLLoader(...)} non-statis.</li>
 *   <li>Mendaftarkan shortcut: ESC (reset form login) dan Ctrl+S (simpan data di dashboard).</li>
 *   <li>Mengambil Controller lewat {@code loader.getController()} lalu menyuntikkan Model (Dependency Injection),
 *       sehingga Login dan Dashboard memakai objek Model yang SAMA.</li>
 * </ol>
 */
public class SmartLaundry extends Application {

    private static final String NAMA_OUTLET = "Smart Laundry Pusat";
    private static final String FXML_LOGIN = "/fxml/LoginView.fxml";
    private static final String FXML_DASHBOARD = "/fxml/DashboardView.fxml";

    private static final String JUDUL_LOGIN = "Smart Laundry - Login Petugas";
    private static final String JUDUL_DASHBOARD = "Smart Laundry - Dashboard (";
    private static final String JUDUL_ERROR_TAMPILAN = "Gagal Memuat Tampilan";
    private static final String JUDUL_ERROR_DATA = "Gagal Memuat Data";
    private static final String JUDUL_ERROR_SIMPAN = "Gagal Menyimpan Data";

    private static final double LEBAR_LOGIN = 440;
    private static final double TINGGI_LOGIN = 380;
    private static final double LEBAR_DASHBOARD = 1150;
    private static final double TINGGI_DASHBOARD = 700;
    private static final double LEBAR_MIN_DASHBOARD = 1000;
    private static final double TINGGI_MIN_DASHBOARD = 650;

    private final Outlet outlet = new Outlet(NAMA_OUTLET);
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        // TAHAP 1: muat data persisten (.dat); bila belum ada, pakai data awal
        muatDataOutlet();

        // WindowEvent: konfirmasi sebelum jendela ditutup. event.consume() membatalkan penutupan.
        stage.setOnCloseRequest(event -> {
            if (!konfirmasiKeluarDanSimpan()) {
                event.consume();
            }
        });

        tampilkanLogin();
        stage.show();
    }

    // =====================================================================
    //  PEMUATAN DATA
    // =====================================================================
    private void muatDataOutlet() {
        try {
            if (!outlet.muatDataDariFile()) {
                outlet.isiDataAwal();
            }
        } catch (IOException | ClassNotFoundException e) {
            // Berkas ada tetapi tidak terbaca: jangan dianggap "belum ada data" lalu ditimpa saat keluar
            DialogHelper.error(JUDUL_ERROR_DATA, "Data lama tidak dapat dimuat:\n" + e.getMessage()
                    + "\n\n" + amankanBerkasLama() + "\nData awal dipakai sebagai gantinya.");
            isiDataAwalAman();
        } catch (DataTidakValidException e) {
            DialogHelper.error(JUDUL_ERROR_DATA, e.getMessage());
        }
    }

    /** @return kalimat yang menjelaskan nasib berkas lama (dicadangkan atau gagal dicadangkan) */
    private String amankanBerkasLama() {
        try {
            String cadangan = outlet.cadangkanBerkasData();
            return "Berkas lama dicadangkan ke " + cadangan + ".";
        } catch (IOException e) {
            return "Berkas lama gagal dicadangkan (" + e.getMessage() + ") dan dapat tertimpa.";
        }
    }

    private void isiDataAwalAman() {
        try {
            outlet.isiDataAwal();
        } catch (DataTidakValidException e) {
            DialogHelper.error(JUDUL_ERROR_DATA, e.getMessage());
        }
    }

    private boolean konfirmasiKeluarDanSimpan() {
        if (!DialogHelper.konfirmasi("Konfirmasi Keluar", "Tutup aplikasi?",
                "Data akan disimpan otomatis sebelum aplikasi ditutup.")) {
            return false;
        }
        try {
            outlet.simpanDataKeFile();
            return true;
        } catch (IOException e) {
            DialogHelper.error(JUDUL_ERROR_SIMPAN, "Aplikasi tidak ditutup karena data gagal disimpan:\n" + e.getMessage());
            return false;
        }
    }

    // =====================================================================
    //  PERPINDAHAN HALAMAN (WIRING FXMLLoader + DEPENDENCY INJECTION)
    // =====================================================================
    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_LOGIN));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setModel(outlet);                                  // Dependency Injection
            controller.setAksiLoginBerhasil(this::tampilkanDashboard);
            controller.setAksiKeluar(() -> stage.fireEvent(
                    new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST)));

            stage.setTitle(JUDUL_LOGIN);
            Scene sceneLogin = new Scene(root, LEBAR_LOGIN, TINGGI_LOGIN);
            // Shortcut ESC: mengosongkan form login
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });
            stage.setScene(sceneLogin);
            stage.setResizable(false);
            stage.setMinWidth(0);
            stage.setMinHeight(0);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.error(JUDUL_ERROR_TAMPILAN, "File LoginView.fxml tidak dapat dimuat:\n" + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_DASHBOARD));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setModel(outlet);                                  // Dependency Injection (Model yang sama)
            controller.setPetugas(namaPetugas);
            controller.setAksiLogout(this::tampilkanLogin);

            stage.setTitle(JUDUL_DASHBOARD + outlet.getNamaOutlet() + ")");
            Scene sceneDashboard = new Scene(root, LEBAR_DASHBOARD, TINGGI_DASHBOARD);
            // Shortcut Ctrl+S: simpan data (memakai handler yang sama dengan tombol Simpan Data)
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData);
            stage.setScene(sceneDashboard);
            stage.setResizable(true);
            stage.setMinWidth(LEBAR_MIN_DASHBOARD);
            stage.setMinHeight(TINGGI_MIN_DASHBOARD);
            stage.centerOnScreen();
        } catch (IOException e) {
            // FXML tidak ditemukan / sintaks XML salah / nama controller salah
            DialogHelper.error(JUDUL_ERROR_TAMPILAN, "File DashboardView.fxml tidak dapat dimuat:\n" + e.getMessage());
        }
    }

    /**
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
