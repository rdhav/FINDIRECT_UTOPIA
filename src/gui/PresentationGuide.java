package gui;

import benchmark.BenchmarkResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Penyusun narasi analisis performa dan penjelasan konsep kerja algoritma
 * untuk ditampilkan di panel presentasi.
 */
public final class PresentationGuide {

    private PresentationGuide() {
    }

    public static String buatPenjelasan(List<BenchmarkResult> hasil, int n, String infoKolom, boolean modeObjek) {
        if (hasil.isEmpty()) {
            return " ";
        }

        String basis = modeObjek ? "Objek Transaksi (data berisi banyak kolom)" : "Angka Integer";

        // Mode 1 Algoritma
        if (hasil.size() == 1) {
            BenchmarkResult r = hasil.get(0);
            return String.format(
                    "%s Sort selesai mengurutkan %,d data [%s] berdasarkan %s dalam %.3f ms.\n\n"
                            + "Cara kerjanya:\n%s",
                    r.getNamaAlgoritma(), n, basis, infoKolom, r.getWaktuMs(),
                    caraKerjaAlgoritma(r.getNamaAlgoritma()));
        }

        // Mode Perbandingan Semua Algoritma
        List<BenchmarkResult> urut = new ArrayList<>(hasil);
        urut.sort((a, b) -> Long.compare(a.getWaktuNano(), b.getWaktuNano()));
        BenchmarkResult cepat = urut.get(0);
        BenchmarkResult lambat = urut.get(urut.size() - 1);
        double kali = (double) lambat.getWaktuNano() / Math.max(1, cepat.getWaktuNano());

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Kami mengurutkan %,d data [%s] berdasarkan %s.\n\n", n, basis, infoKolom));
        sb.append(String.format("Pemenangnya: %s Sort (%.3f ms).\n", cepat.getNamaAlgoritma(), cepat.getWaktuMs()));
        sb.append(String.format("Paling lambat: %s Sort (%.3f ms), sekitar %.1fx lebih lama.\n\n",
                lambat.getNamaAlgoritma(), lambat.getWaktuMs(), kali));

        sb.append("Peringkat (tercepat ke terlambat):\n");
        for (int i = 0; i < urut.size(); i++) {
            BenchmarkResult r = urut.get(i);
            double banding = (double) r.getWaktuNano() / Math.max(1, cepat.getWaktuNano());
            sb.append(String.format("%d. %s - %.3f ms%s\n", i + 1, r.getNamaAlgoritma(), r.getWaktuMs(),
                    i == 0 ? " (acuan)" : String.format(" (%.1fx dari yang tercepat)", banding)));
        }

        sb.append("\nBiar mudah dibayangkan:\n");
        sb.append("- Bubble: seperti gelembung udara. Dua data bersebelahan dibandingkan, "
                + "yang besar ditukar ke kanan, diulang berkali-kali. Aman tapi capek karena banyak tukar.\n");
        sb.append("- Selection: seperti memilih juara. Cari data terkecil, taruh paling depan, "
                + "lalu cari terkecil berikutnya, dan seterusnya.\n");
        sb.append("- Insertion: seperti menyusun kartu di tangan. Setiap kartu baru "
                + "disisipkan ke tempat yang pas. Sangat cepat kalau data sudah hampir rapi.\n");
        sb.append("- Shell: Insertion yang lebih pintar. Data yang berjauhan ditukar duluan "
                + "(lompat jauh), baru dirapikan pelan-pelan.\n");
        sb.append("- Merge: bagi dua terus sampai kecil, urutkan, lalu gabungkan hasilnya "
                + "seperti menggabung dua tumpukan kartu yang sudah rapi.\n");
        sb.append("- Quick: pilih satu data sebagai patokan (pivot). Yang lebih kecil ke kiri, "
                + "yang lebih besar ke kanan, lalu ulangi di tiap sisi.\n");

        sb.append("\nKenapa ada yang cepat dan lambat?\n");
        sb.append("1. Bubble, Selection, dan Insertion hanya bekerja dengan data yang bersebelahan. "
                + "Jika datanya naik 10x, kerjanya bisa naik sekitar 100x (disebut O(n²)).\n");
        sb.append("2. Shell memakai lompatan jauh sehingga lebih hemat langkah. Merge dan Quick "
                + "memakai strategi bagi-dan-taklukkan (O(n log n)), jadi jauh lebih unggul saat data banyak.\n");
        sb.append("3. Semua algoritma ini bisa mengurutkan data apa saja (angka, teks, transaksi), "
                + "asalkan ada aturan pembandingnya (Comparable/Comparator), misalnya \"urut nominal besar ke kecil\".\n");

        if (n <= 1000) {
            sb.append("\nCatatan: datanya masih sedikit, jadi selisih waktunya sangat kecil dan bisa "
                    + "berubah-ubah tiap dijalankan. Coba 10K atau 50K untuk melihat perbedaan yang jelas.");
        } else {
            sb.append("\nCatatan: semakin banyak data, semakin besar jarak antara algoritma lambat dan cepat.");
        }

        return sb.toString();
    }

