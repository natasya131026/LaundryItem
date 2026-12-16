package com.mycompany.laundryitemm;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * SMART LAUNDRY - GUI JavaFX (Modul 13).
 *
 * Stage        : 1 jendela, judul dinamis, resizable berbeda per halaman, min size, auto-save saat ditutup.
 * Scene        : sceneLogin  <-->  sceneDashboard (berpindah lewat tombol Masuk / Logout).
 * Layout       : VBox, HBox, GridPane, BorderPane.
 * Controls     : Label, TextField, PasswordField, Button, ComboBox, CheckBox, ListView, TextArea.
 * Event        : ActionEvent, MouseEvent (hover + double-click), KeyEvent (live search + ESC).
 * Integrasi    : seluruh data diambil dari objek Outlet (ArrayList Pesanan + HashMap Pelanggan + File I/O).
 */
public class SmartLaundry extends Application {

    // ===== Akun petugas (sederhana, untuk keperluan praktikum) =====
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";

    private static final String STYLE_TOMBOL = "-fx-background-color: #1e88e5; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;";
    private static final String STYLE_HOVER = "-fx-background-color: #0d47a1; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;";
    private static final String STYLE_LOGOUT = "-fx-background-color: #e53935; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;";
    private static final String STYLE_LOGOUT_HOVER = "-fx-background-color: #b71c1c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6;";

    // ===== Model (backend dari modul sebelumnya) =====
    private final Outlet outlet = new Outlet("Smart Laundry Pusat");

    // ===== Stage & Scene =====
    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // ===== Komponen Login =====
    private TextField fieldUser;
    private PasswordField fieldPass;
    private Label labelErrorLogin;

    // ===== Komponen Dashboard =====
    private BorderPane dashRoot;
    private VBox panelDaftar;
    private GridPane panelForm;
    private TextField fieldCari;
    private ListView<Pesanan> listPesanan;
    private TextArea areaDetail;
    private Label labelStatus;
    private Label labelJumlah;

    // ===== Komponen form Tambah Order =====
    private ComboBox<String> comboJenis;
    private TextField fieldNama, fieldPakaian, fieldBerat, fieldExtra1, fieldExtra2;
    private Label labelExtra1, labelExtra2, labelPesanForm;
    private CheckBox checkLipat;

    // =====================================================================
    //  START: titik awal GUI
    // =====================================================================
    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        // Modul 11: muat data dari file; kalau belum ada pakai data awal
        if (!outlet.muatDataDariFile()) {
            isiDataAwal();
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Modul 11: auto-save data biner saat jendela ditutup
        stage.setOnCloseRequest(e -> outlet.simpanDataKeFile());

        tampilkanLogin();
        stage.show();
    }

    // =====================================================================
    //  PENGATURAN STAGE + PERPINDAHAN SCENE
    // =====================================================================
    private void tampilkanLogin() {
        fieldPass.clear();
        labelErrorLogin.setText("");
        stage.setTitle("Smart Laundry - Login Petugas");
        stage.setScene(sceneLogin);
        stage.setResizable(false);   // login: ukuran tetap
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void tampilkanDashboard() {
        stage.setTitle("Smart Laundry - Dashboard (" + outlet.getNamaOutlet() + ")");
        stage.setScene(sceneDashboard);
        stage.setResizable(true);    // dashboard: boleh di-resize
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setWidth(1000);
        stage.setHeight(650);
        stage.centerOnScreen();
        tampilkanDaftar("");
        setStatus("Selamat datang, " + USERNAME + "!");
    }

    // =====================================================================
    //  SCENE 1: HALAMAN LOGIN  (VBox + GridPane + HBox)
    // =====================================================================
    private Scene buatSceneLogin() {
        Label judul = new Label("SMART LAUNDRY");
        judul.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0d47a1;");
        Label subjudul = new Label("Silakan login sebagai petugas");
        subjudul.setStyle("-fx-text-fill: #616161;");

        fieldUser = new TextField();
        fieldUser.setPromptText("Username");
        fieldPass = new PasswordField();
        fieldPass.setPromptText("Password");

        // GridPane: form login (kolom 0 = label, kolom 1 = isian)
        GridPane formLogin = new GridPane();
        formLogin.setHgap(10);
        formLogin.setVgap(12);
        formLogin.setAlignment(Pos.CENTER);
        formLogin.add(new Label("Username:"), 0, 0);
        formLogin.add(fieldUser, 1, 0);
        formLogin.add(new Label("Password:"), 0, 1);
        formLogin.add(fieldPass, 1, 1);

        labelErrorLogin = new Label("");
        labelErrorLogin.setStyle("-fx-text-fill: #d32f2f;");

        Button tombolMasuk = new Button("Masuk");
        Button tombolBatal = new Button("Keluar");
        aturTombol(tombolMasuk, STYLE_TOMBOL, STYLE_HOVER);
        aturTombol(tombolBatal, STYLE_LOGOUT, STYLE_LOGOUT_HOVER);

        // ActionEvent: klik tombol, dan Enter di PasswordField
        tombolMasuk.setOnAction(e -> prosesLogin());
        fieldPass.setOnAction(e -> prosesLogin());
        tombolBatal.setOnAction(e -> {
            outlet.simpanDataKeFile();
            stage.close();
        });

        HBox barisTombol = new HBox(10, tombolMasuk, tombolBatal);
        barisTombol.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, judul, subjudul, formLogin, labelErrorLogin, barisTombol);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #e3f2fd;");

        return new Scene(root, 420, 360);
    }

