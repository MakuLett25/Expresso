package structures;

import model.ActionRecord;

public class ActionStack {
    private ActionRecord[] stack;
    private int top;
    private int capacity;

    public ActionStack(int initialCapacity) {
        this.capacity = initialCapacity;
        this.stack = new ActionRecord[capacity];
        this.top = -1;
    }

    public ActionStack() {
        this(50); // Default history capacity
    }

    // O(1) amortized - Push new action onto the top of the stack
    public void push(ActionRecord record) {
        if (top == capacity - 1) {
            resize();
        }
        stack[++top] = record;
    }

    // O(1) - Pop most recent action for Undo
    public ActionRecord pop() {
        if (isEmpty()) {
            return null;
        }
        ActionRecord popped = stack[top];
        stack[top--] = null; // Prevent memory leak
        return popped;
    }

    // O(1) - Inspect last action without removing
    public ActionRecord peek() {
        return isEmpty() ? null : stack[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public int size() {
        return top + 1;
    }

    // O(n) - Doubles stack capacity if history exceeds initial size
    private void resize() {
        int newCapacity = capacity * 2;
        ActionRecord[] newStack = new ActionRecord[newCapacity];
        for (int i = 0; i <= top; i++) {
            newStack[i] = stack[i];
        }
        stack = newStack;
        capacity = newCapacity;
    }

    // O(n) - Returns history from newest (top) to oldest for UI log display
    public Object[][] toObjectArray() {
        Object[][] rows = new Object[size()][3];
        int row = 0;
        for (int i = top; i >= 0; i--) {
            rows[row][0] = stack[i].getActionType();
            rows[row][1] = stack[i].getReferenceId();
            rows[row][2] = stack[i].getPreviousValue();
            row++;
        }
        return rows;
    }
}