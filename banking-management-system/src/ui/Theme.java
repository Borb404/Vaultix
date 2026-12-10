package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import javax.swing.text.JTextComponent;

/**
 * All colours, fonts and small styling helpers in ONE place.
 * Change a colour here and every screen changes with it.
 * Contains no banking logic.
 */
public final class Theme {

    private Theme() { }

    // ---------- colours ----------
    public static final Color BG = new Color(0xF4F5F7);
    public static final Color CARD = Color.WHITE;
    public static final Color ACCENT = new Color(0x2563EB);
    public static final Color ACCENT_DARK = new Color(0x1D4ED8);
    public static final Color ACCENT_LIGHT = new Color(0xEAF1FF);
    public static final Color TEXT = new Color(0x111827);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color HINT = new Color(0x9CA3AF);
    public static final Color BORDER = new Color(0xE2E5EA);
    public static final Color HOVER = new Color(0xF3F4F6);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color DANGER_LIGHT = new Color(0xFEF2F2);
    public static final Color SUCCESS = new Color(0x16A34A);

    // ---------- fonts ----------
    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, 14).deriveFont(style, size);
    }

    public static final Font BASE = font(Font.PLAIN, 14f);
    public static final Font SMALL = font(Font.PLAIN, 12f);
    public static final Font SMALL_BOLD = font(Font.BOLD, 12f);
    public static final Font HEADING = font(Font.BOLD, 16f);
    public static final Font TITLE = font(Font.BOLD, 24f);

    // ---------- labels ----------
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // ---------- card: white rounded panel with a soft shadow ----------

    /** Height of the soft shadow under cards (the shadow is painted inside the component). */
    public static final int SHADOW = 5;

    /** Paints a soft shadow below a rounded rectangle of the given width and body height. */
    public static void paintShadow(Graphics2D g2, int width, int bodyHeight, int arc) {
        for (int i = 1; i < SHADOW; i++) {
            g2.setColor(new Color(16, 24, 40, 14 - 3 * i));
            g2.fillRoundRect(0, i, width - 1, bodyHeight - 1, arc, arc);
        }
    }

    public static class Card extends JPanel {
        private static final long serialVersionUID = 1L;

        public Card() {
            setOpaque(false);
            setPadding(18, 20, 18, 20);
        }

        /** Inner spacing. The shadow height is added to the bottom automatically. */
        public void setPadding(int top, int left, int bottom, int right) {
            setBorder(BorderFactory.createEmptyBorder(top, left, bottom + SHADOW, right));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int bodyHeight = getHeight() - SHADOW;
            paintShadow(g2, getWidth(), bodyHeight, 16);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, bodyHeight - 1, 16, 16);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, bodyHeight - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- rounded 1px border used by text fields ----------
    public static class RoundedBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final Color color;
        private final int radius;

        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(1, 1, 1, 1);
            return insets;
        }
    }

    /** Border for an input field: grey normally, blue when it has focus. */
    public static Border fieldBorder(boolean focused, int top, int left, int bottom, int right) {
        return BorderFactory.createCompoundBorder(
                new RoundedBorder(focused ? ACCENT : BORDER, 10),
                BorderFactory.createEmptyBorder(top, left, bottom, right));
    }

    public static void styleField(JTextComponent field) {
        field.setFont(BASE);
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(TEXT);
        field.setBorder(fieldBorder(false, 8, 10, 8, 10));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(true, 8, 10, 8, 10));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(false, 8, 10, 8, 10));
            }
        });
    }

    // ---------- layout helpers ----------

    /** Adds a component as a new full-width row of a GridBagLayout panel. */
    public static void addRow(JPanel panel, Component c, int topGap) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = panel.getComponentCount();
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.insets = new Insets(topGap, 0, 0, 0);
        panel.add(c, gc);
    }

    /** A page: big title (with an optional component on the right) above the content. */
    public static JPanel page(String title, Component headerRight, Component content) {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(label(title, TITLE, TEXT), BorderLayout.WEST);
        if (headerRight != null) {
            header.add(headerRight, BorderLayout.EAST);
        }
        page.add(header, BorderLayout.NORTH);
        page.add(content, BorderLayout.CENTER);
        return page;
    }

    // ---------- status message under a form (replaces pop-up dialogs) ----------

    /** Shows a green (success) or red (error) message that disappears after 5 seconds. */
    public static void flash(JLabel label, String message, boolean success) {
        label.setForeground(success ? SUCCESS : DANGER);
        label.setText(message);
        Object old = label.getClientProperty("flashTimer");
        if (old instanceof Timer) {
            ((Timer) old).stop();
        }
        Timer timer = new Timer(5000, e -> label.setText(" "));
        timer.setRepeats(false);
        timer.start();
        label.putClientProperty("flashTimer", timer);
    }

    // ---------- tables ----------

    private static boolean isRightAligned(int[] columns, int column) {
        for (int c : columns) {
            if (c == column) {
                return true;
            }
        }
        return false;
    }

    /**
     * Flat, minimal table. Columns listed in rightAligned are right-aligned (numbers).
     * Text starting with "+" shows green and text starting with "-" shows red.
     */
    public static void styleTable(JTable table, int... rightAligned) {
        table.setFont(font(Font.PLAIN, 13f));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(ACCENT_LIGHT);
        table.setSelectionForeground(TEXT);
        table.setFocusable(false);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                String text = (value == null) ? "" : value.toString();
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setHorizontalAlignment(isRightAligned(rightAligned, col) ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBackground(selected ? ACCENT_LIGHT : Color.WHITE);
                if (text.startsWith("+")) {
                    setForeground(SUCCESS);
                } else if (text.startsWith("-")) {
                    setForeground(DANGER);
                } else {
                    setForeground(TEXT);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cell);

        DefaultTableCellRenderer head = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                setBackground(Color.WHITE);
                setForeground(MUTED);
                setFont(SMALL_BOLD);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                setHorizontalAlignment(isRightAligned(rightAligned, col) ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        };
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(head);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBackground(Color.WHITE);
    }

    /** Sets how wide each column should be, relative to the others. */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** A scroll pane with no border and a white background, for a table. */
    public static JScrollPane scroll(JTable table) {
        // Swing adds a grey outline around tables by default; switch it off
        javax.swing.UIManager.put("Table.scrollPaneBorder", BorderFactory.createEmptyBorder());
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Lets a search box filter the rows of a table as you type (case-insensitive). */
    public static void attachFilter(JTable table, DefaultTableModel model, JTextComponent search) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        for (int i = 0; i < model.getColumnCount(); i++) {
            sorter.setSortable(i, false); // values are text, so click-sorting would give wrong number order
        }
        table.setRowSorter(sorter);
        search.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String text = search.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) { update(); }

            @Override
            public void removeUpdate(DocumentEvent e) { update(); }

            @Override
            public void changedUpdate(DocumentEvent e) { update(); }
        });
    }

    // ---------- coloured pills inside table cells ----------

    /** Returns { pill background, text colour } for a status word such as DEPOSIT or Savings. */
    private static Color[] pillColors(String text) {
        switch (text) {
            case "DEPOSIT":
                return new Color[] { new Color(0xDCFCE7), new Color(0x15803D) };
            case "WITHDRAWAL":
                return new Color[] { new Color(0xFEE2E2), new Color(0xB91C1C) };
            case "Savings":
                return new Color[] { new Color(0xDBEAFE), new Color(0x1D4ED8) };
            case "Current":
                return new Color[] { new Color(0xEDE9FE), new Color(0x6D28D9) };
            default:
                return new Color[] { new Color(0xF3F4F6), new Color(0x374151) };
        }
    }

    /** Draws the cell text on a small rounded coloured background. */
    private static class PillRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private Color pillBackground = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean selected, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            String text = (value == null) ? "" : value.toString();
            Color[] colors = pillColors(text);
            pillBackground = colors[0];
            setForeground(colors[1]);
            setFont(font(Font.BOLD, 11f));
            setBackground(selected ? ACCENT_LIGHT : Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 12)); // text starts 8px inside the pill
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(false);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            java.awt.FontMetrics fm = g2.getFontMetrics(getFont());
            int pillWidth = fm.stringWidth(getText()) + 16;
            int pillHeight = fm.getHeight() + 6;
            g2.setColor(pillBackground);
            g2.fillRoundRect(12, (getHeight() - pillHeight) / 2, pillWidth, pillHeight, pillHeight, pillHeight);
            g2.dispose();
            super.paintComponent(g); // draws the text on top
        }
    }

    /** Shows the values of one table column as coloured pills. */
    public static void pillColumn(JTable table, int column) {
        table.getColumnModel().getColumn(column).setCellRenderer(new PillRenderer());
    }
}
