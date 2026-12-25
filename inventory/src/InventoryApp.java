import java.util.*;

/** Small inventory domain model and in-memory service. */
public class InventoryApp {
    public static final class Product {
        private final String sku;
        private final String name;
        private int quantity;
        private final long unitPricePaise;

        public Product(String sku, String name, int quantity, long unitPricePaise) {
            if (sku == null || sku.isBlank()) throw new IllegalArgumentException("SKU is required");
            if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
            if (quantity < 0 || unitPricePaise < 0) throw new IllegalArgumentException("Quantity and price must be non-negative");
            this.sku = sku; this.name = name; this.quantity = quantity; this.unitPricePaise = unitPricePaise;
        }
        public String sku() { return sku; }
        public String name() { return name; }
        public int quantity() { return quantity; }
        public long unitPricePaise() { return unitPricePaise; }
        private void adjust(int delta) {
            if (quantity + delta < 0) throw new IllegalStateException("Insufficient stock");
            quantity += delta;
        }
    }

    public static final class InventoryService {
        private final Map<String, Product> products = new LinkedHashMap<>();
        public void add(Product product) {
            Objects.requireNonNull(product, "product");
            if (products.containsKey(product.sku())) throw new IllegalArgumentException("Duplicate SKU: " + product.sku());
            products.put(product.sku(), product);
        }
        public Product find(String sku) {
            Product p = products.get(sku);
            if (p == null) throw new NoSuchElementException("Unknown SKU: " + sku);
            return p;
        }
        public void receive(String sku, int quantity) {
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
            find(sku).adjust(quantity);
        }
        public void sell(String sku, int quantity) {
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
            find(sku).adjust(-quantity);
        }
        public List<Product> lowStock(int threshold) {
            if (threshold < 0) throw new IllegalArgumentException("Threshold cannot be negative");
            return products.values().stream().filter(p -> p.quantity() <= threshold).toList();
        }
        public long inventoryValuePaise() {
            return products.values().stream().mapToLong(p -> (long) p.quantity() * p.unitPricePaise()).sum();
        }
    }

    public static void main(String[] args) {
        InventoryService inventory = new InventoryService();
        inventory.add(new Product("KB-01", "Keyboard", 12, 149900));
        inventory.add(new Product("MS-02", "Mouse", 4, 79900));
        inventory.sell("KB-01", 2);
        System.out.println("Low-stock products: " + inventory.lowStock(5).stream().map(Product::name).toList());
        System.out.println("Inventory value (paise): " + inventory.inventoryValuePaise());
    }
}
