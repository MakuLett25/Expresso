import controller.CoffeeShopController;

public class MainTest {
    public static void main(String[] args) {
        CoffeeShopController controller = new CoffeeShopController();

        System.out.println("=== 1. INITIAL SEEDED INVENTORY ===");
        printTable(controller.getInventoryTableData());

        System.out.println("\n=== 2. PLACING ORDERS (FIFO Queue + Stock Deduction + Undo Stack) ===");
        System.out.println(controller.placeOrder("Spanish Latte", 2));
        System.out.println(controller.placeOrder("Butter Croissant", 1));
        System.out.println("Active Queue:");
        printTable(controller.getOrderQueueTableData());

        System.out.println("\n=== 3. UNDO LAST ORDER (LIFO Stack Rollback) ===");
        System.out.println(controller.undoLastAction());
        System.out.println("Queue after Undo:");
        printTable(controller.getOrderQueueTableData());

        System.out.println("\n=== 4. COMPLETING NEXT ORDER & LOGGING EXPENSE (Doubly Linked List) ===");
        System.out.println(controller.completeNextOrder());
        System.out.println(controller.logExpense("Fresh Milk & Beans Restock", 120.00));

        System.out.println("\nTransactions (Newest First - Backward Traversal):");
        printTable(controller.getTransactionsNewestFirst());

        System.out.printf("\nTotal Sales: PHP %.2f | Total Expenses: PHP %.2f | Net Profit: PHP %.2f%n",
                controller.getTotalSales(), controller.getTotalExpenses(), controller.getNetProfit());
    }

    private static void printTable(Object[][] rows) {
        for (Object[] row : rows) {
            for (Object cell : row) {
                System.out.print(cell + " | ");
            }
            System.out.println();
        }
    }
}