# Smart Laundry - Modul 15 (MVC, Refactoring, Testing, Dokumentasi)

Aplikasi desktop JavaFX untuk mengelola outlet laundry: login petugas, CRUD pesanan
(Reguler / Kering / Setrika / Express), data pelanggan, transaksi, rating, pengantaran,
log aktivitas, dan penyimpanan data ke file (serialisasi).

Proyek ini adalah kelanjutan Modul 14 yang disusun ulang memakai **Separation of Concerns**
dan pola **MVC**.

## Arsitektur MVC

```
src/
├─ main/
│  ├─ java/com/mycompany/laundryitemm/
│  │  ├─ Launcher.java            # entry point (menghindari masalah modul JavaFX)
│  │  ├─ SmartLaundry.java        # Application: memuat FXML, Dependency Injection, shortcut
│  │  ├─ model/                   # MODEL - bebas import javafx.*
│  │  │   ├─ Outlet, Pesanan (+ 4 subclass), Pelanggan, TransaksiLaundry
│  │  │   ├─ JenisLayanan (enum), DapatDiantar, DapatDinilai, RuangCuci
│  │  │   └─ DataTidakValidException, DataTidakDitemukanException
│  │  ├─ view/DialogHelper.java   # utilitas dialog/Alert
│  │  └─ controller/              # CONTROLLER
│  │      ├─ LoginController.java
│  │      └─ DashboardController.java
│  └─ resources/fxml/             # VIEW (FXML "dumb view" + CSS)
│     ├─ LoginView.fxml
│     ├─ DashboardView.fxml
│     └─ laundry.css
└─ test/java/com/mycompany/laundryitemm/test/ModelTest.java
```

| Lapisan | Tanggung jawab | Aturan |
|---|---|---|
| Model | Data, validasi, aturan bisnis, keunikan ID, File I/O | Tidak boleh `import javafx.*`; getter koleksi `unmodifiableList` |
| View | Tata letak FXML + CSS | Tidak ada logika; hanya `fx:id`, `onAction`, `fx:controller` |
| Controller | Menghubungkan input View ke Model, menampilkan Alert | Tidak ada `FileWriter`/`FileOutputStream`; `IOException` ditangkap lalu ditampilkan |

Controller menerima Model lewat *Dependency Injection*:
`FXMLLoader loader = new FXMLLoader(...)`, `controller = loader.getController()`,
`controller.setModel(outlet)`. Navigasi antar halaman memakai callback (`Runnable`/`Consumer`),
bukan variabel `static`.

## Prasyarat

- JDK 17 atau lebih baru
- JavaFX 21 (diunduh otomatis oleh Maven lewat `javafx-controls` dan `javafx-fxml`)
- Apache Maven 3.8+ (atau NetBeans/IntelliJ yang memuat `pom.xml`)

## Menjalankan aplikasi

Dari IDE: jalankan kelas `com.mycompany.laundryitemm.Launcher`.

Dari terminal:

```bash
mvn compile exec:java -Dexec.mainClass=com.mycompany.laundryitemm.Launcher
```

Login: username `admin`, kata sandi `admin123` (diverifikasi di `Outlet.verifikasiLogin`;
panjang sandi minimal `Outlet.PASSWORD_MIN` = 8 diperiksa di `LoginController`).

Pintasan: **Ctrl+S** menyimpan data (dasbor), **ESC** mengosongkan form (login) / kolom cari.

> Catatan: file `data_laundry.dat` dari Modul 14 TIDAK kompatibel karena kelas dipindah ke
> package `model`. Hapus file itu sebelum menjalankan pertama kali. Jika lupa, aplikasi
> menampilkan Alert, memindahkan file lama menjadi `data_laundry.dat.bak`, lalu memakai data awal.

## Menjalankan pengujian (ModelTest)

`ModelTest` memakai `assert`, jadi **wajib** dijalankan dengan `-ea`.

```bash
mvn test-compile exec:exec@model-test
```

atau dari IDE: Run -> Edit Configurations -> VM options `-ea`, main class
`com.mycompany.laundryitemm.test.ModelTest`.

Isi pengujian (27 kasus): positif (TC-01..07), negatif (TC-08..17), enkapsulasi
`UnsupportedOperationException` (TC-18..19), dan integrasi File I/O memakai file sementara
(TC-20..27). Setiap kasus mencetak `[PASS]` atau `[FAIL]`; program keluar dengan kode 1
bila ada yang gagal dan kode 2 bila `-ea` tidak aktif.

## Dokumentasi API (Javadoc)

```bash
mvn javadoc:javadoc
```

Hasil ada di `target/site/apidocs/index.html`.
