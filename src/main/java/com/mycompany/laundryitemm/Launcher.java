package com.mycompany.laundryitemm;

/**
 * Titik masuk pembungkus. Class Application tidak boleh dijadikan main class langsung
 * bila JavaFX berada di classpath (bukan module path), jadi proyek dijalankan lewat Launcher.
 */
public class Launcher {
    /**
     * @param args argumen baris perintah (tidak dipakai)
     */
    public static void main(String[] args) {
        SmartLaundry.main(args);
    }
}
