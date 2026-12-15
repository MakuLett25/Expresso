package ui;

import controller.CoffeeShopController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FinancePanel extends JPanel {
    private final CoffeeShopController controller;
    private final Runnable onDataChanged;
    private final ToastNotification toast;

    private JLabel salesValueLabel;
    private JLabel expensesValueLabel;
    private JLabel profitValueLabel;

    private CashFlowChartPanel cashFlowChart;
    private ModernComponents.RoundedTextField expenseDescField;
    private ModernComponents.RoundedTextField expenseAmountField;

    private CardLayout ledgerCardLayout;
    private JPanel ledgerContentHolder;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private boolean newestFirst = true;

    private static final String[] COLUMNS = {"Transaction ID", "Type", "Description", "Amount", "Timestamp"};

    public FinancePanel(CoffeeShopController controller, Runnable onDataChanged, ToastNotification toast) {
        this.controller = controller;
        this.onDataChanged = onDataChanged;
        this.toast = toast;

        rebuildUI();
    }

    public void rebuildUI() {
        removeAll();
        setLayout(new BorderLayout(18, 16));
        setBackground(Theme.CANVAS_CREAM);
        setBorder(new EmptyBorder(14, 24, 20, 24));

        add(buildTopAnalyticsSection(), BorderLayout.NORTH);
        add(buildLedgerCard(), BorderLayout.CENTER);

        revalidate();
        repaint();
        refreshData();
    }

    private JPanel buildTopAnalyticsSection() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);

        // 1. Three High-Contrast Espresso KPI Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiGrid.setOpaque(false);

        salesValueLabel = new JLabel("₱0.00");
        expensesValueLabel = new JLabel("₱0.00");
        profitValueLabel = new JLabel("₱0.00");

        kpiGrid.add(buildDarkKpiCard("Total Sales", salesValueLabel,
                ModernComponents.VectorIcon.Type.SALES, new Color(156, 224, 172)));
        kpiGrid.add(buildDarkKpiCard("Total Expenses", expensesValueLabel,
                ModernComponents.VectorIcon.Type.EXPENSE, new Color(245, 172, 162)));
        kpiGrid.add(buildDarkKpiCard("Net Profit", profitValueLabel,
                ModernComponents.VectorIcon.Type.PROFIT, new Color(245, 236, 226)));

        // 2. Middle Split: Live Cash Flow Chart (Left) + Record Expense Form (Right)
        JPanel midRow = new JPanel(new GridLayout(1, 2, 16, 0));
        midRow.setOpaque(false);

        cashFlowChart = new CashFlowChartPanel();
        midRow.add(cashFlowChart);
        midRow.add(buildExpenseCard());

        wrapper.add(kpiGrid, BorderLayout.NORTH);
        wrapper.add(midRow, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildDarkKpiCard(String title, JLabel valueLabel,
                                    ModernComponents.VectorIcon.Type iconType, Color valueColor) {
        // Explicit deep espresso fill so KPI cards stay rich in both Light & Dark Roast
        Color cardFill = Theme.isDarkRoast ? new Color(38, 29, 22) : new Color(46, 30, 18);
        Color cardBorder = Theme.isDarkRoast ? Theme.BORDER_TAN : null;
        Color subtitleCol = new Color(216, 200, 184);

        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, cardFill, cardBorder);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topRow.setOpaque(false);
        topRow.add(new JLabel(new ModernComponents.VectorIcon(iconType, subtitleCol, 20)));

        JPanel stack = new JPanel(new GridLayout(2, 1, 0, 3));
        stack.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_BODY);
        titleLbl.setForeground(subtitleCol);

        valueLabel.setFont(Theme.FONT_METRIC);
        valueLabel.setForeground(valueColor);

        stack.add(titleLbl);
        stack.add(valueLabel);

        card.add(topRow, BorderLayout.NORTH);
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildExpenseCard() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, Theme.CARD_IVORY, Theme.BORDER_TAN);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);

        JLabel title = new JLabel("Record an Expense");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.ESPRESSO_DARK);

        JLabel sub = new JLabel("Log supplies, milk, or utilities into the ledger");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_MUTED);

        header.add(title);
        header.add(sub);

        JPanel fieldsRow = new JPanel(new GridBagLayout());
        fieldsRow.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 8);

        expenseDescField = new ModernComponents.RoundedTextField("Expense description...", 12);
        expenseDescField.setPreferredSize(new Dimension(0, 38));

        expenseAmountField = new ModernComponents.RoundedTextField("Amount", 7);
        expenseAmountField.setPreferredSize(new Dimension(0, 38));

        ModernComponents.RoundedButton logBtn = new ModernComponents.RoundedButton(
                "+ Log", Theme.ESPRESSO_DARK, Theme.CANVAS_CREAM, 12);
        logBtn.setBorder(new EmptyBorder(8, 14, 8, 14));
        logBtn.setMinimumSize(new Dimension(76, 38));
        logBtn.setPreferredSize(new Dimension(76, 38));
        logBtn.addActionListener(e -> handleLogExpense());

        gbc.gridx = 0; gbc.weightx = 0.62;
        fieldsRow.add(expenseDescField, gbc);

        gbc.gridx = 1; gbc.weightx = 0.38;
        fieldsRow.add(expenseAmountField, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.insets = new Insets(0, 0, 0, 0);
        fieldsRow.add(logBtn, gbc);

        card.add(header, BorderLayout.NORTH);
        card.add(fieldsRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildLedgerCard() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, Theme.CARD_IVORY, Theme.BORDER_TAN);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        JLabel title = new JLabel("Transaction History");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.ESPRESSO_DARK);

        JLabel sub = new JLabel("Doubly Linked List traversal (Head ⇄ Tail)");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_MUTED);

        titleStack.add(title);
        titleStack.add(sub);

        // Segmented Toggle Pill Bar
        ModernComponents.RoundedPanel toggleBar = new ModernComponents.RoundedPanel(14, Theme.CANVAS_CREAM, Theme.BORDER_TAN);
        toggleBar.setLayout(new GridLayout(1, 2, 4, 0));
        toggleBar.setBorder(new EmptyBorder(4, 4, 4, 4));

        ModernComponents.RoundedButton oldestBtn = new ModernComponents.RoundedButton(
                "Oldest First",
                newestFirst ? Theme.CANVAS_CREAM : Theme.ROAST_MEDIUM,
                newestFirst ? Theme.ESPRESSO_DARK : Theme.CANVAS_CREAM,
                10
        );
        ModernComponents.RoundedButton newestBtn = new ModernComponents.RoundedButton(
                "Newest First",
                newestFirst ? Theme.ROAST_MEDIUM : Theme.CANVAS_CREAM,
                newestFirst ? Theme.CANVAS_CREAM : Theme.ESPRESSO_DARK,
                10
        );

        oldestBtn.addActionListener(e -> {
            newestFirst = false;
            oldestBtn.setColors(Theme.ROAST_MEDIUM, Theme.CANVAS_CREAM);
            newestBtn.setColors(Theme.CANVAS_CREAM, Theme.ESPRESSO_DARK);
            refreshData();
        });

        newestBtn.addActionListener(e -> {
            newestFirst = true;
            newestBtn.setColors(Theme.ROAST_MEDIUM, Theme.CANVAS_CREAM);
            oldestBtn.setColors(Theme.CANVAS_CREAM, Theme.ESPRESSO_DARK);
            refreshData();
        });

        toggleBar.add(oldestBtn);
        toggleBar.add(newestBtn);

        headerRow.add(titleStack, BorderLayout.WEST);
        headerRow.add(toggleBar, BorderLayout.EAST);

        // CardLayout: Empty State vs Ledger Table
        ledgerCardLayout = new CardLayout();
        ledgerContentHolder = new JPanel(ledgerCardLayout);
        ledgerContentHolder.setOpaque(false);
        // Empty State
        JPanel emptyState = new JPanel(new GridBagLayout());
        emptyState.setBackground(Theme.CARD_IVORY);

        JPanel emptyBox = new JPanel();
        emptyBox.setLayout(new BoxLayout(emptyBox, BoxLayout.Y_AXIS));
        emptyBox.setOpaque(false);

        JLabel iconLbl = new JLabel(new ModernComponents.VectorIcon(
                ModernComponents.VectorIcon.Type.FINANCE, Theme.CARAMEL_ACCENT, 34));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emptyTitle = new JLabel("No financial transactions yet");
        emptyTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        emptyTitle.setForeground(Theme.ESPRESSO_DARK);
        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emptySub = new JLabel("Serve an order from POS or log an expense above to populate the ledger.");
        emptySub.setFont(Theme.FONT_SUBTITLE);
        emptySub.setForeground(Theme.TEXT_MUTED);
        emptySub.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyBox.add(iconLbl);
        emptyBox.add(Box.createVerticalStrut(10));
        emptyBox.add(emptyTitle);
        emptyBox.add(Box.createVerticalStrut(4));
        emptyBox.add(emptySub);
        emptyState.add(emptyBox);

        // Ledger Table
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        transactionTable = new JTable(tableModel);
        ModernComponents.applyModernTableStyle(transactionTable);

        JScrollPane scroll = new JScrollPane(transactionTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CARD_IVORY);

        ledgerContentHolder.add(emptyState, "EMPTY");
        ledgerContentHolder.add(scroll, "TABLE");

        card.add(headerRow, BorderLayout.NORTH);
        card.add(ledgerContentHolder, BorderLayout.CENTER);
        return card;
    }

    private void handleLogExpense() {
        String desc = expenseDescField.getText();
        double amount;
        try {
            amount = Double.parseDouble(expenseAmountField.getText().trim());
        } catch (NumberFormatException ex) {
            toast.show("ERROR: Enter a valid number for Expense Amount.");
            return;
        }

        String result = controller.logExpense(desc, amount);
        toast.show(result);
        if (result.startsWith("SUCCESS")) {
            expenseDescField.setText("");
            expenseAmountField.setText("");
            onDataChanged.run();
        }
    }

    public void refreshData() {
        double sales = controller.getTotalSales();
        double expenses = controller.getTotalExpenses();
        double profit = controller.getNetProfit();

        salesValueLabel.setText(String.format("₱%,.2f", sales));
        expensesValueLabel.setText(String.format("₱%,.2f", expenses));
        profitValueLabel.setText(String.format("₱%,.2f", profit));

        if (cashFlowChart != null) {
            cashFlowChart.updateMetrics(sales, expenses, profit);
        }

        Object[][] rawRows = newestFirst
                ? controller.getTransactionsNewestFirst()
                : controller.getTransactionsOldestFirst();

        if (rawRows.length == 0) {
            ledgerCardLayout.show(ledgerContentHolder, "EMPTY");
        } else {
            Object[][] display = new Object[rawRows.length][5];
            for (int i = 0; i < rawRows.length; i++) {
                display[i][0] = rawRows[i][0];
                display[i][1] = rawRows[i][1];
                display[i][2] = rawRows[i][2];
                display[i][3] = "₱" + rawRows[i][3];
                display[i][4] = rawRows[i][4];
            }
            tableModel.setDataVector(display, COLUMNS);
            if (transactionTable.getColumnCount() >= 5) {
                transactionTable.getColumnModel().getColumn(0).setPreferredWidth(75);  // Txn ID
                transactionTable.getColumnModel().getColumn(1).setPreferredWidth(82);  // Type
                transactionTable.getColumnModel().getColumn(2).setPreferredWidth(245); // Description
                transactionTable.getColumnModel().getColumn(3).setPreferredWidth(90);  // Amount
                transactionTable.getColumnModel().getColumn(4).setPreferredWidth(130); // Timestamp
                transactionTable.getColumnModel().getColumn(1).setCellRenderer(new ModernComponents.StatusPillRenderer());
            }
            if (transactionTable.getColumnCount() >= 2) {
                transactionTable.getColumnModel().getColumn(1).setCellRenderer(new ModernComponents.StatusPillRenderer());
            }
            ledgerCardLayout.show(ledgerContentHolder, "TABLE");
        }
    }

    // Custom Graphics2D Cash Flow Ratio & Margin Visualizer (Zero External Libraries)
    private static class CashFlowChartPanel extends ModernComponents.RoundedPanel {
        private double sales = 0.0;
        private double expenses = 0.0;
        private double profit = 0.0;

        public CashFlowChartPanel() {
            super(16, Theme.CARD_IVORY, Theme.BORDER_TAN);
            setPreferredSize(new Dimension(0, 114));
        }

        public void updateMetrics(double sales, double expenses, double profit) {
            this.sales = sales;
            this.expenses = expenses;
            this.profit = profit;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padX = 20;
            int w = getWidth() - (padX * 2);

            // Title
            // Title
            g2.setFont(Theme.FONT_CARD_TITLE);
            g2.setColor(Theme.ESPRESSO_DARK);
            g2.drawString("Cash Flow Ratio", padX, 32);

            // Profit Margin Pill on Top Right
            String marginText;
            Color pillBg;
            Color pillFg;
            if (sales <= 0 && expenses <= 0) {
                marginText = "Awaiting Data";
                pillBg = Theme.CANVAS_CREAM;
                pillFg = Theme.TEXT_MUTED;
            } else if (sales <= 0) {
                marginText = "Expense Only";
                pillBg = Theme.RUST_PILL_BG;
                pillFg = Theme.RUST_TEXT;
            } else {
                double marginPct = (profit / sales) * 100.0;
                marginText = String.format("%+.1f%% Margin", marginPct);
                pillBg = marginPct >= 0 ? Theme.SAGE_PILL_BG : Theme.RUST_PILL_BG;
                pillFg = marginPct >= 0 ? Theme.SAGE_TEXT : Theme.RUST_TEXT;
            }

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int pillW = fm.stringWidth(marginText) + 18;
            int pillH = 22;
            int pillX = getWidth() - padX - pillW;
            int pillY = 14;
            g2.setColor(pillBg);
            g2.fillRoundRect(pillX, pillY, pillW, pillH, 14, 14);
            g2.setColor(pillFg);
            g2.drawString(marginText, pillX + 9, pillY + 15);

            // Horizontal Split Progress Bar
            int barY = 50;
            int barH = 18;
            g2.setColor(Theme.CANVAS_CREAM);
            g2.fillRoundRect(padX, barY, w, barH, 10, 10);

            double totalVolume = sales + expenses;
            int salesPct = 0;
            int expPct = 0;

            if (totalVolume > 0) {
                int salesW = (int) Math.round((sales / totalVolume) * w);
                int expW = w - salesW;
                salesPct = (int) Math.round((sales / totalVolume) * 100.0);
                expPct = 100 - salesPct;

                if (salesW > 0) {
                    g2.setColor(Theme.SAGE_TEXT);
                    g2.fillRoundRect(padX, barY, Math.max(salesW, 10), barH, 10, 10);
                }
                if (expW > 0) {
                    g2.setColor(Theme.RUST_TEXT);
                    int startX = padX + salesW;
                    g2.fillRoundRect(startX, barY, Math.max(expW, 10), barH, 10, 10);
                }
            }

            // Legend Row Below Bar
            int legendY = 92;
            g2.setFont(Theme.FONT_SUBTITLE);

            // Sales dot + label
            g2.setColor(Theme.SAGE_TEXT);
            g2.fillOval(padX, legendY - 9, 9, 9);
            g2.setColor(Theme.ESPRESSO_DARK);
            g2.drawString("Sales (" + salesPct + "%)", padX + 15, legendY);

            // Expenses dot + label
            int expLegendX = padX + 125;
            g2.setColor(Theme.RUST_TEXT);
            g2.fillOval(expLegendX, legendY - 9, 9, 9);
            g2.setColor(Theme.ESPRESSO_DARK);
            g2.drawString("Expenses (" + expPct + "%)", expLegendX + 15, legendY);

            g2.dispose();
        }
    }
}