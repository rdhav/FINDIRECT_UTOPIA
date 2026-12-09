package benchmark;

/**
 * Wadah hasil pengukuran SATU algoritma.
 * Sengaja dipisah jadi class sendiri supaya GUI dan bar chart nanti
 * cukup menerima daftar BenchmarkResult tanpa tahu cara mengukurnya.
 */
public class BenchmarkResult {

    private final String namaAlgoritma;
    private final long waktuNano; // hasil mentah dari System.nanoTime()
    private final boolean terurut; // hasil verifikasi: benar-benar urut atau tidak

    public BenchmarkResult(String namaAlgoritma, long waktuNano, boolean terurut) {
        this.namaAlgoritma = namaAlgoritma;
        this.waktuNano = waktuNano;
        this.terurut = terurut;
    }

    public String getNamaAlgoritma() {
        return namaAlgoritma;
    }

    public long getWaktuNano() {
        return waktuNano;
    }

    public boolean isTerurut() {
        return terurut;
    }

    /** Konversi ns -> ms (soal minta milidetik). 1 ms = 1.000.000 ns. */
    public double getWaktuMs() {
        return waktuNano / 1_000_000.0;
    }
}