package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * A flat, rounded button that draws itself, so it looks the same on every computer.
 * PRIMARY = filled blue, SECONDARY = white with border, DANGER = red text,
 * NAV = sidebar item, SEGMENT = one option of a two-option switch.
 */
public class FlatButton extends JButton {
    private static final long serialVersionUID = 1L;

    public enum Kind { PRIMARY, SECONDARY, DANGER, NAV, SEGMENT }

    private final Kind kind;
    private boolean active = false; // used by NAV and SEGMENT: is this the selected one?

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(Font.BOLD, 13f));
        if (kind == Kind.NAV) {
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        } else {
            setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        }
    }

    public void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean hover = getModel().isRollover();
        boolean pressed = getModel().isArmed() && getModel().isPressed();
        Color fill = null;
        Color line = null;
        Color text = Theme.TEXT;

        switch (kind) {
            case PRIMARY:
                fill = (hover || pressed) ? Theme.ACCENT_DARK : Theme.ACCENT;
                text = Color.WHITE;
                break;
            case SECONDARY:
                fill = hover ? Theme.HOVER : Color.WHITE;
                line = Theme.BORDER;
                break;
            case DANGER:
                fill = hover ? Theme.DANGER_LIGHT : Color.WHITE;
                line = hover ? new Color(0xFCA5A5) : Theme.BORDER;
                text = Theme.DANGER;
                break;
            case NAV:
                if (active) {
                    fill = Theme.ACCENT_LIGHT;
                    text = Theme.ACCENT;
                } else if (hover) {
                    fill = Theme.HOVER;
                }
                break;
            case SEGMENT:
                fill = active ? Theme.ACCENT_LIGHT : (hover ? Theme.HOVER : Color.WHITE);
                line = active ? Theme.ACCENT : Theme.BORDER;
                if (active) {
                    text = Theme.ACCENT;
                }
                break;
            default:
                break;
        }

        int w = getWidth();
        int h = getHeight();
        if (fill != null) {
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
        }
        if (line != null) {
            g2.setColor(line);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(getText());
        int x = (kind == Kind.NAV) ? getInsets().left : (w - textWidth) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(text);
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
