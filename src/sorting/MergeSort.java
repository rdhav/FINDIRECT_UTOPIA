package sorting;

import java.util.Comparator;

/**
 * MERGE SORT
 * Ide : "Divide and Conquer".
 * 1) DIVIDE : bagi array jadi 2 bagian sampai tersisa 1 elemen
 * 2) CONQUER: elemen tunggal pasti sudah urut (base case)
 * 3) COMBINE: gabung (merge) dua bagian urut jadi satu bagian urut.
 * Menggabungkan 2 array urut hanya butuh O(n), membagi hanya O(1).
 * Waktu: Best/Average/Worst SEMUANYA O(n log n).
 * (log n level pembagian x O(n) kerja merge tiap level)
 * Memori: O(n), butuh array bantu (aux). Stabil: YA.
 * Catatan: waktunya konsisten, tidak terpengaruh kondisi data. Harganya memori
 * ekstra.
 */
public class MergeSort implements Sorter {

    @Override
    public String getName() {
        return "Merge";
    }

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp) {
        if (a.length < 2)
            return;
        // Array bantu dibuat SEKALI di awal (clone), bukan di tiap rekursi,
        // supaya tidak boros alokasi memori.
        T[] aux = a.clone();
        mergeSort(a, aux, 0, a.length - 1, cmp);
    }

    // Bagian rekursif: bagi dua, urutkan masing-masing, lalu gabung
    private <T> void mergeSort(T[] a, T[] aux, int low, int high, Comparator<? super T> cmp) {
        if (low >= high)
            return; // BASE CASE: 0 atau 1 elemen
        int mid = (low + high) >>> 1; // titik tengah (>>>1 = bagi 2, aman dari overflow)
        mergeSort(a, aux, low, mid, cmp); // urutkan setengah kiri
        mergeSort(a, aux, mid + 1, high, cmp); // urutkan setengah kanan
        merge(a, aux, low, mid, high, cmp); // gabungkan keduanya
    }

    // Menggabungkan a[low..mid] dan a[mid+1..high] yang masing-masing sudah urut
    private <T> void merge(T[] a, T[] aux, int low, int mid, int high, Comparator<? super T> cmp) {
        // Salin dulu ke aux, supaya kita bisa menulis hasil ke a
        for (int k = low; k <= high; k++)
            aux[k] = a[k];

        int i = low; // penunjuk bagian kiri
        int j = mid + 1; // penunjuk bagian kanan
        for (int k = low; k <= high; k++) {
            if (i > mid)
                a[k] = aux[j++]; // kiri habis -> ambil kanan
            else if (j > high)
                a[k] = aux[i++]; // kanan habis -> ambil kiri
            else if (cmp.compare(aux[j], aux[i]) < 0)
                a[k] = aux[j++]; // kanan lebih kecil -> ambil kanan
            else
                a[k] = aux[i++]; // sama/kiri lebih kecil -> ambil kiri
            // Saat sama, kiri yang diambil duluan -> inilah yang menjaga sifat STABIL.
        }
    }
}