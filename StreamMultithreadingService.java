import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StreamMultithreadingService {

    // ЗАВДАННЯ 2: Метод, що приймає власний @FunctionalInterface DishPromotionRule
    public static List<String> formatMenuWithPromotion(List<Dish> menu, DishPromotionRule rule) {
        return menu.stream()
                .map(dish -> String.format("   * %-20s : стандарт %6.2f грн -> акція %6.2f грн",
                        dish.getName(), dish.getPrice(), rule.calculatePromoPrice(dish)))
                .collect(Collectors.toList());
    }


    // ЗАВДАННЯ 1 та 3: Stream API + 3 вбудовані функціональні інтерфейси
    // (Predicate<Dish>, Function<Dish, String>, Consumer<String>)
    public static void demonstrateStreamsAndBuiltInInterfaces(List<Dish> menu) {
        System.out.println("\n1) Stream API та вбудовані функціональні інтерфейси (Predicate, Function, Consumer):");

        Predicate<Dish> affordableFilter = dish -> dish.getPrice() <= 200.0;

        Function<Dish, String> dishFormatter = dish ->
                String.format("   - [%s] %-20s | %6.2f грн (%d хв)",
                        dish.getCategory(), dish.getName(), dish.getPrice(), dish.getCookingTimeMinutes());

        Consumer<String> printer = System.out::println;


        menu.stream()
                .filter(affordableFilter)
                .sorted(Comparator.comparingDouble(Dish::getPrice))
                .map(dishFormatter)
                .forEach(printer);
    }

    // ЗАВДАННЯ 4: Багатопотокова обробка замовлень (3 потоки + join)
    public static void runParallelOrderProcessing(List<Dish> menu) {
        System.out.println("\n2) Паралельна обробка замовлень у 3 потоках із очікуванням через join():");

        // Формуємо тестовий пакет із 9 замовлень для розподілу між 3 потоками
        List<Order> batchOrders = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            Order o = new Order(2000 + i);
            if (!menu.isEmpty()) {
                o.addDish(menu.get(i % menu.size()));
                o.addDish(menu.get((i + 1) % menu.size()));
            }
            batchOrders.add(o);
        }

        double[] partialTotals = new double[3];
        Thread[] workers = new Thread[3];

        for (int t = 0; t < 3; t++) {
            final int threadIndex = t;
            final int start = t * 3;
            final int end = start + 3;

            workers[t] = new Thread(() -> {
                List<Order> subList = batchOrders.subList(start, end);
                double sum = subList.stream()
                        .mapToDouble(Order::calculateTotalCost)
                        .sum();
                partialTotals[threadIndex] = sum;
                System.out.printf("   [Потік-%d] Обробив замовлення #%d..#%d -> сума: %.2f грн\n",
                        threadIndex + 1,
                        subList.get(0).getOrderId(),
                        subList.get(subList.size() - 1).getOrderId(),
                        sum);
            });
            workers[t].start();
        }

        for (Thread worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Потік було перервано: " + e.getMessage());
            }
        }

        double grandTotal = partialTotals[0] + partialTotals[1] + partialTotals[2];
        System.out.printf("   Загальна виручка за всіма 9 замовленнями після join(): %.2f грн\n", grandTotal);
    }

    // ЗАВДАННЯ 5: Демонстрація Race Condition (без synchronized vs із synchronized)
    private static class SharedKitchenCounter {
        private int unsafeCount = 0;
        private int safeCount = 0;

        public void incrementUnsafe() {
            int current = unsafeCount;
            Thread.yield();
            unsafeCount = current + 1;
        }

        public synchronized void incrementSafe() {
            safeCount++;
        }

        public int getUnsafeCount() { return unsafeCount; }
        public int getSafeCount() { return safeCount; }
    }

    public static void demonstrateSynchronization() {
        System.out.println("\n3) Порівняння доступу до спільного лічильника (без synchronized та із synchronized):");
        final int threadsCount = 4;
        final int incrementsPerThread = 10_000;
        final int expected = threadsCount * incrementsPerThread;

        SharedKitchenCounter counter = new SharedKitchenCounter();

        // Тест 1: Без synchronized (Race Condition)
        Thread[] unsafeThreads = new Thread[threadsCount];
        for (int i = 0; i < threadsCount; i++) {
            unsafeThreads[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter.incrementUnsafe();
                }
            });
            unsafeThreads[i].start();
        }
        for (Thread t : unsafeThreads) {
            try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }

        // Тест 2: Із synchronized
        Thread[] safeThreads = new Thread[threadsCount];
        for (int i = 0; i < threadsCount; i++) {
            safeThreads[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter.incrementSafe();
                }
            });
            safeThreads[i].start();
        }
        for (Thread t : safeThreads) {
            try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }

        System.out.printf("   Очікуване значення лічильника : %d\n", expected);
        System.out.printf("   БЕЗ synchronized (race condition): %d (втрачено операцій: %d)\n",
                counter.getUnsafeCount(), expected - counter.getUnsafeCount());
        System.out.printf("   ІЗ synchronized (коректно)      : %d\n", counter.getSafeCount());
    }
}