package com.mycompany.laundryitemm;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * SMART LAUNDRY - Modul 14 (kombinasi Java Programmatic + FXML).
 *
 * Java Programmatic (class ini): Stage, WindowEvent penutupan jendela, Scene 1 (Login) beserta
 *                                validasi dan event-nya, serta pemuatan FXML yang dibungkus error handling.
 * FXML Declarative             : DashboardView.fxml + DashboardController (Scene 2).
 * Utilitas bersama             : DialogHelper (Alert & Dialog).
 */
public class SmartLaundry extends Application {

    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";
    private static final String BORDER_ERROR = "-fx-border-color: red;";

    private static final String STYLE_TOMBOL = "-fx-background-color: #1e88e5; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;";
    private static final String STYLE_HOVER = "-fx-background-color: #0d47a1; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;";
    private static final String STYLE_KELUAR = "-fx-background-color: #e53935; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;";
    private static final String STYLE_KELUAR_HOVER = "-fx-background-color: #b71c1c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;";

    private final Outlet outlet = new Outlet("Smart Laundry Pusat");

    private Stage stage;
    private Scene sceneLogin;

    private TextField fieldUser;
    private PasswordField fieldPass;
    private Label labelErrUser;
    private Label labelErrPass;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        // Modul 11: muat data dari file; jika belum ada pakai data awal
        if (!outlet.muatDataDariFile()) {
            isiDataAwal();
        }

        sceneLogin = buatSceneLogin();

        // WindowEvent: konfirmasi sebelum jendela ditutup. event.consume() membatalkan penutupan.
        stage.setOnCloseRequest(event -> {
            boolean keluar = DialogHelper.konfirmasi("Konfirmasi Keluar", "Tutup aplikasi?",
                    "Data akan disimpan otomatis sebelum aplikasi ditutup.");
            if (keluar) {
                outlet.simpanDataKeFile();
            } else {
                event.consume();
            }
        });

