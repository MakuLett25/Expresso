package ui;

import controller.CoffeeShopController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PosPanel extends JPanel {
    private final CoffeeShopController controller;
    private final Runnable onDataChanged;
    private final ToastNotification toast;

    // Selection & Filter State (Preserved across Light/Dark Roast switches)
    private String activeCategory = "All";
    private String searchQuery = "";
    private String selectedItemName = null;
    private double selectedItemPrice = 0.0;
    private int selectedItemStock = 0;
    private int orderQty = 1;

    // UI References
    private ModernComponents.RoundedTextField menuSearchField;
    private JPanel categoryBar;
    private JPanel menuGrid;
    private JLabel selectedNameLabel;
    private JLabel selectedMetaLabel;
    private JLabel qtyValueLabel;
    private JLabel subtotalValueLabel;
    private JLabel queueBadgeLabel;

    private CardLayout queueCardLayout;
    private JPanel queueContentHolder;
    private JTable orderTable;
    private DefaultTableModel tableModel;

    private static final String[] COLUMNS = {"Order ID", "Item", "Qty", "Total", "Status"};

    public PosPanel(CoffeeShopController controller, Runnable onDataChanged, ToastNotification toast) {
        this.controller = controller;
        this.onDataChanged = onDataChanged;
        this.toast = toast;

        rebuildUI();

        // Press ENTER anywhere on POS (outside the search box) to place the order fast
        registerKeyboardAction(
                e -> {
                    if (isShowing() && (menuSearchField == null || !menuSearchField.isFocusOwner())) {
                        handlePlaceOrder();
                    }
                },
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    public void rebuildUI() {
        removeAll();
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.CANVAS_CREAM);
        setBorder(new EmptyBorder(14, 24, 20, 24));

        add(buildMenuCatalogCard(), BorderLayout.CENTER);
        add(buildRightOrderColumn(), BorderLayout.EAST);

        revalidate();
        repaint();
        refreshData();
    }

    private JPanel buildMenuCatalogCard() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, Theme.CARD_IVORY, Theme.BORDER_TAN);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header Row (Title on Left + Live Menu Search on Right) + Dynamic Category Pills
        JPanel topHeader = new JPanel(new BorderLayout(0, 12));
        topHeader.setOpaque(false);

        JPanel titleAndSearchRow = new JPanel(new BorderLayout(12, 0));
        titleAndSearchRow.setOpaque(false);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        JLabel title = new JLabel("Café Menu");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.ESPRESSO_DARK);

        JLabel sub = new JLabel("Tap an item tile to build a customer order");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_MUTED);

        titleStack.add(title);
        titleStack.add(sub);

        JPanel searchAnchor = new JPanel(new GridBagLayout());
        searchAnchor.setOpaque(false);

        menuSearchField = new ModernComponents.RoundedTextField("Search menu...", 14);
        menuSearchField.setPreferredSize(new Dimension(185, 34));
        menuSearchField.setText(searchQuery);
        menuSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { onSearchChanged(); }
            @Override public void removeUpdate(DocumentEvent e)  { onSearchChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });
        searchAnchor.add(menuSearchField);

        titleAndSearchRow.add(titleStack, BorderLayout.CENTER);
        titleAndSearchRow.add(searchAnchor, BorderLayout.EAST);

        categoryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        categoryBar.setOpaque(false);

        topHeader.add(titleAndSearchRow, BorderLayout.NORTH);
        topHeader.add(categoryBar, BorderLayout.CENTER);

        // Scrollable 2-Column Product Grid
        menuGrid = new JPanel(new GridLayout(0, 2, 12, 12));
        menuGrid.setOpaque(false);

        JPanel gridAnchor = new JPanel(new BorderLayout());
        gridAnchor.setBackground(Theme.CARD_IVORY);
        gridAnchor.add(menuGrid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridAnchor);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CARD_IVORY);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(topHeader, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void onSearchChanged() {
        searchQuery = menuSearchField.getText();
        Object[][] inventory = controller.getInventoryTableData();
        rebuildMenuGrid(inventory);
    }

    private JPanel buildRightOrderColumn() {
        JPanel col = new JPanel(new BorderLayout(0, 16));
        col.setOpaque(false);
        col.setPreferredSize(new Dimension(380, 0));

        col.add(buildTicketBuilderCard(), BorderLayout.NORTH);
        col.add(buildQueueCard(), BorderLayout.CENTER);
        return col;
    }

    private JPanel buildTicketBuilderCard() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, Theme.CARD_IVORY, Theme.BORDER_TAN);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Selected Item Banner
        ModernComponents.RoundedPanel selectionBox = new ModernComponents.RoundedPanel(12, Theme.CANVAS_CREAM, Theme.BORDER_TAN);
        selectionBox.setLayout(new BorderLayout(10, 4));
        selectionBox.setBorder(new EmptyBorder(12, 14, 12, 14));
        selectionBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        selectionBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel itemInfo = new JPanel(new GridLayout(2, 1, 0, 2));
        itemInfo.setOpaque(false);

        selectedNameLabel = new JLabel("Select a menu item");
        selectedNameLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        selectedNameLabel.setForeground(Theme.ESPRESSO_DARK);

        selectedMetaLabel = new JLabel("Tap any card on the left");
        selectedMetaLabel.setFont(Theme.FONT_SUBTITLE);
        selectedMetaLabel.setForeground(Theme.TEXT_MUTED);

        itemInfo.add(selectedNameLabel);
        itemInfo.add(selectedMetaLabel);

        // Quantity Stepper (- 1 +)
        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        stepper.setOpaque(false);

        ModernComponents.RoundedButton minusBtn = new ModernComponents.RoundedButton(
                "−", Theme.SIDEBAR_LATTE, Theme.ESPRESSO_DARK, 10);
        minusBtn.setPreferredSize(new Dimension(34, 34));
        minusBtn.setBorder(new EmptyBorder(0, 0, 0, 0));
        minusBtn.addActionListener(e -> adjustQuantity(-1));

        qtyValueLabel = new JLabel("1", SwingConstants.CENTER);
        qtyValueLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        qtyValueLabel.setForeground(Theme.ESPRESSO_DARK);
        qtyValueLabel.setPreferredSize(new Dimension(30, 34));

        ModernComponents.RoundedButton plusBtn = new ModernComponents.RoundedButton(
                "+", Theme.SIDEBAR_LATTE, Theme.ESPRESSO_DARK, 10);
        plusBtn.setPreferredSize(new Dimension(34, 34));
        plusBtn.setBorder(new EmptyBorder(0, 0, 0, 0));
        plusBtn.addActionListener(e -> adjustQuantity(1));

        stepper.add(minusBtn);
        stepper.add(qtyValueLabel);
        stepper.add(plusBtn);

        selectionBox.add(itemInfo, BorderLayout.CENTER);
        selectionBox.add(stepper, BorderLayout.EAST);

        // Subtotal Line
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        totalRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel totalLbl = new JLabel("Order Total");
        totalLbl.setFont(Theme.FONT_BOLD);
        totalLbl.setForeground(Theme.TEXT_MUTED);

        subtotalValueLabel = new JLabel("₱0.00", SwingConstants.RIGHT);
        subtotalValueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        subtotalValueLabel.setForeground(Theme.ESPRESSO_DARK);

        totalRow.add(totalLbl, BorderLayout.WEST);
        totalRow.add(subtotalValueLabel, BorderLayout.EAST);

        // Action Buttons Row
        JPanel actionsRow = new JPanel(new GridLayout(1, 2, 10, 0));
        actionsRow.setOpaque(false);
        actionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        actionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernComponents.RoundedButton placeOrderBtn = new ModernComponents.RoundedButton(
                "Place Order", Theme.ESPRESSO_DARK, Theme.CANVAS_CREAM, 12);
        placeOrderBtn.addActionListener(e -> handlePlaceOrder());

        ModernComponents.RoundedButton undoBtn = new ModernComponents.RoundedButton(
                " Undo Last", Theme.RUST_PILL_BG, Theme.RUST_TEXT, 12);
        undoBtn.setIcon(new ModernComponents.VectorIcon(ModernComponents.VectorIcon.Type.UNDO, Theme.RUST_TEXT, 15));
        undoBtn.addActionListener(e -> handleUndo());

        actionsRow.add(placeOrderBtn);
        actionsRow.add(undoBtn);

        card.add(selectionBox);
        card.add(Box.createVerticalStrut(14));
        card.add(totalRow);
        card.add(Box.createVerticalStrut(14));
        card.add(actionsRow);

        return card;
    }

    private JPanel buildQueueCard() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, Theme.CARD_IVORY, Theme.BORDER_TAN);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Top Header + Pending Pill + Serve Next Button
        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setOpaque(false);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        leftTitle.setOpaque(false);

        JLabel title = new JLabel("Order Queue");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.ESPRESSO_DARK);

        queueBadgeLabel = new JLabel("0 Pending") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.AMBER_PILL_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        queueBadgeLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        queueBadgeLabel.setForeground(Theme.AMBER_TEXT);
        queueBadgeLabel.setBorder(new EmptyBorder(4, 10, 4, 10));
        queueBadgeLabel.setOpaque(false);

        leftTitle.add(title);
        leftTitle.add(queueBadgeLabel);

        ModernComponents.RoundedButton serveBtn = new ModernComponents.RoundedButton(
                "Serve Next", Theme.SAGE_TEXT, Theme.CANVAS_CREAM, 12);
        serveBtn.setBorder(new EmptyBorder(8, 14, 8, 14));
        serveBtn.addActionListener(e -> handleCompleteOrder());

        headerRow.add(leftTitle, BorderLayout.WEST);
        headerRow.add(serveBtn, BorderLayout.EAST);

        // CardLayout: Empty State vs Active Queue Table
        queueCardLayout = new CardLayout();
        queueContentHolder = new JPanel(queueCardLayout);
        queueContentHolder.setOpaque(false);

        // 1. Empty State View
        JPanel emptyState = new JPanel(new GridBagLayout());
        emptyState.setBackground(Theme.CARD_IVORY);

        JPanel emptyBox = new JPanel();
        emptyBox.setLayout(new BoxLayout(emptyBox, BoxLayout.Y_AXIS));
        emptyBox.setOpaque(false);

        JLabel cupIcon = new JLabel(new ModernComponents.VectorIcon(
                ModernComponents.VectorIcon.Type.COFFEE, Theme.CARAMEL_ACCENT, 34));
        cupIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emptyTitle = new JLabel("All caught up");
        emptyTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        emptyTitle.setForeground(Theme.ESPRESSO_DARK);
        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emptySub = new JLabel("Select a drink from the menu to place an order.");
        emptySub.setFont(Theme.FONT_SUBTITLE);
        emptySub.setForeground(Theme.TEXT_MUTED);
        emptySub.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyBox.add(cupIcon);
        emptyBox.add(Box.createVerticalStrut(10));
        emptyBox.add(emptyTitle);
        emptyBox.add(Box.createVerticalStrut(4));
        emptyBox.add(emptySub);
        emptyState.add(emptyBox);

        // 2. Active Queue Table
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        orderTable = new JTable(tableModel);
        ModernComponents.applyModernTableStyle(orderTable);
        orderTable.setRowHeight(36);

        JScrollPane scroll = new JScrollPane(orderTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.CARD_IVORY);

        queueContentHolder.add(emptyState, "EMPTY");
        queueContentHolder.add(scroll, "TABLE");

        card.add(headerRow, BorderLayout.NORTH);
        card.add(queueContentHolder, BorderLayout.CENTER);
        return card;
    }

    private void rebuildCategoryPills(Object[][] inventory) {
        categoryBar.removeAll();

        String[] categories = new String[inventory.length + 1];
        categories[0] = "All";
        int catCount = 1;

        for (int i = 0; i < inventory.length; i++) {
            String cat = inventory[i][2].toString();
            boolean exists = false;
            for (int j = 0; j < catCount; j++) {
                if (categories[j].equalsIgnoreCase(cat)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                categories[catCount++] = cat;
            }
        }

        boolean activeStillExists = false;
        for (int i = 0; i < catCount; i++) {
            if (categories[i].equalsIgnoreCase(activeCategory)) {
                activeStillExists = true;
                break;
            }
        }
        if (!activeStillExists) {
            activeCategory = "All";
        }

        for (int i = 0; i < catCount; i++) {
            final String catName = categories[i];
            boolean isActive = catName.equalsIgnoreCase(activeCategory);

            ModernComponents.RoundedButton pill = new ModernComponents.RoundedButton(
                    catName,
                    isActive ? Theme.ROAST_MEDIUM : Theme.CANVAS_CREAM,
                    isActive ? Theme.CANVAS_CREAM : Theme.ESPRESSO_DARK,
                    18
            );
            pill.setFont(new Font("SansSerif", Font.BOLD, 12));
            pill.setBorder(new EmptyBorder(6, 14, 6, 14));
            pill.addActionListener(e -> {
                activeCategory = catName;
                refreshData();
            });
            categoryBar.add(pill);
        }

        categoryBar.revalidate();
        categoryBar.repaint();
    }

    private void rebuildMenuGrid(Object[][] inventory) {
        menuGrid.removeAll();

        String lowerQuery = searchQuery == null ? "" : searchQuery.trim().toLowerCase();
        boolean selectionFound = false;
        int visibleCount = 0;

        for (int i = 0; i < inventory.length; i++) {
            String name = inventory[i][1].toString();
            String category = inventory[i][2].toString();
            double price = Double.parseDouble(inventory[i][3].toString());
            int stock = Integer.parseInt(inventory[i][4].toString());
            String status = inventory[i][5].toString();

            if (selectedItemName != null && selectedItemName.equals(name)) {
                selectedItemPrice = price;
                selectedItemStock = stock;
                selectionFound = true;
                if (stock <= 0) {
                    // Deselect if item just sold out
                    selectedItemName = null;
                    selectionFound = false;
                } else if (orderQty > stock) {
                    orderQty = stock;
                }
            }

            if (!"All".equalsIgnoreCase(activeCategory) && !category.equalsIgnoreCase(activeCategory)) {
                continue;
            }

            if (!lowerQuery.isEmpty()
                    && !name.toLowerCase().contains(lowerQuery)
                    && !category.toLowerCase().contains(lowerQuery)) {
                continue;
            }

            // Auto-select first available in-stock item if nothing is currently selected
            if (selectedItemName == null && stock > 0) {
                selectedItemName = name;
                selectedItemPrice = price;
                selectedItemStock = stock;
                orderQty = 1;
                selectionFound = true;
            }

            boolean isSelected = name.equals(selectedItemName) && stock > 0;
            menuGrid.add(createMenuTile(name, category, price, stock, status, isSelected));
            visibleCount++;
        }

        if (!selectionFound) {
            for (int i = 0; i < inventory.length; i++) {
                int st = Integer.parseInt(inventory[i][4].toString());
                if (st > 0) {
                    selectedItemName = inventory[i][1].toString();
                    selectedItemPrice = Double.parseDouble(inventory[i][3].toString());
                    selectedItemStock = st;
                    orderQty = 1;
                    selectionFound = true;
                    break;
                }
            }
        }

        if (!selectionFound) {
            selectedItemName = null;
            selectedItemPrice = 0.0;
            selectedItemStock = 0;
            orderQty = 0;
        }

        if (visibleCount == 0) {
            JLabel empty = new JLabel("No menu items match your filter.");
            empty.setFont(Theme.FONT_BODY);
            empty.setForeground(Theme.TEXT_MUTED);
            menuGrid.add(empty);
        }

        menuGrid.revalidate();
        menuGrid.repaint();
        updateTicketDisplay();
    }

    private JPanel createMenuTile(String name, String category, double price, int stock, String status, boolean isSelected) {
        boolean isSoldOut = stock <= 0;

        Color bg = isSoldOut
                ? (Theme.isDarkRoast ? new Color(34, 26, 20) : new Color(238, 231, 222))
                : (isSelected ? Theme.TABLE_HOVER : Theme.CANVAS_CREAM);

        Color border = isSelected ? Theme.ROAST_MEDIUM : Theme.BORDER_TAN;

        ModernComponents.RoundedPanel tile = new ModernComponents.RoundedPanel(14, bg, border) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (isSelected) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.ROAST_MEDIUM);
                    g2.setStroke(new BasicStroke(2.0f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                    g2.dispose();
                }
            }
        };
        tile.setLayout(new BorderLayout(0, 10));
        tile.setBorder(new EmptyBorder(14, 15, 14, 15));
        tile.setPreferredSize(new Dimension(170, 106));
        tile.setCursor(isSoldOut ? Cursor.getDefaultCursor() : new Cursor(Cursor.HAND_CURSOR));

        // Top Row: Category label + Stock badge
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel catLbl = new JLabel(category.toUpperCase());
        catLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        catLbl.setForeground(Theme.TEXT_MUTED);

        boolean lowOrEmpty = isSoldOut || "LOW STOCK".equalsIgnoreCase(status);
        String stockText = isSoldOut ? "SOLD OUT" : stock + " left";
        Color pillBg = lowOrEmpty ? Theme.RUST_PILL_BG : Theme.SAGE_PILL_BG;
        Color pillFg = lowOrEmpty ? Theme.RUST_TEXT : Theme.SAGE_TEXT;

        JLabel stockBadge = new JLabel(stockText) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(pillBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        stockBadge.setFont(new Font("SansSerif", Font.BOLD, 10));
        stockBadge.setForeground(pillFg);
        stockBadge.setBorder(new EmptyBorder(3, 8, 3, 8));
        stockBadge.setOpaque(false);

        topRow.add(catLbl, BorderLayout.WEST);
        topRow.add(stockBadge, BorderLayout.EAST);

        // Center: Item Name (Dimmed if Sold Out)
        JLabel nameLbl = new JLabel(name);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        nameLbl.setForeground(isSoldOut ? Theme.TEXT_MUTED : Theme.ESPRESSO_DARK);

        // Bottom: Price (Dimmed if Sold Out)
        JLabel priceLbl = new JLabel(String.format("₱%,.2f", price));
        priceLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        priceLbl.setForeground(isSoldOut ? Theme.TEXT_MUTED : Theme.CARAMEL_ACCENT);

        tile.add(topRow, BorderLayout.NORTH);
        tile.add(nameLbl, BorderLayout.CENTER);
        tile.add(priceLbl, BorderLayout.SOUTH);

        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (isSoldOut) {
                    toast.show("ERROR: " + name + " is currently sold out.");
                    return;
                }
                if (name.equals(selectedItemName)) {
                    adjustQuantity(1);
                } else {
                    selectedItemName = name;
                    selectedItemPrice = price;
                    selectedItemStock = stock;
                    orderQty = 1;
                    refreshData();
                }
            }
        });

        return tile;
    }

    private void adjustQuantity(int delta) {
        if (selectedItemName == null || selectedItemStock <= 0) return;
        int next = orderQty + delta;
        if (next < 1) {
            next = 1;
        } else if (next > selectedItemStock) {
            toast.show("ERROR: Only " + selectedItemStock + " " + selectedItemName + " left in stock.");
            next = selectedItemStock;
        }
        orderQty = next;
        updateTicketDisplay();
    }

    private void updateTicketDisplay() {
        if (selectedItemName == null || selectedItemStock <= 0) {
            selectedNameLabel.setText("No available items");
            selectedMetaLabel.setText("Restock items in Inventory first");
            qtyValueLabel.setText("0");
            subtotalValueLabel.setText("₱0.00");
            return;
        }
        selectedNameLabel.setText(selectedItemName);
        selectedMetaLabel.setText(String.format("₱%,.2f each  •  %d in stock", selectedItemPrice, selectedItemStock));
        qtyValueLabel.setText(String.valueOf(orderQty));
        subtotalValueLabel.setText(String.format("₱%,.2f", selectedItemPrice * orderQty));
    }

    private void handlePlaceOrder() {
        if (selectedItemName == null) {
            toast.show("ERROR: Please select an available menu item first.");
            return;
        }
        String result = controller.placeOrder(selectedItemName, orderQty);
        toast.show(result);
        if (result.startsWith("SUCCESS")) {
            orderQty = 1;
            onDataChanged.run();
        }
    }

    private void handleCompleteOrder() {
        String result = controller.completeNextOrder();
        toast.show(result);
        if (result.startsWith("SUCCESS")) {
            onDataChanged.run();
            String[] receipt = controller.getLastServedReceipt();
            if (receipt != null && receipt.length >= 4) {
                ReceiptDialog.showReceipt(
                        this,
                        receipt[0],
                        receipt[1],
                        Integer.parseInt(receipt[2]),
                        receipt[3]
                );
            }
        }
    }

    private void handleUndo() {
        String result = controller.undoLastAction();
        toast.show(result);
        if (result.startsWith("UNDO SUCCESS")) {
            onDataChanged.run();
        }
    }

    public void refreshData() {
        Object[][] inventory = controller.getInventoryTableData();
        rebuildCategoryPills(inventory);
        rebuildMenuGrid(inventory);

        Object[][] rawQueue = controller.getOrderQueueTableData();
        queueBadgeLabel.setText(rawQueue.length + " Pending");

        if (rawQueue.length == 0) {
            queueCardLayout.show(queueContentHolder, "EMPTY");
        } else {
            Object[][] displayRows = new Object[rawQueue.length][5];
            for (int i = 0; i < rawQueue.length; i++) {
                displayRows[i][0] = rawQueue[i][0];
                displayRows[i][1] = rawQueue[i][1];
                displayRows[i][2] = rawQueue[i][2];
                displayRows[i][3] = "₱" + rawQueue[i][3];
                displayRows[i][4] = rawQueue[i][4];
            }
            tableModel.setDataVector(displayRows, COLUMNS);
            if (orderTable.getColumnCount() >= 5) {
                orderTable.getColumnModel().getColumn(0).setPreferredWidth(72);
                orderTable.getColumnModel().getColumn(2).setPreferredWidth(42);
                orderTable.getColumnModel().getColumn(4).setCellRenderer(new ModernComponents.StatusPillRenderer());
            }
            queueCardLayout.show(queueContentHolder, "TABLE");
        }
    }
}