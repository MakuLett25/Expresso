package structures;

import model.Order;

public class OrderQueue {
    private static class Node {
        Order data;
        Node next;

        Node(Order data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public OrderQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    // O(1) - Add order to the back of the queue
    public void enqueue(Order order) {
        Node newNode = new Node(order);
        if (isEmpty()) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    // O(1) - Remove and return the oldest order at the front
    public Order dequeue() {
        if (isEmpty()) {
            return null;
        }
        Order removed = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return removed;
    }

    // O(1) - View front order without removing
    public Order peek() {
        return isEmpty() ? null : front.data;
    }

    // O(n) - Useful if an Undo action cancels a specific queued order by ID
    public boolean removeById(String orderId) {
        if (isEmpty()) return false;

        if (front.data.getOrderId().equals(orderId)) {
            dequeue();
            return true;
        }

        Node current = front;
        while (current.next != null) {
            if (current.next.data.getOrderId().equals(orderId)) {
                if (current.next == rear) {
                    rear = current;
                }
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // O(n) - Converts queue contents into a 2D array for Swing JTable
    public Object[][] toObjectArray() {
        Object[][] rows = new Object[size][5];
        Node current = front;
        int row = 0;
        while (current != null) {
            Order o = current.data;
            rows[row][0] = o.getOrderId();
            rows[row][1] = o.getItemName();
            rows[row][2] = o.getQuantity();
            rows[row][3] = String.format("%.2f", o.getTotalPrice());
            rows[row][4] = o.getStatus();
            current = current.next;
            row++;
        }
        return rows;
    }
}