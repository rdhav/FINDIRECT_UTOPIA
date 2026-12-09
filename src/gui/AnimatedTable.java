package gui;

import javax.swing.*;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.geom.AffineTransform;

/**
 * JTable kustom dengan efek 3D Lift (mengambang, membesar, berbayang dalam,
 * dan memiliki ketebalan bevel) saat baris diangkat dan dipindahkan.
 */
public class AnimatedTable extends JTable {

    private static final Color SLOT_ORIGIN_BG = new Color(0x090F1D);
    private static final Color SLOT_ORIGIN_BORDER = new Color(0x38BDF8);
    private static final Color SLOT_TARGET_BORDER = new Color(0x34D399);

    private static final Color FLOAT_BG_TOP = new Color(0xB45309);
    private static final Color FLOAT_BG_BOTTOM = new Color(0x78350F);
    private static final Color FLOAT_EDGE_3D = new Color(0x451A03);
    private static final Color FLOAT_BORDER = new Color(0xFBBF24);

    private final CellRendererPane rendererPane = new CellRendererPane();
    private SortAnimator.AnimFrame activeMoveFrame;
    private double animProgress = 0.0; // 0.0 .. 1.0

    public AnimatedTable(TableModel model) {
        super(model);
        add(rendererPane);
    }

    public void setMoveAnimation(SortAnimator.AnimFrame frame, double progress) {
        System.out.println("type=" + (frame == null ? null : frame.type)
                + " before=" + (frame != null && frame.beforeData != null)
                + " progress=" + progress);
        this.activeMoveFrame = frame;
        this.animProgress = Math.max(0.0, Math.min(1.0, progress));
        repaint();
    }

    public void clearMoveAnimation() {
        this.activeMoveFrame = null;
        this.animProgress = 0.0;
        repaint();
    }

    private boolean isTransitionActive() {
        return activeMoveFrame != null
                && activeMoveFrame.beforeData != null
                && (activeMoveFrame.type == SortAnimator.AnimType.SWAP
                        || activeMoveFrame.type == SortAnimator.AnimType.MOVE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (!isTransitionActive()) {
            super.paintComponent(g);
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();
        int rowH = getRowHeight();
        int rows = Math.min(getRowCount(), activeMoveFrame.beforeData.length);

        // 1) Latar bersih
        g2.setColor(Theme.CARD);
        g2.fillRect(0, 0, w, h);

        // Fase: 0..0.25 angkat 3D, 0.25..0.78 pindah melayang, 0.78..1.0 mendarat
        double liftFactor = computeLiftFactor(animProgress);
        double moveFactor = computeMoveFactor(animProgress);

        int fromRow = activeMoveFrame.idxA;
        int toRow = activeMoveFrame.idxB;

        // 2) Gambar baris latar & slot kosong asal
        for (int r = 0; r < rows; r++) {
            int baseY = r * rowH;

            // Lubang slot asal tempat baris diangkat
            if (r == fromRow) {
                drawDashedSlot(g2, w, rowH, baseY, SLOT_ORIGIN_BG, SLOT_ORIGIN_BORDER);
                continue;
            }

            // Pada SWAP: baris tujuan bergeser ke posisi fromRow
            if (activeMoveFrame.type == SortAnimator.AnimType.SWAP && r == toRow) {
                double swapY = lerp(toRow * rowH, fromRow * rowH, moveFactor);
                drawRowFromSnapshot(g2, activeMoveFrame.beforeData, r, 0, (int) Math.round(swapY));
                continue;
            }

            // Pada MOVE: baris di antara fromRow & toRow bergeser 1 baris
            int slideY = baseY + computeSlideOffsetY(r, fromRow, toRow, rowH, moveFactor);
            drawRowFromSnapshot(g2, activeMoveFrame.beforeData, r, 0, slideY);
        }

        // Indikator tipis di slot tujuan agar terlihat jelas ke mana kartu akan
        // mendarat
        if (toRow >= 0 && toRow < rows && liftFactor > 0.15) {
            drawTargetHighlight(g2, w, rowH, toRow * rowH, liftFactor);
        }

        // 3) Redupkan sedikit latar belakang saat kartu terangkat tinggi (efek
        // kedalaman Z-axis)
        if (liftFactor > 0.01) {
            int dimAlpha = (int) Math.round(75 * liftFactor);
            g2.setColor(new Color(4, 8, 18, dimAlpha));
            g2.fillRect(0, 0, w, h);
        }

        // 4) Gambar kartu baris yang diangkat dengan efek 3D Pop-Out (scale + elevasi +
        // shadow berlapis)
        if (fromRow >= 0 && fromRow < rows && toRow >= 0 && toRow < rows) {
            double currentY = lerp(fromRow * rowH, toRow * rowH, moveFactor);
            drawFloating3DCard(g2, activeMoveFrame.beforeData, fromRow, currentY, liftFactor, moveFactor);
        }

        g2.dispose();
    }

    private int computeSlideOffsetY(int r, int from, int to, int rowH, double moveFactor) {
        if (activeMoveFrame.type != SortAnimator.AnimType.MOVE)
            return 0;
        if (from > to && r >= to && r < from) {
            return (int) Math.round(rowH * moveFactor);
        }
        if (from < to && r > from && r <= to) {
            return (int) Math.round(-rowH * moveFactor);
        }
        return 0;
    }

    private void drawDashedSlot(Graphics2D g2, int w, int rowH, int y, Color bg, Color border) {
        g2.setColor(bg);
        g2.fillRoundRect(8, y + 2, Math.max(20, w - 16), rowH - 4, 10, 10);

        Stroke oldStroke = g2.getStroke();
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[] { 6f, 5f }, 0));
        g2.setColor(border);
        g2.drawRoundRect(8, y + 2, Math.max(20, w - 16), rowH - 4, 10, 10);
        g2.setStroke(oldStroke);
    }

