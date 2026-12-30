import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class InventoryServiceTest {
    private static int passed = 0;

    private static void check(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS: " + name);
            passed++;
        } catch (Throwable ex) {
            System.out.println("FAIL: " + name + " -> " + ex.getMessage());
            throw ex;
        }
    }

    public static void main(String[] args) throws Exception {
        check("normal inbound and outbound movements", () -> {
            InventoryService service = new InventoryService();
            service.setOpeningBalance("WH-A", "SKU-001", 10);
            service.apply("M1", "WH-A", "SKU-001", "in", 5);
            service.apply("M2", "WH-A", "SKU-001", "out", 3);
            if (service.getBalance("WH-A", "SKU-001") != 12) throw new AssertionError("Expected 12");
        });

        check("invalid outbound does not make stock negative", () -> {
            InventoryService service = new InventoryService();
            service.setOpeningBalance("WH-A", "SKU-002", 4);
            try {
                service.apply("M3", "WH-A", "SKU-002", "out", 5);
                throw new AssertionError("Expected insufficient-stock rejection");
            } catch (IllegalStateException expected) {
                if (service.getBalance("WH-A", "SKU-002") != 4) throw new AssertionError("Balance changed");
            }
        });

        check("missing input and invalid quantity are rejected", () -> {
            InventoryService service = new InventoryService();
            try { service.apply("", "WH-A", "SKU-003", "in", 2); throw new AssertionError("Missing ID accepted"); }
            catch (IllegalArgumentException expected) { }
            try { service.apply("M4", "WH-A", "SKU-003", "in", 0); throw new AssertionError("Zero accepted"); }
            catch (IllegalArgumentException expected) { }
        });

        check("concurrent outbound movements are atomic", () -> {
            InventoryService service = new InventoryService();
            service.setOpeningBalance("WH-A", "SKU-004", 100);
            int workers = 20;
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(workers);
            List<Thread> threads = new ArrayList<>();
            for (int i = 0; i < workers; i++) {
                final int id = i;
                Thread t = new Thread(() -> {
                    try {
                        start.await();
                        service.apply("C" + id, "WH-A", "SKU-004", "out", 4);
                    } catch (Exception ignored) {
                    } finally { done.countDown(); }
                });
                threads.add(t);
                t.start();
            }
            start.countDown();
            try { done.await(); } catch (InterruptedException e) { throw new RuntimeException(e); }
            if (service.getBalance("WH-A", "SKU-004") != 20)
                throw new AssertionError("Expected final balance 20; got " + service.getBalance("WH-A", "SKU-004"));
        });

        System.out.println("TOTAL: " + passed + "/4 tests passed");
    }
}
