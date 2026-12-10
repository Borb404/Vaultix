package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JLabel;

/**
 * A small label with a rounded coloured background, for example "SAVINGS".
 */
public class Pill extends JLabel {
    private static final long serialVersionUID = 1L;

    private final Color pillColor;

    public Pill(String text, Color pillColor, Color textColor) {
        super(text);
        this.pillColor = pillColor;
        setForeground(textColor);
        setFont(Theme.font(Font.BOLD, 11f));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(pillColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
