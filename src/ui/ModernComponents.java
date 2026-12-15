package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernComponents {

    // 1. Rounded Card Container
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color borderColor;

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setBackground(bgColor);
            setOpaque(false);
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 2. Modern Rounded Button with Smart Hover State
    public static class RoundedButton extends JButton {
        private final int radius;
        private Color baseBg;
        private Color hoverBg;
        private boolean hovered = false;

        public RoundedButton(String text, Color bg, Color fg, int radius) {
            super(text);
            this.radius = radius;
            setColors(bg, fg);

            setFont(Theme.FONT_BUTTON);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 16, 10, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setColors(Color bg, Color fg) {
            this.baseBg = bg;
            this.hoverBg = shiftLuminance(bg);
            setForeground(fg);
            repaint();
        }

        private static Color shiftLuminance(Color c) {
            int brightness = (c.getRed() + c.getGreen() + c.getBlue()) / 3;
            if (brightness < 70) {
                return new Color(
                        Math.min(255, c.getRed() + 22),
                        Math.min(255, c.getGreen() + 18),
                        Math.min(255, c.getBlue() + 15)
                );
            }
            return new Color(
                    Math.max(0, (int) (c.getRed() * 0.90f)),
                    Math.max(0, (int) (c.getGreen() * 0.90f)),
                    Math.max(0, (int) (c.getBlue() * 0.90f))
            );
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hoverBg : baseBg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 3. Theme-Aware Rounded Input Field with Placeholder & Focus Ring
    public static class RoundedTextField extends JTextField {
        private final String placeholder;
        private boolean focused = false;

        public RoundedTextField(String placeholder, int columns) {
            super(columns);
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(Theme.FONT_BODY);
            setForeground(Theme.ESPRESSO_DARK);
            setCaretColor(Theme.ESPRESSO_DARK);
            setBorder(new EmptyBorder(8, 12, 8, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.INPUT_BG);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(focused ? Theme.CARAMEL_ACCENT : Theme.BORDER_TAN);
            g2.setStroke(new BasicStroke(focused ? 1.6f : 1.0f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            super.paintComponent(g);

            if (getText().isEmpty() && !focused && placeholder != null) {
                g2.setColor(Theme.TEXT_MUTED);
                g2.setFont(Theme.FONT_BODY);
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, 12, y);
            }
            g2.dispose();
        }
    }

    // 4. Pill Badge Cell Renderer for JTable Status/Type Columns
    public static class StatusPillRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            String text = value == null ? "" : value.toString();
            JPanel cell = new JPanel(new GridBagLayout());
            cell.setBackground(isSelected ? Theme.TABLE_HOVER : Theme.CARD_IVORY);

            Color pillBg = Theme.AMBER_PILL_BG;
            Color pillFg = Theme.AMBER_TEXT;

            if ("SALE".equalsIgnoreCase(text) || "OK".equalsIgnoreCase(text) || "COMPLETED".equalsIgnoreCase(text)) {
                pillBg = Theme.SAGE_PILL_BG;
                pillFg = Theme.SAGE_TEXT;
            } else if ("EXPENSE".equalsIgnoreCase(text) || "LOW STOCK".equalsIgnoreCase(text)) {
                pillBg = Theme.RUST_PILL_BG;
                pillFg = Theme.RUST_TEXT;
            }

            final Color finalBg = pillBg;
            final Color finalFg = pillFg;

            JLabel badge = new JLabel(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(finalBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setFont(new Font("SansSerif", Font.BOLD, 11));
            badge.setForeground(finalFg);
            badge.setBorder(new EmptyBorder(4, 12, 4, 12));
            badge.setOpaque(false);

            cell.add(badge);
            return cell;
        }
    }

    // 5. Crisp Vector Icons Drawn via Graphics2D
    public static class VectorIcon implements Icon {
        public enum Type { POS, INVENTORY, FINANCE, SALES, EXPENSE, PROFIT, UNDO, CHECK, ALERT, COFFEE, SUN, MOON, LAYERS }

        private final Type type;
        private final Color color;
        private final int size;

        public VectorIcon(Type type, Color color, int size) {
            this.type = type;
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            int s = size;
            switch (type) {
                case POS:
                    g2.drawRoundRect(2, 4, s - 4, s - 8, 4, 4);
                    g2.drawLine(6, s - 2, s - 6, s - 2);
                    g2.drawLine(6, 9, s - 6, 9);
                    break;
                case INVENTORY:
                    g2.drawRect(3, 6, s - 6, s - 8);
                    g2.drawLine(2, 6, s - 2, 6);
                    g2.drawLine(s / 2 - 2, 10, s / 2 + 2, 10);
                    break;
                case FINANCE:
                    g2.drawRoundRect(2, 4, s - 4, s - 7, 4, 4);
                    g2.drawLine(2, 9, s - 2, 9);
                    g2.fillOval(s - 7, 12, 2, 2);
                    break;
                case SALES:
                    g2.drawLine(3, s - 4, 3, s - 8);
                    g2.drawLine(8, s - 4, 8, s - 12);
                    g2.drawLine(13, s - 4, 13, 4);
                    break;
                case EXPENSE:
                    g2.drawRoundRect(3, 2, s - 6, s - 4, 3, 3);
                    g2.drawLine(6, 7, s - 6, 7);
                    g2.drawLine(6, 11, s - 8, 11);
                    break;
                case PROFIT:
                    g2.drawOval(2, 2, s - 4, s - 4);
                    g2.drawLine(s / 2, 6, s / 2, s - 6);
                    g2.drawLine(6, s / 2, s - 6, s / 2);
                    break;
                case UNDO:
                    g2.drawArc(4, 6, s - 8, s - 8, 0, 220);
                    g2.drawLine(4, 9, 4, 5);
                    g2.drawLine(4, 9, 8, 9);
                    break;
                case CHECK:
                    g2.drawOval(2, 2, s - 4, s - 4);
                    g2.drawLine(6, s / 2, s / 2 - 1, s - 6);
                    g2.drawLine(s / 2 - 1, s - 6, s - 5, 6);
                    break;
                case ALERT:
                    g2.drawOval(2, 2, s - 4, s - 4);
                    g2.drawLine(s / 2, 6, s / 2, s - 8);
                    g2.fillOval(s / 2 - 1, s - 5, 2, 2);
                    break;
                case COFFEE:
                    g2.drawRoundRect(3, 6, s - 8, s - 8, 4, 4);
                    g2.drawArc(s - 6, 8, 4, 6, -90, 180);
                    g2.drawLine(6, 2, 6, 4);
                    g2.drawLine(10, 2, 10, 4);
                    break;
                case SUN:
                    g2.drawOval(5, 5, s - 10, s - 10);
                    g2.drawLine(s / 2, 1, s / 2, 3);
                    g2.drawLine(s / 2, s - 3, s / 2, s - 1);
                    g2.drawLine(1, s / 2, 3, s / 2);
                    g2.drawLine(s - 3, s / 2, s - 1, s / 2);
                    break;
                case MOON:
                    g2.drawArc(4, 3, s - 6, s - 6, 45, 230);
                    g2.drawArc(7, 4, s - 9, s - 9, 60, 200);
                    break;
                case LAYERS:
                    g2.drawPolygon(new int[]{s / 2, s - 2, s / 2, 2}, new int[]{2, 7, 12, 7}, 4);
                    g2.drawPolyline(new int[]{2, s / 2, s - 2}, new int[]{11, 16, 11}, 3);
                    break;
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return size; }

        @Override
        public int getIconHeight() { return size; }
    }

    // 6. Shared Modern JTable Styling Helper
    public static void applyModernTableStyle(JTable table) {
        table.setRowHeight(40);
        table.setBackground(Theme.CARD_IVORY);
        table.setForeground(Theme.ESPRESSO_DARK);
        table.setFont(Theme.FONT_BODY);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Theme.BORDER_TAN);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(Theme.TABLE_HOVER);
        table.setSelectionForeground(Theme.ESPRESSO_DARK);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false); // Locks column order across POS, Inventory & Finance
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(Theme.CANVAS_CREAM);
        header.setForeground(Theme.TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_TAN));

        DefaultTableCellRenderer paddedCell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel,
                                                           boolean focus, int r, int c) {
                super.getTableCellRendererComponent(tbl, val, sel, focus, r, c);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) {
                    setBackground(Theme.CARD_IVORY);
                    setForeground(Theme.ESPRESSO_DARK);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, paddedCell);
    }
}