import java.util.*;

public class CollectionsService {

    // ЗАВДАННЯ 1: Використання List, Set, Map та Queue з обґрунтуванням вибору
    public static void demonstrateCollections(List<Dish> menu, List<Order> orders) {
        System.out.println("\n1) Використання різних типів колекцій JCF:");

        // 1. List (ArrayList) — зберігає впорядкований список меню з дублікатами категорій
        // і забезпечує швидкий доступ за індексом O(1) для посторінкового виводу (пагінації).
        List<Dish> menuList = new ArrayList<>(menu);
        System.out.println("   - List<Dish> (усього позицій у меню): " + menuList.size());

        // 2. Set (HashSet) — автоматично відкидає дублікати, тому ідеально підходить
        // для отримання переліку всіх унікальних категорій страв у ресторані.
        Set<String> uniqueCategories = new HashSet<>();
        for (Dish d : menuList) {
            uniqueCategories.add(d.getCategory());
        }
        System.out.println("   - Set<String> (унікальні категорії): " + uniqueCategories);

        // 3. Map (HashMap) — зберігає пари "ID страви -> Об'єкт Dish",
        // що дозволяє миттєво знаходити страву за її кодом за час O(1) без перебору списку.
        Map<Integer, Dish> dishByIdMap = new HashMap<>();
        for (Dish d : menuList) {
            dishByIdMap.put(d.getId(), d);
        }
        Dish quickFound = dishByIdMap.get(4);
        System.out.println("   - Map<Integer, Dish> (швидкий пошук ID=4): " +
                (quickFound != null ? quickFound.getName() : "не знайдено"));

        // 4. Queue (ArrayDeque) — реалізує принцип FIFO (першим прийшов — першим обслужений),
        // що точно моделює чергу замовлень на кухню для кухарів.
        Queue<Order> kitchenQueue = new ArrayDeque<>(orders);
        if (kitchenQueue.isEmpty() && menuList.size() >= 2) {
            Order demoOrder = new Order(501);
            demoOrder.addDish(menuList.get(0));
            demoOrder.addDish(menuList.get(1));
            kitchenQueue.offer(demoOrder);
        }
        System.out.println("   - Queue<Order> (замовлень у черзі на кухню): " + kitchenQueue.size());
        if (!kitchenQueue.isEmpty()) {
            System.out.println("     Наступне замовлення в роботу (peek): #" + kitchenQueue.peek().getOrderId());
        }
    }


    // ЗАВДАННЯ 3: Сортування одного списку (Comparable + 2 Comparator)
    public static void demonstrateSorting(List<Dish> menu) {
        System.out.println("\n2) Сортування одного й того самого списку різними способами:");
        List<Dish> copy = new ArrayList<>(menu);

        Collections.sort(copy);
        System.out.println("   а) Comparable (за алфавітом):");
        printCompactList(copy);

        copy.sort(Comparator.comparingDouble(Dish::getPrice));
        System.out.println("   б) Comparator (за зростанням ціни):");
        printCompactList(copy);

        copy.sort(Comparator.comparingInt(Dish::getCookingTimeMinutes));
        System.out.println("   в) Comparator (за часом приготування):");
        printCompactList(copy);
    }

