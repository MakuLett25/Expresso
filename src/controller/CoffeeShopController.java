package controller;

import model.*;
import structures.*;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CoffeeShopController {
    private static final String DATA_DIR = "data";
    private static final String INVENTORY_CSV = DATA_DIR + File.separator + "inventory.csv";
    private static final String TRANSACTIONS_CSV = DATA_DIR + File.separator + "transactions.csv";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("MMM dd • hh:mm a");

    private final InventoryArray inventory;
    private final OrderQueue orderQueue;
    private final ActionStack undoStack;
    private final TransactionList transactions;

    private int orderCounter = 101;
    private int itemCounter = 1;
    private int txnCounter = 1;

    // Stores [orderId, itemName, qty, formattedTotal] for the digital receipt modal
    private String[] lastServedReceipt = null;

    public CoffeeShopController() {
        this.inventory = new InventoryArray(10);
        this.orderQueue = new OrderQueue();
        this.undoStack = new ActionStack(50);
        this.transactions = new TransactionList();

        boolean loadedInventory = loadInventoryFromCsv();
        loadTransactionsFromCsv();

        if (!loadedInventory) {
            seedInitialData();
            saveAllData();
        }
    }

    // Pre-loads sample items on first run (when data/inventory.csv does not yet exist)
    private void seedInitialData() {
        addInventoryItem("Spanish Latte", "Espresso", 145.00, 25, 5);
        addInventoryItem("Caramel Macchiato", "Espresso", 155.00, 20, 5);
        addInventoryItem("Iced Americano", "Espresso", 120.00, 30, 8);
        addInventoryItem("Matcha Latte", "Non-Coffee", 160.00, 15, 5);
        addInventoryItem("Butter Croissant", "Pastry", 95.00, 4, 5); // Low stock demo item

        // Clear initial seed actions so user starts with a clean undo stack
        while (!undoStack.isEmpty()) {
            undoStack.pop();
        }
    }

    // =========================================================
    // SCREEN 1: POINT-OF-SALE & ORDER QUEUE OPERATIONS
    // =========================================================

    public String placeOrder(String itemName, int quantity) {
        if (itemName == null || itemName.trim().isEmpty()) {
            return "ERROR: Please select a menu item.";
        }
        if (quantity <= 0) {
            return "ERROR: Quantity must be at least 1.";
        }

        InventoryItem item = inventory.searchByName(itemName);
        if (item == null) {
            return "ERROR: Item not found in inventory.";
        }
        if (item.getStockQty() < quantity) {
            return "ERROR: Insufficient stock for " + itemName + " (Available: " + item.getStockQty() + ").";
        }

        // 1. Deduct stock from Dynamic Array
        int previousStock = item.getStockQty();
        item.setStockQty(previousStock - quantity);

        // 2. Create Order and enqueue into FIFO Queue
        String orderId = "ORD-" + (orderCounter++);
        double totalPrice = item.getPrice() * quantity;
        Order newOrder = new Order(orderId, item.getName(), quantity, totalPrice, "PENDING");
        orderQueue.enqueue(newOrder);

        // 3. Push snapshot onto Undo Stack (Format: "itemId:prevStock:qtyOrdered")
        String snapshot = item.getItemId() + ":" + previousStock + ":" + quantity;
        undoStack.push(new ActionRecord("PLACE_ORDER", orderId, snapshot));

        saveInventoryToCsv();
        return "SUCCESS: Order " + orderId + " placed (" + item.getName() + " x" + quantity + ").";
    }

    public String completeNextOrder() {
        if (orderQueue.isEmpty()) {
            return "ERROR: No pending orders in the queue.";
        }

        // 1. Dequeue front order (FIFO)
        Order completed = orderQueue.dequeue();
        completed.setStatus("COMPLETED");

        // 2. Record sale in Doubly Linked List
        String txnId = "TXN-" + String.format("%03d", txnCounter++);
        String desc = completed.getOrderId() + " - " + completed.getItemName() + " x" + completed.getQuantity();
        Transaction sale = new Transaction(txnId, "SALE", desc, completed.getTotalPrice(), getCurrentTimestamp());
        transactions.insertLast(sale);

        // 3. Cache receipt details for the printable ReceiptDialog
        lastServedReceipt = new String[]{
                completed.getOrderId(),
                completed.getItemName(),
                String.valueOf(completed.getQuantity()),
                String.format("%,.2f", completed.getTotalPrice())
        };

        saveTransactionsToCsv();
        return "SUCCESS: Completed " + completed.getOrderId() + " (₱ " + String.format("%.2f", completed.getTotalPrice()) + ").";
    }

    public String[] getLastServedReceipt() {
        return lastServedReceipt;
    }

    // =========================================================
    // SCREEN 2: INVENTORY & MENU MANAGEMENT OPERATIONS
    // =========================================================

    public String addInventoryItem(String name, String category, double price, int stockQty, int reorderLevel) {
        if (name == null || name.trim().isEmpty()) {
            return "ERROR: Item name cannot be empty.";
        }
        if (category == null || category.trim().isEmpty()) {
            return "ERROR: Category cannot be empty.";
        }
        if (price < 0 || stockQty < 0 || reorderLevel < 0) {
            return "ERROR: Price, stock, and reorder level cannot be negative.";
        }
        if (inventory.searchByName(name.trim()) != null) {
            return "ERROR: An item named '" + name + "' already exists.";
        }

        String itemId = "ITM-" + String.format("%02d", itemCounter++);
        InventoryItem newItem = new InventoryItem(itemId, name.trim(), category.trim(), price, stockQty, reorderLevel);
        inventory.add(newItem);

        undoStack.push(new ActionRecord("ADD_ITEM", itemId, name.trim()));
        saveInventoryToCsv();
        return "SUCCESS: Added " + name.trim() + " (" + itemId + ").";
    }

    public String updateInventoryStock(String itemId, int newStockQty) {
        InventoryItem item = inventory.searchById(itemId);
        if (item == null) {
            return "ERROR: Item ID not found.";
        }
        if (newStockQty < 0) {
            return "ERROR: Stock quantity cannot be negative.";
        }

        int prevStock = item.getStockQty();
        inventory.updateStock(itemId, newStockQty);

        undoStack.push(new ActionRecord("UPDATE_STOCK", itemId, String.valueOf(prevStock)));
        saveInventoryToCsv();
        return "SUCCESS: Updated " + item.getName() + " stock to " + newStockQty + ".";
    }

    public String deleteInventoryItemByIndex(int index) {
        InventoryItem removed = inventory.remove(index);
        if (removed == null) {
            return "ERROR: Please select a valid item row to delete.";
        }

        // Push complete item snapshot + original index onto ActionStack for full Undo restore
        String snapshot = index + "|"
                + safeSnap(removed.getName()) + "|"
                + safeSnap(removed.getCategory()) + "|"
                + removed.getPrice() + "|"
                + removed.getStockQty() + "|"
                + removed.getReorderLevel();

        undoStack.push(new ActionRecord("DELETE_ITEM", removed.getItemId(), snapshot));
        saveInventoryToCsv();
        return "SUCCESS: Deleted " + removed.getName() + " (Press Ctrl+Z to undo).";
    }

    // Triggers custom O(n log n) Merge Sort inside InventoryArray
    public String sortInventory(String sortMode) {
        inventory.mergeSort(sortMode);
        saveInventoryToCsv();

        if ("PRICE_ASC".equals(sortMode))  return "SUCCESS: Sorted inventory by Price (Low → High) via Merge Sort.";
        if ("PRICE_DESC".equals(sortMode)) return "SUCCESS: Sorted inventory by Price (High → Low) via Merge Sort.";
        if ("STOCK_ASC".equals(sortMode))  return "SUCCESS: Sorted inventory by Stock (Low → High) via Merge Sort.";
        if ("NAME_ASC".equals(sortMode))   return "SUCCESS: Sorted inventory alphabetically (A → Z) via Merge Sort.";
        return "SUCCESS: Sorted inventory by Default ID via Merge Sort.";
    }

    public Object[][] searchInventory(String query) {
        Object[][] allItems = getInventoryTableData();
        if (query == null || query.trim().isEmpty()) {
            return allItems;
        }

        String q = query.trim().toLowerCase();

        // Pass 1: Count matches (plain array, zero java.util)
        int matchCount = 0;
        for (int i = 0; i < allItems.length; i++) {
            if (matchesQuery(allItems[i], q)) {
                matchCount++;
            }
        }

        // Pass 2: Collect matches
        Object[][] results = new Object[matchCount][6];
        int idx = 0;
        for (int i = 0; i < allItems.length; i++) {
            if (matchesQuery(allItems[i], q)) {
                results[idx++] = allItems[i];
            }
        }
        return results;
    }

    private boolean matchesQuery(Object[] row, String lowerQuery) {
        String id       = row[0].toString().toLowerCase();
        String name     = row[1].toString().toLowerCase();
        String category = row[2].toString().toLowerCase();
        return name.contains(lowerQuery) || category.contains(lowerQuery) || id.contains(lowerQuery);
    }

    // =========================================================
    // UNDO LAST ACTION (LIFO STACK — ORDERS, STOCK, ADD & DELETE)
    // =========================================================

    public String undoLastAction() {
        if (undoStack.isEmpty()) {
            return "ERROR: Nothing to undo.";
        }

        ActionRecord last = undoStack.pop();
        String type = last.getActionType();

        if ("PLACE_ORDER".equals(type)) {
            String orderId = last.getReferenceId();
            String[] parts = last.getPreviousValue().split(":");
            String itemId = parts[0];
            int restoredStock = Integer.parseInt(parts[1]);

            boolean removedFromQueue = orderQueue.removeById(orderId);
            if (!removedFromQueue) {
                return "ERROR: Cannot undo " + orderId + " because it was already completed.";
            }
            inventory.updateStock(itemId, restoredStock);
            saveInventoryToCsv();
            return "UNDO SUCCESS: Cancelled " + orderId + " and restored stock to " + restoredStock + ".";

        } else if ("UPDATE_STOCK".equals(type)) {
            String itemId = last.getReferenceId();
            int prevStock = Integer.parseInt(last.getPreviousValue());
            inventory.updateStock(itemId, prevStock);
            saveInventoryToCsv();
            return "UNDO SUCCESS: Reverted " + itemId + " stock back to " + prevStock + ".";

        } else if ("ADD_ITEM".equals(type)) {
            String itemId = last.getReferenceId();
            inventory.remove(itemId);
            saveInventoryToCsv();
            return "UNDO SUCCESS: Removed newly added item " + last.getPreviousValue() + ".";

        } else if ("DELETE_ITEM".equals(type)) {
            String itemId = last.getReferenceId();
            String[] p = last.getPreviousValue().split("\\|");
            int originalIndex = Integer.parseInt(p[0]);
            String name = p[1];
            String category = p[2];
            double price = Double.parseDouble(p[3]);
            int stock = Integer.parseInt(p[4]);
            int reorder = Integer.parseInt(p[5]);

            InventoryItem restored = new InventoryItem(itemId, name, category, price, stock, reorder);
            inventory.insertAt(originalIndex, restored);
            saveInventoryToCsv();
            return "UNDO SUCCESS: Restored deleted item '" + name + "' (" + itemId + ").";
        }

        return "ERROR: Unknown action type.";
    }

    // =========================================================
    // SCREEN 3: FINANCE & SALES LEDGER OPERATIONS
    // =========================================================

    public String logExpense(String description, double amount) {
        if (description == null || description.trim().isEmpty()) {
            return "ERROR: Expense description cannot be empty.";
        }
        if (amount <= 0) {
            return "ERROR: Expense amount must be greater than zero.";
        }

        String txnId = "TXN-" + String.format("%03d", txnCounter++);
        Transaction expense = new Transaction(txnId, "EXPENSE", description.trim(), amount, getCurrentTimestamp());
        transactions.insertLast(expense);

        saveTransactionsToCsv();
        return "SUCCESS: Logged expense '" + description.trim() + "' (₱ " + String.format("%.2f", amount) + ").";
    }

    public double getTotalSales() {
        Object[][] rows = transactions.traverseForwardToArray();
        double total = 0.0;
        for (int i = 0; i < rows.length; i++) {
            if ("SALE".equals(rows[i][1])) {
                total += Double.parseDouble(rows[i][3].toString());
            }
        }
        return total;
    }

    public double getTotalExpenses() {
        Object[][] rows = transactions.traverseForwardToArray();
        double total = 0.0;
        for (int i = 0; i < rows.length; i++) {
            if ("EXPENSE".equals(rows[i][1])) {
                total += Double.parseDouble(rows[i][3].toString());
            }
        }
        return total;
    }

    public double getNetProfit() {
        return transactions.calculateNetTotal();
    }

    // =========================================================
    // PURE java.io CSV PERSISTENCE (ZERO java.util)
    // =========================================================

    private void saveAllData() {
        saveInventoryToCsv();
        saveTransactionsToCsv();
    }

    private void saveInventoryToCsv() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();

        try (PrintWriter pw = new PrintWriter(new FileWriter(INVENTORY_CSV))) {
            pw.println("itemId,name,category,price,stockQty,reorderLevel");
            for (int i = 0; i < inventory.size(); i++) {
                InventoryItem item = inventory.get(i);
                pw.println(
                        safeCsv(item.getItemId()) + ","
                                + safeCsv(item.getName()) + ","
                                + safeCsv(item.getCategory()) + ","
                                + item.getPrice() + ","
                                + item.getStockQty() + ","
                                + item.getReorderLevel()
                );
            }
        } catch (IOException ignored) {
            // Keep app responsive even if disk is read-only
        }
    }

    private void saveTransactionsToCsv() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();

        try (PrintWriter pw = new PrintWriter(new FileWriter(TRANSACTIONS_CSV))) {
            pw.println("txnId,type,description,amount,timestamp");
            Object[][] rows = transactions.traverseForwardToArray();
            for (int i = 0; i < rows.length; i++) {
                pw.println(
                        safeCsv(rows[i][0].toString()) + ","
                                + safeCsv(rows[i][1].toString()) + ","
                                + safeCsv(rows[i][2].toString()) + ","
                                + rows[i][3].toString() + ","
                                + safeCsv(rows[i][4].toString())
                );
            }
        } catch (IOException ignored) {
        }
    }

    private boolean loadInventoryFromCsv() {
        File file = new File(INVENTORY_CSV);
        if (!file.exists()) return false;

        int maxIdNum = 0;
        int loadedCount = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 6) continue;

                String id = p[0].trim();
                String name = p[1].trim();
                String category = p[2].trim();
                double price = Double.parseDouble(p[3].trim());
                int stock = Integer.parseInt(p[4].trim());
                int reorder = Integer.parseInt(p[5].trim());

                inventory.add(new InventoryItem(id, name, category, price, stock, reorder));
                loadedCount++;

                int parsedNum = extractTrailingNumber(id);
                if (parsedNum > maxIdNum) maxIdNum = parsedNum;
            }
        } catch (Exception e) {
            return false;
        }

        if (maxIdNum >= itemCounter) {
            itemCounter = maxIdNum + 1;
        }
        return loadedCount > 0;
    }

    private void loadTransactionsFromCsv() {
        File file = new File(TRANSACTIONS_CSV);
        if (!file.exists()) return;

        int maxTxnNum = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", -1);
                if (p.length < 5) continue;

                String txnId = p[0].trim();
                String type = p[1].trim();
                String desc = p[2].trim();
                double amount = Double.parseDouble(p[3].trim());
                String timestamp = p[4].trim();

                transactions.insertLast(new Transaction(txnId, type, desc, amount, timestamp));

                int parsedNum = extractTrailingNumber(txnId);
                if (parsedNum > maxTxnNum) maxTxnNum = parsedNum;
            }
        } catch (Exception ignored) {
        }

        if (maxTxnNum >= txnCounter) {
            txnCounter = maxTxnNum + 1;
        }
    }

    private int extractTrailingNumber(String id) {
        int dash = id.lastIndexOf('-');
        if (dash < 0 || dash >= id.length() - 1) return 0;
        try {
            return Integer.parseInt(id.substring(dash + 1));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String safeCsv(String value) {
        if (value == null) return "";
        return value.replace(",", ";").replace("\r", "").replace("\n", " ").trim();
    }

    private String safeSnap(String value) {
        if (value == null) return "";
        return value.replace("|", "-").trim();
    }

    // =========================================================
    // GUI TABLE, DROPDOWN & LIVE DSA TELEMETRY PROVIDERS
    // =========================================================

    public Object[][] getOrderQueueTableData() {
        return orderQueue.toObjectArray();
    }

    public Object[][] getInventoryTableData() {
        return inventory.toObjectArray();
    }

    public Object[][] getTransactionsOldestFirst() {
        return transactions.traverseForwardToArray();
    }

    public Object[][] getTransactionsNewestFirst() {
        return transactions.traverseBackwardToArray();
    }

    public int getUndoStackSize() {
        return undoStack.size();
    }

    public String getUndoStackTopSummary() {
        ActionRecord top = undoStack.peek();
        if (top == null) return "TOP → empty";
        return "TOP: [" + top.getActionType() + "] " + top.getReferenceId();
    }

    public int getInventoryCapacity() {
        return inventory.getCapacity();
    }

    public String[] getMenuDropdownItems() {
        int count = inventory.size();
        String[] names = new String[count];
        for (int i = 0; i < count; i++) {
            names[i] = inventory.get(i).getName();
        }
        return names;
    }

    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(TIME_FMT);
    }
}