    public static String caraKerjaAlgoritma(String nama) {
        switch (nama) {
            case "Bubble":
                return "BUBBLE SORT\n"
                        + "Seperti gelembung naik ke permukaan: angka terbesar 'mengapung' ke kanan.\n\n"
                        + "Langkah:\n"
                        + "1. Bandingkan 2 angka bersebelahan.\n"
                        + "2. Kiri lebih besar? Tukar.\n"
                        + "3. Ulangi sampai ujung, lalu mulai putaran baru.\n\n"
                        + "Kecepatan: O(n) jika sudah urut, O(n²) jika acak.\n"
                        + "Catatan: paling mudah dipahami, tapi lambat untuk data banyak.";
            case "Selection":
                return "SELECTION SORT\n"
                        + "Seperti memilih juara satu per satu: cari yang terkecil, taruh paling depan.\n\n"
                        + "Langkah:\n"
                        + "1. Cari angka terkecil di bagian belum urut.\n"
                        + "2. Tukar ke posisi paling depan bagian itu.\n"
                        + "3. Ulangi untuk sisa angka.\n\n"
                        + "Kecepatan: selalu O(n²), walau data sudah urut.\n"
                        + "Catatan: jumlah tukar sedikit (maksimal n-1).";
            case "Insertion":
                return "INSERTION SORT\n"
                        + "Seperti merapikan kartu di tangan: ambil satu, selipkan di tempat yang pas.\n\n"
                        + "Langkah:\n"
                        + "1. Anggap angka pertama sudah urut.\n"
                        + "2. Ambil angka berikutnya.\n"
                        + "3. Geser angka yang lebih besar ke kanan, lalu selipkan.\n\n"
                        + "Kecepatan: O(n) jika hampir urut, O(n²) jika terbalik.\n"
                        + "Catatan: bagus untuk data sedikit atau hampir urut.";
            case "Shell":
                return "SHELL SORT\n"
                        + "Insertion Sort dengan 'loncatan': angka yang berjauhan ditukar lebih dulu.\n\n"
                        + "Langkah:\n"
                        + "1. Pilih jarak (gap) besar, urutkan angka yang berjarak segitu.\n"
                        + "2. Perkecil gap, ulangi.\n"
                        + "3. Saat gap = 1, data sudah hampir urut, tinggal dirapikan.\n\n"
                        + "Kecepatan: sekitar O(n^1,5), jauh lebih cepat dari Insertion.\n"
                        + "Di animasi: warna ungu = gap.";
            case "Merge":
                return "MERGE SORT\n"
                        + "Bagi dua, urutkan masing-masing, lalu gabungkan.\n\n"
                        + "Langkah:\n"
                        + "1. Pecah data jadi 2 bagian, terus sampai tersisa 1 angka.\n"
                        + "2. Gabungkan 2 bagian: ambil yang terkecil dari depan masing-masing.\n"
                        + "3. Lanjut sampai semua tergabung.\n\n"
                        + "Kecepatan: selalu O(n log n), di semua kondisi data.\n"
                        + "Catatan: butuh memori tambahan.";
            case "Quick":
                return "QUICK SORT\n"
                        + "Pilih satu patokan (pivot): yang lebih kecil ke kiri, yang lebih besar ke kanan.\n\n"
                        + "Langkah:\n"
                        + "1. Pilih pivot.\n"
                        + "2. Partisi: kecil di kiri, besar di kanan.\n"
                        + "3. Ulangi di kedua sisi (tanpa penggabungan).\n\n"
                        + "Kecepatan: rata-rata O(n log n), terburuk O(n²) jika pivot selalu jelek.\n"
                        + "Di animasi: warna ungu = pivot.";
            default:
                return " ";
        }
    }
}