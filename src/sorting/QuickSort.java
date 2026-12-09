package sorting;

import java.util.Comparator;

/**
 * QUICK SORT
 * Ide : "Divide and Conquer" juga, tapi kerja beratnya di awal (partition).
 * 1) Pilih PIVOT
 * 2) PARTITION: elemen < pivot ke kiri, elemen > pivot ke kanan
 * 3) Pivot otomatis sudah di posisi finalnya
 * 4) Urutkan kiri dan kanan secara rekursif. Tidak perlu merge.
 * Waktu: Best/Average O(n log n). Worst O(n^2) kalau pivot selalu buruk
 * (misal selalu elemen terkecil/terbesar).
 * Memori: O(log n) untuk tumpukan rekursi, TANPA array bantu. Stabil: TIDAK.
 * Pivot: median-of-three (kiri, tengah, kanan). Ini mencegah worst case
 * pada data yang sudah terurut, yang jadi kelemahan pivot "elemen pertama".
 * Catatan: biasanya tercepat di praktik karena akses memori ramah cache.
 */
public class QuickSort implements Sorter {

    @Override
    public String getName() {
        return "Quick";
    }

    @Override
    public <T> void sort(T[] a, Comparator<? super T> cmp) {
        quickSort(a, 0, a.length - 1, cmp);
    }

    private <T> void quickSort(T[] a, int low, int high, Comparator<? super T> cmp) {
        if (high <= low)
            return; // BASE CASE: 0 atau 1 elemen

        // Kasus 2 elemen ditangani langsung (partisi butuh minimal 3 elemen)
        if (high - low == 1) {
            if (cmp.compare(a[low], a[high]) > 0)
                Sorter.swap(a, low, high);
            return;
        }

        // --- 1) PILIH PIVOT: median-of-three ---
        // Urutkan a[low], a[mid], a[high]. Hasilnya a[low] <= a[mid] <= a[high],
        // lalu a[mid] (nilai median) dipakai sebagai pivot.
        int mid = (low + high) >>> 1;
        if (cmp.compare(a[mid], a[low]) < 0)
            Sorter.swap(a, low, mid);
        if (cmp.compare(a[high], a[low]) < 0)
            Sorter.swap(a, low, high);
        if (cmp.compare(a[high], a[mid]) < 0)
            Sorter.swap(a, mid, high);
        T pivot = a[mid];

        // Sembunyikan pivot di high-1 supaya tidak ikut tertukar saat partisi.
        // (a[low] sudah pasti <= pivot dan a[high] sudah pasti >= pivot,
        // jadi keduanya tidak perlu diproses lagi.)
        Sorter.swap(a, mid, high - 1);

        // --- 2) PARTITION: dua penunjuk i (dari kiri) dan j (dari kanan) ---
        int i = low;
        int j = high - 1;
        while (true) {
            while (cmp.compare(a[++i], pivot) < 0) {
            } // cari elemen >= pivot dari kiri
            while (cmp.compare(a[--j], pivot) > 0) {
            } // cari elemen <= pivot dari kanan
            if (i >= j)
                break; // i dan j bersilangan (CROSSING) -> partisi selesai
            Sorter.swap(a, i, j); // keduanya di sisi salah -> tukar
        }

        // --- 3) Kembalikan pivot ke posisi finalnya (i) ---
        Sorter.swap(a, i, high - 1);

        // --- 4) REKURSIF: pivot tidak ikut (sudah di tempatnya) ---
        quickSort(a, low, i - 1, cmp); // bagian kiri (elemen kecil)
        quickSort(a, i + 1, high, cmp); // bagian kanan (elemen besar)
    }
}