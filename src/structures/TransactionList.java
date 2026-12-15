package structures;

import model.Transaction;

public class TransactionList {
    private static class DoublyNode {
        Transaction data;
        DoublyNode prev;
        DoublyNode next;

        DoublyNode(Transaction data) {
            this.data = data;
            this.prev = null;
            this.next = null;
        }
    }

    private DoublyNode head;
    private DoublyNode tail;
    private int size;

    public TransactionList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    // O(1) - Append transaction to the end of the list
    public void insertLast(Transaction transaction) {
        DoublyNode newNode = new DoublyNode(transaction);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        size++;
    }

    // O(n) - Remove a transaction by ID (useful for Undo)
    public boolean deleteById(String transactionId) {
        DoublyNode current = head;
        while (current != null) {
            if (current.data.getTransactionId().equalsIgnoreCase(transactionId)) {
                if (current == head && current == tail) {
                    head = tail = null;
                } else if (current == head) {
                    head = head.next;
                    head.prev = null;
                } else if (current == tail) {
                    tail = tail.prev;
                    tail.next = null;
                } else {
                    current.prev.next = current.next;
                    current.next.prev = current.prev;
                }
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // O(n) - Calculate net revenue (SALES minus EXPENSES)
    public double calculateNetTotal() {
        double net = 0.0;
        DoublyNode current = head;
        while (current != null) {
            if ("SALE".equalsIgnoreCase(current.data.getType())) {
                net += current.data.getAmount();
            } else if ("EXPENSE".equalsIgnoreCase(current.data.getType())) {
                net -= current.data.getAmount();
            }
            current = current.next;
        }
        return net;
    }

    public int size() {
        return size;
    }

    // O(n) - Oldest to Newest for Swing JTable
    public Object[][] traverseForwardToArray() {
        Object[][] rows = new Object[size][5];
        DoublyNode current = head;
        int row = 0;
        while (current != null) {
            Transaction t = current.data;
            rows[row][0] = t.getTransactionId();
            rows[row][1] = t.getType();
            rows[row][2] = t.getDescription();
            rows[row][3] = String.format("%.2f", t.getAmount());
            rows[row][4] = t.getTimestamp();
            current = current.next;
            row++;
        }
        return rows;
    }

    // O(n) - Newest to Oldest (Bidirectional advantage of Doubly Linked List)
    public Object[][] traverseBackwardToArray() {
        Object[][] rows = new Object[size][5];
        DoublyNode current = tail;
        int row = 0;
        while (current != null) {
            Transaction t = current.data;
            rows[row][0] = t.getTransactionId();
            rows[row][1] = t.getType();
            rows[row][2] = t.getDescription();
            rows[row][3] = String.format("%.2f", t.getAmount());
            rows[row][4] = t.getTimestamp();
            current = current.prev;
            row++;
        }
        return rows;
    }
}