package sorting;

import java.util.Comparator;

/**
 * SHELL SORT (Donald Shell, 1959)
 * Ide : pengembangan Insertion Sort. Insertion Sort lambat karena elemen
 * cuma bergeser 1 langkah. Shell Sort menukar elemen yang BERJARAK JAUH
 * (gap h) dulu, lalu gap diperkecil sampai 1 (jadi Insertion Sort biasa
 * tapi data sudah hampir urut, sehingga cepat).
 * Juga disebut "Diminishing Gap Sort".
 * Gap : memakai urutan Knuth: 1, 4, 13, 40, ... (h = 3h + 1)
 * Waktu: bergantung pilihan gap, sekitar O(n^(3/2)) untuk Knuth.
 * Jauh lebih baik dari O(n^2), mendobrak "tembok kompleksitas" adjacent swap.
 * Memori: O(1), in-place. Stabil: TIDAK.
 */
public class ShellSort implements Sorter {

    @Override
    public String getName() {
        return "Shell";
    }

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp) {
        int n = a.length;

        // 1) Cari gap awal terbesar: 1, 4, 13, 40, ... selama masih <= n/3
        int h = 1;
        while (h <= n / 3)
            h = h * 3 + 1;

        // 2) Lakukan "h-sort" (insertion sort dengan loncatan h), lalu kecilkan gap
        while (h > 0) {
            for (int outer = h; outer < n; outer++) {
                T temp = a[outer]; // elemen yang disisipkan
                int inner = outer;

                // Insertion sort, tapi membandingkan elemen berjarak h (bukan 1)
                while (inner >= h && cmp.compare(a[inner - h], temp) > 0) {
                    a[inner] = a[inner - h];
                    inner -= h;
                }
                a[inner] = temp;
            }
            h = (h - 1) / 3; // kebalikan dari h = 3h + 1; berakhir di 0
        }
    }
}