package ui;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JComponent;

/**
 * A round badge showing a person's initials, for example "AR" for Asha Rao.
 */
public class Avatar extends JComponent {
    private static final long serialVersionUID = 1L;

    private final String initials;
    private final int size;

    public Avatar(String name, int size) {
        this.initials = UiHelper.initials(name);
        this.size = size;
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
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Theme.ACCENT_LIGHT);
        g2.fillOval(0, 0, size - 1, size - 1);
        g2.setColor(Theme.ACCENT);
        g2.setFont(Theme.font(java.awt.Font.BOLD, size * 0.36f));
        FontMetrics fm = g2.getFontMetrics();
        int x = (size - fm.stringWidth(initials)) / 2;
        int y = (size - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(initials, x, y);
        g2.dispose();
    }
}
