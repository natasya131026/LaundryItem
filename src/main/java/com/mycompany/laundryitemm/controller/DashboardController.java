package com.mycompany.laundryitemm.controller;

import com.mycompany.laundryitemm.model.CuciExpress;
import com.mycompany.laundryitemm.model.CuciKering;
import com.mycompany.laundryitemm.model.CuciReguler;
import com.mycompany.laundryitemm.model.CuciSetrika;
import com.mycompany.laundryitemm.model.DapatDiantar;
import com.mycompany.laundryitemm.model.DapatDinilai;
import com.mycompany.laundryitemm.model.DataTidakDitemukanException;
import com.mycompany.laundryitemm.model.DataTidakValidException;
import com.mycompany.laundryitemm.model.JenisLayanan;
import com.mycompany.laundryitemm.model.Outlet;
import com.mycompany.laundryitemm.model.Pelanggan;
import com.mycompany.laundryitemm.model.Pesanan;
import com.mycompany.laundryitemm.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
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
 * CONTROLLER untuk DashboardView.fxml (Modul 14, direfactor di Modul 15).
 *
 * <p>Tugas class ini hanya: menerima event dari View, membaca isian form, memanggil Model, dan
 * memperbarui tampilan/Alert. Aturan validasi domain TIDAK ditulis di sini, melainkan dipanggil dari
 * Model (mis. {@link Pesanan#validasiBerat(double)}). Controller juga tidak menyentuh FileWriter/
 * FileOutputStream: seluruh File I/O dilakukan Model, dan {@link IOException}-nya ditampilkan lewat Alert.</p>
 *
 * <p>Nama variabel {@code @FXML} wajib sama persis dengan {@code fx:id} di FXML. Model disuntikkan
 * oleh SmartLaundry lewat {@link #setModel(Outlet)}.</p>
 */
public class DashboardController {

    // ===== Konstanta (Refactoring: Introduce Constant) =====
    private static final String STYLE_ERROR = "-fx-border-color: red;";
    private static final String ID_TOMBOL_SIMPAN = "btnSimpan";
    private static final String ID_TOMBOL_RESET = "btnReset";
    private static final String KARAKTER_BERAT_BOLEH = "[0-9.,]";
    private static final int KLIK_DETAIL = 2;

    private static final String JUDUL_BERHASIL = "Berhasil";
    private static final String JUDUL_VALIDASI = "Validasi Gagal";
    private static final String JUDUL_DITOLAK = "Data Ditolak Model";
    private static final String JUDUL_BELUM_PILIH = "Belum Ada Pilihan";
    private static final String JUDUL_TIDAK_DIDUKUNG = "Tidak Didukung";
    private static final String JUDUL_ERROR_FILE = "Kesalahan File";
    private static final String JUDUL_TRANSAKSI = "Transaksi Gagal";

    private static final String ERR_PELANGGAN_KOSONG = "Pilih pelanggan terlebih dahulu.";
    private static final String ERR_BERAT_KOSONG = "Berat wajib diisi.";
    private static final String ERR_BERAT_ANGKA = "Berat harus berupa angka (contoh: 3.5).";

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

    // ===== Model & callback yang disuntikkan SmartLaundry =====
    private Outlet outlet;
    private Runnable aksiLogout;

    /** Data hasil pembacaan form order yang sudah lolos validasi tampilan. */
    private static final class FormOrder {
        private Pelanggan pelanggan;
        private JenisLayanan jenis;
        private String pakaian;
        private double berat;
        private LocalDate tanggal;
        private int angka1;
        private int angka2;
        private String teks = "";
    }

    /** Fungsi pemeriksaan milik Model yang bisa melempar DataTidakValidException. */
    @FunctionalInterface
    private interface PemeriksaModel {
        void periksa() throws DataTidakValidException;
    }

    // =====================================================================
    //  INISIALISASI DAN DEPENDENCY INJECTION
    // =====================================================================

    /** Dipanggil otomatis oleh FXMLLoader. Model belum tersedia, jadi hanya menyiapkan komponen. */
    @FXML
    public void initialize() {
        dpTanggal.setValue(LocalDate.now());
        pasangKonverter();
        pasangCellFactory();
        // Komponen yang disembunyikan tidak memakai ruang di GridPane
        for (Node n : new Node[]{lblExtra1, boxExtra1, lblExtra2, boxExtra2, chkLipat}) {
            n.managedProperty().bind(n.visibleProperty());
        }
        sesuaikanFormDenganJenis();
    }

    /**
     * Dependency Injection: menerima Model dari SmartLaundry lalu mengisi seluruh tampilan.
     *
     * @param outlet model utama aplikasi
     */
    public void setModel(Outlet outlet) {
        this.outlet = outlet;
        muatUlangSemua();
    }

    /**
     * @param namaPetugas nama petugas yang login
     */
    public void setPetugas(String namaPetugas) {
        lblUser.setText("Petugas: " + namaPetugas);
        setStatus("Selamat datang, " + namaPetugas + "!");
    }

    /**
     * @param aksiLogout dipanggil setelah logout dikonfirmasi dan data tersimpan
     */
    public void setAksiLogout(Runnable aksiLogout) {
        this.aksiLogout = aksiLogout;
    }

    private void pasangKonverter() {
        StringConverter<Pelanggan> konverterPelanggan = new StringConverter<Pelanggan>() {
            @Override public String toString(Pelanggan p) { return p == null ? "" : p.getIdPelanggan() + " - " + p.getNama(); }
            @Override public Pelanggan fromString(String s) { return null; }
        };
        StringConverter<Pesanan> konverterPesanan = new StringConverter<Pesanan>() {
            @Override public String toString(Pesanan p) {
                return p == null ? "" : "#" + p.getIdOrder() + " " + p.getJenisLayanan().getLabel() + " - " + p.getNamaPelanggan();
            }
            @Override public Pesanan fromString(String s) { return null; }
        };
        cbPelanggan.setConverter(konverterPelanggan);
        cbTrxPelanggan.setConverter(konverterPelanggan);
        cbTrxOrder.setConverter(konverterPesanan);
    }

    private void pasangCellFactory() {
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
    }

    // =====================================================================
    //  EVENT HANDLING (memanfaatkan parameter event)
    // =====================================================================

    /**
     * ActionEvent: dua tombol memakai satu handler, dibedakan dengan event.getSource().
     *
     * @param event event klik dari tombol Simpan atau Reset
     */
    @FXML
    private void handleOperasi(ActionEvent event) {
        String idSumber = ((Button) event.getSource()).getId();
        if (ID_TOMBOL_SIMPAN.equals(idSumber)) {
            handleSimpan();
        } else if (ID_TOMBOL_RESET.equals(idSumber)) {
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
        if (!event.getCharacter().matches(KARAKTER_BERAT_BOLEH)) {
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
        if (!klikGanda(event)) {
            return;
        }
        Pesanan dipilih = lvOrder.getSelectionModel().getSelectedItem();
        if (dipilih != null) {
            DialogHelper.info("Detail Order #" + dipilih.getIdOrder(), buatDetailTeks(dipilih));
        }
    }

    /** MouseEvent: double-click tombol kiri untuk melihat detail pelanggan. */
    @FXML
    private void handleKlikPelanggan(MouseEvent event) {
        if (!klikGanda(event)) {
            return;
        }
        Pelanggan dipilih = lvPelanggan.getSelectionModel().getSelectedItem();
        if (dipilih != null) {
            DialogHelper.info("Detail Pelanggan", "ID     : " + dipilih.getIdPelanggan()
                    + "\nNama   : " + dipilih.getNama()
                    + "\nNo. HP : " + dipilih.getNoHp()
                    + "\nEmail  : " + (dipilih.getEmail().isEmpty() ? "-" : dipilih.getEmail()));
        }
    }

    private boolean klikGanda(MouseEvent event) {
        return event.getButton() == MouseButton.PRIMARY && event.getClickCount() == KLIK_DETAIL;
    }

    // =====================================================================
    //  FORM ORDER: baca form -> validasi lewat Model -> simpan
    // =====================================================================

    /** Alur simpan order: baca form, bila lolos buat objek Model lalu simpan. */
    private void handleSimpan() {
        bersihkanErrorOrder();
        FormOrder form = bacaFormOrder();
        if (form == null) {
            laporkanValidasiGagal("Beberapa isian belum valid.\nPeriksa kolom yang bertanda merah.",
                    "Validasi gagal, periksa isian yang bertanda merah.");
            return;
        }
        simpanOrder(form);
    }

    /**
     * Membaca seluruh isian form order. Setiap bagian diperiksa terpisah agar semua kolom
     * yang salah ditandai sekaligus (operator &= tidak melakukan short-circuit).
     *
     * @return data form, atau null jika ada isian yang tidak valid
     */
    private FormOrder bacaFormOrder() {
        FormOrder form = new FormOrder();
        form.jenis = jenisTerpilih();
        boolean valid = bacaPelanggan(form);
        valid &= bacaPakaian(form);
        valid &= bacaBerat(form);
        valid &= bacaTanggal(form);
        valid &= bacaIsianKhusus(form);
        return valid ? form : null;
    }

    private boolean bacaPelanggan(FormOrder form) {
        form.pelanggan = cbPelanggan.getValue();
        if (form.pelanggan == null) {
            tandaiError(lblErrPelanggan, cbPelanggan, ERR_PELANGGAN_KOSONG);
            return false;
        }
        return true;
    }

    private boolean bacaPakaian(FormOrder form) {
        form.pakaian = tfPakaian.getText().trim();
        return periksa(lblErrPakaian, tfPakaian, () -> Pesanan.validasiJenisPakaian(form.pakaian));
    }

    private boolean bacaBerat(FormOrder form) {
        String teks = tfBerat.getText().trim().replace(',', '.');
        if (teks.isEmpty()) {
            tandaiError(lblErrBerat, tfBerat, ERR_BERAT_KOSONG);
            return false;
        }
        try {
            form.berat = Double.parseDouble(teks);
        } catch (NumberFormatException e) {
            tandaiError(lblErrBerat, tfBerat, ERR_BERAT_ANGKA);
            return false;
        }
        return periksa(lblErrBerat, tfBerat, () -> Pesanan.validasiBerat(form.berat));
    }

    private boolean bacaTanggal(FormOrder form) {
        form.tanggal = dpTanggal.getValue();
        return periksa(lblErrTanggal, dpTanggal, () -> Pesanan.validasiTanggal(form.tanggal));
    }

    /** Isian khusus tiap layanan: Kering (suhu, durasi), Setrika (pewangi), Express (target jam). */
    private boolean bacaIsianKhusus(FormOrder form) {
        switch (form.jenis) {
            case KERING:
                boolean suhuValid = bacaAngka(tfExtra1, lblErrExtra1, "Suhu", v -> form.angka1 = v, CuciKering::validasiSuhu);
                boolean durasiValid = bacaAngka(tfExtra2, lblErrExtra2, "Durasi", v -> form.angka2 = v, CuciKering::validasiDurasi);
                return suhuValid && durasiValid;
            case SETRIKA:
                form.teks = tfExtra1.getText().trim();
                return periksa(lblErrExtra1, tfExtra1, () -> CuciSetrika.validasiPewangi(form.teks));
            case EXPRESS:
                return bacaAngka(tfExtra1, lblErrExtra1, "Target selesai", v -> form.angka1 = v, CuciExpress::validasiTargetJam);
            default:
                return true;   // REGULER tidak punya isian khusus
        }
    }

    /** Fungsi yang menerima angka bulat dan boleh melempar DataTidakValidException. */
    @FunctionalInterface
    private interface ValidatorAngka {
        void periksa(int nilai) throws DataTidakValidException;
    }

    /**
     * Membaca angka bulat dari TextField (cek tipe data), lalu memeriksa rentangnya lewat Model.
     *
     * @return true jika angka valid dan sudah disimpan lewat penerima
     */
    private boolean bacaAngka(TextField field, Label labelError, String nama,
                              java.util.function.IntConsumer penerima, ValidatorAngka validatorModel) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            tandaiError(labelError, field, nama + " wajib diisi.");
            return false;
        }
        int nilai;
        try {
            nilai = Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            tandaiError(labelError, field, nama + " harus berupa angka bulat.");
            return false;
        }
        if (!periksa(labelError, field, () -> validatorModel.periksa(nilai))) {
            return false;
        }
        penerima.accept(nilai);
        return true;
    }

    /** Menjalankan pemeriksaan Model; bila ditolak, pesan exception ditampilkan di bawah kolom. */
    private boolean periksa(Label labelError, Node kontrol, PemeriksaModel pemeriksa) {
        try {
            pemeriksa.periksa();
            return true;
        } catch (DataTidakValidException e) {
            tandaiError(labelError, kontrol, e.getMessage());
            return false;
        }
    }

    private void simpanOrder(FormOrder form) {
        try {
            Pesanan baru = buatPesanan(form);
            baru.setTanggalMasuk(form.tanggal);
            baru.setCatatan(taCatatan.getText());
            outlet.tambahPesanan(baru);
            catatLog("ORDER BARU | #" + baru.getIdOrder() + " " + baru.getJenisLayanan().getLabel()
                    + " | " + baru.getNamaPelanggan() + " | " + baru.getBeratKg() + " kg");

            muatUlangOrder();
            resetFormOrder();
            setStatus("Order #" + baru.getIdOrder() + " berhasil ditambahkan.");
            DialogHelper.info(JUDUL_BERHASIL, "Order #" + baru.getIdOrder() + " (" + baru.getJenisLayanan().getLabel()
                    + ") atas nama " + baru.getNamaPelanggan() + " berhasil disimpan.");
        } catch (DataTidakValidException e) {
            DialogHelper.error(JUDUL_DITOLAK, e.getMessage());
        }
    }

    /** Membuat objek subclass yang sesuai; variabelnya bertipe superclass (polimorfisme). */
    private Pesanan buatPesanan(FormOrder f) throws DataTidakValidException {
        String nama = f.pelanggan.getNama();
        switch (f.jenis) {
            case KERING:
                return new CuciKering(nama, f.pakaian, f.berat, f.angka1, f.angka2);
            case SETRIKA:
                return new CuciSetrika(nama, f.pakaian, f.berat, f.teks, chkLipat.isSelected());
            case EXPRESS:
                return new CuciExpress(nama, f.pakaian, f.berat, f.angka1);
            default:
                return new CuciReguler(nama, f.pakaian, f.berat);
        }
    }

    // =====================================================================
    //  AKSI PADA ORDER TERPILIH: ALERT DAN DIALOG
    // =====================================================================

    /** AlertType.CONFIRMATION + Optional<ButtonType> (di dalam DialogHelper.konfirmasi). */
    @FXML
    private void handleHapusOrder() {
        Pesanan dipilih = ambilOrderTerpilih("Pilih order yang ingin dihapus pada daftar.");
        if (dipilih == null) {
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
            catatLog("HAPUS ORDER | #" + dipilih.getIdOrder());
            muatUlangOrder();
            setStatus("Order #" + dipilih.getIdOrder() + " dihapus.");
            DialogHelper.info("Terhapus", "Order #" + dipilih.getIdOrder() + " telah dihapus.");
        } catch (DataTidakDitemukanException e) {
            DialogHelper.error("Gagal Menghapus", e.getMessage());
        }
    }

    /** ChoiceDialog: memilih rating (hanya untuk layanan yang mengimplementasikan DapatDinilai). */
    @FXML
    private void handleRating() {
        Pesanan dipilih = ambilOrderTerpilih("Pilih order yang ingin diberi rating.");
        if (dipilih == null) {
            return;
        }
        if (!(dipilih instanceof DapatDinilai)) {
            DialogHelper.warning(JUDUL_TIDAK_DIDUKUNG, dipilih.getJenisLayanan().getLabel() + " belum mendukung rating.");
            return;
        }
        List<Integer> pilihan = IntStream.rangeClosed(DapatDinilai.RATING_MIN, DapatDinilai.RATING_MAKS)
                .boxed().collect(Collectors.toList());
        Optional<Integer> hasil = DialogHelper.pilih("Beri Rating", "Order #" + dipilih.getIdOrder(),
                "Rating (" + DapatDinilai.RATING_MIN + "-" + DapatDinilai.RATING_MAKS + "):",
                DapatDinilai.RATING_MAKS, pilihan);
        hasil.ifPresent(nilai -> terapkanRating(dipilih, nilai));
    }

    private void terapkanRating(Pesanan pesanan, int nilai) {
        try {
            ((DapatDinilai) pesanan).beriRating(nilai);
            catatLog("RATING | Order #" + pesanan.getIdOrder() + " = " + nilai);
            refreshOrder();
            setStatus("Rating " + nilai + " diberikan untuk order #" + pesanan.getIdOrder());
            DialogHelper.info("Terima Kasih", "Rating " + nilai + " tersimpan untuk order #" + pesanan.getIdOrder() + ".");
        } catch (DataTidakValidException e) {
            DialogHelper.error("Rating Ditolak", e.getMessage());
        }
    }

    /** TextInputDialog: mengubah catatan order terpilih. Optional.ifPresent aman dari NullPointerException. */
    @FXML
    private void handleCatatan() {
        Pesanan dipilih = ambilOrderTerpilih("Pilih order yang catatannya ingin diubah.");
        if (dipilih == null) {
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
        Pesanan dipilih = ambilOrderTerpilih("Pilih order yang ingin diantar.");
        if (dipilih == null) {
            return;
        }
        if (dipilih instanceof DapatDiantar) {
            catatLog("ANTAR | Order #" + dipilih.getIdOrder() + " ke " + dipilih.getNamaPelanggan());
            DialogHelper.info("Pengantaran", "Order #" + dipilih.getIdOrder() + " akan diantar ke rumah "
                    + dipilih.getNamaPelanggan() + ".");
        } else {
            DialogHelper.warning(JUDUL_TIDAK_DIDUKUNG, dipilih.getJenisLayanan().getLabel()
                    + " tidak melayani pengantaran. Ambil sendiri di outlet.");
        }
    }

    /**
     * Mengambil order yang dipilih di ListView (Extract Method: sebelumnya diulang di 4 handler).
     *
     * @param pesanBelumPilih pesan peringatan jika belum ada yang dipilih
     * @return order terpilih, atau null (setelah menampilkan peringatan)
     */
    private Pesanan ambilOrderTerpilih(String pesanBelumPilih) {
        Pesanan dipilih = lvOrder.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            DialogHelper.warning(JUDUL_BELUM_PILIH, pesanBelumPilih);
        }
        return dipilih;
    }

    // =====================================================================
    //  TAB PELANGGAN
    // =====================================================================

    @FXML
    private void handleTambahPelanggan() {
        bersihkanErrorPelanggan();
        String id = tfIdPel.getText().trim().toUpperCase();
        String nama = tfNamaPel.getText().trim();
        String hp = tfHpPel.getText().trim();
        String email = tfEmailPel.getText().trim();

        boolean valid = periksa(lblErrIdPel, tfIdPel, () -> {
            Pelanggan.validasiId(id);
            outlet.validasiIdUnik(id);   // keunikan ID ditegakkan Model
        });
        valid &= periksa(lblErrNamaPel, tfNamaPel, () -> Pelanggan.validasiNama(nama));
        valid &= periksa(lblErrHpPel, tfHpPel, () -> Pelanggan.validasiNoHp(hp));
        valid &= periksa(lblErrEmailPel, tfEmailPel, () -> Pelanggan.validasiEmail(email));

        if (!valid) {
            laporkanValidasiGagal("Data pelanggan belum valid.\nPeriksa kolom yang bertanda merah.",
                    "Validasi pelanggan gagal.");
            return;
        }
        simpanPelanggan(id, nama, hp, email);
    }

    private void simpanPelanggan(String id, String nama, String hp, String email) {
        try {
            outlet.tambahPelanggan(new Pelanggan(id, nama, hp, email));
            catatLog("PELANGGAN BARU | " + id + " " + nama);
            muatUlangPelanggan();
            resetFormPelanggan();
            setStatus("Pelanggan " + nama + " berhasil ditambahkan.");
            DialogHelper.info(JUDUL_BERHASIL, "Pelanggan " + nama + " (" + id + ") berhasil didaftarkan.");
        } catch (DataTidakValidException e) {
            DialogHelper.error(JUDUL_DITOLAK, e.getMessage());
        }
    }

    @FXML
    private void handleResetPelanggan() {
        resetFormPelanggan();
        setStatus("Form pelanggan direset.");
    }

    // =====================================================================
    //  TAB TRANSAKSI DAN LOG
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
            String ringkasan = outlet.prosesTransaksi(pelanggan, pesanan);
            handleRefreshLog();
            setStatus("Transaksi order #" + pesanan.getIdOrder() + " berhasil diproses.");
            DialogHelper.info("Transaksi Berhasil", ringkasan);
        } catch (DataTidakValidException e) {
            // Contoh error aturan bisnis: order bukan milik pelanggan yang dipilih
            DialogHelper.error(JUDUL_TRANSAKSI, e.getMessage());
        } catch (IOException e) {
            tampilkanErrorFile("Transaksi diproses, tetapi log gagal ditulis", e);
        }
    }

    @FXML
    private void handleRefreshLog() {
        try {
            taLog.setText(outlet.bacaLogTeks());
            taLog.positionCaret(taLog.getLength());
            setStatus("Log dimuat ulang.");
        } catch (IOException e) {
            tampilkanErrorFile("Log tidak dapat dibaca", e);
        }
    }

    /** Menyimpan data ke berkas .dat. Dipanggil tombol "Simpan Data" dan shortcut Ctrl+S. */
    @FXML
    public void handleSimpanData() {
        try {
            outlet.simpanDataKeFile();
            catatLog("SIMPAN DATA | " + outlet.getJumlahPesanan() + " order");
            setStatus("Data disimpan ke " + Outlet.FILE_DATA);
            DialogHelper.info("Tersimpan", "Data berhasil disimpan ke file " + Outlet.FILE_DATA + ".");
        } catch (IOException e) {
            tampilkanErrorFile("Data gagal disimpan", e);
        }
    }

    @FXML
    private void handleLogout() {
        if (!DialogHelper.konfirmasi("Konfirmasi Logout", "Keluar dari dashboard?",
                "Data akan disimpan otomatis sebelum logout.")) {
            return;
        }
        try {
            outlet.simpanDataKeFile();
            catatLog("LOGOUT");
            aksiLogout.run();
        } catch (IOException e) {
            tampilkanErrorFile("Logout dibatalkan karena data gagal disimpan", e);
        }
    }

    // =====================================================================
    //  ERROR HANDLING BERSAMA
    // =====================================================================

    /** Mencatat log lewat Model; kegagalan File I/O ditampilkan lewat Alert, bukan ditelan. */
    private void catatLog(String aktivitas) {
        try {
            outlet.catatLog(aktivitas);
        } catch (IOException e) {
            tampilkanErrorFile("Log gagal ditulis", e);
        }
    }

    private void tampilkanErrorFile(String konteks, IOException e) {
        DialogHelper.error(JUDUL_ERROR_FILE, konteks + ":\n" + e.getMessage());
        setStatus(konteks + ".");
    }

    private void laporkanValidasiGagal(String pesanAlert, String pesanStatus) {
        setStatus(pesanStatus);
        DialogHelper.warning(JUDUL_VALIDASI, pesanAlert);
    }

    // =====================================================================
    //  UTILITAS TAMPILAN
    // =====================================================================

    private JenisLayanan jenisTerpilih() {
        if (tgJenis.getSelectedToggle() == rbKering) {
            return JenisLayanan.KERING;
        } else if (tgJenis.getSelectedToggle() == rbSetrika) {
            return JenisLayanan.SETRIKA;
        } else if (tgJenis.getSelectedToggle() == rbExpress) {
            return JenisLayanan.EXPRESS;
        }
        return JenisLayanan.REGULER;
    }

    /** Menampilkan/menyembunyikan isian khusus sesuai layanan yang dipilih. */
    private void sesuaikanFormDenganJenis() {
        JenisLayanan jenis = jenisTerpilih();
        boolean kering = jenis == JenisLayanan.KERING;
        boolean setrika = jenis == JenisLayanan.SETRIKA;
        boolean express = jenis == JenisLayanan.EXPRESS;

        lblExtra1.setVisible(kering || setrika || express);
        boxExtra1.setVisible(kering || setrika || express);
        lblExtra2.setVisible(kering);
        boxExtra2.setVisible(kering);
        chkLipat.setVisible(setrika);

        if (kering) {
            lblExtra1.setText("Suhu (" + CuciKering.SUHU_MIN + "-" + CuciKering.SUHU_MAKS + " C):");
            lblExtra2.setText("Durasi (menit):");
            tfExtra1.setPromptText("Contoh: 60");
            tfExtra2.setPromptText("Contoh: 45");
        } else if (setrika) {
            lblExtra1.setText("Jenis pewangi:");
            tfExtra1.setPromptText("Contoh: Lavender");
        } else if (express) {
            lblExtra1.setText("Target (" + CuciExpress.TARGET_MIN + "-" + CuciExpress.TARGET_MAKS + " jam):");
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
        kontrol.setStyle(STYLE_ERROR);
    }

    private void bersihkanErrorOrder() {
        bersihkan(new Label[]{lblErrPelanggan, lblErrPakaian, lblErrBerat, lblErrTanggal, lblErrExtra1, lblErrExtra2},
                new Node[]{cbPelanggan, tfPakaian, tfBerat, dpTanggal, tfExtra1, tfExtra2});
    }

    private void bersihkanErrorPelanggan() {
        bersihkan(new Label[]{lblErrIdPel, lblErrNamaPel, lblErrHpPel, lblErrEmailPel},
                new Node[]{tfIdPel, tfNamaPel, tfHpPel, tfEmailPel});
    }

    private void bersihkan(Label[] labelError, Node[] kontrol) {
        for (Label l : labelError) {
            l.setText("");
        }
        for (Node n : kontrol) {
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
        for (TextField tf : new TextField[]{tfIdPel, tfNamaPel, tfHpPel, tfEmailPel}) {
            tf.clear();
        }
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
        List<Pelanggan> daftar = outlet.getDaftarPelanggan();
        lvPelanggan.getItems().setAll(daftar);
        cbPelanggan.getItems().setAll(daftar);
        cbTrxPelanggan.getItems().setAll(daftar);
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