    private static void printCompactList(List<Dish> list) {
        StringBuilder sb = new StringBuilder("      ");
        for (int i = 0; i < list.size(); i++) {
            Dish d = list.get(i);
            sb.append(String.format("%s (%.0f грн, %d хв)", d.getName(), d.getPrice(), d.getCookingTimeMinutes()));
            if (i < list.size() - 1) sb.append(" | ");
        }
        System.out.println(sb);
    }
    // ЗАВДАННЯ 4: TreeSet / NavigableSet для пошуку в діапазоні та найближчого
    public static void demonstrateNavigableSet(List<Dish> menu) {
        System.out.println("\n3) Пошук у ціновому діапазоні та найближчої страви через NavigableSet (TreeSet):");

        // Впорядковуємо страви за ціною, а при однаковій ціні — за ID, щоб не втратити жодної позиції
        NavigableSet<Dish> priceTree = new TreeSet<>(
                Comparator.comparingDouble(Dish::getPrice).thenComparingInt(Dish::getId)
        );
        priceTree.addAll(menu);

        double minPrice = 80.0;
        double maxPrice = 200.0;
        Dish lowBound = new StandardDish(0, "Low", "Filter", minPrice, 1);
        Dish highBound = new StandardDish(Integer.MAX_VALUE, "High", "Filter", maxPrice, 1);

        // subSet повертає всі страви у діапазоні [80.0; 200.0] грн
        NavigableSet<Dish> inRange = priceTree.subSet(lowBound, true, highBound, true);
        System.out.printf("   Страви у діапазоні від %.0f до %.0f грн:\n", minPrice, maxPrice);
        for (Dish d : inRange) {
            System.out.printf("     * %-20s — %.2f грн\n", d.getName(), d.getPrice());
        }

        // floor / ceiling — пошук найближчої страви до бюджету 150 грн
        double budget = 150.0;
        Dish target = new StandardDish(0, "Target", "Filter", budget, 1);
        Dish cheaperOrEqual = priceTree.floor(target);
        Dish moreExpensiveOrEqual = priceTree.ceiling(target);

        System.out.printf("   Найближча страва до бюджету %.0f грн:\n", budget);
        if (cheaperOrEqual != null) {
            System.out.printf("     - Не дорожче (floor):   %s (%.2f грн)\n", cheaperOrEqual.getName(), cheaperOrEqual.getPrice());
        }
        if (moreExpensiveOrEqual != null) {
            System.out.printf("     - Не дешевше (ceiling): %s (%.2f грн)\n", moreExpensiveOrEqual.getName(), moreExpensiveOrEqual.getPrice());
        }
    }

    // ЗАВДАННЯ 6: Бенчмарк вставки/видалення в середину (ArrayList vs LinkedList)
    public static void runListBenchmark() {
        final int elementsCount = 50_000;
        System.out.printf("\n4) Бенчмарк вставки та видалення в середину (%d елементів):\n", elementsCount);

        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        // --- Тест ArrayList ---
        long startArrayInsert = System.currentTimeMillis();
        for (int i = 0; i < elementsCount; i++) {
            arrayList.add(arrayList.size() / 2, i);
        }
        long arrayInsertTime = System.currentTimeMillis() - startArrayInsert;

        long startArrayRemove = System.currentTimeMillis();
        for (int i = 0; i < elementsCount; i++) {
            arrayList.remove(arrayList.size() / 2);
        }
        long arrayRemoveTime = System.currentTimeMillis() - startArrayRemove;

        // --- Тест LinkedList ---
        long startLinkedInsert = System.currentTimeMillis();
        for (int i = 0; i < elementsCount; i++) {
            linkedList.add(linkedList.size() / 2, i);
        }
        long linkedInsertTime = System.currentTimeMillis() - startLinkedInsert;

        long startLinkedRemove = System.currentTimeMillis();
        for (int i = 0; i < elementsCount; i++) {
            linkedList.remove(linkedList.size() / 2);
        }
        long linkedRemoveTime = System.currentTimeMillis() - startLinkedRemove;

        System.out.printf("   ArrayList  -> Вставка: %5d мс | Видалення: %5d мс\n", arrayInsertTime, arrayRemoveTime);
        System.out.printf("   LinkedList -> Вставка: %5d мс | Видалення: %5d мс\n", linkedInsertTime, linkedRemoveTime);

        /*
         * ВИСНОВОК:
         * При роботі з серединою списку LinkedList змушений щоразу проходити по посиланнях
         * від початку або кінця до індексу size/2 за O(n) (повільний пошук позиції + промахи кешу CPU).
         * ArrayList знаходить середину миттєво за O(1) і зсуває хвост масиву через швидкий
         * нативний метод System.arraycopy(), тому на великих обсягах працює значно швидше.
         */
    }
}