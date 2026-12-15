package ui;

import controller.CoffeeShopController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;

public class InventoryPanel extends JPanel {
    private final CoffeeShopController controller;
    private final Runnable onDataChanged;
    private final ToastNotification toast;

    // Persistent Filter & Sort State Across Theme Switches
    private String searchQuery = "";
    private String activeSortMode = "DEFAULT";

    private ModernComponents.RoundedTextField searchField;
    private ModernComponents.RoundedTextField nameField;
    private ModernComponents.RoundedTextField categoryField;
    private ModernComponents.RoundedTextField priceField;
    private ModernComponents.RoundedTextField stockField;
    private ModernComponents.RoundedTextField reorderField;

    private JLabel totalSkuLabel;
    private JLabel lowStockPill;
    private JLabel inspectorTitleLabel;
    private JLabel inspectorSubLabel;
    private JPanel sortBar;

    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private String selectedItemId = null;
    private String selectedItemName = null;
    private int selectedItemStock = 0;

    private static final String[] COLUMNS = {"ID", "Item Name", "Category", "Price", "Stock", "Status"};

    private static final String[][] SORT_OPTIONS = {
            {"DEFAULT",    "ID"},
            {"STOCK_ASC",  "Low Stock"},
            {"PRICE_ASC",  "Price ↑"},
            {"PRICE_DESC", "Price ↓"},
            {"NAME_ASC",   "A–Z"}
    };

    public InventoryPanel(CoffeeShopController controller, Runnable onDataChanged, ToastNotification toast) {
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

        add(buildTopToolbar(), BorderLayout.NORTH);
        add(buildCatalogTableCard(), BorderLayout.CENTER);
        add(buildInspectorCard(), BorderLayout.EAST);

        revalidate();
        repaint();
        refreshData();
    }

