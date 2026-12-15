package model;

public class InventoryItem {
    private String itemId;
    private String name;
    private String category; // e.g., "Espresso", "Pastry", "Ingredient"
    private double price;
    private int stockQty;
    private int reorderLevel;

    public InventoryItem(String itemId, String name, String category, double price, int stockQty, int reorderLevel) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
    }

    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }
    public int getReorderLevel() { return reorderLevel; }

    public boolean isLowStock() {
        return stockQty <= reorderLevel;
    }

    @Override
    public String toString() {
        return itemId + " - " + name + " (" + category + ") | Stock: " + stockQty;
    }
}