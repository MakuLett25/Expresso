package structures;

import model.InventoryItem;

public class InventoryArray {
    private InventoryItem[] items;
    private int size;
    private int capacity;

    public InventoryArray(int initialCapacity) {
        this.capacity = initialCapacity;
        this.items = new InventoryItem[capacity];
        this.size = 0;
    }

    public InventoryArray() {
        this(10); // Default starting capacity
    }

    // O(1) amortized - Add item and double array size if full
    public void add(InventoryItem item) {
        if (size == capacity) {
            resize();
        }
        items[size++] = item;
    }

    // O(n) - Insert item at a specific index (used by ActionStack to restore deleted items)
    public void insertAt(int index, InventoryItem item) {
        if (size == capacity) {
            resize();
        }
        if (index < 0) index = 0;
        if (index > size) index = size;
        for (int j = size; j > index; j--) {
            items[j] = items[j - 1];
        }
        items[index] = item;
        size++;
    }

    // O(n) - Manual array expansion without java.util.Arrays
    private void resize() {
        int newCapacity = capacity * 2;
        InventoryItem[] newItems = new InventoryItem[newCapacity];
        for (int i = 0; i < size; i++) {
            newItems[i] = items[i];
        }
        items = newItems;
        capacity = newCapacity;
    }

    // O(1) - Access by index
    public InventoryItem get(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        return items[index];
    }

    // O(n) - Linear search by exact item name (case-insensitive)
    public InventoryItem searchByName(String name) {
        for (int i = 0; i < size; i++) {
            if (items[i].getName().equalsIgnoreCase(name)) {
                return items[i];
            }
        }
        return null;
    }

    // O(n) - Search by ID
    public InventoryItem searchById(String itemId) {
        for (int i = 0; i < size; i++) {
            if (items[i].getItemId().equalsIgnoreCase(itemId)) {
                return items[i];
            }
        }
        return null;
    }

    // O(n) - Update stock quantity directly
    public boolean updateStock(String itemId, int newStockQty) {
        InventoryItem item = searchById(itemId);
        if (item != null && newStockQty >= 0) {
            item.setStockQty(newStockQty);
            return true;
        }
        return false;
    }

    // O(n) - Remove item by ID and shift remaining elements left
    public boolean remove(String itemId) {
        for (int i = 0; i < size; i++) {
            if (items[i].getItemId().equalsIgnoreCase(itemId)) {
                for (int j = i; j < size - 1; j++) {
                    items[j] = items[j + 1];
                }
                items[--size] = null;
                return true;
            }
        }
        return false;
    }

    // O(n) - Remove item by index and shift remaining elements left
    public InventoryItem remove(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        InventoryItem removed = items[index];
        for (int j = index; j < size - 1; j++) {
            items[j] = items[j + 1];
        }
        items[--size] = null;
        return removed;
    }

    // =========================================================
    // CUSTOM O(n log n) MERGE SORT (ZERO java.util.Arrays)
    // Modes: "DEFAULT" (ID), "PRICE_ASC", "PRICE_DESC", "STOCK_ASC", "NAME_ASC"
    // =========================================================

    public void mergeSort(String sortMode) {
        if (size <= 1) return;
        InventoryItem[] temp = new InventoryItem[size];
        mergeSortRecursive(0, size - 1, temp, sortMode);
    }

    private void mergeSortRecursive(int left, int right, InventoryItem[] temp, String sortMode) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        mergeSortRecursive(left, mid, temp, sortMode);
        mergeSortRecursive(mid + 1, right, temp, sortMode);
        merge(left, mid, right, temp, sortMode);
    }

    private void merge(int left, int mid, int right, InventoryItem[] temp, String sortMode) {
        for (int i = left; i <= right; i++) {
            temp[i] = items[i];
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (compareItems(temp[i], temp[j], sortMode) <= 0) {
                items[k++] = temp[i++];
            } else {
                items[k++] = temp[j++];
            }
        }

        while (i <= mid) {
            items[k++] = temp[i++];
        }
    }

    private int compareItems(InventoryItem a, InventoryItem b, String sortMode) {
        if ("PRICE_ASC".equals(sortMode)) {
            return Double.compare(a.getPrice(), b.getPrice());
        } else if ("PRICE_DESC".equals(sortMode)) {
            return Double.compare(b.getPrice(), a.getPrice());
        } else if ("STOCK_ASC".equals(sortMode)) {
            return Integer.compare(a.getStockQty(), b.getStockQty());
        } else if ("NAME_ASC".equals(sortMode)) {
            return a.getName().compareToIgnoreCase(b.getName());
        }
        return a.getItemId().compareToIgnoreCase(b.getItemId());
    }

    public int size() {
        return size;
    }

    public int getCapacity() {
        return capacity;
    }

    // O(n) - Formats inventory data for Swing JTable (6 columns)
    public Object[][] toObjectArray() {
        Object[][] rows = new Object[size][6];
        for (int i = 0; i < size; i++) {
            InventoryItem item = items[i];
            rows[i][0] = item.getItemId();
            rows[i][1] = item.getName();
            rows[i][2] = item.getCategory();
            rows[i][3] = String.format("%.2f", item.getPrice());
            rows[i][4] = item.getStockQty();
            rows[i][5] = item.getStockQty() == 0 ? "SOLD OUT" : (item.isLowStock() ? "LOW STOCK" : "OK");
        }
        return rows;
    }
}