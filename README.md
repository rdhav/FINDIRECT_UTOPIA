<div align="center">

# FinDirect - Sorting Algorithm Benchmark & 3D Visualizer

**Laboratorium interaktif berbasis Java Swing untuk menguji performa, membandingkan kompleksitas waktu, dan memvisualisasikan cara kerja algoritma sorting secara step-by-step.**

![Java](https://img.shields.io/badge/Java-Swing%20%2F%20AWT-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![UI](https://img.shields.io/badge/Look%20%26%20Feel-FlatLaf-12A150?style=for-the-badge)
![Domain](https://img.shields.io/badge/Course-Struktur%20Data%20%26%20Pola%20Desain-1E3A8A?style=for-the-badge)
![Timing](https://img.shields.io/badge/Benchmark-System.nanoTime()-0F172A?style=for-the-badge)

</div>

---

## Ringkasan Proyek

**FinDirect** dirancang untuk memudahkan eksperimen dan perbandingan algoritma pengurutan data pada dua jenis dataset utama-**Angka (`Integer`)** dan **Objek `Transaksi` (7 atribut)**-serta **Input Data Manual**. Setiap algoritma diuji pada salinan (`clone`) dataset awal yang sama persis agar hasil pengukuran waktu eksekusi (`ms`) adil dan dapat dipertanggungjawabkan.

---

## Fitur Utama

* **3 Mode Data & Sumber Dataset Fleksibel**
  * **Mode A (Angka):** Menghasilkan data `Integer` acak sesuai jumlah `N` (dengan preset cepat `100`, `1K`, `10K`, `50K` atau input bebas).
  * **Mode B (Objek Transaksi - 7 Atribut):** Menguji pengurutan pada objek `Transaksi` lengkap dengan multi-level sorting (`Default (Nominal ↓, Nama ↑)`) maupun pengurutan per kolom/arah (`Naik` / `Turun`).
  * **Mode C (Input Data Sendiri):** Menambah, menghapus, atau me-reset data angka maupun transaksi secara manual melalui UI.
* **Benchmark Adil & Visualisasi Performa**
  * Mengukur waktu eksekusi tiap algoritma menggunakan `System.nanoTime()` dan mengonversinya ke milidetik (`ms`).
  * Menampilkan tabel hasil eksekusi dan **Bar Chart interaktif** (klik batang grafik atau baris tabel untuk memutar ulang animasi algoritma terkait).
* **Animasi 3D Step-by-Step di Tabel `AFTER`**
  * Memvisualisasikan proses perbandingan (`COMPARE`), angkat & pindah (`SWAP` / `MOVE`) dengan efek elevasi 3D, bayangan berlapis, serta indikator `Pivot/Gap` dan elemen `Terurut`.
  * Dilengkapi kontrol **Kecepatan (`Lambat`, `Sedang`, `Cepat`)**, **Jeda/Lanjut**, **Langkah**, dan **Lewati** untuk kebutuhan demo.
* **Narasi & Panduan Presentasi Terintegrasi**
  * Menyusun ringkasan peringkat kecepatan, analogi cara kerja tiap algoritma, serta catatan analisis kompleksitas langsung di panel samping aplikasi.

---

## Algoritma & Analisis Kompleksitas

| Algoritma | Pendekatan Utama | Best Case | Average Case | Worst Case | Catatan |
| :--- | :--- | :---: | :---: | :---: | :--- |
| **Bubble Sort** | Pertukaran elemen bersebelahan | O(n) | O(n²) | O(n²) | Mudah dipahami; banyak operasi *swap* |
| **Selection Sort** | Pilih elemen minimum per iterasi | O(n²) | O(n²) | O(n²) | Jumlah *swap* minimal, waktu tetap kuadratik |
| **Insertion Sort** | Penyisipan elemen ke bagian terurut | O(n) | O(n²) | O(n²) | Sangat cepat pada data kecil atau hampir terurut |
| **Shell Sort** | *Diminishing gap* insertion sort | O(n log n) | O(n^1.5) | O(n²) | Melompati elemen berjauhan sebelum *gap = 1* |
| **Merge Sort** | *Divide and conquer* + *merge* | O(n log n) | O(n log n) | O(n log n) | Stabil di semua kasus; butuh memori tambahan |
| **Quick Sort** | Partisi berbasis *pivot* | O(n log n) | O(n log n) | O(n²) | Sangat cepat di praktik; bergantung kualitas *pivot* |

---

## Arsitektur & Struktur Folder

Kode antarmuka dipisah secara modular agar alur logika mudah ditelusuri dan dijelaskan saat presentasi:

```text
Findirect_UTOPIA/
├── lib/
│   └── flatlaf-3.7.2.jar
├── src/
│   ├── Main.java
│   ├── benchmark/
│   │   ├── Benchmark.java
│   │   └── BenchmarkResult.java
│   ├── gui/
│   │   ├── MainFrame.java                # Koordinator utama tampilan & event UI
│   │   ├── AfterAnimationController.java # Kontrol state & timer animasi tabel AFTER
│   │   ├── AnimatedTable.java            # Renderer kustom efek angkat & pindah 3D
│   │   ├── BarChartPanel.java            # Grafik batang perbandingan waktu (ms)
│   │   ├── DataTableModel.java           # Model data tabel Before & After
│   │   ├── PresentationGuide.java        # Penyusun narasi & penjelasan algoritma
│   │   ├── RoundedPanel.java             # Panel kartu bersudut membulat
│   │   ├── SortAnimator.java             # Perekam frame langkah animasi sorting
│   │   ├── SortComparatorFactory.java    # Comparator kolom, preview & ringkasan
│   │   └── Theme.java                    # Palet warna & tema aplikasi
│   ├── model/
│   │   └── Transaksi.java                # Model objek transaksi multi-atribut
│   ├── sorting/
│   │   ├── Sorter.java
│   │   ├── BubbleSort.java
│   │   ├── SelectionSort.java
│   │   ├── InsertionSort.java
│   │   ├── ShellSort.java
│   │   ├── MergeSort.java
│   │   └── QuickSort.java
│   └── util/
│       └── DataGenerator.java            # Generator data acak angka & transaksi
└── README.md
```

```mermaid
flowchart LR
    UI[MainFrame & GUI Components] --> GEN[DataGenerator]
    UI --> BENCH[Benchmark Runner]
    BENCH --> SORT[6 Sorting Algorithms]
    UI --> COMP[SortComparatorFactory]
    UI --> ANIM[SortAnimator + AfterAnimationController + AnimatedTable]
    BENCH --> GUIDE[PresentationGuide & BarChartPanel]
```

---

## Cara Menjalankan Proyek

> [!NOTE]
> Pastikan **JDK** sudah terpasang dan file `lib/flatlaf-3.7.2.jar` berada pada *classpath* saat kompilasi maupun menjalankan aplikasi.

### 1. Menggunakan VS Code / IntelliJ / NetBeans
1. Buka folder `Findirect_UTOPIA` di IDE pilihanmu.
2. Pastikan `lib/flatlaf-3.7.2.jar` sudah terdaftar di *Referenced Libraries* / *Project Dependencies*.
3. Jalankan `src/Main.java`.

### 2. Menggunakan Terminal (Windows / Linux / macOS)
```bash
# Kompilasi seluruh file Java ke folder out/
javac -encoding UTF-8 -cp "lib/flatlaf-3.7.2.jar" -d out $(find src -name "*.java")

# Jalankan aplikasi
java -cp "out:lib/flatlaf-3.7.2.jar" Main

# Atau dengan
javac -cp "lib/flatlaf-3.7.2.jar" -d out src/Main.java
java -cp "out;lib/flatlaf-3.7.2.jar" Main
```



*(Di **Command Prompt / PowerShell Windows**, ganti tanda titik dua `:` pada `-cp` menjadi titik koma `;`, misalnya: `java -cp "out;lib/flatlaf-3.7.2.jar" Main`.)*

---

## Catatan Presentasi Singkat

* Mulai demo dari dataset kecil (`100` atau `1.000` data) untuk menunjukkan **animasi 3D step-by-step** dan **perbedaan mekanisme** tiap algoritma.
* Naikkan jumlah data ke `10K` atau `50K` untuk memperlihatkan mengapa algoritma O(n log n) (*Merge* dan *Quick*) jauh melampaui algoritma berbasis pertukaran bersebelahan O(n²).
* Tunjukkan `SortComparatorFactory`, `AfterAnimationController`, dan `PresentationGuide` saat menjelaskan pemisahan tanggung jawab kode.
