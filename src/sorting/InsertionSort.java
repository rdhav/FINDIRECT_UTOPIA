package sorting;

import java.util.Comparator;

/**
 * INSERTION SORT (versi efisien/modifikasi dari slide)
 * Ide : seperti mengurutkan kartu di tangan. Ambil satu elemen dari bagian
 * unsorted, sisipkan ke posisi yang benar di bagian sorted.
 * Waktu: Best O(n) (data sudah urut), Average/Worst O(n^2)
 * Memori: O(1), in-place. Stabil: YA.
 * Catatan: lebih cepat dari Selection/Bubble pada data yang hampir urut.
 * Versi ini menggeser elemen (1 assignment) bukan menukar (3 assignment),
 * makanya disebut versi efisien.
 */
public class InsertionSort implements Sorter {

    @Override
    public String getName() {
        return "Insertion";
    }

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp) {
        for (int i = 1; i < a.length; i++) { // a[0] dianggap sudah sorted
            T temp = a[i]; // elemen yang mau disisipkan, disimpan dulu
            int j = i;

            // Geser elemen sorted yang lebih besar dari temp satu langkah ke kanan
            while (j > 0 && cmp.compare(temp, a[j - 1]) < 0) {
                a[j] = a[j - 1];
                j--;
            }
            a[j] = temp; // taruh di lubang yang tersisa
        }
    }
}