package util;

import model.Transaksi;
import java.time.LocalDate;
import java.util.Random;

/**
 * Pembangkit data acak (Random Data Generator) untuk FinDirect.
 * Semua method static: kita nggak perlu bikin objek DataGenerator,
 * cukup panggil DataGenerator.generateAngka(1000).
 *
 * Hasilnya array (bukan ArrayList) karena slide sorting memakai array,
 * dan array lebih cepat serta lebih adil untuk membandingkan algoritma.
 */
public class DataGenerator {

    private static final Random RANDOM = new Random();

    // Bank data untuk Mode B. Dipisah antara pemasukan dan pengeluaran
    // supaya data terlihat masuk akal (gaji tidak berkategori "Tagihan").
    private static final String[] NAMA_PEMASUKAN = {
            "Gaji Bulanan", "Bonus Kinerja", "Dividen Saham", "Penjualan Online",
            "Hasil Freelance", "Bunga Deposito", "Cashback", "Beasiswa"
    };
    private static final String[] KATEGORI_PEMASUKAN = {
            "Gaji", "Investasi", "Bisnis", "Hadiah"
    };
    private static final String[] NAMA_PENGELUARAN = {
            "Bayar Listrik", "Cicilan Motor", "Belanja Bulanan", "Langganan Internet",
            "Biaya Kuliah", "Servis Kendaraan", "Donasi", "Makan di Luar"
    };
    private static final String[] KATEGORI_PENGELUARAN = {
            "Tagihan", "Pendidikan", "Konsumsi", "Transportasi", "Sosial"
    };

    /**
     * MODE A: bilangan bulat acak sebanyak n.
     * Pakai Integer (bukan int) karena algoritma kita generic dan butuh
     * compareTo; tipe primitif int tidak punya compareTo.
     * Rentang 1..1.000.000, sengaja besar supaya angka kembar jarang
     * tapi tetap mungkin muncul.
     */
    public static Integer[] generateAngka(int n) {
        Integer[] data = new Integer[n];
        for (int i = 0; i < n; i++) {
            data[i] = RANDOM.nextInt(1_000_000) + 1;
        }
        return data;
    }

    /**
     * MODE B: objek Transaksi acak sebanyak n (7 atribut tiap objek).
     */
    public static Transaksi[] generateTransaksi(int n) {
        Transaksi[] data = new Transaksi[n];
        for (int i = 0; i < n; i++) {

            // Kode unik berurutan, contoh "TRX-000042"
            String kode = String.format("TRX-%06d", i + 1);

            // Tentukan dulu jenisnya, nama dan kategori mengikuti jenis itu
            boolean pemasukan = RANDOM.nextBoolean();
            String nama;
            String kategori;
            if (pemasukan) {
                nama = NAMA_PEMASUKAN[RANDOM.nextInt(NAMA_PEMASUKAN.length)];
                kategori = KATEGORI_PEMASUKAN[RANDOM.nextInt(KATEGORI_PEMASUKAN.length)];
            } else {
                nama = NAMA_PENGELUARAN[RANDOM.nextInt(NAMA_PENGELUARAN.length)];
                kategori = KATEGORI_PENGELUARAN[RANDOM.nextInt(KATEGORI_PENGELUARAN.length)];
            }

            // Tanggal acak dalam 1 tahun terakhir
            LocalDate tanggal = LocalDate.now().minusDays(RANDOM.nextInt(365));

            // Nominal dibulatkan ke kelipatan Rp50.000 (50rb s/d 20jt).
            // SENGAJA dibulatkan agar nominal kembar sering muncul, sehingga
            // aturan Prioritas 2 (nama A-Z) benar-benar teruji.
            // Kalau nominal acak penuh, hampir tidak pernah ada yang sama.
            long nominal = (RANDOM.nextInt(400) + 1) * 50_000L;

            // Tingkat prioritas 1..10
            int prioritas = RANDOM.nextInt(10) + 1;

            data[i] = new Transaksi(i + 1, kode, nama, kategori, tanggal,
                    nominal, prioritas, pemasukan);
        }
        return data;
    }
}