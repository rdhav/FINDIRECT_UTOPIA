package gui;

import benchmark.Benchmark;
import benchmark.BenchmarkResult;
import model.Transaksi;
import sorting.Sorter;
import util.DataGenerator;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Jendela utama FinDirect (koordinator antarmuka & alur interaksi pengguna).
 * Logika comparator, narasi presentasi, dan kontrol animasi dipisah ke kelas
 * masing-masing.
 */
public class MainFrame extends JFrame {

    private static final Color ALT_ROW = new Color(0x182338);
    private static final Color HL_COMPARE = new Color(0x1E3A8A);
    private static final Color HL_SWAP = new Color(0x92400E);
    private static final Color HL_PIVOT = new Color(0x6B21A8);
    private static final Color HL_SORTED = new Color(0x064E3B);

    private static final String CARD_GENERATE = "GENERATE";
    private static final String CARD_MANUAL = "MANUAL";
    private static final String SUB_ANGKA = "ANGKA";
    private static final String SUB_OBJEK = "OBJEK";

    private static final String[] OPSI_KOLOM_ANGKA = { "Nominal", "Kategori", "No" };
    private static final String[] OPSI_KOLOM_TRX = {
            SortComparatorFactory.KOLOM_DEFAULT_TRX, "No", "Kode", "Nama Transaksi",
            "Kategori", "Tanggal", "Nominal", "Prioritas", "Jenis"
    };

    // ----- Kontrol mode data -----
    private final JRadioButton rbAngka = new JRadioButton("Mode A: Angka (Integer)", true);
    private final JRadioButton rbTransaksi = new JRadioButton("Mode B: Objek Transaksi (7 atribut)");
    private final JRadioButton rbManual = new JRadioButton("Mode C: Input Data Sendiri");

    // ----- Panel dinamis sumber data -----
    private final CardLayout cardSumberLayout = new CardLayout();
    private final JPanel panelSumber = new JPanel(cardSumberLayout);

    private final JSpinner spN = new JSpinner(new SpinnerNumberModel(1000, 1, 500_000, 100));
    private final List<JButton> tombolPreset = new ArrayList<>();
    private final JButton btnGenerate = new JButton("Generate Data");

    // ----- Mode C: Input Data Sendiri -----
    private final JRadioButton rbManualAngka = new JRadioButton("Angka (Integer)", true);
    private final JRadioButton rbManualObjek = new JRadioButton("Objek (7 atribut)");
    private final CardLayout manualSubLayout = new CardLayout();
    private final JPanel panelManualSub = new JPanel(manualSubLayout);
    private final JTextField txtManualAngka = new JTextField();
    private final JButton btnTambahAngka = new JButton("+ Tambah");
    private final JButton btnHapusAngka = new JButton("Hapus");
    private final JButton btnResetAngka = new JButton("Reset");
    private final JButton btnTambahObjek = new JButton("+ Transaksi");
    private final JButton btnHapusObjek = new JButton("Hapus");
    private final JButton btnResetObjek = new JButton("Reset");

    private final List<Integer> manualAngkaList = new ArrayList<>();
    private final List<Transaksi> manualTransaksiList = new ArrayList<>();

    // ----- Pilihan kolom & arah sorting -----
    private final JComboBox<String> cbKolom = new JComboBox<>(OPSI_KOLOM_ANGKA);
    private final JComboBox<String> cbArah = new JComboBox<>(new String[] { "Naik", "Turun" });

    // ----- Pilihan algoritma -----
    private final Sorter[] semuaSorter = Benchmark.daftarSorter();
    private final JCheckBox cbSemua = new JCheckBox("Semua algoritma (bandingkan)");
    private final JCheckBox[] cbSorter = new JCheckBox[semuaSorter.length];

    // ----- Eksekusi, status & penjelasan -----
    private final JButton btnRun = new JButton("Jalankan Sorting");
    private final JProgressBar progress = new JProgressBar();
    private final JLabel lblStatus = new JLabel("Belum ada data");
    private final JTextArea lblPenjelasan = new JTextArea(" ");
    private final JLabel lblRingkasBefore = new JLabel(" ");
    private final JLabel lblRingkasAfter = new JLabel(" ");
    private final List<BenchmarkResult> hasilTerakhir = new ArrayList<>();

