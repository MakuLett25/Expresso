package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class ToastNotification {
    private final JLayeredPane layeredPane;
    private final JPanel toastContainer;

    public ToastNotification(JFrame parentFrame) {
        this.layeredPane = parentFrame.getLayeredPane();
        this.toastContainer = new JPanel();
        this.toastContainer.setLayout(new BoxLayout(toastContainer, BoxLayout.Y_AXIS));
        this.toastContainer.setOpaque(false);

        layeredPane.add(toastContainer, JLayeredPane.POPUP_LAYER);
        repositionContainer();

        parentFrame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                repositionContainer();
            }
        });
    }

    private void repositionContainer() {
        int width = 370;
        int height = 260;
        int x = Math.max(10, layeredPane.getWidth() - width - 24);
        int y = Math.max(10, layeredPane.getHeight() - height - 42);
        toastContainer.setBounds(x, y, width, height);
    }

    public void show(String message) {
        boolean isError = message.startsWith("ERROR");
        boolean isUndo = message.startsWith("UNDO");

        // Fixed high-contrast dark espresso surface with bright semantic accents (works in both Light & Dark Roast)
        Color surfaceBg = Theme.isDarkRoast ? new Color(56, 44, 35) : new Color(40, 26, 16);
        Color surfaceBorder = Theme.isDarkRoast ? new Color(96, 76, 60) : new Color(72, 52, 38);
        Color bodyColor = new Color(245, 236, 226);

        Color accent = isError
                ? new Color(245, 142, 132)
                : (isUndo ? new Color(245, 194, 112) : new Color(134, 214, 154));

        ModernComponents.VectorIcon.Type iconType = isError
                ? ModernComponents.VectorIcon.Type.ALERT
                : (isUndo ? ModernComponents.VectorIcon.Type.UNDO : ModernComponents.VectorIcon.Type.CHECK);

        String titleText = isError ? "Action Blocked" : (isUndo ? "Action Reverted" : "Success");
        String cleanBody = message.replaceFirst("^(SUCCESS: |ERROR: |UNDO SUCCESS: )", "");

        JPanel toast = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(surfaceBg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(surfaceBorder);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 6, getHeight() - 1, 6, 6);
                g2.dispose();
            }
        };
        toast.setOpaque(false);
        toast.setBorder(new EmptyBorder(12, 16, 12, 14));
        toast.setMaximumSize(new Dimension(360, 74));
        toast.setPreferredSize(new Dimension(360, 68));

        JLabel iconLabel = new JLabel(new ModernComponents.VectorIcon(iconType, accent, 20));

        JPanel textCol = new JPanel(new GridLayout(2, 1, 0, 2));
        textCol.setOpaque(false);

        JLabel titleLbl = new JLabel(titleText);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        titleLbl.setForeground(accent);

        JLabel bodyLbl = new JLabel("<html><body style='width: 245px'>" + cleanBody + "</body></html>");
        bodyLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        bodyLbl.setForeground(bodyColor);

        textCol.add(titleLbl);
        textCol.add(bodyLbl);

        toast.add(iconLabel, BorderLayout.WEST);
        toast.add(textCol, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        wrapper.setOpaque(false);
        wrapper.add(toast);

        toastContainer.add(wrapper);
        toastContainer.revalidate();
        toastContainer.repaint();

        Timer timer = new Timer(3200, e -> {
            toastContainer.remove(wrapper);
            toastContainer.revalidate();
            toastContainer.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }
}