package ui;

import controller.CoffeeShopController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;

public class MainFrame extends JFrame {
    private final CoffeeShopController controller;
    private final ToastNotification toast;

    private final PosPanel posPanel;
    private final InventoryPanel inventoryPanel;
    private final FinancePanel financePanel;

    private CardLayout cardLayout;
    private JPanel cardContainer;

    private JLabel pageTitleLabel;
    private JLabel pageSubtitleLabel;
    private JLabel statusBarLabel;

    private ModernComponents.RoundedButton posNavBtn;
    private ModernComponents.RoundedButton invNavBtn;
    private ModernComponents.RoundedButton finNavBtn;
    private ModernComponents.RoundedButton dsaToggleBtn;
    private ModernComponents.RoundedButton themeToggleBtn;

    // Collapsible DSA Inspector Drawer Telemetry
    private JPanel dsaDrawer;
    private JLabel queueMetaLabel;
    private JLabel queueChainLabel;
    private JLabel stackMetaLabel;
    private JLabel stackTopLabel;
    private JLabel arrayMetaLabel;
    private JLabel listMetaLabel;
    private JLabel listPointersLabel;

    // Persistent View State Across Theme Switches
    private String activeScreen = "POS";
    private boolean dsaDrawerVisible = false;

    public MainFrame() {
        this.controller = new CoffeeShopController();

        setTitle("Espresso — Coffee Shop Management System");
        setSize(1240, 760);
        setMinimumSize(new Dimension(1040, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setIconImage(EspressoLogo.createWindowIcon(64));

        this.toast = new ToastNotification(this);

        this.posPanel = new PosPanel(controller, this::refreshAllViews, toast);
        this.inventoryPanel = new InventoryPanel(controller, this::refreshAllViews, toast);
        this.financePanel = new FinancePanel(controller, this::refreshAllViews, toast);

        // Global Ctrl+Z (Windows/Linux) or Cmd+Z (macOS) Undo Shortcut
        int shortcutMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        getRootPane().registerKeyboardAction(
                e -> triggerGlobalUndo(),
                KeyStroke.getKeyStroke(KeyEvent.VK_Z, shortcutMask),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        buildFrameLayout();
    }

    private void triggerGlobalUndo() {
        String res = controller.undoLastAction();
        toast.show(res);
        if (res.startsWith("UNDO SUCCESS")) {
            refreshAllViews();
        }
    }

    private void buildFrameLayout() {
        Container content = getContentPane();
        content.removeAll();
        content.setLayout(new BorderLayout());
        content.setBackground(Theme.CANVAS_CREAM);

        // 1. Left Sidebar
        JPanel sidebar = buildSidebar();

        // 2. Center Workspace (Header + Screens + Optional Right DSA Drawer)
        JPanel rightWorkspace = new JPanel(new BorderLayout());
        rightWorkspace.setBackground(Theme.CANVAS_CREAM);

        JPanel topBar = buildTopBar();

        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.setOpaque(false);
        cardContainer.add(posPanel, "POS");
        cardContainer.add(inventoryPanel, "INVENTORY");
        cardContainer.add(financePanel, "FINANCE");

        dsaDrawer = buildDsaInspectorDrawer();
        dsaDrawer.setVisible(dsaDrawerVisible);

        JPanel bodySplit = new JPanel(new BorderLayout());
        bodySplit.setOpaque(false);
        bodySplit.add(cardContainer, BorderLayout.CENTER);
        bodySplit.add(dsaDrawer, BorderLayout.EAST);

        rightWorkspace.add(topBar, BorderLayout.NORTH);
        rightWorkspace.add(bodySplit, BorderLayout.CENTER);

        // 3. Bottom Live Status Bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Theme.SIDEBAR_LATTE);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_TAN),
                new EmptyBorder(7, 20, 7, 20)
        ));

        statusBarLabel = new JLabel("Ready");
        statusBarLabel.setFont(Theme.uiBold(12f));
        statusBarLabel.setForeground(Theme.ESPRESSO_DARK);

        JLabel engineBadge = new JLabel("Ctrl+Z: Undo  •  Auto-Saved CSV  •  Zero java.util");
        engineBadge.setFont(Theme.uiRegular(11f));
        engineBadge.setForeground(Theme.TEXT_MUTED);

        statusBar.add(statusBarLabel, BorderLayout.WEST);
        statusBar.add(engineBadge, BorderLayout.EAST);

        content.add(sidebar, BorderLayout.WEST);
        content.add(rightWorkspace, BorderLayout.CENTER);
        content.add(statusBar, BorderLayout.SOUTH);

        restoreActiveScreen();
        content.revalidate();
        content.repaint();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_LATTE);
        sidebar.setPreferredSize(new Dimension(238, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER_TAN));

        // Brand Header Block (Animated Logo + Title Lockup)
        Color brandBg = Theme.isDarkRoast ? new Color(24, 18, 14) : new Color(92, 68, 49);
        JPanel brandBox = new JPanel(new BorderLayout(11, 0));
        brandBox.setBackground(brandBg);
        brandBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_TAN),
                new EmptyBorder(16, 16, 16, 14)
        ));

        EspressoLogo logoMark = new EspressoLogo(42, true);

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel brandTitle = new JLabel("ESPRESSO");
        brandTitle.setFont(Theme.FONT_BRAND);
        brandTitle.setForeground(new Color(245, 236, 226));

        JLabel brandSub = new JLabel("POS & OPERATIONS");
        brandSub.setFont(Theme.uiBold(10f));
        brandSub.setForeground(new Color(214, 198, 182));

        brandText.add(Box.createVerticalGlue());
        brandText.add(brandTitle);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(brandSub);
        brandText.add(Box.createVerticalGlue());

        brandBox.add(logoMark, BorderLayout.WEST);
        brandBox.add(brandText, BorderLayout.CENTER);

        // Navigation Links
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(22, 16, 16, 16));

        JLabel menuHeading = new JLabel("OPERATIONS");
        menuHeading.setFont(Theme.uiBold(10f));
        menuHeading.setForeground(Theme.TEXT_MUTED);
        menuHeading.setBorder(new EmptyBorder(0, 10, 8, 0));
        menuHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        posNavBtn = createNavPill("POS & Queue", ModernComponents.VectorIcon.Type.POS);
        posNavBtn.addActionListener(e -> switchScreen("POS"));

        invNavBtn = createNavPill("Inventory", ModernComponents.VectorIcon.Type.INVENTORY);
        invNavBtn.addActionListener(e -> switchScreen("INVENTORY"));

        finNavBtn = createNavPill("Finance", ModernComponents.VectorIcon.Type.FINANCE);
        finNavBtn.addActionListener(e -> switchScreen("FINANCE"));

        navList.add(menuHeading);
        navList.add(posNavBtn);
        navList.add(Box.createVerticalStrut(8));
        navList.add(invNavBtn);
        navList.add(Box.createVerticalStrut(8));
        navList.add(finNavBtn);
        navList.add(Box.createVerticalGlue());

        // Bottom Controls: DSA Inspector + Light/Dark Roast Theme Switcher
        JPanel bottomControls = new JPanel();
        bottomControls.setLayout(new BoxLayout(bottomControls, BoxLayout.Y_AXIS));
        bottomControls.setOpaque(false);
        bottomControls.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_TAN),
                new EmptyBorder(14, 16, 18, 16)
        ));

        JLabel toolsHeading = new JLabel("WORKSPACE");
        toolsHeading.setFont(Theme.uiBold(10f));
        toolsHeading.setForeground(Theme.TEXT_MUTED);
        toolsHeading.setBorder(new EmptyBorder(0, 8, 8, 0));
        toolsHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        dsaToggleBtn = new ModernComponents.RoundedButton(
                "  DSA Inspector",
                dsaDrawerVisible ? Theme.ROAST_MEDIUM : Theme.CARD_IVORY,
                dsaDrawerVisible ? Theme.CANVAS_CREAM : Theme.ESPRESSO_DARK,
                14
        );
        dsaToggleBtn.setIcon(new ModernComponents.VectorIcon(
                ModernComponents.VectorIcon.Type.LAYERS,
                dsaDrawerVisible ? Theme.CANVAS_CREAM : Theme.ESPRESSO_DARK, 16));
        dsaToggleBtn.setHorizontalAlignment(SwingConstants.LEFT);
        dsaToggleBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        dsaToggleBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        dsaToggleBtn.addActionListener(e -> toggleDsaDrawer());

        String roastLabel = Theme.isDarkRoast ? "  Light Roast" : "  Dark Roast";
        ModernComponents.VectorIcon.Type roastIcon = Theme.isDarkRoast
                ? ModernComponents.VectorIcon.Type.SUN
                : ModernComponents.VectorIcon.Type.MOON;

        themeToggleBtn = new ModernComponents.RoundedButton(
                roastLabel, Theme.CARD_IVORY, Theme.ESPRESSO_DARK, 14);
        themeToggleBtn.setIcon(new ModernComponents.VectorIcon(roastIcon, Theme.CARAMEL_ACCENT, 16));
        themeToggleBtn.setHorizontalAlignment(SwingConstants.LEFT);
        themeToggleBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        themeToggleBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        themeToggleBtn.addActionListener(e -> toggleRoastTheme());

        bottomControls.add(toolsHeading);
        bottomControls.add(dsaToggleBtn);
        bottomControls.add(Box.createVerticalStrut(8));
        bottomControls.add(themeToggleBtn);

        sidebar.add(brandBox, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(bottomControls, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.CANVAS_CREAM);
        topBar.setBorder(new EmptyBorder(18, 24, 6, 24));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        pageTitleLabel = new JLabel("Point of Sale & Queue");
        pageTitleLabel.setFont(Theme.FONT_PAGE_TITLE);
        pageTitleLabel.setForeground(Theme.ESPRESSO_DARK);

        pageSubtitleLabel = new JLabel("Tap menu tiles to ring up orders and serve in FIFO sequence.");
        pageSubtitleLabel.setFont(Theme.FONT_SUBTITLE);
        pageSubtitleLabel.setForeground(Theme.TEXT_MUTED);

        titleStack.add(pageTitleLabel);
        titleStack.add(pageSubtitleLabel);

        JPanel rightAnchor = new JPanel(new GridBagLayout());
        rightAnchor.setOpaque(false);

        ModernComponents.RoundedPanel stationBadge = new ModernComponents.RoundedPanel(
                20, Theme.CARD_IVORY, Theme.BORDER_TAN);
        stationBadge.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 6));
        stationBadge.setBorder(new EmptyBorder(0, 6, 0, 6));

        JLabel dot = new JLabel("●");
        dot.setFont(Theme.uiRegular(11f));
        dot.setForeground(Theme.SAGE_TEXT);

        String shiftName = Theme.isDarkRoast ? "Evening Shift" : "Morning Shift";
        JLabel stationText = new JLabel("Counter 01  •  " + shiftName);
        stationText.setFont(Theme.uiBold(12f));
        stationText.setForeground(Theme.ESPRESSO_DARK);

        stationBadge.add(dot);
        stationBadge.add(stationText);
        rightAnchor.add(stationBadge);

        topBar.add(titleStack, BorderLayout.WEST);
        topBar.add(rightAnchor, BorderLayout.EAST);
        return topBar;
    }

    private JPanel buildDsaInspectorDrawer() {
        JPanel drawer = new JPanel();
        drawer.setLayout(new BoxLayout(drawer, BoxLayout.Y_AXIS));
        drawer.setBackground(Theme.SIDEBAR_LATTE);
        drawer.setPreferredSize(new Dimension(260, 0));
        drawer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 0, 0, Theme.BORDER_TAN),
                new EmptyBorder(16, 14, 16, 14)
        ));

        JLabel title = new JLabel("Live DSA Inspector");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.ESPRESSO_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Real-time custom structure telemetry");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 1. OrderQueue Card
        queueMetaLabel = new JLabel("Pending Nodes: 0  |  FIFO");
        queueChainLabel = new JLabel("FRONT → null");
        JPanel queueCard = buildDsaCard("1. OrderQueue (Linked FIFO)", queueMetaLabel, queueChainLabel);

        // 2. ActionStack Card with Live Depth, Top Peek & Undo Trigger
        stackMetaLabel = new JLabel("Depth: 0  |  LIFO (Ctrl+Z)");
        stackTopLabel = new JLabel("TOP → empty");
        JPanel stackCard = buildDsaCard("2. ActionStack (Array LIFO)", stackMetaLabel, stackTopLabel);

        ModernComponents.RoundedButton popBtn = new ModernComponents.RoundedButton(
                "Pop & Undo Last", Theme.RUST_PILL_BG, Theme.RUST_TEXT, 10);
        popBtn.setFont(Theme.uiBold(12f));
        popBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        popBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        popBtn.addActionListener(e -> triggerGlobalUndo());
        stackCard.add(Box.createVerticalStrut(8));
        stackCard.add(popBtn);

        // 3. InventoryArray Card (Shows Live Size / Capacity + Merge Sort)
        arrayMetaLabel = new JLabel("Size: 0 / Cap: 10");
        JLabel arrayDesc = new JLabel("<html><body style='width:168px'>Auto-doubles capacity &amp; O(n log n) Merge Sort</body></html>");
        JPanel arrayCard = buildDsaCard("3. InventoryArray (Dynamic)", arrayMetaLabel, arrayDesc);

        // 4. TransactionList Card
        listMetaLabel = new JLabel("Total Nodes: 0  |  Doubly Linked");
        listPointersLabel = new JLabel("HEAD ⇄ TAIL: empty");
        JPanel listCard = buildDsaCard("4. TransactionList (Doubly Linked)", listMetaLabel, listPointersLabel);

        drawer.add(title);
        drawer.add(Box.createVerticalStrut(2));
        drawer.add(sub);
        drawer.add(Box.createVerticalStrut(14));
        drawer.add(queueCard);
        drawer.add(Box.createVerticalStrut(10));
        drawer.add(stackCard);
        drawer.add(Box.createVerticalStrut(10));
        drawer.add(arrayCard);
        drawer.add(Box.createVerticalStrut(10));
        drawer.add(listCard);
        drawer.add(Box.createVerticalGlue());

        return drawer;
    }

    private JPanel buildDsaCard(String heading, JLabel metaLbl, JLabel detailLbl) {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(12, Theme.CARD_IVORY, Theme.BORDER_TAN);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(11, 13, 11, 13));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

        JLabel h = new JLabel(heading);
        h.setFont(Theme.uiBold(12f));
        h.setForeground(Theme.ESPRESSO_DARK);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);

        metaLbl.setFont(Theme.uiBold(11f));
        metaLbl.setForeground(Theme.CARAMEL_ACCENT);
        metaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailLbl.setFont(Theme.mono(11f, false));
        detailLbl.setForeground(Theme.TEXT_MUTED);
        detailLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(h);
        card.add(Box.createVerticalStrut(4));
        card.add(metaLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(detailLbl);
        return card;
    }

    private ModernComponents.RoundedButton createNavPill(String text, ModernComponents.VectorIcon.Type iconType) {
        ModernComponents.RoundedButton btn = new ModernComponents.RoundedButton(
                "  " + text, Theme.SIDEBAR_LATTE, Theme.ESPRESSO_DARK, 22);
        btn.setIcon(new ModernComponents.VectorIcon(iconType, Theme.ESPRESSO_DARK, 18));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void switchScreen(String screenKey) {
        this.activeScreen = screenKey;
        restoreActiveScreen();
    }

    private void restoreActiveScreen() {
        ModernComponents.RoundedButton activeBtn;
        if ("INVENTORY".equals(activeScreen)) {
            activeBtn = invNavBtn;
            pageTitleLabel.setText("Inventory & Menu");
            pageSubtitleLabel.setText("Manage catalog items, quick-restock levels, and Merge Sort views.");
        } else if ("FINANCE".equals(activeScreen)) {
            activeBtn = finNavBtn;
            pageTitleLabel.setText("Finance & Sales");
            pageSubtitleLabel.setText("Monitor revenue margin, log expenses, and traverse ledger history.");
        } else {
            activeBtn = posNavBtn;
            pageTitleLabel.setText("Point of Sale & Queue");
            pageSubtitleLabel.setText("Tap menu tiles to ring up orders and serve in FIFO sequence.");
        }

        cardLayout.show(cardContainer, activeScreen);

        ModernComponents.RoundedButton[] navs = {posNavBtn, invNavBtn, finNavBtn};
        ModernComponents.VectorIcon.Type[] icons = {
                ModernComponents.VectorIcon.Type.POS,
                ModernComponents.VectorIcon.Type.INVENTORY,
                ModernComponents.VectorIcon.Type.FINANCE
        };

        for (int i = 0; i < navs.length; i++) {
            if (navs[i] == activeBtn) {
                navs[i].setColors(Theme.ROAST_MEDIUM, Theme.CANVAS_CREAM);
                navs[i].setIcon(new ModernComponents.VectorIcon(icons[i], Theme.CANVAS_CREAM, 18));
            } else {
                navs[i].setColors(Theme.SIDEBAR_LATTE, Theme.ESPRESSO_DARK);
                navs[i].setIcon(new ModernComponents.VectorIcon(icons[i], Theme.ESPRESSO_DARK, 18));
            }
        }
        refreshAllViews();
    }

    private void toggleDsaDrawer() {
        dsaDrawerVisible = !dsaDrawerVisible;
        dsaDrawer.setVisible(dsaDrawerVisible);
        dsaToggleBtn.setColors(
                dsaDrawerVisible ? Theme.ROAST_MEDIUM : Theme.CARD_IVORY,
                dsaDrawerVisible ? Theme.CANVAS_CREAM : Theme.ESPRESSO_DARK
        );
        dsaToggleBtn.setIcon(new ModernComponents.VectorIcon(
                ModernComponents.VectorIcon.Type.LAYERS,
                dsaDrawerVisible ? Theme.CANVAS_CREAM : Theme.ESPRESSO_DARK, 16));
        refreshAllViews();
    }

    private void toggleRoastTheme() {
        Theme.setDarkRoast(!Theme.isDarkRoast);
        posPanel.rebuildUI();
        inventoryPanel.rebuildUI();
        financePanel.rebuildUI();
        buildFrameLayout();

        toast.show(Theme.isDarkRoast
                ? "SUCCESS: Switched to Dark Roast (Evening Shift)."
                : "SUCCESS: Switched to Light Roast (Morning Shift).");
    }

    private void refreshAllViews() {
        posPanel.refreshData();
        inventoryPanel.refreshData();
        financePanel.refreshData();

        Object[][] queue = controller.getOrderQueueTableData();
        Object[][] inv = controller.getInventoryTableData();
        Object[][] txns = controller.getTransactionsOldestFirst();
        double netProfit = controller.getNetProfit();

        statusBarLabel.setText(String.format(
                "Queue: %d Pending   •   Catalog: %d Items   •   Net Profit: ₱%,.2f",
                queue.length, inv.length, netProfit
        ));

        // Update Live DSA Inspector Telemetry
        if (queueMetaLabel != null) {
            queueMetaLabel.setText("Pending Nodes: " + queue.length + "  |  FIFO");
            if (queue.length == 0) {
                queueChainLabel.setText("FRONT → null");
            } else {
                String frontId = queue[0][0].toString();
                String rearId = queue[queue.length - 1][0].toString();
                queueChainLabel.setText(queue.length == 1
                        ? "FRONT/REAR: [" + frontId + "]"
                        : "FRONT [" + frontId + "] → ... → REAR [" + rearId + "]");
            }

            stackMetaLabel.setText("Depth: " + controller.getUndoStackSize() + "  |  LIFO (Ctrl+Z)");
            stackTopLabel.setText(controller.getUndoStackTopSummary());

            int lowStock = 0;
            for (int i = 0; i < inv.length; i++) {
                String st = inv[i][5].toString();
                if ("LOW STOCK".equalsIgnoreCase(st) || "SOLD OUT".equalsIgnoreCase(st)) lowStock++;
            }
            arrayMetaLabel.setText("Size: " + inv.length + " / Cap: " + controller.getInventoryCapacity() + "  |  Low: " + lowStock);

            listMetaLabel.setText("Total Nodes: " + txns.length + "  |  Doubly Linked");
            if (txns.length == 0) {
                listPointersLabel.setText("HEAD ⇄ TAIL: empty");
            } else {
                String headId = txns[0][0].toString();
                String tailId = txns[txns.length - 1][0].toString();
                listPointersLabel.setText("HEAD [" + headId + "] ⇄ TAIL [" + tailId + "]");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}