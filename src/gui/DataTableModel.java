package gui;

import model.Transaksi;

import javax.swing.table.AbstractTableModel;
import java.awt.Color;

/**
 * Model data untuk JTable (Before dan After).
 * Satu model melayani dua mode:
 * Mode A: Integer[] -> dibaca sebagai "nominal transaksi (Rp)"
 * Mode B: Transaksi[] -> 7 atribut
 */
public class DataTableModel extends AbstractTableModel {

    private static final String[] KOLOM_ANGKA = { "No", "Nominal Transaksi (Rp)", "Kategori" };
    private static final String[] KOLOM_TRX = {
            "No", "Kode", "Nama Transaksi", "Kategori", "Tanggal",
            "Nominal (Rp)", "Prioritas", "Jenis"
    };

    private Object[] data = new Integer[0];
    private boolean reverseAngkaNo = false;

    public void setData(Object[] data) {
        setData(data, false);
    }

    public void setData(Object[] data, boolean reverseAngkaNo) {
        this.data = data;
        this.reverseAngkaNo = reverseAngkaNo;
        fireTableStructureChanged();
    }

    /**
     * Memperbarui isi baris tanpa merombak struktur kolom (halus untuk animasi).
     */
    public void updateRows(Object[] data, boolean reverseAngkaNo) {
        this.data = data;
        this.reverseAngkaNo = reverseAngkaNo;
        fireTableDataChanged();
    }

    private boolean modeAngka() {
        return data instanceof Integer[];
    }

    /**
     * Kategori hanya LABEL TAMPILAN, dihitung dari nilainya saat ditampilkan.
     * Datanya tetap Integer biasa, jadi algoritma sorting tidak terpengaruh.
     * Setelah diurutkan naik, kategori otomatis mengelompok: Kecil -> Jumbo.
     */
    public static String kategori(int nominal) {
        if (nominal < 250_000)
            return "Kecil";
        if (nominal < 500_000)
            return "Sedang";
        if (nominal < 750_000)
            return "Besar";
        return "Jumbo";
    }

    /** Warna tiap kategori; null kalau teksnya bukan kategori (sel biasa). */
    public static Color warnaKategori(String k) {
        switch (k) {
            case "Kecil":
                return new Color(0x60A5FA); // biru
            case "Sedang":
                return Theme.ACCENT; // hijau
            case "Besar":
                return new Color(0xF59E0B); // kuning
            case "Jumbo":
                return new Color(0xF43F5E); // merah
            default:
                return null;
        }
    }

    @Override
    public int getRowCount() {
        return data.length;
    }

    @Override
    public int getColumnCount() {
        return modeAngka() ? KOLOM_ANGKA.length : KOLOM_TRX.length;
    }

    @Override
    public String getColumnName(int c) {
        return modeAngka() ? KOLOM_ANGKA[c] : KOLOM_TRX[c];
    }

    @Override
    public Object getValueAt(int row, int col) {
        if (modeAngka()) {
            if (col == 0)
                return reverseAngkaNo ? (data.length - row) : (row + 1);
            int nilai = (Integer) data[row];
            return col == 1 ? String.format("%,d", nilai) : kategori(nilai);
        }
        Transaksi t = (Transaksi) data[row];
        switch (col) {
            case 0:
                return t.getNo() > 0 ? t.getNo() : (row + 1);
            case 1:
                return t.getKodeTransaksi();
            case 2:
                return t.getNamaTransaksi();
            case 3:
                return t.getKategori();
            case 4:
                return t.getTanggal();
            case 5:
                return String.format("%,d", t.getNominal());
            case 6:
                return t.getTingkatPrioritas();
            default:
                return t.isPemasukan() ? "Pemasukan" : "Pengeluaran";
        }
    }

    /**
     * Mengambil nilai kolom untuk satu item (Integer atau Transaksi) pada posisi
     * baris tertentu.
     * Dipakai AnimatedTable saat menggambar kartu terangkat atau baris yang
     * bergeser.
     */
    public Object getValueForItem(Object item, int rowIndex, int col) {
        if (item == null) {
            return "";
        }
        if (item instanceof Integer) {
            if (col == 0) {
                return reverseAngkaNo ? (data.length - rowIndex) : (rowIndex + 1);
            }
            int nilai = (Integer) item;
            return col == 1 ? String.format("%,d", nilai) : kategori(nilai);
        }
        if (item instanceof Transaksi) {
            Transaksi t = (Transaksi) item;
            switch (col) {
                case 0:
                    return t.getNo() > 0 ? t.getNo() : (rowIndex + 1);
                case 1:
                    return t.getKodeTransaksi();
                case 2:
                    return t.getNamaTransaksi();
                case 3:
                    return t.getKategori();
                case 4:
                    return t.getTanggal();
                case 5:
                    return String.format("%,d", t.getNominal());
                case 6:
                    return t.getTingkatPrioritas();
                default:
                    return t.isPemasukan() ? "Pemasukan" : "Pengeluaran";
            }
        }
        return String.valueOf(item);
    }
}