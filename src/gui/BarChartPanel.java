package gui;

import benchmark.BenchmarkResult;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Komponen grafik batang (Bar Chart) kustom untuk memvisualisasikan
 * perbandingan waktu eksekusi algoritma sorting:
 * - Sumbu X: Nama Algoritma (Insertion, Selection, Shell, Bubble, Merge, Quick)
 * - Sumbu Y: Waktu Eksekusi (milidetik / ms)
 */
public class BarChartPanel extends JPanel {

    private static final Color GRID_COLOR = new Color(0x23304A);
    private static final Color BAR_BLUE = new Color(0x38BDF8);
    private static final Color BAR_SLOW = new Color(0xF59E0B);

    private final List<BenchmarkResult> data = new ArrayList<>();
    private final List<Rectangle2D> barBounds = new ArrayList<>();
    private Consumer<String> onBarClick;

    /** Dipanggil saat sebuah bar diklik; menerima nama algoritma bar tersebut. */
    public void setOnBarClick(Consumer<String> c) {
        this.onBarClick = c;
    }

    private int indeksBarDi(java.awt.Point p) {
        for (int i = 0; i < barBounds.size() && i < data.size(); i++) {
            if (barBounds.get(i).contains(p))
                return i;
        }
        return -1;
    }

    public BarChartPanel() {
        setOpaque(false);
        ToolTipManager.sharedInstance().registerComponent(this);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = indeksBarDi(e.getPoint());
                if (i >= 0 && onBarClick != null) {
                    onBarClick.accept(data.get(i).getNamaAlgoritma());
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(
                        indeksBarDi(e.getPoint()) >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    public void setData(List<BenchmarkResult> hasil) {
        data.clear();
        if (hasil != null) {
            data.addAll(hasil);
        }
        repaint();
    }

    public void clear() {
        data.clear();
        barBounds.clear();
        repaint();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        for (int i = 0; i < barBounds.size() && i < data.size(); i++) {
            if (barBounds.get(i).contains(e.getPoint())) {
                BenchmarkResult r = data.get(i);
                return String.format("%s Sort: %.3f ms (%s)",
                        r.getNamaAlgoritma(), r.getWaktuMs(), r.isTerurut() ? "Terurut" : "Gagal");
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        barBounds.clear();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (data.isEmpty()) {
            g2.setColor(Theme.MUTED);
            g2.setFont(getFont().deriveFont(12f));
            String msg = "Jalankan sorting untuk melihat grafik perbandingan (ms)";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        // Area plot dengan ruang untuk sumbu Y (kiri), label nilai (atas), dan sumbu X
        // (bawah)
        int padLeft = 58;
        int padRight = 16;
        int padTop = 24;
        int padBottom = 34;

        int plotW = Math.max(40, w - padLeft - padRight);
        int plotH = Math.max(40, h - padTop - padBottom);
        int plotBottom = padTop + plotH;

        // Cari nilai maksimum, tercepat, dan terlambat
        double maxMs = 0;
        long minNano = Long.MAX_VALUE;
        long maxNano = Long.MIN_VALUE;
        for (BenchmarkResult r : data) {
            maxMs = Math.max(maxMs, r.getWaktuMs());
            minNano = Math.min(minNano, r.getWaktuNano());
            maxNano = Math.max(maxNano, r.getWaktuNano());
        }
        if (maxMs <= 0)
            maxMs = 0.001;
        double scaleMax = maxMs * 1.15;

        // --- Garis grid & label Sumbu Y (Waktu ms) ---
        Font smallFont = getFont().deriveFont(10.5f);
        g2.setFont(smallFont);
        FontMetrics fmSmall = g2.getFontMetrics();

        int gridLines = 4;
        for (int i = 0; i <= gridLines; i++) {
            double ratio = (double) i / gridLines;
            int y = plotBottom - (int) Math.round(ratio * plotH);
            g2.setColor(GRID_COLOR);
            g2.drawLine(padLeft, y, padLeft + plotW, y);

            double val = scaleMax * ratio;
            String tick = formatTick(val);
            g2.setColor(Theme.MUTED);
            g2.drawString(tick, padLeft - fmSmall.stringWidth(tick) - 8, y + fmSmall.getAscent() / 2 - 1);
        }

        // Label satuan Sumbu Y
        g2.setColor(Theme.MUTED);
        g2.drawString("ms", 8, padTop - 6);

        // Garis sumbu X dan Y
        g2.setColor(new Color(0x334155));
        g2.drawLine(padLeft, padTop, padLeft, plotBottom);
        g2.drawLine(padLeft, plotBottom, padLeft + plotW, plotBottom);

        // --- Gambar tiap batang (Sumbu X = Nama Algoritma) ---
        int count = data.size();
        double slotW = (double) plotW / count;
        int barW = (int) Math.min(54, Math.max(18, slotW * 0.56));

        for (int i = 0; i < count; i++) {
            BenchmarkResult r = data.get(i);
            double ratio = Math.min(1.0, r.getWaktuMs() / scaleMax);
            int barH = Math.max(3, (int) Math.round(ratio * plotH));

            int centerX = padLeft + (int) Math.round((i + 0.5) * slotW);
            int x = centerX - barW / 2;
            int y = plotBottom - barH;

            Color barColor;
            if (count == 1 || r.getWaktuNano() == minNano) {
                barColor = Theme.ACCENT; // tercepat = hijau emerald
            } else if (r.getWaktuNano() == maxNano) {
                barColor = BAR_SLOW; // terlambat = kuning/oranye
            } else {
                barColor = BAR_BLUE; // lainnya = biru cerah
            }

            // Batang dengan sudut atas membulat dan alas rata di sumbu X
            g2.setColor(barColor);
            g2.fillRoundRect(x, y, barW, barH, 8, 8);
            if (barH > 8) {
                g2.fillRect(x, y + barH - 4, barW, 4);
            }
            barBounds.add(new Rectangle2D.Double(x, padTop, barW, plotH));

            // Nilai waktu di atas batang
            String valLabel = String.format("%.3f", r.getWaktuMs());
            g2.setColor(Theme.TEXT);
            g2.setFont(smallFont);
            int valW = fmSmall.stringWidth(valLabel);
            g2.drawString(valLabel, centerX - valW / 2, Math.max(12, y - 5));

            // Nama algoritma di bawah sumbu X
            String name = r.getNamaAlgoritma();
            g2.setColor(Theme.TEXT);
            int nameW = fmSmall.stringWidth(name);
            g2.drawString(name, centerX - nameW / 2, plotBottom + fmSmall.getAscent() + 6);
        }

        g2.dispose();
    }

    private String formatTick(double val) {
        if (val == 0)
            return "0";
        if (val < 1.0)
            return String.format("%.2f", val);
        if (val < 10.0)
            return String.format("%.1f", val);
        return String.format("%.0f", val);
    }
}