    private void prosesLogin() {
        if (USERNAME.equals(fieldUser.getText().trim()) && PASSWORD.equals(fieldPass.getText())) {
            TransaksiLaundry.catatLog("LOGIN | petugas " + USERNAME);
            tampilkanDashboard();
        } else {
            labelErrorLogin.setText("Username atau password salah!");
            fieldPass.clear();
        }
    }

    // =====================================================================
    //  SCENE 2: DASHBOARD  (BorderPane: Top, Left, Center, Bottom)
    // =====================================================================
    private Scene buatSceneDashboard() {
        dashRoot = new BorderPane();

        // ---------- TOP: navbar (HBox) ----------
        Label judul = new Label("Smart Laundry Dashboard");
        judul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label labelUser = new Label("Petugas: " + USERNAME);
        labelUser.setStyle("-fx-text-fill: white;");
        HBox navbar = new HBox(10, judul, spacer, labelUser);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(12, 15, 12, 15));
        navbar.setStyle("-fx-background-color: #0d47a1;");
        dashRoot.setTop(navbar);

        // ---------- LEFT: sidebar menu (VBox) ----------
        Button btnDaftar = new Button("Daftar Order");
        Button btnTambah = new Button("Tambah Order");
        Button btnPelanggan = new Button("Data Pelanggan");
        Button btnPendapatan = new Button("Total Pendapatan");
        Button btnLog = new Button("Log Transaksi");
        Button btnSimpan = new Button("Simpan Data");
        Button btnLogout = new Button("Logout");

        for (Button b : new Button[]{btnDaftar, btnTambah, btnPelanggan, btnPendapatan, btnLog, btnSimpan}) {
            b.setMaxWidth(Double.MAX_VALUE);
            aturTombol(b, STYLE_TOMBOL, STYLE_HOVER);
        }
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        aturTombol(btnLogout, STYLE_LOGOUT, STYLE_LOGOUT_HOVER);

        VBox sidebar = new VBox(10, btnDaftar, btnTambah, btnPelanggan, btnPendapatan, btnLog, btnSimpan, btnLogout);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(190);
        sidebar.setStyle("-fx-background-color: #e3f2fd;");
        dashRoot.setLeft(sidebar);

        // ---------- CENTER (1): panel daftar order ----------
        panelDaftar = buatPanelDaftar();

        // ---------- CENTER (2): form tambah order (GridPane) ----------
        panelForm = buatPanelForm();

        dashRoot.setCenter(panelDaftar);

        // ---------- BOTTOM: status bar (HBox) ----------
        labelStatus = new Label("Siap.");
        labelJumlah = new Label("");
        Region spacerBawah = new Region();
        HBox.setHgrow(spacerBawah, Priority.ALWAYS);
        HBox statusBar = new HBox(10, labelStatus, spacerBawah, labelJumlah);
        statusBar.setPadding(new Insets(6, 15, 6, 15));
        statusBar.setStyle("-fx-background-color: #eeeeee; -fx-border-color: #bdbdbd; -fx-border-width: 1 0 0 0;");
        dashRoot.setBottom(statusBar);

