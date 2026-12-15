package model;

public class Order {
    private String orderId;
    private String itemName;
    private int quantity;
    private double totalPrice;
    private String status;

    public Order(String orderId, String itemName, int quantity, double totalPrice, String status) {
        this.orderId = orderId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public String getOrderId() { return orderId; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return orderId + " | " + itemName + " x" + quantity + " | PHP " + totalPrice + " [" + status + "]";
    }
}