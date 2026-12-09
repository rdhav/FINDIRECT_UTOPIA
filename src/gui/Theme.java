package gui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;

/**
 * Pusat tema warna FinDirect: tema gelap (hitam) dengan aksen hijau YARSI dan
 * teks putih.
 * Semua warna ditaruh di satu tempat, jadi kalau mau ganti tema cukup ubah file
 * ini.
 */
public final class Theme {

    public static final Color BG = new Color(0x0A0F0C); // latar utama: hitam kehijauan
    public static final Color CARD = new Color(0x141B17); // warna kartu
    public static final Color ACCENT = new Color(0x12A150); // hijau YARSI (cukup terang agar jelas di latar hitam)
    public static final Color TEXT = new Color(0xFFFFFF); // teks putih
    public static final Color MUTED = new Color(0x9CA3AF); // teks sekunder

    private Theme() {
    }

    /** Dipanggil SEKALI di awal program, sebelum membuat jendela apa pun. */
    public static void install() {
        // Aksen FlatLaf (tombol utama, fokus, checkbox) = hijau YARSI.
        // Harus di-set SEBELUM setup().
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#12A150"));
        FlatDarkLaf.setup();

        // Sudut membulat untuk komponen
        UIManager.put("Button.arc", 16);
        UIManager.put("Component.arc", 16);
        UIManager.put("TextComponent.arc", 16);
        UIManager.put("ProgressBar.arc", 999);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 12);

        // Warna latar panel dan tabel
        UIManager.put("Panel.background", BG);
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.alternateRowColor", new Color(0x1A241F));
        UIManager.put("TableHeader.background", CARD);
    }
}