package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.print.PrinterException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReceiptDialog extends JDialog {

    private final String receiptPlainText;

    public ReceiptDialog(Window owner, String orderId, String itemName, int qty, String totalText) {
        super(owner, "Order Receipt — " + orderId, ModalityType.APPLICATION_MODAL);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a"));
        this.receiptPlainText = buildPlainReceipt(orderId, itemName, qty, totalText, timestamp);

        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));

        ModernComponents.RoundedPanel shell = new ModernComponents.RoundedPanel(
                18, Theme.CARD_IVORY, Theme.BORDER_TAN);
        shell.setLayout(new BorderLayout(0, 14));
        shell.setBorder(new EmptyBorder(22, 24, 20, 24));
        shell.setPreferredSize(new Dimension(350, 420));

        // Header
        JPanel header = new JPanel(new GridLayout(3, 1, 0, 2));
        header.setOpaque(false);

        JLabel brand = new JLabel("ESPRESSO", SwingConstants.CENTER);
        brand.setFont(Theme.FONT_BRAND);
        brand.setForeground(Theme.ESPRESSO_DARK);

        JLabel sub = new JLabel("OFFICIAL COUNTER RECEIPT", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.BOLD, 10));
        sub.setForeground(Theme.TEXT_MUTED);

        JLabel timeLbl = new JLabel(timestamp, SwingConstants.CENTER);
        timeLbl.setFont(Theme.FONT_SUBTITLE);
        timeLbl.setForeground(Theme.TEXT_MUTED);

        header.add(brand);
        header.add(sub);
        header.add(timeLbl);

        // Receipt Body (Monospaced Ticket Paper)
        ModernComponents.RoundedPanel paper = new ModernComponents.RoundedPanel(
                12, Theme.CANVAS_CREAM, Theme.BORDER_TAN);
        paper.setLayout(new BorderLayout());
        paper.setBorder(new EmptyBorder(14, 16, 14, 16));

        JTextArea ticketArea = new JTextArea(receiptPlainText);
        ticketArea.setEditable(false);
        ticketArea.setOpaque(false);
        ticketArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ticketArea.setForeground(Theme.ESPRESSO_DARK);
        ticketArea.setFocusable(false);

        paper.add(ticketArea, BorderLayout.CENTER);

        // Action Buttons (Print + Done)
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);

        ModernComponents.RoundedButton printBtn = new ModernComponents.RoundedButton(
                "Print Receipt", Theme.SIDEBAR_LATTE, Theme.ESPRESSO_DARK, 12);
        printBtn.addActionListener(e -> handlePrint(ticketArea));

        ModernComponents.RoundedButton closeBtn = new ModernComponents.RoundedButton(
                "Done", Theme.ESPRESSO_DARK, Theme.CANVAS_CREAM, 12);
        closeBtn.addActionListener(e -> dispose());

        buttons.add(printBtn);
        buttons.add(closeBtn);

        shell.add(header, BorderLayout.NORTH);
        shell.add(paper, BorderLayout.CENTER);
        shell.add(buttons, BorderLayout.SOUTH);

        setContentPane(shell);
        pack();
        setLocationRelativeTo(owner);

        // Close on Escape or Enter
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private String buildPlainReceipt(String orderId, String itemName, int qty, String totalText, String timestamp) {
        String cleanTotal = totalText.startsWith("₱") ? totalText : "₱" + totalText;
        StringBuilder sb = new StringBuilder();
        sb.append("================================\n");
        sb.append(" Order ID : ").append(orderId).append("\n");
        sb.append(" Station  : Counter 01\n");
        sb.append(" Date  : ").append(timestamp).append("\n");
        sb.append("--------------------------------\n");
        sb.append(" ITEM                      QTY\n");
        sb.append(String.format(" %-24s  x%d\n", truncate(itemName, 24), qty));
        sb.append("--------------------------------\n");
        sb.append(String.format(" TOTAL DUE        %13s\n", cleanTotal));
        sb.append(" STATUS               COMPLETED\n");
        sb.append("================================\n\n");
        sb.append("   Thank you for choosing\n");
        sb.append("          ESPRESSO!\n");
        return sb.toString();
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private void handlePrint(JTextArea ticketArea) {
        try {
            ticketArea.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to print receipt: " + ex.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void showReceipt(Component parent, String orderId, String itemName, int qty, String totalText) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        ReceiptDialog dialog = new ReceiptDialog(owner, orderId, itemName, qty, totalText);
        dialog.setVisible(true);
    }
}