    // ----- Tabel & grafik -----
    private final DataTableModel modelBefore = new DataTableModel();
    private final DataTableModel modelAfter = new DataTableModel();
    private final DefaultTableModel modelHasil = new DefaultTableModel(
            new Object[] { "Algoritma", "Waktu (ms)", "Status" }, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private JTable tblBefore;
    private AnimatedTable tblAfter;
    private JTable tblHasil;
    private final BarChartPanel barChart = new BarChartPanel();

    // ----- Kontrol animasi (didelegasikan ke AfterAnimationController) -----
    private final JComboBox<String> cbKecepatan = new JComboBox<>(new String[] { "Lambat", "Sedang", "Cepat" });
    private final JButton btnAnimJeda = new JButton("Jeda");
    private final JButton btnAnimStep = new JButton("Langkah");
    private final JButton btnAnimSkip = new JButton("Lewati");
    private AfterAnimationController animController;

    private Object[] dataAwal;
    private int barisKe = 0;
    private boolean sedangUpdateKolom = false;

    public MainFrame() {
        super("FinDirect — Lab Perbandingan Algoritma Sorting");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);
        setBounds(GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration().getBounds());

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        root.add(buatHeader(), BorderLayout.NORTH);
        root.add(buatSidebar(), BorderLayout.WEST);
        root.add(buatKonten(), BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().setDefaultButton(btnRun);
        btnRun.setEnabled(false);

        animController = new AfterAnimationController(
                tblAfter, modelAfter, lblRingkasAfter, cbKecepatan,
                btnAnimJeda, btnAnimStep, btnAnimSkip);

        pasangListeners();
    }

    private void pasangListeners() {
        btnGenerate.addActionListener(e -> generate());
        btnRun.addActionListener(e -> jalankan());

        rbAngka.addActionListener(e -> onModeBerubah());
        rbTransaksi.addActionListener(e -> onModeBerubah());
        rbManual.addActionListener(e -> onModeBerubah());

        rbManualAngka.addActionListener(e -> onSubManualBerubah());
        rbManualObjek.addActionListener(e -> onSubManualBerubah());

        btnTambahAngka.addActionListener(e -> tambahManualAngka());
        txtManualAngka.addActionListener(e -> tambahManualAngka());
        btnHapusAngka.addActionListener(e -> hapusManualTerpilih());
        btnResetAngka.addActionListener(e -> resetManualAktif());

        btnTambahObjek.addActionListener(e -> bukaDialogTambahTransaksi());
        btnHapusObjek.addActionListener(e -> hapusManualTerpilih());
        btnResetObjek.addActionListener(e -> resetManualAktif());

        cbKolom.addActionListener(e -> {
            if (!sedangUpdateKolom) {
                perbaruiStatusArah();
            }
        });

        cbKecepatan.setSelectedIndex(1);
        btnAnimJeda.addActionListener(e -> animController.toggleJeda());
        btnAnimStep.addActionListener(e -> animController.langkahManual());
        btnAnimSkip.addActionListener(e -> animController.selesaikan());
    }

    // =====================================================================
    // BAGIAN 1: MEMBANGUN TAMPILAN
    // =====================================================================

    private JPanel buatHeader() {
        JLabel judul = new JLabel("<html><span style='color:#FFFFFF'>Fin</span>"
                + "<span style='color:#12A150'>Direct</span></html>");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 34f));
        judul.setForeground(Theme.ACCENT);

        JLabel sub = new JLabel("Laboratorium Perbandingan Algoritma Sorting");
        sub.setForeground(Theme.MUTED);

        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(judul);
        teks.add(sub);

        JButton btnMin = new JButton("—");
        btnMin.setToolTipText("Minimize");
        btnMin.addActionListener(e -> setState(Frame.ICONIFIED));

        JButton btnKeluar = new JButton("✕");
        btnKeluar.setToolTipText("Keluar");
        btnKeluar.addActionListener(e -> System.exit(0));

        for (JButton b : new JButton[] { btnMin, btnKeluar }) {
            b.putClientProperty("JButton.buttonType", "toolBarButton");
            b.setPreferredSize(new Dimension(44, 34));
            b.setFocusable(false);
        }

        JPanel kontrol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kontrol.setOpaque(false);
        kontrol.add(btnMin);
        kontrol.add(btnKeluar);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(kontrol, BorderLayout.NORTH);

        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(teks, BorderLayout.WEST);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    private JPanel buatSidebar() {
        RoundedPanel card = new RoundedPanel(new GridBagLayout(), 24, Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(340, 0));
        barisKe = 0;

        ButtonGroup grup = new ButtonGroup();
        grup.add(rbAngka);
        grup.add(rbTransaksi);
        grup.add(rbManual);
        rbAngka.setOpaque(false);
        rbTransaksi.setOpaque(false);
        rbManual.setOpaque(false);
        tambah(card, label("MODE DATA"), 0);
        tambah(card, rbAngka, 4);
        tambah(card, rbTransaksi, 2);
        tambah(card, rbManual, 2);

        panelSumber.setOpaque(false);
        panelSumber.add(buatPanelGenerate(), CARD_GENERATE);
        panelSumber.add(buatPanelManual(), CARD_MANUAL);
        cardSumberLayout.show(panelSumber, CARD_GENERATE);
        tambah(card, panelSumber, 14);

        tambah(card, label("URUTKAN BERDASARKAN KOLOM"), 14);
        JPanel pSort = new JPanel(new BorderLayout(6, 0));
        pSort.setOpaque(false);
        pSort.add(cbKolom, BorderLayout.CENTER);
        pSort.add(cbArah, BorderLayout.EAST);
        cbArah.setPreferredSize(new Dimension(92, cbArah.getPreferredSize().height));
        tambah(card, pSort, 6);

        tambah(card, label("ALGORITMA"), 14);
        cbSemua.setOpaque(false);
        tambah(card, cbSemua, 4);

        JPanel gridRb = new JPanel(new GridLayout(3, 2, 4, 2));
        gridRb.setOpaque(false);
        for (int i = 0; i < semuaSorter.length; i++) {
            cbSorter[i] = new JCheckBox(semuaSorter[i].getName());
            cbSorter[i].setOpaque(false);
            cbSorter[i].addActionListener(e -> sinkronkanCheckboxSemua());
            gridRb.add(cbSorter[i]);
        }
        tambah(card, gridRb, 2);

        // Centang/lepas "Semua" -> ikuti ke semua checkbox algoritma
        cbSemua.addActionListener(e -> {
            for (JCheckBox c : cbSorter) {
                c.setSelected(cbSemua.isSelected());
            }
        });

        btnRun.setMargin(new Insets(10, 10, 10, 10));
        tambah(card, btnRun, 14);
        tambah(card, progress, 10);
        lblStatus.setForeground(Theme.MUTED);
        tambah(card, lblStatus, 6);

        lblPenjelasan.setLineWrap(true);
        lblPenjelasan.setWrapStyleWord(true);
        lblPenjelasan.setEditable(false);
        lblPenjelasan.setFocusable(false);
        lblPenjelasan.setOpaque(false);
        lblPenjelasan.setBorder(null);
        lblPenjelasan.setForeground(Theme.TEXT);
        lblPenjelasan.setFont(lblPenjelasan.getFont().deriveFont(12f));

        JScrollPane spPenjelasan = new JScrollPane(lblPenjelasan);
        spPenjelasan.setBorder(BorderFactory.createEmptyBorder());
        spPenjelasan.setOpaque(false);
        spPenjelasan.getViewport().setOpaque(false);
        spPenjelasan.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sembunyikanScrollbarVertikal(spPenjelasan);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = barisKe++;
        gc.weightx = 1;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        gc.insets = new Insets(8, 0, 0, 0);
        card.add(spPenjelasan, gc);

        return card;
    }

