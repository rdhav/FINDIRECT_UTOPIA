package model;

import java.time.LocalDate;

/**
 * Class model untuk Mode B (Data Object, minimal 7 atribut).
 * Satu objek = satu catatan transaksi keuangan di FinDirect.
 *
 * "implements Comparable<Transaksi>" artinya objek ini PUNYA aturan
 * pembanding sendiri (lewat compareTo). Karena itu semua algoritma sorting
 * cukup memanggil a.compareTo(b) tanpa tahu isi objeknya (generic sort).
 */
public class Transaksi implements Comparable<Transaksi> {

    // Nomor urut awal data (1..N) agar kolom No tetap terlacak & dapat di-sort
    private final int no;

    // 7 atribut dengan tipe data bervariasi (syarat soal):
    private final String kodeTransaksi; // String -> "TRX-0421"
    private final String namaTransaksi; // String -> "Gaji Bulanan"
    private final String kategori; // String -> "Pendapatan"
    private final LocalDate tanggal; // LocalDate -> 2026-12-08
    private final long nominal; // long -> 5000000 (rupiah)
    private final int tingkatPrioritas; // int -> 1 sampai 10
    private final boolean isPemasukan; // boolean -> true = pemasukan

    public Transaksi(String kodeTransaksi, String namaTransaksi, String kategori,
            LocalDate tanggal, long nominal, int tingkatPrioritas,
            boolean isPemasukan) {
        this(0, kodeTransaksi, namaTransaksi, kategori, tanggal, nominal, tingkatPrioritas, isPemasukan);
    }

    public Transaksi(int no, String kodeTransaksi, String namaTransaksi, String kategori,
            LocalDate tanggal, long nominal, int tingkatPrioritas,
            boolean isPemasukan) {
        this.no = no;
        this.kodeTransaksi = kodeTransaksi;
        this.namaTransaksi = namaTransaksi;
        this.kategori = kategori;
        this.tanggal = tanggal;
        this.nominal = nominal;
        this.tingkatPrioritas = tingkatPrioritas;
        this.isPemasukan = isPemasukan;
    }

    /**
     * ATURAN PENGURUTAN (multi-level sorting):
     * Prioritas 1: nominal terbesar dulu (besar -> kecil)
     * Prioritas 2: kalau nominal sama, namaTransaksi A-Z
     *
     * Hasil return:
     * negatif -> objek ini tampil LEBIH DULU
     * nol -> dianggap sama
     * positif -> objek ini tampil BELAKANGAN
     */
    @Override
    public int compareTo(Transaksi other) {
        // Parameter sengaja DIBALIK (other dulu, baru this) supaya urutannya
        // menurun (besar ke kecil). Kalau urut naik, tinggal ditukar.
        int hasil = Long.compare(other.nominal, this.nominal);
        if (hasil != 0)
            return hasil; // nominal beda -> selesai

        // Nominal sama -> tie-breaker (Prioritas 2): nama alfabetis,
        // compareToIgnoreCase biar huruf besar/kecil nggak ngaruh.
        return this.namaTransaksi.compareToIgnoreCase(other.namaTransaksi);
    }

    // Getter: dipakai nanti oleh JTable untuk menampilkan data
    public int getNo() {
        return no;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public String getNamaTransaksi() {
        return namaTransaksi;
    }

    public String getKategori() {
        return kategori;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public long getNominal() {
        return nominal;
    }

    public int getTingkatPrioritas() {
        return tingkatPrioritas;
    }

    public boolean isPemasukan() {
        return isPemasukan;
    }

    // Dipanggil otomatis saat objek dicetak (println). Berguna untuk debugging.
    @Override
    public String toString() {
        return kodeTransaksi + " | " + namaTransaksi + " | " + kategori + " | "
                + tanggal + " | Rp" + nominal + " | P" + tingkatPrioritas
                + " | " + (isPemasukan ? "Masuk" : "Keluar");
    }
}