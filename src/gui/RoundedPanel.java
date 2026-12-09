package gui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel dengan sudut membulat, dipakai sebagai "kartu" di seluruh GUI.
 * setOpaque(false) wajib: kita menggambar sendiri latarnya di paintComponent,
 * kalau tidak, sudut persegi bawaan Swing akan kelihatan.
 */
public class RoundedPanel extends JPanel {

    private final int radius;

    public RoundedPanel(LayoutManager layout, int radius, Color background) {
        super(layout);
        this.radius = radius;
        setBackground(background);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        // Antialiasing: bikin tepi lengkung halus, tidak bergerigi
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}