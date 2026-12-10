package ui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * A panel with a diagonal colour gradient, optional rounded corners, an optional soft
 * shadow, and optional faint decorative circles.
 */
public class GradientPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final Color from;
    private final Color to;
    private final int arc;
    private final boolean shadow;
    private final boolean decorations;

    public GradientPanel(Color from, Color to, int arc, boolean shadow, boolean decorations) {
        this.from = from;
        this.to = to;
        this.arc = arc;
        this.shadow = shadow;
        this.decorations = decorations;
        setOpaque(false);
        setPadding(18, 20, 18, 20);
    }

    /** Inner spacing. The shadow height is added to the bottom automatically. */
    public void setPadding(int top, int left, int bottom, int right) {
        setBorder(BorderFactory.createEmptyBorder(top, left, bottom + (shadow ? Theme.SHADOW : 0), right));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int bodyHeight = shadow ? getHeight() - Theme.SHADOW : getHeight();
        if (shadow) {
            Theme.paintShadow(g2, w, bodyHeight, arc);
        }
        Shape shape = new RoundRectangle2D.Float(0, 0, w - 1, bodyHeight - 1, arc, arc);
        g2.setPaint(new GradientPaint(0, 0, from, w, bodyHeight, to));
        g2.fill(shape);

        if (decorations) {
            int m = Math.min(w, bodyHeight);
            g2.setClip(shape);
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillOval(w - (int) (0.6 * m), -(int) (0.6 * m), (int) (1.2 * m), (int) (1.2 * m));
            g2.setColor(new Color(255, 255, 255, 15));
            g2.fillOval(-(int) (0.3 * m), bodyHeight - (int) (0.55 * m), (int) (0.9 * m), (int) (0.9 * m));
            g2.setClip(null);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
