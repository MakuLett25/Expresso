package model;

public class Transaction {
    private String transactionId;
    private String type; // "SALE" or "EXPENSE"
    private String description;
    private double amount;
    private String timestamp;

    public Transaction(String transactionId, String type, String description, double amount, String timestamp) {
        this.transactionId = transactionId;
        this.type = type;
        this.description = description;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public String getTransactionId() { return transactionId; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return transactionId + " | " + type + " | " + description + " | PHP " + amount + " | " + timestamp;
    }
}