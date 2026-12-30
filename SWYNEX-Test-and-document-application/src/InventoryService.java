import java.util.HashMap;
import java.util.Map;

public class InventoryService {
    private final Map<String, Integer> balances = new HashMap<>();

    private String key(String warehouse, String sku) {
        return warehouse + "|" + sku;
    }

    public synchronized void setOpeningBalance(String warehouse, String sku, int quantity) {
        if (warehouse == null || warehouse.isBlank() || sku == null || sku.isBlank() || quantity < 0)
            throw new IllegalArgumentException("Invalid opening balance");
        balances.put(key(warehouse, sku), quantity);
    }

    public synchronized int getBalance(String warehouse, String sku) {
        return balances.getOrDefault(key(warehouse, sku), 0);
    }

    public synchronized int apply(String movementId, String warehouse, String sku,
                                  String direction, int quantity) {
        if (movementId == null || movementId.isBlank() || warehouse == null || warehouse.isBlank()
                || sku == null || sku.isBlank())
            throw new IllegalArgumentException("Required field is missing");
        if (!"in".equals(direction) && !"out".equals(direction))
            throw new IllegalArgumentException("Direction must be in or out");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");

        int current = getBalance(warehouse, sku);
        if ("out".equals(direction) && quantity > current)
            throw new IllegalStateException("Insufficient stock");
        int updated = "in".equals(direction) ? current + quantity : current - quantity;
        balances.put(key(warehouse, sku), updated);
        return updated;
    }
}