        // ---------- ActionEvent sidebar ----------
        btnDaftar.setOnAction(e -> {
            dashRoot.setCenter(panelDaftar);
            tampilkanDaftar("");
            setStatus("Menampilkan semua order.");
        });
        btnTambah.setOnAction(e -> {
            kosongkanForm();
            dashRoot.setCenter(panelForm);
            setStatus("Isi form untuk menambah order baru.");
        });
        btnPelanggan.setOnAction(e -> {
            dashRoot.setCenter(panelDaftar);
            areaDetail.setText(outlet.getSemuaPelangganTeks());
            setStatus("Menampilkan data pelanggan (" + outlet.getJumlahPelanggan() + ").");
        });
        btnPendapatan.setOnAction(e -> {
            dashRoot.setCenter(panelDaftar);
            areaDetail.setText(outlet.getInfoOutletTeks());
            setStatus(String.format("Total pendapatan: Rp %,.0f", outlet.hitungTotalPendapatan()));
        });
        btnLog.setOnAction(e -> {
            dashRoot.setCenter(panelDaftar);
            areaDetail.setText(outlet.bacaLogTeks());
            setStatus("Menampilkan isi " + TransaksiLaundry.FILE_LOG);
        });
        btnSimpan.setOnAction(e -> {
            outlet.simpanDataKeFile();
            TransaksiLaundry.catatLog("SIMPAN DATA | " + outlet.getJumlahPesanan() + " order");
            setStatus("Data berhasil disimpan ke " + Outlet.FILE_DATA);
        });
        btnLogout.setOnAction(e -> {
            outlet.simpanDataKeFile();
            TransaksiLaundry.catatLog("LOGOUT | petugas " + USERNAME);
            tampilkanLogin();
        });

