package sorting;

import java.util.Comparator;

/**
 * BUBBLE SORT
 * Ide : bandingkan dua elemen bersebelahan, tukar kalau salah urutan.
 *       Seperti gelembung, elemen terbesar "naik" ke ujung kanan tiap putaran.
 * Waktu: Best O(n) (data sudah urut, berkat flag swapped)
 *        Average/Worst O(n^2)
 * Memori: O(1), in-place.   Stabil: YA (elemen sama tidak ditukar).
 * Catatan: paling lambat dari semuanya, karena banyak sekali tukar-menukar.
 */
public class BubbleSort implements Sorter {

    @Override
    public String getName() { return "Bubble"; }

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {          // i = jumlah elemen yang sudah "mengendap" di kanan
            boolean swapped = false;               // optimasi: tandai kalau ada pertukaran

            // Setelah putaran ke-i, i elemen terbesar sudah di posisi benar,
            // jadi batas j dikurangi i (nggak perlu dicek lagi).
            for (int j = 1; j < n - i; j++) {
                if (cmp.compare(a[j - 1], a[j]) > 0) { // kiri lebih besar? salah urutan -> tukar
                    Sorter.swap(a, j - 1, j);
                    swapped = true;
                }
            }
            // Kalau satu putaran penuh tanpa tukar, berarti sudah urut -> berhenti.
            // Inilah yang membuat best case jadi O(n) bukan O(n^2).
            if (!swapped) break;
        }
    }
}