        tampilkanLogin();
        stage.show();
    }

    // =====================================================================
    //  PERPINDAHAN SCENE
    // =====================================================================
    private void tampilkanLogin() {
        fieldPass.clear();
        bersihkanErrorLogin();
        stage.setTitle("Smart Laundry - Login Petugas");
        stage.setScene(sceneLogin);
        stage.setResizable(false);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    /** Memuat Scene 2 dari FXML. Seluruh proses dibungkus try-catch agar tidak crash atau silent failure. */
    private void tampilkanDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardView.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.init(outlet, USERNAME, this::tampilkanLogin);

            stage.setTitle("Smart Laundry - Dashboard (" + outlet.getNamaOutlet() + ")");
            stage.setScene(new Scene(root, 1150, 700));
            stage.setResizable(true);
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            stage.centerOnScreen();
        } catch (IOException e) {
            // FXML tidak ditemukan / sintaks XML salah / nama controller salah
            DialogHelper.error("Gagal Memuat Tampilan", "File DashboardView.fxml tidak dapat dimuat:\n" + e.getMessage());
            e.printStackTrace();
        } catch (RuntimeException e) {
            // Mis. getResource() bernilai null atau fx:id tidak cocok dengan variabel @FXML
            DialogHelper.error("Kesalahan Tampilan", "Terjadi kesalahan saat menyiapkan dashboard:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // =====================================================================
    //  SCENE 1: LOGIN (Java programmatic)
    // =====================================================================
    private Scene buatSceneLogin() {
        Label judul = new Label("SMART LAUNDRY");
        judul.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0d47a1;");
        Label subjudul = new Label("Silakan login sebagai petugas");
        subjudul.setStyle("-fx-text-fill: #616161;");

        fieldUser = new TextField();
        fieldUser.setPromptText("Username");
        fieldPass = new PasswordField();
        fieldPass.setPromptText("Password (min. 8 karakter)");
        labelErrUser = new Label();
        labelErrPass = new Label();
        labelErrUser.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
        labelErrPass.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(4);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username:"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(labelErrUser, 1, 1);
        form.add(new Label("Password:"), 0, 2);
        form.add(fieldPass, 1, 2);
        form.add(labelErrPass, 1, 3);

        Button tombolMasuk = new Button("Masuk");
        Button tombolKeluar = new Button("Keluar");
        aturTombol(tombolMasuk, STYLE_TOMBOL, STYLE_HOVER);
        aturTombol(tombolKeluar, STYLE_KELUAR, STYLE_KELUAR_HOVER);

        // ActionEvent: tombol Masuk dan Enter pada PasswordField memakai satu handler
        tombolMasuk.setOnAction(e -> prosesLogin());
        fieldPass.setOnAction(e -> prosesLogin());
        // Tombol Keluar memakai WindowEvent: menutup stage akan memicu setOnCloseRequest
        tombolKeluar.setOnAction(e -> stage.fireEvent(
                new javafx.stage.WindowEvent(stage, javafx.stage.WindowEvent.WINDOW_CLOSE_REQUEST)));

        HBox barisTombol = new HBox(10, tombolMasuk, tombolKeluar);
        barisTombol.setAlignment(Pos.CENTER);

        VBox root = new VBox(12, judul, subjudul, form, barisTombol);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #e3f2fd;");
        return new Scene(root, 440, 380);
    }

    /** Validasi login berlapis: keberadaan, panjang karakter, lalu kecocokan akun. */
    private void prosesLogin() {
        bersihkanErrorLogin();
        boolean valid = true;
        String user = fieldUser.getText().trim();
        String pass = fieldPass.getText();

        if (user.isEmpty()) {                       // presence check
            labelErrUser.setText("Username wajib diisi.");
            fieldUser.setStyle(BORDER_ERROR);
            valid = false;
        }
        if (pass.isEmpty()) {                       // presence check
            labelErrPass.setText("Password wajib diisi.");
            fieldPass.setStyle(BORDER_ERROR);
            valid = false;
        } else if (pass.length() < 8) {             // length check
            labelErrPass.setText("Password minimal 8 karakter.");
            fieldPass.setStyle(BORDER_ERROR);
            valid = false;
        }
        if (!valid) {
            DialogHelper.warning("Login Belum Lengkap", "Periksa kembali isian yang bertanda merah.");
            return;
        }

        if (USERNAME.equals(user) && PASSWORD.equals(pass)) {
            TransaksiLaundry.catatLog("LOGIN | petugas " + USERNAME);
            tampilkanDashboard();
        } else {
            fieldPass.clear();
            fieldPass.setStyle(BORDER_ERROR);
            DialogHelper.error("Login Gagal", "Username atau password salah.");
        }
    }

    private void bersihkanErrorLogin() {
        labelErrUser.setText("");
        labelErrPass.setText("");
        fieldUser.setStyle("");
        fieldPass.setStyle("");
    }

    /** MouseEvent: efek hover pada tombol. */
    private void aturTombol(Button b, String normal, String hover) {
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
    }

    // ================= DATA AWAL (dipakai saat file data belum ada) =================
    private void isiDataAwal() {
        try {
            outlet.tambahPelanggan(new Pelanggan("P001", "Budi", "081234567890", "budi@mail.com"));
            outlet.tambahPelanggan(new Pelanggan("P002", "Siti", "082345678901", "siti@mail.com"));
            outlet.tambahPelanggan(new Pelanggan("P003", "Andi", "083456789012", "andi@mail.com"));

            outlet.tambahPesanan(new CuciReguler("Budi", "Kaos", 3.5));
            outlet.tambahPesanan(new CuciKering("Siti", "Jeans", 4.0, 60, 45));
            outlet.tambahPesanan(new CuciSetrika("Andi", "Kemeja", 2.5, "Lavender", true));
            outlet.tambahPesanan(new CuciSetrika("Dewi", "Seragam", 5.0, "Mawar", false));
            outlet.tambahPesanan(new CuciKering("Rina", "Handuk", 3.0, 70, 60));
            outlet.tambahPesanan(new CuciExpress("Tono", "Jas", 2.0, 6));
        } catch (DataTidakValidException e) {
            DialogHelper.error("Data Awal Gagal", e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
