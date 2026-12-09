package sorting;

import java.util.Comparator;

/**
 * Interface = "kontrak" yang harus dipenuhi semua algoritma sorting.
 * Keuntungannya: nanti saat benchmark, kita cukup bikin daftar Sorter
 * lalu di-loop, tanpa menulis kode terpisah untuk tiap algoritma.
 */
public interface Sorter {

    /** Nama algoritma, dipakai untuk label bar chart dan tabel hasil. */
    String getName();

    /**
     * Mengurutkan array secara IN-PLACE memakai aturan Comparable alami (compareTo).
     * Ini konsep Generic Sort dari slide.
     */
    default <T extends Comparable<T>> void sort(T[] a) {
        sort(a, Comparator.naturalOrder());
    }

    /**
     * Mengurutkan array secara IN-PLACE memakai Comparator khusus (misal per kolom).
     */
    <T> void sort(T[] a, Comparator<? super T> cmp);

    /** Helper tukar posisi dua elemen, dipakai bersama oleh banyak algoritma. */
    static <T> void swap(T[] a, int i, int j) {
        T temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }
}