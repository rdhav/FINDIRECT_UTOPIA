package gui;

import model.Transaksi;
import sorting.MergeSort;

import java.util.Comparator;

/**
 * Factory pembuat Comparator untuk Mode Angka maupun Mode Objek Transaksi,
 * sekaligus penyedia pratinjau data terurut dan ringkasan statistik.
 */
public final class SortComparatorFactory {

    public static final String KOLOM_DEFAULT_TRX = "Default (Nominal ↓, Nama ↑)";

    private SortComparatorFactory() {
    }

    public static Comparator<Integer> comparatorAngka(String kolom, boolean turun) {
        Comparator<Integer> cmp;
        if ("Kategori".equals(kolom)) {
            cmp = Comparator.comparing(DataTableModel::kategori, String.CASE_INSENSITIVE_ORDER)
                    .thenComparingInt(Integer::intValue);
        } else {
            cmp = Comparator.naturalOrder();
        }
        return turun ? cmp.reversed() : cmp;
    }

    public static Comparator<Transaksi> comparatorTransaksi(String kolom, boolean turun) {
        if (KOLOM_DEFAULT_TRX.equals(kolom)) {
            return Transaksi::compareTo;
        }
        Comparator<Transaksi> cmp;
        switch (kolom) {
            case "No":
                cmp = Comparator.comparingInt(Transaksi::getNo);
                break;
            case "Kode":
                cmp = Comparator.comparing(Transaksi::getKodeTransaksi, String.CASE_INSENSITIVE_ORDER);
                break;
            case "Nama Transaksi":
                cmp = Comparator.comparing(Transaksi::getNamaTransaksi, String.CASE_INSENSITIVE_ORDER);
                break;
            case "Kategori":
                cmp = Comparator.comparing(Transaksi::getKategori, String.CASE_INSENSITIVE_ORDER);
                break;
            case "Tanggal":
                cmp = Comparator.comparing(Transaksi::getTanggal);
                break;
            case "Nominal":
                cmp = Comparator.comparingLong(Transaksi::getNominal);
                break;
            case "Prioritas":
                cmp = Comparator.comparingInt(Transaksi::getTingkatPrioritas);
                break;
            case "Jenis":
                cmp = Comparator.comparing(
                        t -> t.isPemasukan() ? "Pemasukan" : "Pengeluaran",
                        String.CASE_INSENSITIVE_ORDER);
                break;
            default:
                return Transaksi::compareTo;
        }
        return turun ? cmp.reversed() : cmp;
    }

    public static Object[] urutkanUntukPreview(Object[] data, String kolom, boolean turun) {
        if (data instanceof Integer[]) {
            Integer[] salinan = ((Integer[]) data).clone();
            if ("No".equals(kolom)) {
                if (turun) {
                    for (int l = 0, r = salinan.length - 1; l < r; l++, r--) {
                        Integer tmp = salinan[l];
                        salinan[l] = salinan[r];
                        salinan[r] = tmp;
                    }
                }
                return salinan;
            }
            new MergeSort().sort(salinan, comparatorAngka(kolom, turun));
            return salinan;
        }
        Transaksi[] salinan = ((Transaksi[]) data).clone();
        new MergeSort().sort(salinan, comparatorTransaksi(kolom, turun));
        return salinan;
    }

    public static String ringkasBefore(Object[] data) {
        if (!(data instanceof Integer[]) || data.length == 0) {
            return " ";
        }
        long total = 0;
        for (Integer x : (Integer[]) data) {
            total += x;
        }
        return String.format("%,d data  •  Total Rp %,d  •  Rata-rata Rp %,d",
                data.length, total, total / data.length);
    }

    public static String ringkasAfter(Object[] terurut) {
        if (!(terurut instanceof Integer[]) || terurut.length == 0) {
            return " ";
        }
        Integer[] a = (Integer[]) terurut;
        int min = a[0], max = a[0];
        for (Integer v : a) {
            if (v < min)
                min = v;
            if (v > max)
                max = v;
        }
        return String.format("Terkecil Rp %,d  •  Tengah Rp %,d  •  Terbesar Rp %,d",
                min, a[a.length / 2], max);
    }
}