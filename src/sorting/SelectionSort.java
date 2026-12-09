package sorting;

import java.util.Comparator;

/**
 * SELECTION SORT
 * Ide : cari elemen "terbaik" (terkecil) dari bagian yang belum urut,
 * taruh di ujung bagian yang sudah urut. Ulangi sampai habis.
 * Waktu: Best/Average/Worst SEMUANYA O(n^2), karena selalu scan sisa array.
 * Memori: O(1), in-place. Stabil: TIDAK (tukar jarak jauh bisa melompati
 * elemen yang nilainya sama).
 * Catatan: jumlah tukar cuma maksimal n-1, jadi lebih hemat tukar daripada
 * Bubble Sort, walau jumlah perbandingannya tetap O(n^2).
 */
public class SelectionSort implements Sorter {

    @Override
    public String getName() {
        return "Selection";
    }

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp) {
        int n = a.length;
        for (int i = 0; i < n - 1; i++) {
            int min = i; // anggap elemen ke-i yang terkecil

            // Cari indeks elemen terkecil di bagian unsorted (i+1 sampai akhir)
            for (int j = i + 1; j < n; j++) {
                if (cmp.compare(a[j], a[min]) < 0) {
                    min = j;
                }
            }
            // Pindahkan yang terkecil ke ujung bagian sorted (posisi i)
            if (min != i)
                Sorter.swap(a, min, i);
        }
    }
}