    private void drawTargetHighlight(Graphics2D g2, int w, int rowH, int y, double liftFactor) {
        int alpha = (int) Math.round(140 * liftFactor);
        Stroke oldStroke = g2.getStroke();
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[] { 4f, 4f }, 0));
        g2.setColor(new Color(SLOT_TARGET_BORDER.getRed(), SLOT_TARGET_BORDER.getGreen(),
                SLOT_TARGET_BORDER.getBlue(), alpha));
        g2.drawRoundRect(8, y + 2, Math.max(20, w - 16), rowH - 4, 10, 10);
        g2.setStroke(oldStroke);
    }

    private void drawRowFromSnapshot(Graphics2D g2, Object[] snapshot, int rowIndex, int offsetX, int y) {
        Object rowObj = snapshot[rowIndex];
        int colX = offsetX;
        int rowH = getRowHeight();
        for (int c = 0; c < getColumnCount(); c++) {
            TableColumn col = getColumnModel().getColumn(c);
            int colW = col.getWidth();
            Object cellVal = extractCellValue(rowObj, rowIndex, c);
            Component comp = prepareRenderer(getCellRenderer(rowIndex, c), rowIndex, c);
            terapkanNilaiKeRenderer(comp, cellVal, false);
            if (comp instanceof JComponent) {
                ((JComponent) comp).setOpaque(true);
            }
            rendererPane.paintComponent(g2, comp, this, colX, y, colW, rowH, true);
            colX += colW;
        }
    }

    private void drawFloating3DCard(Graphics2D g2, Object[] snapshot, int sourceRow,
            double baseY, double liftFactor, double moveFactor) {
        int rowH = getRowHeight();
        int w = getWidth();

        // Parameter 3D:
        // - Skala membesar hingga 1.045x (seolah mendekat ke arah mata)
        // - Terangkat ke atas (-11px) dan melengkung keluar jalur saat berpindah (arcX)
        double scale = 1.0 + 0.045 * liftFactor;
        double liftY = -11.0 * liftFactor;
        double arcX = (14.0 * liftFactor) + (10.0 * Math.sin(Math.PI * moveFactor) * liftFactor);

        double centerX = w / 2.0 + arcX;
        double centerY = baseY + rowH / 2.0 + liftY;

        int cardW = Math.max(40, w - 18);
        int cardH = rowH + 2;
        int cardX = 9;
        int cardY = (int) Math.round(baseY) - 1;
        int bevelDepth = (int) Math.round(5.0 * liftFactor); // ketebalan sisi bawah kartu 3D

        Graphics2D cg = (Graphics2D) g2.create();

        // Transformasi skala dari titik tengah kartu sehingga seluruh teks & sel ikut
        // membesar mulus
        AffineTransform at = new AffineTransform();
        at.translate(centerX, centerY);
        at.scale(scale, scale);
        at.translate(-(w / 2.0), -(baseY + rowH / 2.0));
        cg.transform(at);

        // 1) Bayangan jatuh berlapis (soft multi-layer drop shadow) semakin jauh saat
        // terangkat tinggi
        int shadowShiftY = (int) Math.round(12.0 * liftFactor);
        int shadowShiftX = (int) Math.round(6.0 * liftFactor);
        for (int layer = 3; layer >= 1; layer--) {
            int spread = layer * 3;
            int alpha = (int) Math.round((48.0 / layer) * liftFactor);
            cg.setColor(new Color(0, 0, 0, Math.max(0, Math.min(255, alpha))));
            cg.fillRoundRect(
                    cardX + shadowShiftX - spread / 2,
                    cardY + shadowShiftY - spread / 2,
                    cardW + spread,
                    cardH + bevelDepth + spread,
                    14, 14);
        }

        // 2) Sisi ketebalan 3D di bagian bawah kartu (bevel extrusion)
        if (bevelDepth > 0) {
            cg.setColor(FLOAT_EDGE_3D);
            cg.fillRoundRect(cardX, cardY + bevelDepth, cardW, cardH, 12, 12);
        }

        // 3) Permukaan atas kartu dengan gradasi cahaya (lebih terang di atas seperti
        // terkena lampu)
        GradientPaint grad = new GradientPaint(
                0, cardY, FLOAT_BG_TOP,
                0, cardY + cardH, FLOAT_BG_BOTTOM);
        cg.setPaint(grad);
        cg.fillRoundRect(cardX, cardY, cardW, cardH, 12, 12);

        // 4) Isi sel tiap kolom dari baris yang diangkat
        Object rowObj = snapshot[sourceRow];
        int colX = 0;
        for (int c = 0; c < getColumnCount(); c++) {
            TableColumn col = getColumnModel().getColumn(c);
            int colW = col.getWidth();
            Object cellVal = extractCellValue(rowObj, sourceRow, c);
            Component comp = prepareRenderer(getCellRenderer(sourceRow, c), sourceRow, c);
            terapkanNilaiKeRenderer(comp, cellVal, true);
            if (comp instanceof JComponent) {
                ((JComponent) comp).setOpaque(false);
            }
            rendererPane.paintComponent(cg, comp, this, colX, (int) Math.round(baseY), colW, rowH, true);
            if (comp instanceof JComponent) {
                ((JComponent) comp).setOpaque(true);
            }
            colX += colW;
        }

        // 5) Highlight kilap tipis di sisi atas + border emas menyala
        Stroke oldStroke = cg.getStroke();
        cg.setStroke(new BasicStroke(1.2f));
        cg.setColor(new Color(255, 255, 255, (int) Math.round(110 * liftFactor)));
        cg.drawLine(cardX + 10, cardY + 1, cardX + cardW - 10, cardY + 1);

        cg.setStroke(new BasicStroke(2.0f));
        cg.setColor(FLOAT_BORDER);
        cg.drawRoundRect(cardX, cardY, cardW, cardH, 12, 12);
        cg.setStroke(oldStroke);

        cg.dispose();
    }

    private void terapkanNilaiKeRenderer(Component comp, Object cellVal, boolean floating) {
        if (comp instanceof JLabel) {
            JLabel lbl = (JLabel) comp;
            String teks = cellVal == null ? "" : String.valueOf(cellVal);
            lbl.setText(teks);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            Color warnaKat = DataTableModel.warnaKategori(teks);
            if (floating) {
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                lbl.setForeground(warnaKat != null ? warnaKat.brighter() : Color.WHITE);
            } else {
                lbl.setForeground(warnaKat != null ? warnaKat : Theme.TEXT);
            }
        }
    }

    private Object extractCellValue(Object rowObj, int rowIndex, int col) {
        if (getModel() instanceof DataTableModel) {
            return ((DataTableModel) getModel()).getValueForItem(rowObj, rowIndex, col);
        }
        int safeRow = Math.max(0, Math.min(rowIndex, getRowCount() - 1));
        return getValueAt(safeRow, col);
    }

    private double computeLiftFactor(double t) {
        if (t < 0.25)
            return easeInOut(t / 0.25);
        if (t <= 0.78)
            return 1.0;
        return 1.0 - easeInOut((t - 0.78) / 0.22);
    }

    private double computeMoveFactor(double t) {
        if (t <= 0.25)
            return 0.0;
        if (t >= 0.78)
            return 1.0;
        return easeInOut((t - 0.25) / 0.53);
    }

    private double easeInOut(double u) {
        u = Math.max(0.0, Math.min(1.0, u));
        return u * u * (3.0 - 2.0 * u);
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}