        // KeyEvent: shortcut ESC di mana saja pada dashboard -> kembali ke daftar
        Scene scene = new Scene(dashRoot, 1000, 650);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fieldCari.clear();
                dashRoot.setCenter(panelDaftar);
                tampilkanDaftar("");
                setStatus("Pintasan ESC: kembali ke daftar order.");
            }
        });
        return scene;
    }

    // ---------- Panel daftar order: HBox pencarian + ListView + TextArea ----------
    private VBox buatPanelDaftar() {
        fieldCari = new TextField();
        fieldCari.setPromptText("Cari nama / layanan / pakaian... (ESC untuk reset)");
        HBox.setHgrow(fieldCari, Priority.ALWAYS);
        Button tombolCari = new Button("Cari");
        aturTombol(tombolCari, STYLE_TOMBOL, STYLE_HOVER);
        HBox barCari = new HBox(10, new Label("Pencarian:"), fieldCari, tombolCari);
        barCari.setAlignment(Pos.CENTER_LEFT);

        // KeyEvent: live search setiap tombol dilepas
        fieldCari.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fieldCari.clear();
            }
            tampilkanDaftar(fieldCari.getText());
        });
        // ActionEvent: tombol Cari / Enter
        tombolCari.setOnAction(e -> tampilkanDaftar(fieldCari.getText()));
        fieldCari.setOnAction(e -> tampilkanDaftar(fieldCari.getText()));

        listPesanan = new ListView<>();
        listPesanan.setPrefHeight(250);
        listPesanan.setCellFactory(lv -> new ListCell<Pesanan>() {
            @Override
            protected void updateItem(Pesanan item, boolean kosong) {
                super.updateItem(item, kosong);
                setText(kosong || item == null ? null : item.getRingkasan());
            }
        });

        // MouseEvent: double-click pada baris -> tampilkan detail lengkap
        listPesanan.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Pesanan dipilih = listPesanan.getSelectionModel().getSelectedItem();
                if (dipilih != null) {
                    areaDetail.setText(buatDetailTeks(dipilih));
                    setStatus("Double-click: detail order #" + dipilih.getIdOrder());
                }
            }
        });
        // MouseEvent: efek hover pada ListView
        listPesanan.setOnMouseEntered(e -> listPesanan.setStyle("-fx-border-color: #1e88e5;"));
        listPesanan.setOnMouseExited(e -> listPesanan.setStyle(""));

        areaDetail = new TextArea();
        areaDetail.setEditable(false);
        areaDetail.setWrapText(true);
        areaDetail.setStyle("-fx-font-family: 'Monospaced';");
        areaDetail.setText("Double-click sebuah order pada daftar untuk melihat detailnya.");
        VBox.setVgrow(areaDetail, Priority.ALWAYS);

        Label labelDaftar = new Label("Daftar Order");
        labelDaftar.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        VBox panel = new VBox(10, labelDaftar, barCari, listPesanan, new Label("Detail / Informasi:"), areaDetail);
        panel.setPadding(new Insets(15));
        return panel;
    }

    // ---------- Panel form tambah order (GridPane) ----------
    private GridPane buatPanelForm() {
        comboJenis = new ComboBox<>();
        comboJenis.getItems().addAll("Cuci Reguler", "Cuci Kering", "Cuci Setrika", "Cuci Express");
        comboJenis.setValue("Cuci Reguler");

        fieldNama = new TextField();
        fieldPakaian = new TextField();
        fieldBerat = new TextField();
        fieldBerat.setPromptText("contoh: 3.5");
        fieldExtra1 = new TextField();
        fieldExtra2 = new TextField();
        labelExtra1 = new Label();
        labelExtra2 = new Label();
        checkLipat = new CheckBox("Dilipat rapi");
        labelPesanForm = new Label("");

        Button tombolSimpan = new Button("Simpan Order");
        Button tombolBatal = new Button("Batal");
        aturTombol(tombolSimpan, STYLE_TOMBOL, STYLE_HOVER);
        aturTombol(tombolBatal, STYLE_LOGOUT, STYLE_LOGOUT_HOVER);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(12);
        grid.setVgap(12);

        Label judul = new Label("Tambah Order Baru");
        judul.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        grid.add(judul, 0, 0, 2, 1);
        grid.add(new Label("Jenis layanan:"), 0, 1);
        grid.add(comboJenis, 1, 1);
        grid.add(new Label("Nama pelanggan:"), 0, 2);
        grid.add(fieldNama, 1, 2);
        grid.add(new Label("Jenis pakaian:"), 0, 3);
        grid.add(fieldPakaian, 1, 3);
        grid.add(new Label("Berat (kg):"), 0, 4);
        grid.add(fieldBerat, 1, 4);
        grid.add(labelExtra1, 0, 5);
        grid.add(fieldExtra1, 1, 5);
        grid.add(labelExtra2, 0, 6);
        grid.add(fieldExtra2, 1, 6);
        grid.add(checkLipat, 1, 7);
        grid.add(labelPesanForm, 0, 8, 2, 1);
        grid.add(new HBox(10, tombolSimpan, tombolBatal), 1, 9);

        // Komponen yang disembunyikan tidak memakai ruang di GridPane
        for (javafx.scene.Node n : new javafx.scene.Node[]{labelExtra1, fieldExtra1, labelExtra2, fieldExtra2, checkLipat}) {
            n.managedProperty().bind(n.visibleProperty());
        }

        // ActionEvent pada ComboBox: ubah isian tambahan sesuai layanan
        comboJenis.setOnAction(e -> sesuaikanFormDenganJenis());
        sesuaikanFormDenganJenis();

        tombolSimpan.setOnAction(e -> simpanOrderBaru());
        tombolBatal.setOnAction(e -> {
            dashRoot.setCenter(panelDaftar);
            setStatus("Penambahan order dibatalkan.");
        });
        return grid;
    }

    private void sesuaikanFormDenganJenis() {
        String jenis = comboJenis.getValue();
        boolean kering = "Cuci Kering".equals(jenis);
        boolean setrika = "Cuci Setrika".equals(jenis);
        boolean express = "Cuci Express".equals(jenis);

        labelExtra1.setVisible(kering || setrika || express);
        fieldExtra1.setVisible(kering || setrika || express);
        labelExtra2.setVisible(kering);
        fieldExtra2.setVisible(kering);
        checkLipat.setVisible(setrika);

        if (kering) {
            labelExtra1.setText("Suhu pengering (40-90 C):");
            labelExtra2.setText("Durasi (10-120 menit):");
        } else if (setrika) {
            labelExtra1.setText("Jenis pewangi:");
        } else if (express) {
            labelExtra1.setText("Target selesai (3-12 jam):");
        }
        fieldExtra1.clear();
        fieldExtra2.clear();
    }

    // =====================================================================
    //  LOGIKA: integrasi GUI <-> class model (Outlet, Pesanan, dst.)
    // =====================================================================
    private void simpanOrderBaru() {
        try {
            String nama = fieldNama.getText();
            String pakaian = fieldPakaian.getText();
            double berat = Double.parseDouble(fieldBerat.getText().trim().replace(',', '.'));

            Pesanan baru;   // referensi superclass (polimorfisme)
            switch (comboJenis.getValue()) {
                case "Cuci Kering":
                    baru = new CuciKering(nama, pakaian, berat,
                            Integer.parseInt(fieldExtra1.getText().trim()),
                            Integer.parseInt(fieldExtra2.getText().trim()));
                    break;
                case "Cuci Setrika":
                    baru = new CuciSetrika(nama, pakaian, berat, fieldExtra1.getText(), checkLipat.isSelected());
                    break;
                case "Cuci Express":
                    baru = new CuciExpress(nama, pakaian, berat, Integer.parseInt(fieldExtra1.getText().trim()));
                    break;
                default:
                    baru = new CuciReguler(nama, pakaian, berat);
            }

            outlet.tambahPesanan(baru);
            TransaksiLaundry.catatLog("ORDER BARU | #" + baru.getIdOrder() + " " + baru.getJenisLayanan()
                    + " | " + baru.getNamaPelanggan() + " | " + baru.getBeratKg() + " kg");

            dashRoot.setCenter(panelDaftar);
            tampilkanDaftar("");
            areaDetail.setText("Order baru berhasil ditambahkan:\n\n" + buatDetailTeks(baru));
            setStatus("Order #" + baru.getIdOrder() + " berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            labelPesanForm.setStyle("-fx-text-fill: #d32f2f;");
            labelPesanForm.setText("Berat / suhu / durasi / target harus berupa angka!");
        } catch (DataTidakValidException ex) {
            labelPesanForm.setStyle("-fx-text-fill: #d32f2f;");
            labelPesanForm.setText(ex.getMessage());
        }
    }

    /** Detail order untuk TextArea; memanfaatkan interface DapatDiantar / DapatDinilai lewat instanceof. */
    private String buatDetailTeks(Pesanan p) {
        StringBuilder sb = new StringBuilder(p.getInfoTeks());
        sb.append("\nPengantaran: ")
          .append(p instanceof DapatDiantar ? "tersedia antar ke rumah" : "ambil sendiri di outlet");
        sb.append("\nRating     : ").append(p instanceof DapatDinilai ? "dapat dinilai" : "belum mendukung rating");
        return sb.toString();
    }

    private void tampilkanDaftar(String kata) {
        listPesanan.getItems().setAll(outlet.filterPesanan(kata));
        labelJumlah.setText("Menampilkan " + listPesanan.getItems().size() + " dari "
                + outlet.getJumlahPesanan() + " order");
    }

    private void kosongkanForm() {
        fieldNama.clear();
        fieldPakaian.clear();
        fieldBerat.clear();
        checkLipat.setSelected(false);
        labelPesanForm.setText("");
        comboJenis.setValue("Cuci Reguler");
        sesuaikanFormDenganJenis();
    }

    private void setStatus(String teks) {
        labelStatus.setText(teks);
    }

    /** MouseEvent: efek hover (setOnMouseEntered / setOnMouseExited) pada tombol. */
    private void aturTombol(Button b, String normal, String hover) {
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
    }

    // ================= DATA AWAL (dipakai saat file data belum ada) =================
    private void isiDataAwal() {
        try {
            outlet.tambahPesanan(new CuciReguler("Budi", "Kaos", 3.5));
            outlet.tambahPesanan(new CuciKering("Siti", "Jeans", 4.0, 60, 45));
            outlet.tambahPesanan(new CuciSetrika("Andi", "Kemeja", 2.5, "Lavender", true));
            outlet.tambahPesanan(new CuciSetrika("Dewi", "Seragam", 5.0, "Mawar", false));
            outlet.tambahPesanan(new CuciKering("Rina", "Handuk", 3.0, 70, 60));
            outlet.tambahPesanan(new CuciExpress("Tono", "Jas", 2.0, 6));

            outlet.tambahPelanggan(new Pelanggan("P001", "Budi", "081234567890"));
            outlet.tambahPelanggan(new Pelanggan("P002", "Siti", "082345678901"));
            outlet.tambahPelanggan(new Pelanggan("P003", "Andi", "083456789012"));
        } catch (DataTidakValidException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Gagal memuat data awal: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
