package com.mycompany.laundryitemm;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Controller untuk DashboardView.fxml (Modul 14).
 *
 * Nama variabel @FXML WAJIB sama persis dengan fx:id di FXML.
 * initialize() dipanggil otomatis oleh FXMLLoader setelah semua @FXML selesai disuntikkan.
 * Data (Outlet) diberikan dari SmartLaundry lewat method init().
 */
public class DashboardController {

    private static final String BORDER_ERROR = "-fx-border-color: red;";

    // ===== Header / status =====
    @FXML private Label lblUser;
    @FXML private Label lblStatus;

    // ===== Tab Order: form =====
    @FXML private ToggleGroup tgJenis;
    @FXML private RadioButton rbReguler, rbKering, rbSetrika, rbExpress;
    @FXML private ComboBox<Pelanggan> cbPelanggan;
    @FXML private TextField tfPakaian, tfBerat, tfExtra1, tfExtra2;
    @FXML private DatePicker dpTanggal;
    @FXML private CheckBox chkLipat;
    @FXML private TextArea taCatatan;
    @FXML private Label lblExtra1, lblExtra2;
    @FXML private VBox boxExtra1, boxExtra2;
    @FXML private Label lblErrPelanggan, lblErrPakaian, lblErrBerat, lblErrTanggal, lblErrExtra1, lblErrExtra2;
    @FXML private Button btnSimpan, btnReset;

    // ===== Tab Order: daftar =====
    @FXML private TextField tfCari;
    @FXML private ListView<Pesanan> lvOrder;

    // ===== Tab Pelanggan =====
    @FXML private TextField tfIdPel, tfNamaPel, tfHpPel, tfEmailPel;
    @FXML private Label lblErrIdPel, lblErrNamaPel, lblErrHpPel, lblErrEmailPel;
    @FXML private ListView<Pelanggan> lvPelanggan;

    // ===== Tab Transaksi & Log =====
    @FXML private ComboBox<Pelanggan> cbTrxPelanggan;
    @FXML private ComboBox<Pesanan> cbTrxOrder;
    @FXML private TextArea taLog;

    // ===== Model & callback dari SmartLaundry =====
    private Outlet outlet;
    private Runnable aksiLogout;

    // =====================================================================
    //  INISIALISASI
    // =====================================================================

    /** Dipanggil otomatis oleh FXMLLoader. Di sini outlet belum tersedia, jadi hanya menyiapkan komponen. */
    @FXML
    public void initialize() {
        dpTanggal.setValue(LocalDate.now());

        // Tampilan teks untuk ComboBox & ListView yang berisi objek
        StringConverter<Pelanggan> konverterPelanggan = new StringConverter<Pelanggan>() {
            @Override public String toString(Pelanggan p) { return p == null ? "" : p.getIdPelanggan() + " - " + p.getNama(); }
            @Override public Pelanggan fromString(String s) { return null; }
        };
        StringConverter<Pesanan> konverterPesanan = new StringConverter<Pesanan>() {
            @Override public String toString(Pesanan p) {
                return p == null ? "" : "#" + p.getIdOrder() + " " + p.getJenisLayanan() + " - " + p.getNamaPelanggan();
            }
            @Override public Pesanan fromString(String s) { return null; }
        };
        cbPelanggan.setConverter(konverterPelanggan);
        cbTrxPelanggan.setConverter(konverterPelanggan);
        cbTrxOrder.setConverter(konverterPesanan);

        lvOrder.setCellFactory(lv -> new ListCell<Pesanan>() {
            @Override protected void updateItem(Pesanan item, boolean kosong) {
                super.updateItem(item, kosong);
                setText(kosong || item == null ? null : item.getRingkasan());
            }
        });
        lvPelanggan.setCellFactory(lv -> new ListCell<Pelanggan>() {
            @Override protected void updateItem(Pelanggan item, boolean kosong) {
                super.updateItem(item, kosong);
                setText(kosong || item == null ? null : item.getInfoTeks());
            }
        });

        // Komponen yang disembunyikan tidak memakai ruang di GridPane
        for (Node n : new Node[]{lblExtra1, boxExtra1, lblExtra2, boxExtra2, chkLipat}) {
            n.managedProperty().bind(n.visibleProperty());
        }
        sesuaikanFormDenganJenis();
    }

