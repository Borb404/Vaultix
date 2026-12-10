package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

import javax.swing.JComponent;

/**
 * The app logo: a simple bank building (roof, three pillars, base) drawn with shapes.
 * No image file is needed.
 */
public class Logo extends JComponent {
    private static final long serialVersionUID = 1L;

    private final int size;
    private final Color background;
    private final Color glyph;

    public Logo(int size, Color background, Color glyph) {
        this.size = size;
        this.background = background;
        this.glyph = glyph;
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(background);
        g2.fillRoundRect(0, 0, size, size, size / 3, size / 3);

        g2.setColor(glyph);
        // roof
        Polygon roof = new Polygon(
                new int[] { (int) (0.2 * size), (int) (0.5 * size), (int) (0.8 * size) },
                new int[] { (int) (0.42 * size), (int) (0.2 * size), (int) (0.42 * size) }, 3);
        g2.fillPolygon(roof);
        // three pillars
        int pillarWidth = Math.max(2, (int) (0.1 * size));
        for (int i = 0; i < 3; i++) {
            g2.fillRect((int) ((0.25 + i * 0.2) * size), (int) (0.48 * size), pillarWidth, (int) (0.22 * size));
        }
        // base
        g2.fillRect((int) (0.2 * size), (int) (0.74 * size), (int) (0.6 * size), Math.max(2, (int) (0.07 * size)));
        g2.dispose();
    }
}
