public class InventoryAppTest {
    private static int passed = 0;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }
    private static void expect(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); } catch (Throwable t) {
            if (type.isInstance(t)) { passed++; return; }
            throw new AssertionError("Expected " + type.getSimpleName() + " but got " + t, t);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
    public static void main(String[] args) {
        InventoryApp.InventoryService s = new InventoryApp.InventoryService();
        s.add(new InventoryApp.Product("A1", "Adapter", 10, 500));
        s.sell("A1", 3);
        check(s.find("A1").quantity() == 7, "sale updates stock");
        s.receive("A1", 2);
        check(s.find("A1").quantity() == 9, "receipt updates stock");
        check(s.inventoryValuePaise() == 4500, "inventory valuation");
        check(s.lowStock(9).size() == 1, "low-stock filter");
        expect(IllegalStateException.class, () -> s.sell("A1", 10));
        expect(IllegalArgumentException.class, () -> s.add(new InventoryApp.Product("A1", "Duplicate", 1, 1)));
        expect(IllegalArgumentException.class, () -> s.receive("A1", 0));
        expect(java.util.NoSuchElementException.class, () -> s.find("missing"));
        System.out.println("Java InventoryApp tests passed: " + passed + "/8");
    }
}