    /** Dipanggil SmartLaundry setelah FXML dimuat: menyerahkan model dan callback logout. */
    public void init(Outlet outlet, String namaUser, Runnable aksiLogout) {
        this.outlet = outlet;
        this.aksiLogout = aksiLogout;
        lblUser.setText("Petugas: " + namaUser);
        muatUlangSemua();
        setStatus("Selamat datang, " + namaUser + "!");
    }

    // =====================================================================
    //  EVENT HANDLING (memanfaatkan parameter event)
    // =====================================================================

    /** ActionEvent: dua tombol memakai satu handler, dibedakan dengan event.getSource(). */
    @FXML
    private void handleOperasi(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnSimpan".equals(sumber.getId())) {
            handleSimpan();
        } else if ("btnReset".equals(sumber.getId())) {
            resetFormOrder();
            setStatus("Form order direset.");
        }
    }

    /** ActionEvent: RadioButton jenis layanan; sumbernya diambil dari event. */
    @FXML
    private void handleJenis(ActionEvent event) {
        RadioButton dipilih = (RadioButton) event.getSource();
        sesuaikanFormDenganJenis();
        setStatus("Layanan dipilih: " + dipilih.getText());
    }

    /** KeyEvent (KEY_TYPED): hanya angka, titik, dan koma boleh diketik; selain itu dibatalkan dengan consume(). */
    @FXML
    private void handleBeratTyped(KeyEvent event) {
        String karakter = event.getCharacter();
        if (!karakter.matches("[0-9.,]")) {
            event.consume();
        }
    }

    /** KeyEvent (KEY_PRESSED): tombol ENTER memicu simpan. */
    @FXML
    private void handleEnterSimpan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleSimpan();
        }
    }

    /** KeyEvent (KEY_RELEASED): live search; ESC mengosongkan kolom pencarian. */
    @FXML
    private void handleCari(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear();
        }
        refreshOrder();
    }

    /** MouseEvent: double-click tombol kiri untuk melihat detail order. */
    @FXML
    private void handleKlikOrder(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            Pesanan dipilih = lvOrder.getSelectionModel().getSelectedItem();
            if (dipilih != null) {
                DialogHelper.info("Detail Order #" + dipilih.getIdOrder(), buatDetailTeks(dipilih));
            }
        }
    }

    @FXML
    private void handleKlikPelanggan(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            Pelanggan dipilih = lvPelanggan.getSelectionModel().getSelectedItem();
            if (dipilih != null) {
                DialogHelper.info("Detail Pelanggan", "ID     : " + dipilih.getIdPelanggan()
                        + "\nNama   : " + dipilih.getNama()
                        + "\nNo. HP : " + dipilih.getNoHp()
                        + "\nEmail  : " + (dipilih.getEmail().isEmpty() ? "-" : dipilih.getEmail()));
            }
        }
    }

    // =====================================================================
    //  FORM ORDER: VALIDASI + ERROR HANDLING
    // =====================================================================

    private void handleSimpan() {
        bersihkanErrorOrder();
        boolean valid = true;

        // 1. Validasi keberadaan: ComboBox tidak boleh null
        Pelanggan pelanggan = cbPelanggan.getValue();
        if (pelanggan == null) {
            tandaiError(lblErrPelanggan, cbPelanggan, "Pilih pelanggan terlebih dahulu.");
            valid = false;
        }

        // 2. Validasi keberadaan + panjang karakter
        String pakaian = tfPakaian.getText().trim();
        if (pakaian.isEmpty()) {
            tandaiError(lblErrPakaian, tfPakaian, "Jenis pakaian wajib diisi.");
            valid = false;
        } else if (pakaian.length() > 30) {
            tandaiError(lblErrPakaian, tfPakaian, "Maksimal 30 karakter.");
            valid = false;
        }

        // 3. Validasi tipe data + rentang nilai
        double berat = 0;
        String teksBerat = tfBerat.getText().trim().replace(',', '.');
        if (teksBerat.isEmpty()) {
            tandaiError(lblErrBerat, tfBerat, "Berat wajib diisi.");
            valid = false;
        } else {
            try {
                berat = Double.parseDouble(teksBerat);
                if (berat <= 0 || berat > 50) {
                    tandaiError(lblErrBerat, tfBerat, "Berat harus lebih dari 0 dan maksimal 50 kg.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                tandaiError(lblErrBerat, tfBerat, "Berat harus berupa angka (contoh: 3.5).");
                valid = false;
            }
        }

        // 4. Validasi tanggal: wajib diisi dan tidak boleh di masa depan
        LocalDate tanggal = dpTanggal.getValue();
        if (tanggal == null) {
            tandaiError(lblErrTanggal, dpTanggal, "Tanggal masuk wajib dipilih.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            tandaiError(lblErrTanggal, dpTanggal, "Tanggal tidak boleh melewati hari ini.");
            valid = false;
        }

        // 5. Validasi isian khusus layanan
        String jenis = jenisTerpilih();
        int angka1 = 0, angka2 = 0;
        if ("Cuci Kering".equals(jenis)) {
            Integer suhu = bacaAngka(tfExtra1, lblErrExtra1, "Suhu", 40, 90);
            Integer durasi = bacaAngka(tfExtra2, lblErrExtra2, "Durasi", 10, 120);
            if (suhu == null || durasi == null) valid = false; else { angka1 = suhu; angka2 = durasi; }
        } else if ("Cuci Setrika".equals(jenis)) {
            if (tfExtra1.getText().trim().isEmpty()) {
                tandaiError(lblErrExtra1, tfExtra1, "Jenis pewangi wajib diisi.");
                valid = false;
            }
        } else if ("Cuci Express".equals(jenis)) {
            Integer target = bacaAngka(tfExtra1, lblErrExtra1, "Target selesai", 3, 12);
            if (target == null) valid = false; else angka1 = target;
        }

        if (!valid) {
            setStatus("Validasi gagal, periksa isian yang bertanda merah.");
            DialogHelper.warning("Validasi Gagal", "Beberapa isian belum valid.\nPeriksa kolom yang bertanda merah.");
            return;
        }

        // ===== Proses simpan dibungkus try-catch agar GUI tidak crash =====
        try {
            Pesanan baru;   // referensi superclass (polimorfisme)
            switch (jenis) {
                case "Cuci Kering":
                    baru = new CuciKering(pelanggan.getNama(), pakaian, berat, angka1, angka2);
                    break;
                case "Cuci Setrika":
                    baru = new CuciSetrika(pelanggan.getNama(), pakaian, berat, tfExtra1.getText().trim(), chkLipat.isSelected());
                    break;
                case "Cuci Express":
                    baru = new CuciExpress(pelanggan.getNama(), pakaian, berat, angka1);
                    break;
                default:
                    baru = new CuciReguler(pelanggan.getNama(), pakaian, berat);
            }
            baru.setTanggalMasuk(tanggal);
            baru.setCatatan(taCatatan.getText());

            outlet.tambahPesanan(baru);
            TransaksiLaundry.catatLog("ORDER BARU | #" + baru.getIdOrder() + " " + baru.getJenisLayanan()
                    + " | " + baru.getNamaPelanggan() + " | " + baru.getBeratKg() + " kg");

            muatUlangOrder();
            resetFormOrder();
            setStatus("Order #" + baru.getIdOrder() + " berhasil ditambahkan.");
            DialogHelper.info("Berhasil", "Order #" + baru.getIdOrder() + " (" + baru.getJenisLayanan()
                    + ") atas nama " + baru.getNamaPelanggan() + " berhasil disimpan.");
        } catch (DataTidakValidException e) {
            // Custom exception dari lapisan model
            DialogHelper.error("Data Ditolak Model", e.getMessage());
        } catch (NullPointerException e) {
            DialogHelper.error("Kesalahan Data", "Ada isian yang belum terisi dengan benar.");
        } catch (Exception e) {
            // Penangkap darurat untuk error tak terduga
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Membaca angka bulat dari TextField dengan validasi tipe + rentang. Mengembalikan null jika tidak valid. */
    private Integer bacaAngka(TextField field, Label labelError, String nama, int min, int maks) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            tandaiError(labelError, field, nama + " wajib diisi.");
            return null;
        }
        try {
            int nilai = Integer.parseInt(teks);
            if (nilai < min || nilai > maks) {
                tandaiError(labelError, field, nama + " harus antara " + min + " dan " + maks + ".");
                return null;
            }
            return nilai;
        } catch (NumberFormatException e) {
            tandaiError(labelError, field, nama + " harus berupa angka bulat.");
            return null;
        }
    }

    // =====================================================================
    //  AKSI PADA ORDER TERPILIH: ALERT & DIALOG
    // =====================================================================

    /** AlertType.CONFIRMATION + Optional<ButtonType> (di dalam DialogHelper.konfirmasi). */
    @FXML
    private void handleHapusOrder() {
        Pesanan dipilih = lvOrder.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            DialogHelper.warning("Belum Ada Pilihan", "Pilih order yang ingin dihapus pada daftar.");
            return;
        }
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Order #" + dipilih.getIdOrder(),
                "Apakah Anda yakin ingin menghapus order milik " + dipilih.getNamaPelanggan() + "?");
        if (!setuju) {
            setStatus("Penghapusan dibatalkan.");
            return;
        }
        try {
            outlet.hapusPesanan(dipilih.getIdOrder());
            TransaksiLaundry.catatLog("HAPUS ORDER | #" + dipilih.getIdOrder());
            muatUlangOrder();
            setStatus("Order #" + dipilih.getIdOrder() + " dihapus.");
            DialogHelper.info("Terhapus", "Order #" + dipilih.getIdOrder() + " telah dihapus.");
        } catch (DataTidakDitemukanException e) {
            DialogHelper.error("Gagal Menghapus", e.getMessage());
        }
    }

    /** ChoiceDialog: memilih rating 1-5 (hanya untuk layanan yang mengimplementasikan DapatDinilai). */
    @FXML
    private void handleRating() {
        Pesanan dipilih = lvOrder.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            DialogHelper.warning("Belum Ada Pilihan", "Pilih order yang ingin diberi rating.");
            return;
        }
        if (!(dipilih instanceof DapatDinilai)) {
            DialogHelper.warning("Tidak Didukung", dipilih.getJenisLayanan() + " belum mendukung rating.");
            return;
        }
        Optional<Integer> hasil = DialogHelper.pilih("Beri Rating", "Order #" + dipilih.getIdOrder(),
                "Rating (1-5):", 5, Arrays.asList(1, 2, 3, 4, 5));
        hasil.ifPresent(nilai -> {
            try {
                ((DapatDinilai) dipilih).beriRating(nilai);
                TransaksiLaundry.catatLog("RATING | Order #" + dipilih.getIdOrder() + " = " + nilai);
                setStatus("Rating " + nilai + " diberikan untuk order #" + dipilih.getIdOrder());
                DialogHelper.info("Terima Kasih", "Rating " + nilai + " tersimpan untuk order #" + dipilih.getIdOrder() + ".");
            } catch (IllegalArgumentException e) {
                DialogHelper.error("Rating Ditolak", e.getMessage());
            }
        });
    }

    /** TextInputDialog: mengubah catatan order terpilih. Optional.ifPresent aman dari NullPointerException. */
    @FXML
    private void handleCatatan() {
        Pesanan dipilih = lvOrder.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            DialogHelper.warning("Belum Ada Pilihan", "Pilih order yang catatannya ingin diubah.");
            return;
        }
        Optional<String> hasil = DialogHelper.inputTeks("Ubah Catatan", "Order #" + dipilih.getIdOrder(),
                "Catatan baru:", dipilih.getCatatan());
        hasil.ifPresent(teks -> {
            dipilih.setCatatan(teks);
            refreshOrder();
            setStatus("Catatan order #" + dipilih.getIdOrder() + " diperbarui.");
        });
    }

    @FXML
    private void handleAntar() {
        Pesanan dipilih = lvOrder.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            DialogHelper.warning("Belum Ada Pilihan", "Pilih order yang ingin diantar.");
            return;
        }
        if (dipilih instanceof DapatDiantar) {
            TransaksiLaundry.catatLog("ANTAR | Order #" + dipilih.getIdOrder() + " ke " + dipilih.getNamaPelanggan());
            DialogHelper.info("Pengantaran", "Order #" + dipilih.getIdOrder() + " akan diantar ke rumah "
                    + dipilih.getNamaPelanggan() + ".");
        } else {
            DialogHelper.warning("Tidak Didukung", dipilih.getJenisLayanan() + " tidak melayani pengantaran. Ambil sendiri di outlet.");
        }
    }

    // =====================================================================
    //  TAB PELANGGAN
    // =====================================================================

    @FXML
    private void handleTambahPelanggan() {
        bersihkanErrorPelanggan();
        boolean valid = true;

        String id = tfIdPel.getText().trim().toUpperCase();
        String nama = tfNamaPel.getText().trim();
        String hp = tfHpPel.getText().trim();
        String email = tfEmailPel.getText().trim();

        // Presence + format Regex + aturan bisnis (duplikasi)
        if (id.isEmpty()) {
            tandaiError(lblErrIdPel, tfIdPel, "ID wajib diisi.");
            valid = false;
        } else if (!id.matches("P\\d{3}")) {
            tandaiError(lblErrIdPel, tfIdPel, "Format ID harus P diikuti 3 angka (contoh: P004).");
            valid = false;
        } else if (outlet.idPelangganSudahAda(id)) {
            tandaiError(lblErrIdPel, tfIdPel, "ID " + id + " sudah terdaftar.");
            valid = false;
        }

        // Presence + panjang karakter
        if (nama.isEmpty()) {
            tandaiError(lblErrNamaPel, tfNamaPel, "Nama wajib diisi.");
            valid = false;
        } else if (nama.length() < 3 || nama.length() > 30) {
            tandaiError(lblErrNamaPel, tfNamaPel, "Nama harus 3-30 karakter.");
            valid = false;
        }

        // Regex nomor HP
        if (!hp.matches("\\d{8,15}")) {
            tandaiError(lblErrHpPel, tfHpPel, "No. HP harus 8-15 digit angka.");
            valid = false;
        }

        // Regex email
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            tandaiError(lblErrEmailPel, tfEmailPel, "Format email tidak valid.");
            valid = false;
        }

        if (!valid) {
            setStatus("Validasi pelanggan gagal.");
            DialogHelper.warning("Validasi Gagal", "Data pelanggan belum valid.\nPeriksa kolom yang bertanda merah.");
            return;
        }

        try {
            outlet.tambahPelanggan(new Pelanggan(id, nama, hp, email));
            TransaksiLaundry.catatLog("PELANGGAN BARU | " + id + " " + nama);
            muatUlangPelanggan();
            resetFormPelanggan();
            setStatus("Pelanggan " + nama + " berhasil ditambahkan.");
            DialogHelper.info("Berhasil", "Pelanggan " + nama + " (" + id + ") berhasil didaftarkan.");
        } catch (DataTidakValidException e) {
            DialogHelper.error("Data Ditolak Model", e.getMessage());
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleResetPelanggan() {
        resetFormPelanggan();
        setStatus("Form pelanggan direset.");
    }

    // =====================================================================
    //  TAB TRANSAKSI & LOG
    // =====================================================================

    @FXML
    private void handleProsesTransaksi() {
        Pelanggan pelanggan = cbTrxPelanggan.getValue();
        Pesanan pesanan = cbTrxOrder.getValue();
        if (pelanggan == null || pesanan == null) {
            DialogHelper.warning("Data Belum Lengkap", "Pilih pelanggan dan order terlebih dahulu.");
            return;
        }
        try {
            String ringkasan = TransaksiLaundry.buatTransaksiTeks(pelanggan, pesanan);
            handleRefreshLog();
            setStatus("Transaksi order #" + pesanan.getIdOrder() + " berhasil diproses.");
            DialogHelper.info("Transaksi Berhasil", ringkasan);
        } catch (DataTidakValidException e) {
            // Contoh error aturan bisnis: order bukan milik pelanggan yang dipilih
            DialogHelper.error("Transaksi Gagal", e.getMessage());
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefreshLog() {
        taLog.setText(outlet.bacaLogTeks());
        taLog.positionCaret(taLog.getLength());
        setStatus("Log dimuat ulang.");
    }

    @FXML
    private void handleSimpanData() {
        outlet.simpanDataKeFile();
        TransaksiLaundry.catatLog("SIMPAN DATA | " + outlet.getJumlahPesanan() + " order");
        setStatus("Data disimpan ke " + Outlet.FILE_DATA);
        DialogHelper.info("Tersimpan", "Data berhasil disimpan ke file " + Outlet.FILE_DATA + ".");
    }

    @FXML
    private void handleLogout() {
        if (DialogHelper.konfirmasi("Konfirmasi Logout", "Keluar dari dashboard?", "Data akan disimpan otomatis sebelum logout.")) {
            outlet.simpanDataKeFile();
            TransaksiLaundry.catatLog("LOGOUT");
            aksiLogout.run();
        }
    }

    // =====================================================================
    //  UTILITAS TAMPILAN
    // =====================================================================

    private String jenisTerpilih() {
        return ((RadioButton) tgJenis.getSelectedToggle()).getText();
    }

    private void sesuaikanFormDenganJenis() {
        String jenis = jenisTerpilih();
        boolean kering = "Cuci Kering".equals(jenis);
        boolean setrika = "Cuci Setrika".equals(jenis);
        boolean express = "Cuci Express".equals(jenis);

        lblExtra1.setVisible(kering || setrika || express);
        boxExtra1.setVisible(kering || setrika || express);
        lblExtra2.setVisible(kering);
        boxExtra2.setVisible(kering);
        chkLipat.setVisible(setrika);

        if (kering) {
            lblExtra1.setText("Suhu (40-90 C):");
            lblExtra2.setText("Durasi (menit):");
            tfExtra1.setPromptText("Contoh: 60");
            tfExtra2.setPromptText("Contoh: 45");
        } else if (setrika) {
            lblExtra1.setText("Jenis pewangi:");
            tfExtra1.setPromptText("Contoh: Lavender");
        } else if (express) {
            lblExtra1.setText("Target (3-12 jam):");
            tfExtra1.setPromptText("Contoh: 6");
        }
        tfExtra1.clear();
        tfExtra2.clear();
        lblErrExtra1.setText("");
        lblErrExtra2.setText("");
        tfExtra1.setStyle("");
        tfExtra2.setStyle("");
    }

    private void tandaiError(Label label, Node kontrol, String pesan) {
        label.setText(pesan);
        kontrol.setStyle(BORDER_ERROR);
    }

    private void bersihkanErrorOrder() {
        for (Label l : new Label[]{lblErrPelanggan, lblErrPakaian, lblErrBerat, lblErrTanggal, lblErrExtra1, lblErrExtra2}) {
            l.setText("");
        }
        for (Node n : new Node[]{cbPelanggan, tfPakaian, tfBerat, dpTanggal, tfExtra1, tfExtra2}) {
            n.setStyle("");
        }
    }

    private void bersihkanErrorPelanggan() {
        for (Label l : new Label[]{lblErrIdPel, lblErrNamaPel, lblErrHpPel, lblErrEmailPel}) {
            l.setText("");
        }
        for (Node n : new Node[]{tfIdPel, tfNamaPel, tfHpPel, tfEmailPel}) {
            n.setStyle("");
        }
    }

    private void resetFormOrder() {
        bersihkanErrorOrder();
        rbReguler.setSelected(true);
        cbPelanggan.setValue(null);
        tfPakaian.clear();
        tfBerat.clear();
        dpTanggal.setValue(LocalDate.now());
        chkLipat.setSelected(false);
        taCatatan.clear();
        sesuaikanFormDenganJenis();
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPel.clear();
        tfNamaPel.clear();
        tfHpPel.clear();
        tfEmailPel.clear();
    }

    private String buatDetailTeks(Pesanan p) {
        return p.getInfoTeks()
                + "\nPengantaran: " + (p instanceof DapatDiantar ? "tersedia antar ke rumah" : "ambil sendiri di outlet")
                + "\nRating     : " + (p instanceof DapatDinilai ? "dapat dinilai" : "belum mendukung rating");
    }

    private void refreshOrder() {
        lvOrder.getItems().setAll(outlet.filterPesanan(tfCari.getText()));
    }

    private void muatUlangOrder() {
        refreshOrder();
        cbTrxOrder.getItems().setAll(outlet.getDaftarPesanan());
    }

    private void muatUlangPelanggan() {
        lvPelanggan.getItems().setAll(outlet.getDaftarPelanggan());
        cbPelanggan.getItems().setAll(outlet.getDaftarPelanggan());
        cbTrxPelanggan.getItems().setAll(outlet.getDaftarPelanggan());
    }

    private void muatUlangSemua() {
        muatUlangOrder();
        muatUlangPelanggan();
        handleRefreshLog();
    }

    private void setStatus(String teks) {
        lblStatus.setText(teks);
    }
}
