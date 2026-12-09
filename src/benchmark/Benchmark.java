package benchmark;

import sorting.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Mesin pengukur performa algoritma sorting.
 *
 * PRINSIP ADIL:
 * Dataset awal (unsorted) TIDAK PERNAH diubah. Setiap algoritma
 * mendapat SALINAN (clone) yang isinya persis sama, sehingga
 * perbandingan waktu valid.
 */
public class Benchmark {

    /** Daftar semua algoritma yang akan diadu, urutan sesuai soal. */
    public static Sorter[] daftarSorter() {
        return new Sorter[] {
                new InsertionSort(), new SelectionSort(), new ShellSort(),
                new BubbleSort(), new MergeSort(), new QuickSort()
        };
    }

    /**
     * Mengukur satu algoritma terhadap dataset asli memakai compareTo alami.
     */
    public static <T extends Comparable<T>> BenchmarkResult ukur(Sorter sorter, T[] original) {
        return ukur(sorter, original, Comparator.naturalOrder());
    }

    /**
     * Mengukur satu algoritma terhadap dataset asli memakai Comparator tertentu
     * (misalnya berdasarkan kolom yang dipilih pengguna).
     *
     * @param sorter   algoritma yang diuji
     * @param original dataset awal (tidak akan diubah)
     * @param cmp      aturan pembanding yang dipakai
     */
    public static <T> BenchmarkResult ukur(Sorter sorter, T[] original, Comparator<? super T> cmp) {

        // 1) WARM-UP: Java menjalankan kode lewat JIT compiler, jadi panggilan
        // PERTAMA selalu lebih lambat (kode belum dioptimasi). Supaya algoritma
        // yang kebetulan dijalankan pertama tidak dirugikan, kita "panaskan"
        // dulu pakai data kecil. Waktu ini TIDAK dicatat.
        T[] pemanasan = Arrays.copyOf(original, Math.min(original.length, 2000));
        sorter.sort(pemanasan, cmp);

        // 2) CLONE: salinan dataset awal. clone() cukup (shallow copy) karena
        // objek Transaksi immutable (semua field final), jadi tidak ada
        // risiko objek aslinya ikut berubah.
        T[] salinan = original.clone();

        // 3) UKUR: hanya proses sorting yang dihitung. Clone dan verifikasi
        // sengaja di luar pengukuran agar tidak mengotori waktu.
        long mulai = System.nanoTime();
        sorter.sort(salinan, cmp);
        long selesai = System.nanoTime();

        // 4) VERIFIKASI: pastikan hasilnya benar-benar urut
        // (menangkap bug algoritma sebelum angkanya dipercaya)
        return new BenchmarkResult(sorter.getName(), selesai - mulai, cekTerurut(salinan, cmp));
    }

    /** Menjalankan beberapa algoritma sekaligus pada dataset yang sama. */
    public static <T extends Comparable<T>> List<BenchmarkResult> ukurSemua(Sorter[] daftar, T[] original) {
        List<BenchmarkResult> hasil = new ArrayList<>();
        for (Sorter s : daftar) {
            hasil.add(ukur(s, original));
        }
        return hasil;
    }

    /**
     * Cek array urut menurut comparator: tiap elemen harus <= elemen sesudahnya.
     */
    private static <T> boolean cekTerurut(T[] a, Comparator<? super T> cmp) {
        for (int i = 1; i < a.length; i++) {
            if (cmp.compare(a[i - 1], a[i]) > 0)
                return false;
        }
        return true;
    }
}