    private void sembunyikanScrollbarVertikal(JScrollPane sp) {
        JScrollBar verticalBar = sp.getVerticalScrollBar();
        verticalBar.setUI(new BasicScrollBarUI() {
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
        verticalBar.setPreferredSize(new Dimension(0, 0));
        verticalBar.setMinimumSize(new Dimension(0, 0));
        sp.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
    }

    private JPanel buatPanelGenerate() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        int row = 0;

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;

        gc.gridy = row++;
        p.add(label("JUMLAH DATA (N)"), gc);

        gc.gridy = row++;
        gc.insets = new Insets(6, 0, 0, 0);
        p.add(spN, gc);

        JPanel preset = new JPanel(new GridLayout(1, 4, 6, 0));
        preset.setOpaque(false);
        int[] nilaiPreset = { 100, 1000, 10_000, 50_000 };
        String[] teksPreset = { "100", "1K", "10K", "50K" };
        for (int i = 0; i < nilaiPreset.length; i++) {
            final int nilai = nilaiPreset[i];
            JButton b = new JButton(teksPreset[i]);
            b.addActionListener(e -> spN.setValue(nilai));
            tombolPreset.add(b);
            preset.add(b);
        }
        gc.gridy = row++;
        gc.insets = new Insets(8, 0, 0, 0);
        p.add(preset, gc);

        btnGenerate.setMargin(new Insets(9, 10, 9, 10));
        gc.gridy = row++;
        gc.insets = new Insets(10, 0, 0, 0);
        p.add(btnGenerate, gc);

        return p;
    }

    private JPanel buatPanelManual() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        int row = 0;

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;

        gc.gridy = row++;
        p.add(label("TIPE DATA MANUAL"), gc);

        ButtonGroup grupSub = new ButtonGroup();
        grupSub.add(rbManualAngka);
        grupSub.add(rbManualObjek);
        rbManualAngka.setOpaque(false);
        rbManualObjek.setOpaque(false);

        JPanel subRadio = new JPanel(new GridLayout(1, 2, 4, 0));
        subRadio.setOpaque(false);
        subRadio.add(rbManualAngka);
        subRadio.add(rbManualObjek);

        gc.gridy = row++;
        gc.insets = new Insets(4, 0, 0, 0);
        p.add(subRadio, gc);

        JPanel subAngka = new JPanel(new GridBagLayout());
        subAngka.setOpaque(false);
        GridBagConstraints sg = new GridBagConstraints();
        sg.gridx = 0;
        sg.weightx = 1;
        sg.fill = GridBagConstraints.HORIZONTAL;

        txtManualAngka.putClientProperty("JTextField.placeholderText", "Contoh: 50000, 120000, 30000");
        txtManualAngka.setToolTipText("Masukkan satu atau beberapa angka bulat dipisah koma atau spasi");
        sg.gridy = 0;
        subAngka.add(txtManualAngka, sg);

        JPanel btnRowAngka = new JPanel(new GridLayout(1, 3, 6, 0));
        btnRowAngka.setOpaque(false);
        btnRowAngka.add(btnTambahAngka);
        btnRowAngka.add(btnHapusAngka);
        btnRowAngka.add(btnResetAngka);
        sg.gridy = 1;
        sg.insets = new Insets(8, 0, 0, 0);
        subAngka.add(btnRowAngka, sg);

        JPanel subObjek = new JPanel(new GridBagLayout());
        subObjek.setOpaque(false);
        GridBagConstraints og = new GridBagConstraints();
        og.gridx = 0;
        og.weightx = 1;
        og.fill = GridBagConstraints.HORIZONTAL;

        JPanel btnRowObjek = new JPanel(new GridLayout(1, 3, 6, 0));
        btnRowObjek.setOpaque(false);
        btnRowObjek.add(btnTambahObjek);
        btnRowObjek.add(btnHapusObjek);
        btnRowObjek.add(btnResetObjek);
        og.gridy = 0;
        subObjek.add(btnRowObjek, og);

        JLabel infoObjek = new JLabel("Klik + Transaksi untuk input 7 atribut");
        infoObjek.setForeground(Theme.MUTED);
        infoObjek.setFont(infoObjek.getFont().deriveFont(11f));
        og.gridy = 1;
        og.insets = new Insets(6, 0, 0, 0);
        subObjek.add(infoObjek, og);

        panelManualSub.setOpaque(false);
        panelManualSub.add(subAngka, SUB_ANGKA);
        panelManualSub.add(subObjek, SUB_OBJEK);
        manualSubLayout.show(panelManualSub, SUB_ANGKA);

        gc.gridy = row++;
        gc.insets = new Insets(8, 0, 0, 0);
        p.add(panelManualSub, gc);

        return p;
    }

