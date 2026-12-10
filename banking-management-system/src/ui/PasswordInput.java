package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/**
 * A password field with an "eye" button at the right.
 * Click the eye to show the typed password, click again to hide it.
 * The eye is drawn with code, so no image files are needed.
 */
public class PasswordInput extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JPasswordField field = new JPasswordField();
    private final char hiddenEcho = field.getEchoChar(); // the dot/star shown while hidden
    private boolean shown = false;
    // same height as a normal text field, so all inputs line up
    private final int fieldHeight = new HintTextField("", 1).getPreferredSize().height;

    public PasswordInput() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(Theme.fieldBorder(false, 3, 10, 3, 4));

        field.setFont(Theme.BASE);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.TEXT);
        field.setOpaque(false);
        field.setBorder(null);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                setBorder(Theme.fieldBorder(true, 3, 10, 3, 4));
            }

            @Override
            public void focusLost(FocusEvent e) {
                setBorder(Theme.fieldBorder(false, 3, 10, 3, 4));
            }
        });

        JButton eye = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setColor(getModel().isRollover() ? Theme.TEXT : Theme.MUTED);
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                float cx = getWidth() / 2f;
                float cy = getHeight() / 2f;

                // eye outline (an almond shape) and the pupil
                Path2D eyeShape = new Path2D.Float();
                eyeShape.moveTo(cx - 9, cy);
                eyeShape.quadTo(cx, cy - 10, cx + 9, cy);
                eyeShape.quadTo(cx, cy + 10, cx - 9, cy);
                g2.draw(eyeShape);
                g2.drawOval((int) (cx - 3), (int) (cy - 3), 6, 6);

                // a slash across the eye while the password is hidden
                if (!shown) {
                    g2.draw(new java.awt.geom.Line2D.Float(cx - 8, cy + 8, cx + 8, cy - 8));
                }
                g2.dispose();
            }
        };
        eye.setPreferredSize(new Dimension(36, 30));
        eye.setContentAreaFilled(false);
        eye.setBorderPainted(false);
        eye.setFocusPainted(false);
        eye.setFocusable(false); // Tab skips the eye
        eye.setRolloverEnabled(true);
        eye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eye.setToolTipText("Show or hide password");
        eye.addActionListener(e -> {
            shown = !shown;
            field.setEchoChar(shown ? (char) 0 : hiddenEcho); // (char) 0 means "show the real text"
            eye.repaint();
            field.requestFocusInWindow();
        });

        add(field, BorderLayout.CENTER);
        add(eye, BorderLayout.EAST);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.height = fieldHeight;
        return d;
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    public String getPassword() {
        return new String(field.getPassword());
    }

    public void setText(String text) {
        field.setText(text);
    }

    /** Runs the action when the user presses Enter inside the field. */
    public void addActionListener(ActionListener listener) {
        field.addActionListener(listener);
    }

    public void focusField() {
        field.requestFocusInWindow();
    }
}