    private JPanel buildTopToolbar() {
        ModernComponents.RoundedPanel bar = new ModernComponents.RoundedPanel(14, Theme.CARD_IVORY, Theme.BORDER_TAN);
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));

        // Left: Live Catalog Summary Pills
        JPanel leftStats = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        leftStats.setOpaque(false);

        totalSkuLabel = new JLabel("0 Menu Items");
        totalSkuLabel.setFont(Theme.FONT_BOLD);
        totalSkuLabel.setForeground(Theme.ESPRESSO_DARK);

        lowStockPill = new JLabel("0 Low Stock") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lowStockPill.setFont(new Font("SansSerif", Font.BOLD, 11));
        lowStockPill.setBorder(new EmptyBorder(4, 10, 4, 10));
        lowStockPill.setOpaque(false);

        leftStats.add(totalSkuLabel);
        leftStats.add(lowStockPill);

        // Right: Live Substring Search + Clear Button
        JPanel rightSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightSearch.setOpaque(false);

        searchField = new ModernComponents.RoundedTextField("Search name, category, or ID...", 18);
        searchField.setPreferredSize(new Dimension(235, 36));
        searchField.setText(searchQuery);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { onSearchChanged(); }
            @Override public void removeUpdate(DocumentEvent e)  { onSearchChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });

        ModernComponents.RoundedButton clearSearchBtn = new ModernComponents.RoundedButton(
                "Clear", Theme.SIDEBAR_LATTE, Theme.ESPRESSO_DARK, 10);
        clearSearchBtn.setBorder(new EmptyBorder(8, 14, 8, 14));
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            searchQuery = "";
            refreshData();
        });

        rightSearch.add(searchField);
        rightSearch.add(clearSearchBtn);

        bar.add(leftStats, BorderLayout.WEST);
        bar.add(rightSearch, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCatalogTableCard() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, Theme.CARD_IVORY, Theme.BORDER_TAN);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        JLabel title = new JLabel("Menu & Ingredient Catalog");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.ESPRESSO_DARK);

        JLabel sub = new JLabel("Click any row to inspect, restock, or sort via custom O(n log n) Merge Sort");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_MUTED);

        titleStack.add(title);
        titleStack.add(sub);

        sortBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        sortBar.setOpaque(false);
        rebuildSortPills();

        header.add(titleStack, BorderLayout.NORTH);
        header.add(sortBar, BorderLayout.CENTER);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        inventoryTable = new JTable(tableModel);
        ModernComponents.applyModernTableStyle(inventoryTable);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = inventoryTable.getSelectedRow();
            if (row >= 0 && row < tableModel.getRowCount()) {
                selectedItemId = tableModel.getValueAt(row, 0).toString();
                selectedItemName = tableModel.getValueAt(row, 1).toString();
                String rawPrice = tableModel.getValueAt(row, 3).toString().replace("₱", "").replace(",", "").trim();
                selectedItemStock = Integer.parseInt(tableModel.getValueAt(row, 4).toString());

                nameField.setText(selectedItemName);
                categoryField.setText(tableModel.getValueAt(row, 2).toString());
                priceField.setText(rawPrice);
                stockField.setText(String.valueOf(selectedItemStock));

                inspectorTitleLabel.setText("Editing " + selectedItemId);
                inspectorSubLabel.setText("Use quick restock or update quantity below");
            }
        });

        JScrollPane scroll = new JScrollPane(inventoryTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CARD_IVORY);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void rebuildSortPills() {
        sortBar.removeAll();

        JLabel sortLbl = new JLabel("SORT:");
        sortLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        sortLbl.setForeground(Theme.TEXT_MUTED);
        sortLbl.setBorder(new EmptyBorder(0, 0, 0, 4));
        sortBar.add(sortLbl);

        for (int i = 0; i < SORT_OPTIONS.length; i++) {
            final String mode = SORT_OPTIONS[i][0];
            final String label = SORT_OPTIONS[i][1];
            boolean isActive = mode.equals(activeSortMode);

            ModernComponents.RoundedButton pill = new ModernComponents.RoundedButton(
                    label,
                    isActive ? Theme.ROAST_MEDIUM : Theme.CANVAS_CREAM,
                    isActive ? Theme.CANVAS_CREAM : Theme.ESPRESSO_DARK,
                    14
            );
            pill.setFont(new Font("SansSerif", Font.BOLD, 11));
            pill.setBorder(new EmptyBorder(5, 11, 5, 11));
            pill.addActionListener(e -> handleSort(mode));
            sortBar.add(pill);
        }

        sortBar.revalidate();
        sortBar.repaint();
    }

    private JPanel buildInspectorCard() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, Theme.CARD_IVORY, Theme.BORDER_TAN);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.setPreferredSize(new Dimension(320, 0));

        // Header + New Item Mode Reset Button
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        inspectorTitleLabel = new JLabel("Add New Item");
        inspectorTitleLabel.setFont(Theme.FONT_CARD_TITLE);
        inspectorTitleLabel.setForeground(Theme.ESPRESSO_DARK);

        inspectorSubLabel = new JLabel("Fill fields below to add to menu");
        inspectorSubLabel.setFont(Theme.FONT_SUBTITLE);
        inspectorSubLabel.setForeground(Theme.TEXT_MUTED);

        titleStack.add(inspectorTitleLabel);
        titleStack.add(inspectorSubLabel);

        ModernComponents.RoundedButton clearBtn = new ModernComponents.RoundedButton(
                "+ New", Theme.CANVAS_CREAM, Theme.ESPRESSO_DARK, 10);
        clearBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        clearBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        clearBtn.addActionListener(e -> clearForm());

        topRow.add(titleStack, BorderLayout.CENTER);
        topRow.add(clearBtn, BorderLayout.EAST);

        // Quick Restock Strip
        ModernComponents.RoundedPanel quickBar = new ModernComponents.RoundedPanel(12, Theme.CANVAS_CREAM, Theme.BORDER_TAN);
        quickBar.setLayout(new BorderLayout(0, 6));
        quickBar.setBorder(new EmptyBorder(10, 12, 10, 12));
        quickBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        quickBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel quickLbl = new JLabel("QUICK STOCK ADJUSTMENT");
        quickLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        quickLbl.setForeground(Theme.TEXT_MUTED);

        JPanel quickBtns = new JPanel(new GridLayout(1, 3, 8, 0));
        quickBtns.setOpaque(false);

        ModernComponents.RoundedButton minusOneBtn = new ModernComponents.RoundedButton(
                "−1", Theme.RUST_PILL_BG, Theme.RUST_TEXT, 8);
        minusOneBtn.setBorder(new EmptyBorder(5, 0, 5, 0));
        minusOneBtn.addActionListener(e -> handleQuickRestock(-1));

        ModernComponents.RoundedButton plusFiveBtn = new ModernComponents.RoundedButton(
                "+5", Theme.SAGE_PILL_BG, Theme.SAGE_TEXT, 8);
        plusFiveBtn.setBorder(new EmptyBorder(5, 0, 5, 0));
        plusFiveBtn.addActionListener(e -> handleQuickRestock(5));

        ModernComponents.RoundedButton plusTenBtn = new ModernComponents.RoundedButton(
                "+10", Theme.SAGE_PILL_BG, Theme.SAGE_TEXT, 8);
        plusTenBtn.setBorder(new EmptyBorder(5, 0, 5, 0));
        plusTenBtn.addActionListener(e -> handleQuickRestock(10));

        quickBtns.add(minusOneBtn);
        quickBtns.add(plusFiveBtn);
        quickBtns.add(plusTenBtn);

        quickBar.add(quickLbl, BorderLayout.NORTH);
        quickBar.add(quickBtns, BorderLayout.CENTER);

        // Form Fields
        nameField = new ModernComponents.RoundedTextField("e.g., Hazelnut Latte", 14);
        categoryField = new ModernComponents.RoundedTextField("e.g., Espresso / Pastry", 14);
        priceField = new ModernComponents.RoundedTextField("0.00", 10);
        stockField = new ModernComponents.RoundedTextField("0", 8);
        reorderField = new ModernComponents.RoundedTextField("5", 8);
        reorderField.setText("5");

        // Split Row for Stock & Reorder Level
        JPanel splitNums = new JPanel(new GridLayout(1, 2, 10, 0));
        splitNums.setOpaque(false);
        splitNums.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        splitNums.setAlignmentX(Component.LEFT_ALIGNMENT);
        splitNums.add(buildLabeledInput("STOCK QTY", stockField));
        splitNums.add(buildLabeledInput("REORDER AT", reorderField));

        // Action Buttons
        JPanel primaryRow = new JPanel(new GridLayout(1, 2, 10, 0));
        primaryRow.setOpaque(false);
        primaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        primaryRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernComponents.RoundedButton addBtn = new ModernComponents.RoundedButton(
                "+ Add Item", Theme.SAGE_TEXT, Theme.CANVAS_CREAM, 12);
        addBtn.addActionListener(e -> handleAddItem());

        ModernComponents.RoundedButton updateBtn = new ModernComponents.RoundedButton(
                "Update Stock", Theme.ESPRESSO_DARK, Theme.CANVAS_CREAM, 12);
        updateBtn.addActionListener(e -> handleUpdateStock());

        primaryRow.add(addBtn);
        primaryRow.add(updateBtn);

        ModernComponents.RoundedButton deleteBtn = new ModernComponents.RoundedButton(
                "Delete Selected Item", Theme.RUST_PILL_BG, Theme.RUST_TEXT, 12);
        deleteBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        deleteBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        deleteBtn.addActionListener(e -> handleDeleteItem());

        card.add(topRow);
        card.add(Box.createVerticalStrut(12));
        card.add(quickBar);
        card.add(Box.createVerticalStrut(14));
        card.add(buildLabeledInput("ITEM NAME", nameField));
        card.add(Box.createVerticalStrut(10));
        card.add(buildLabeledInput("CATEGORY", categoryField));
        card.add(Box.createVerticalStrut(10));
        card.add(buildLabeledInput("UNIT PRICE (PHP)", priceField));
        card.add(Box.createVerticalStrut(10));
        card.add(splitNums);
        card.add(Box.createVerticalStrut(16));
        card.add(primaryRow);
        card.add(Box.createVerticalStrut(10));
        card.add(deleteBtn);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private JPanel buildLabeledInput(String labelText, JTextField field) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setOpaque(false);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(Theme.TEXT_MUTED);

        field.setPreferredSize(new Dimension(0, 36));
        box.add(lbl, BorderLayout.NORTH);
        box.add(field, BorderLayout.CENTER);
        return box;
    }

    private void onSearchChanged() {
        searchQuery = searchField.getText();
        populateTable(controller.searchInventory(searchQuery));
    }

    private void handleSort(String sortMode) {
        activeSortMode = sortMode;
        String result = controller.sortInventory(sortMode);
        rebuildSortPills();
        toast.show(result);
        onDataChanged.run();
    }

    private void handleQuickRestock(int delta) {
        if (selectedItemId == null) {
            toast.show("ERROR: Select an item row from the catalog table first.");
            return;
        }
        int nextStock = Math.max(0, selectedItemStock + delta);
        String result = controller.updateInventoryStock(selectedItemId, nextStock);
        toast.show(result);
        if (result.startsWith("SUCCESS")) {
            selectedItemStock = nextStock;
            stockField.setText(String.valueOf(nextStock));
            onDataChanged.run();
        }
    }

    private void handleAddItem() {
        try {
            String result = controller.addInventoryItem(
                    nameField.getText(),
                    categoryField.getText(),
                    Double.parseDouble(priceField.getText().trim()),
                    Integer.parseInt(stockField.getText().trim()),
                    Integer.parseInt(reorderField.getText().trim())
            );
            toast.show(result);
            if (result.startsWith("SUCCESS")) {
                clearForm();
                onDataChanged.run();
            }
        } catch (NumberFormatException ex) {
            toast.show("ERROR: Enter valid numbers for Price, Stock, and Reorder Level.");
        }
    }

    private void handleUpdateStock() {
        if (selectedItemId == null) {
            toast.show("ERROR: Click a row in the table first to select an item.");
            return;
        }
        try {
            int newStock = Integer.parseInt(stockField.getText().trim());
            String result = controller.updateInventoryStock(selectedItemId, newStock);
            toast.show(result);
            if (result.startsWith("SUCCESS")) {
                selectedItemStock = newStock;
                onDataChanged.run();
            }
        } catch (NumberFormatException ex) {
            toast.show("ERROR: Enter a valid whole number for Stock Qty.");
        }
    }

    private void handleDeleteItem() {
        if (selectedItemId == null) {
            toast.show("ERROR: Select an item row from the table to delete.");
            return;
        }

        // Styled confirmation modal before deleting
        if (!showThemedDeleteConfirm(selectedItemName, selectedItemId)) {
            return;
        }

        // Resolve real index inside full InventoryArray safely (works even while searching)
        Object[][] fullData = controller.getInventoryTableData();
        int realIndex = -1;
        for (int i = 0; i < fullData.length; i++) {
            if (selectedItemId.equals(fullData[i][0].toString())) {
                realIndex = i;
                break;
            }
        }
        if (realIndex < 0) {
            toast.show("ERROR: Selected item could not be found.");
            return;
        }

        String result = controller.deleteInventoryItemByIndex(realIndex);
        toast.show(result);
        if (result.startsWith("SUCCESS")) {
            clearForm();
            onDataChanged.run();
        }
    }

    // Theme-aware Confirmation Dialog (Matches Light Roast & Dark Roast)
    private boolean showThemedDeleteConfirm(String itemName, String itemId) {
        final boolean[] confirmed = {false};
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Confirm Delete", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        ModernComponents.RoundedPanel shell = new ModernComponents.RoundedPanel(
                16, Theme.CARD_IVORY, Theme.ROAST_MEDIUM);
        shell.setLayout(new BorderLayout(0, 14));
        shell.setBorder(new EmptyBorder(20, 22, 18, 22));
        shell.setPreferredSize(new Dimension(400, 185));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(new JLabel(new ModernComponents.VectorIcon(
                ModernComponents.VectorIcon.Type.ALERT, Theme.RUST_TEXT, 22)), BorderLayout.WEST);

        JLabel title = new JLabel("Delete " + itemName + " (" + itemId + ")?");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.ESPRESSO_DARK);
        top.add(title, BorderLayout.CENTER);

        JLabel body = new JLabel("<html><body style='width:260px'>This item will be removed from the menu and POS grid. You can press <b>Ctrl+Z</b> anytime to restore it.</body></html>");
        body.setFont(Theme.FONT_BODY);
        body.setForeground(Theme.TEXT_MUTED);

        JPanel btns = new JPanel(new GridLayout(1, 2, 10, 0));
        btns.setOpaque(false);

        ModernComponents.RoundedButton cancelBtn = new ModernComponents.RoundedButton(
                "Cancel", Theme.SIDEBAR_LATTE, Theme.ESPRESSO_DARK, 10);
        cancelBtn.addActionListener(e -> dialog.dispose());

        ModernComponents.RoundedButton deleteBtn = new ModernComponents.RoundedButton(
                "Yes, Delete", Theme.RUST_TEXT, Theme.CANVAS_CREAM, 10);
        deleteBtn.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        btns.add(cancelBtn);
        btns.add(deleteBtn);

        shell.add(top, BorderLayout.NORTH);
        shell.add(body, BorderLayout.CENTER);
        shell.add(btns, BorderLayout.SOUTH);

        dialog.setContentPane(shell);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        dialog.setVisible(true);
        return confirmed[0];
    }

    public void refreshData() {
        Object[][] fullData = controller.getInventoryTableData();
        int lowCount = 0;
        for (int i = 0; i < fullData.length; i++) {
            String status = fullData[i][5].toString();
            if ("LOW STOCK".equalsIgnoreCase(status) || "SOLD OUT".equalsIgnoreCase(status)) {
                lowCount++;
            }
        }
        totalSkuLabel.setText(fullData.length + " Menu Items");
        lowStockPill.setText(lowCount == 0 ? "All Stock Healthy" : lowCount + " Low Stock Alert" + (lowCount > 1 ? "s" : ""));
        lowStockPill.setBackground(lowCount == 0 ? Theme.SAGE_PILL_BG : Theme.RUST_PILL_BG);
        lowStockPill.setForeground(lowCount == 0 ? Theme.SAGE_TEXT : Theme.RUST_TEXT);

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            populateTable(controller.searchInventory(searchQuery));
        } else {
            populateTable(fullData);
        }
    }

    private void populateTable(Object[][] raw) {
        Object[][] display = new Object[raw.length][6];
        for (int i = 0; i < raw.length; i++) {
            display[i][0] = raw[i][0];
            display[i][1] = raw[i][1];
            display[i][2] = raw[i][2];
            display[i][3] = "₱" + raw[i][3];
            display[i][4] = raw[i][4];
            display[i][5] = raw[i][5];
        }
        tableModel.setDataVector(display, COLUMNS);
        if (inventoryTable.getColumnCount() >= 6) {
            inventoryTable.getColumnModel().getColumn(0).setPreferredWidth(68);
            inventoryTable.getColumnModel().getColumn(4).setPreferredWidth(58);
            inventoryTable.getColumnModel().getColumn(5).setCellRenderer(new ModernComponents.StatusPillRenderer());
        }
    }

    private void clearForm() {
        selectedItemId = null;
        selectedItemName = null;
        selectedItemStock = 0;
        inventoryTable.clearSelection();
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        stockField.setText("");
        reorderField.setText("5");
        inspectorTitleLabel.setText("Add New Item");
        inspectorSubLabel.setText("Fill fields below to add to menu");
    }
}