    private JPanel buatKonten() {
        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 12));
        atas.setOpaque(false);

        tblBefore = buatJTable(modelBefore, true);
        tblAfter = new AnimatedTable(modelAfter);
        konfigurasiTampilanTabel(tblAfter, modelAfter, true);

        atas.add(kartu("BEFORE  -  Data Awal Tidak Terurut", bungkusScroll(tblBefore), lblRingkasBefore));
        atas.add(kartuAfter());

        tblHasil = buatJTable(modelHasil, false);
        tblHasil.setRowHeight(24);
        tblHasil.setToolTipText("Klik baris algoritma untuk memutar animasinya di tabel AFTER");
        tblHasil.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tblHasil.getSelectedRow();
                if (r >= 0 && animController.hasSnapshot()) {
                    String namaAlgo = String.valueOf(modelHasil.getValueAt(r, 0));
                    animController.mulai(namaAlgo);
                }
            }
        });

        JPanel kartuTabelHasil = kartu("HASIL WAKTU EKSEKUSI", bungkusScroll(tblHasil), null);

        barChart.setOnBarClick(namaAlgo -> {
            if (animController.hasSnapshot()) {
                for (int i = 0; i < modelHasil.getRowCount(); i++) {
                    if (namaAlgo.equals(String.valueOf(modelHasil.getValueAt(i, 0)))) {
                        tblHasil.setRowSelectionInterval(i, i);
                        break;
                    }
                }
                animController.mulai(namaAlgo);
            }
        });

        JPanel kartuGrafik = kartu("GRAFIK PERBANDINGAN PERFORMA (ms)", barChart, null);

        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);
        bawah.setPreferredSize(new Dimension(0, 225));
        GridBagConstraints bg = new GridBagConstraints();
        bg.gridy = 0;
        bg.weighty = 1;
        bg.fill = GridBagConstraints.BOTH;

        bg.gridx = 0;
        bg.weightx = 0.42;
        bg.insets = new Insets(0, 0, 0, 8);
        bawah.add(kartuTabelHasil, bg);

        bg.gridx = 1;
        bg.weightx = 0.58;
        bg.insets = new Insets(0, 8, 0, 0);
        bawah.add(kartuGrafik, bg);

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.add(atas, BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private void tambah(JPanel p, Component c, int jarakAtas) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = barisKe++;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.insets = new Insets(jarakAtas, 0, 0, 0);
        p.add(c, gc);
    }

    private JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setForeground(Theme.MUTED);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));
        return l;
    }

    private JPanel kartuAfter() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 8), 24, Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel kiriJudul = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiriJudul.setOpaque(false);
        kiriJudul.add(label("AFTER  -  Data Terurut"));
        kiriJudul.add(badgeLegenda("Bandingkan", HL_COMPARE));
        kiriJudul.add(badgeLegenda("Diangkat & Pindah", HL_SWAP));
        kiriJudul.add(badgeLegenda("Pivot/Gap", HL_PIVOT));
        kiriJudul.add(badgeLegenda("Terurut", HL_SORTED));

        JPanel kananKontrol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kananKontrol.setOpaque(false);
        cbKecepatan.setFont(cbKecepatan.getFont().deriveFont(11f));
        for (JButton b : new JButton[] { btnAnimJeda, btnAnimStep, btnAnimSkip }) {
            b.setFont(b.getFont().deriveFont(11f));
            b.setMargin(new Insets(3, 8, 3, 8));
        }
        kananKontrol.add(cbKecepatan);
        kananKontrol.add(btnAnimJeda);
        kananKontrol.add(btnAnimStep);
        kananKontrol.add(btnAnimSkip);

        JPanel barisJudul = new JPanel(new BorderLayout(8, 0));
        barisJudul.setOpaque(false);
        barisJudul.add(kiriJudul, BorderLayout.WEST);
        barisJudul.add(kananKontrol, BorderLayout.EAST);

        lblRingkasAfter.setForeground(Theme.ACCENT);

        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 4));
        atas.setOpaque(false);
        atas.add(barisJudul);
        atas.add(lblRingkasAfter);

        card.add(atas, BorderLayout.NORTH);
        card.add(bungkusScroll(tblAfter), BorderLayout.CENTER);
        return card;
    }

    private JLabel badgeLegenda(String teks, Color warna) {
        JLabel l = new JLabel("■ " + teks);
        l.setForeground(warna.brighter().brighter());
        l.setFont(l.getFont().deriveFont(10.5f));
        return l;
    }

    private JPanel kartu(String judul, JComponent isi, JLabel ringkasan) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10), 24, Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel atas = new JPanel(new GridLayout(ringkasan == null ? 1 : 2, 1, 0, 4));
        atas.setOpaque(false);
        atas.add(label(judul));
        if (ringkasan != null) {
            ringkasan.setForeground(Theme.ACCENT);
            atas.add(ringkasan);
        }
        card.add(atas, BorderLayout.NORTH);
        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private JTable buatJTable(javax.swing.table.TableModel model, boolean rataTengah) {
        JTable t = new JTable(model);
        konfigurasiTampilanTabel(t, model, rataTengah);
        return t;
    }

    private void konfigurasiTampilanTabel(JTable t, javax.swing.table.TableModel model, boolean rataTengah) {
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.getTableHeader().setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel,
                    boolean fokus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(tb, v, sel, fokus, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                Color warna = DataTableModel.warnaKategori(String.valueOf(v));
                if (!sel) {
                    comp.setForeground(warna != null ? warna : Theme.TEXT);
                    SortAnimator.AnimFrame frameAktif = animController != null ? animController.getFrameAktif() : null;
                    if (tb == tblAfter && frameAktif != null) {
                        boolean isMoveOrSwap = frameAktif.type == SortAnimator.AnimType.SWAP
                                || frameAktif.type == SortAnimator.AnimType.MOVE;
                        boolean isCompare = frameAktif.type == SortAnimator.AnimType.COMPARE;
                        if (isMoveOrSwap && (r == frameAktif.idxA || r == frameAktif.idxB)) {
                            comp.setBackground(HL_SWAP);
                        } else if (isCompare && (r == frameAktif.idxA || r == frameAktif.idxB)) {
                            comp.setBackground(HL_COMPARE);
                        } else if (r == frameAktif.pivot) {
                            comp.setBackground(HL_PIVOT);
                        } else if (frameAktif.sorted != null && r < frameAktif.sorted.length && frameAktif.sorted[r]) {
                            comp.setBackground(HL_SORTED);
                        } else {
                            comp.setBackground(r % 2 == 0 ? Theme.CARD : ALT_ROW);
                        }
                    } else {
                        comp.setBackground(r % 2 == 0 ? Theme.CARD : ALT_ROW);
                    }
                }
                return comp;
            }
        });

        if (rataTengah) {
            JTableHeader header = t.getTableHeader();
            TableCellRenderer baseRenderer = header.getDefaultRenderer();
            header.setDefaultRenderer((table, value, isSelected, hasFocus, row, column) -> {
                Component comp = baseRenderer.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (comp instanceof JLabel) {
                    ((JLabel) comp).setHorizontalAlignment(SwingConstants.CENTER);
                }
                return comp;
            });

            header.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!cbKolom.isEnabled())
                        return;
                    int colIdx = t.columnAtPoint(e.getPoint());
                    if (colIdx >= 0) {
                        pilihKolomDariHeader(t.getColumnName(colIdx));
                    }
                }
            });

            model.addTableModelListener(e -> SwingUtilities.invokeLater(() -> sesuaikanLebarKolom(t)));
        }
    }

    private JScrollPane bungkusScroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.CARD);
        if (t == tblBefore || t == tblAfter) {
            sp.getViewport().addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    sesuaikanLebarKolom(t);
                }
            });
        }
        return sp;
    }

    private void sesuaikanLebarKolom(JTable t) {
        if (t.getColumnCount() == 0)
            return;
        Container parent = t.getParent();
        int availableWidth = parent != null ? parent.getWidth() : 0;
        int totalPreferred = 0;
        int[] widths = new int[t.getColumnCount()];
        int maxSampleRows = Math.min(t.getRowCount(), 200);

        TableCellRenderer headerRenderer = t.getTableHeader().getDefaultRenderer();
        for (int c = 0; c < t.getColumnCount(); c++) {
            TableColumn col = t.getColumnModel().getColumn(c);
            Component hComp = headerRenderer.getTableCellRendererComponent(
                    t, col.getHeaderValue(), false, false, -1, c);
            int w = hComp.getPreferredSize().width + 20;

            for (int r = 0; r < maxSampleRows; r++) {
                TableCellRenderer cellRenderer = t.getCellRenderer(r, c);
                Component cComp = t.prepareRenderer(cellRenderer, r, c);
                w = Math.max(w, cComp.getPreferredSize().width + 20);
            }
            if (t.getRowCount() > maxSampleRows) {
                int lastRow = t.getRowCount() - 1;
                TableCellRenderer cellRenderer = t.getCellRenderer(lastRow, c);
                Component cComp = t.prepareRenderer(cellRenderer, lastRow, c);
                w = Math.max(w, cComp.getPreferredSize().width + 20);
            }
            widths[c] = w;
            totalPreferred += w;
        }

        boolean muat = availableWidth <= 0 || totalPreferred <= availableWidth;
        t.setAutoResizeMode(muat ? JTable.AUTO_RESIZE_ALL_COLUMNS : JTable.AUTO_RESIZE_OFF);

        for (int c = 0; c < t.getColumnCount(); c++) {
            TableColumn col = t.getColumnModel().getColumn(c);
            col.setMinWidth(widths[c]);
            col.setPreferredWidth(widths[c]);
        }
    }

    // =====================================================================
    // BAGIAN 2: LOGIKA MODE & INPUT DATA
    // =====================================================================

    private boolean isModeDataAngka() {
        return rbAngka.isSelected() || (rbManual.isSelected() && rbManualAngka.isSelected());
    }

    private void onModeBerubah() {
        animController.hentikan();
        if (rbManual.isSelected()) {
            cardSumberLayout.show(panelSumber, CARD_MANUAL);
            perbaruiPilihanKolom();
            muatDataManualKeTabel();
        } else {
            cardSumberLayout.show(panelSumber, CARD_GENERATE);
            perbaruiPilihanKolom();
            dataAwal = rbAngka.isSelected() ? new Integer[0] : new Transaksi[0];
            modelBefore.setData(dataAwal);
            modelAfter.setData(kosong());
            modelHasil.setRowCount(0);
            barChart.clear();
            lblRingkasBefore.setText(" ");
            lblRingkasAfter.setText(" ");
            lblPenjelasan.setText(" ");
            btnRun.setEnabled(false);
            lblStatus.setText("Klik Generate Data");
        }
    }

    private void onSubManualBerubah() {
        manualSubLayout.show(panelManualSub, rbManualAngka.isSelected() ? SUB_ANGKA : SUB_OBJEK);
        perbaruiPilihanKolom();
        muatDataManualKeTabel();
    }

    private void perbaruiPilihanKolom() {
        sedangUpdateKolom = true;
        cbKolom.removeAllItems();
        String[] opsi = isModeDataAngka() ? OPSI_KOLOM_ANGKA : OPSI_KOLOM_TRX;
        for (String o : opsi) {
            cbKolom.addItem(o);
        }
        sedangUpdateKolom = false;
        perbaruiStatusArah();
    }

    private void perbaruiStatusArah() {
        String terpilih = (String) cbKolom.getSelectedItem();
        boolean isDefault = SortComparatorFactory.KOLOM_DEFAULT_TRX.equals(terpilih);
        cbArah.setEnabled(!isDefault);
    }

    private void pilihKolomDariHeader(String headerName) {
        String target = headerName.startsWith("Nominal") ? "Nominal" : headerName;
        String sebelumnya = (String) cbKolom.getSelectedItem();
        for (int i = 0; i < cbKolom.getItemCount(); i++) {
            if (cbKolom.getItemAt(i).equals(target)) {
                if (target.equals(sebelumnya)) {
                    cbArah.setSelectedIndex(cbArah.getSelectedIndex() == 0 ? 1 : 0);
                } else {
                    cbKolom.setSelectedIndex(i);
                }
                return;
            }
        }
    }

    private void muatDataManualKeTabel() {
        animController.hentikan();
        dataAwal = rbManualAngka.isSelected()
                ? manualAngkaList.toArray(new Integer[0])
                : manualTransaksiList.toArray(new Transaksi[0]);
        modelBefore.setData(dataAwal);
        modelAfter.setData(kosong());
        modelHasil.setRowCount(0);
        barChart.clear();
        lblRingkasBefore.setText(SortComparatorFactory.ringkasBefore(dataAwal));
        lblRingkasAfter.setText(" ");
        lblPenjelasan.setText(" ");
        btnRun.setEnabled(dataAwal.length > 0);
        lblStatus.setText(dataAwal.length == 0
                ? "Belum ada data manual"
                : String.format("%,d data manual siap", dataAwal.length));
    }

    private void tambahManualAngka() {
        String teks = txtManualAngka.getText().trim();
        if (teks.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan minimal satu angka bulat.\nContoh: 50000 atau 50000, 120000, 30000",
                    "Input Kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] bagian = teks.split("[,\\s]+");
        List<Integer> baru = new ArrayList<>();
        try {
            for (String b : bagian) {
                if (!b.isEmpty()) {
                    baru.add(Integer.parseInt(b));
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format angka tidak valid. Gunakan bilangan bulat yang dipisah koma atau spasi.",
                    "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }
        manualAngkaList.addAll(baru);
        txtManualAngka.setText("");
        txtManualAngka.requestFocusInWindow();
        muatDataManualKeTabel();
    }

    private void hapusManualTerpilih() {
        int idx = tblBefore.getSelectedRow();
        if (rbManualAngka.isSelected()) {
            if (manualAngkaList.isEmpty())
                return;
            manualAngkaList.remove(idx >= 0 ? idx : manualAngkaList.size() - 1);
        } else {
            if (manualTransaksiList.isEmpty())
                return;
            manualTransaksiList.remove(idx >= 0 ? idx : manualTransaksiList.size() - 1);
            rapikanNomorManualTransaksi();
        }
        muatDataManualKeTabel();
    }

    private void resetManualAktif() {
        if (rbManualAngka.isSelected()) {
            manualAngkaList.clear();
        } else {
            manualTransaksiList.clear();
        }
        muatDataManualKeTabel();
    }

    private void rapikanNomorManualTransaksi() {
        for (int i = 0; i < manualTransaksiList.size(); i++) {
            Transaksi t = manualTransaksiList.get(i);
            manualTransaksiList.set(i, new Transaksi(
                    i + 1, t.getKodeTransaksi(), t.getNamaTransaksi(), t.getKategori(),
                    t.getTanggal(), t.getNominal(), t.getTingkatPrioritas(), t.isPemasukan()));
        }
    }

    private void bukaDialogTambahTransaksi() {
        JDialog dlg = new JDialog(this, "Tambah Data Transaksi (7 Atribut)", true);
        dlg.setLayout(new BorderLayout(12, 12));
        dlg.getContentPane().setBackground(Theme.BG);

        RoundedPanel form = new RoundedPanel(new GridBagLayout(), 20, Theme.CARD);
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JTextField tfKode = new JTextField(String.format("TRX-%06d", manualTransaksiList.size() + 1));
        JComboBox<String> cbNama = new JComboBox<>(new String[] {
                "Gaji Bulanan", "Bonus Kinerja", "Dividen Saham", "Hasil Freelance",
                "Belanja Bulanan", "Bayar Listrik", "Biaya Kuliah", "Makan di Luar"
        });
        cbNama.setEditable(true);

        JComboBox<String> cbKategori = new JComboBox<>(new String[] {
                "Gaji", "Investasi", "Bisnis", "Hadiah",
                "Tagihan", "Pendidikan", "Konsumsi", "Transportasi", "Sosial"
        });
        cbKategori.setEditable(true);

        JTextField tfTanggal = new JTextField(LocalDate.now().toString());
        JTextField tfNominal = new JTextField("100000");
        JSpinner spPrioritas = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
        JComboBox<String> cbJenis = new JComboBox<>(new String[] { "Pemasukan", "Pengeluaran" });

        String[] labels = {
                "Kode Transaksi", "Nama Transaksi", "Kategori",
                "Tanggal (YYYY-MM-DD)", "Nominal (Rp)", "Prioritas (1-10)", "Jenis"
        };
        JComponent[] fields = { tfKode, cbNama, cbKategori, tfTanggal, tfNominal, spPrioritas, cbJenis };

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0;
            gc.gridy = i;
            gc.weightx = 0.35;
            JLabel l = new JLabel(labels[i]);
            l.setForeground(Theme.MUTED);
            form.add(l, gc);

            gc.gridx = 1;
            gc.weightx = 0.65;
            fields[i].setPreferredSize(new Dimension(220, 30));
            form.add(fields[i], gc);
        }

        JButton btnBatal = new JButton("Batal");
        JButton btnSimpanLagi = new JButton("Simpan & Tambah Lagi");
        JButton btnSimpan = new JButton("Simpan");
        dlg.getRootPane().setDefaultButton(btnSimpan);

        btnBatal.addActionListener(e -> dlg.dispose());

        java.util.function.Supplier<Boolean> simpanAksi = () -> {
            String kode = tfKode.getText().trim();
            String nama = String.valueOf(cbNama.getEditor().getItem()).trim();
            String kat = String.valueOf(cbKategori.getEditor().getItem()).trim();
            String tglStr = tfTanggal.getText().trim();
            String nomStr = tfNominal.getText().trim().replace(".", "").replace(",", "");

            if (kode.isEmpty() || nama.isEmpty() || kat.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Kode, Nama, dan Kategori tidak boleh kosong.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            LocalDate tgl;
            try {
                tgl = LocalDate.parse(tglStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dlg, "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-08).",
                        "Tanggal Tidak Valid", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            long nom;
            try {
                nom = Long.parseLong(nomStr);
                if (nom < 0)
                    throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Nominal harus berupa angka >= 0.",
                        "Nominal Tidak Valid", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            int prio = (Integer) spPrioritas.getValue();
            boolean pemasukan = cbJenis.getSelectedIndex() == 0;

            manualTransaksiList.add(new Transaksi(
                    manualTransaksiList.size() + 1, kode, nama, kat, tgl, nom, prio, pemasukan));
            muatDataManualKeTabel();
            return true;
        };

        btnSimpan.addActionListener(e -> {
            if (simpanAksi.get())
                dlg.dispose();
        });
        btnSimpanLagi.addActionListener(e -> {
            if (simpanAksi.get()) {
                tfKode.setText(String.format("TRX-%06d", manualTransaksiList.size() + 1));
                tfNominal.requestFocusInWindow();
                tfNominal.selectAll();
            }
        });

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bawah.setOpaque(false);
        bawah.add(btnBatal);
        bawah.add(btnSimpanLagi);
        bawah.add(btnSimpan);

        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
        wrap.setBackground(Theme.BG);
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(bawah, BorderLayout.SOUTH);

        dlg.setContentPane(wrap);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void generate() {
        animController.hentikan();
        int n = (Integer) spN.getValue();

        dataAwal = rbAngka.isSelected()
                ? DataGenerator.generateAngka(n)
                : DataGenerator.generateTransaksi(n);

        modelBefore.setData(dataAwal);
        modelAfter.setData(kosong());
        modelHasil.setRowCount(0);
        barChart.clear();
        lblRingkasBefore.setText(SortComparatorFactory.ringkasBefore(dataAwal));
        lblRingkasAfter.setText(" ");
        lblPenjelasan.setText(" ");
        btnRun.setEnabled(true);
        lblStatus.setText(String.format("%,d data siap", n));
    }

    // =====================================================================
    // BAGIAN 3: EKSEKUSI SORTING & BENCHMARK
    // =====================================================================

    private void jalankan() {
        if (dataAwal == null || dataAwal.length == 0) {
            JOptionPane.showMessageDialog(this, "Belum ada data untuk diurutkan.",
                    "Data Kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Sorter> pilihan = new ArrayList<>();
        for (int i = 0; i < semuaSorter.length; i++) {
            if (cbSorter[i].isSelected()) {
                pilihan.add(semuaSorter[i]);
            }
        }

        if (pilihan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu algoritma.",
                    "Algoritma Belum Dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final Object[] data = dataAwal;
        final String kolom = (String) cbKolom.getSelectedItem();
        final boolean turun = cbArah.getSelectedIndex() == 1;

        animController.hentikan();
        animController.clearSnapshot();
        modelHasil.setRowCount(0);
        barChart.clear();
        modelAfter.setData(kosong());
        lblRingkasAfter.setText(" ");
        lblPenjelasan.setText(" ");
        hasilTerakhir.clear();
        setSibuk(true);

        SwingWorker<Object[], BenchmarkResult> worker = new SwingWorker<Object[], BenchmarkResult>() {
            @Override
            protected Object[] doInBackground() {
                for (Sorter s : pilihan) {
                    publish(ukurSatu(s, data, kolom, turun));
                }
                return SortComparatorFactory.urutkanUntukPreview(data, kolom, turun);
            }

            @Override
            protected void process(List<BenchmarkResult> hasil) {
                for (BenchmarkResult r : hasil) {
                    hasilTerakhir.add(r);
                    modelHasil.addRow(new Object[] {
                            r.getNamaAlgoritma(),
                            String.format("%.3f", r.getWaktuMs()),
                            r.isTerurut() ? "✓ Terurut" : "✗ Gagal"
                    });
                }
                barChart.setData(hasilTerakhir);
            }

            @Override
            protected void done() {
                try {
                    Object[] terurut = get();
                    boolean revNoAngka = (data instanceof Integer[]) && "No".equals(kolom) && turun;
                    animController.setSnapshot(data, terurut, kolom, turun, revNoAngka);

                    lblStatus.setText("Selesai");
                    String labelArah = SortComparatorFactory.KOLOM_DEFAULT_TRX.equals(kolom)
                            ? ""
                            : (turun ? " (Turun)" : " (Naik)");
                    lblPenjelasan.setText(PresentationGuide.buatPenjelasan(
                            hasilTerakhir, data.length, kolom + labelArah, !(data instanceof Integer[])));
                    lblPenjelasan.setCaretPosition(0);

                    if (!hasilTerakhir.isEmpty()) {
                        String algoAnimasi = pilihan.size() == 1
                                ? pilihan.get(0).getName()
                                : hasilTerakhir.get(0).getNamaAlgoritma();
                        animController.mulai(algoAnimasi);
                    } else {
                        modelAfter.setData(terurut, revNoAngka);
                        lblRingkasAfter.setText(SortComparatorFactory.ringkasAfter(terurut));
                    }
                } catch (Exception ex) {
                    lblStatus.setText("Error: " + ex.getMessage());
                }
                setSibuk(false);
            }
        };
        worker.execute();
    }

    private BenchmarkResult ukurSatu(Sorter s, Object[] data, String kolom, boolean turun) {
        if (data instanceof Integer[]) {
            if ("No".equals(kolom)) {
                Integer[] nomor = new Integer[data.length];
                for (int i = 0; i < nomor.length; i++) {
                    nomor[i] = i + 1;
                }
                Comparator<Integer> cmp = turun ? Comparator.reverseOrder() : Comparator.naturalOrder();
                return Benchmark.ukur(s, nomor, cmp);
            }
            return Benchmark.ukur(s, (Integer[]) data, SortComparatorFactory.comparatorAngka(kolom, turun));
        }
        return Benchmark.ukur(s, (Transaksi[]) data, SortComparatorFactory.comparatorTransaksi(kolom, turun));
    }

    private Object[] kosong() {
        return isModeDataAngka() ? new Integer[0] : new Transaksi[0];
    }

    /** "Semua algoritma" tercentang hanya kalau seluruh algoritma tercentang. */
    private void sinkronkanCheckboxSemua() {
        boolean semua = true;
        for (JCheckBox c : cbSorter) {
            if (!c.isSelected()) {
                semua = false;
                break;
            }
        }
        cbSemua.setSelected(semua);
    }

    private void setSibuk(boolean sibuk) {
        btnGenerate.setEnabled(!sibuk);
        btnRun.setEnabled(!sibuk && dataAwal != null && dataAwal.length > 0);
        spN.setEnabled(!sibuk);
        for (JButton b : tombolPreset) {
            b.setEnabled(!sibuk);
        }

        rbAngka.setEnabled(!sibuk);
        rbTransaksi.setEnabled(!sibuk);
        rbManual.setEnabled(!sibuk);

        rbManualAngka.setEnabled(!sibuk);
        rbManualObjek.setEnabled(!sibuk);
        txtManualAngka.setEnabled(!sibuk);
        btnTambahAngka.setEnabled(!sibuk);
        btnHapusAngka.setEnabled(!sibuk);
        btnResetAngka.setEnabled(!sibuk);
        btnTambahObjek.setEnabled(!sibuk);
        btnHapusObjek.setEnabled(!sibuk);
        btnResetObjek.setEnabled(!sibuk);

        cbKolom.setEnabled(!sibuk);
        if (sibuk) {
            cbArah.setEnabled(false);
        } else {
            perbaruiStatusArah();
        }

        cbSemua.setEnabled(!sibuk);
        for (JCheckBox c : cbSorter) {
            c.setEnabled(!sibuk);
        }

        progress.setIndeterminate(sibuk);
        if (sibuk) {
            lblStatus.setText("Sedang mengurutkan...");
        }
    }
}