import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static Repository<Dish> menuRepo;
    private static Repository<Order> orderRepo;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        menuRepo = new Repository<>("Страва", DataManager.loadMenu());
        orderRepo = new Repository<>("Замовлення", DataManager.loadOrders());
        AppLogger.log("Запуск системи керування рестораном. Завантажено страв: " + menuRepo.size());

        boolean running = true;
        while (running) {
            System.out.println("\n========== СИСТЕМА КЕРУВАННЯ РЕСТОРАНОМ ==========");
            System.out.println("1. Переглянути меню (з пагінацією)");
            System.out.println("2. Оформити нове замовлення клієнта (+ чек у файл)");
            System.out.println("3. Історія замовлень (та зміна статусу)");
            System.out.println("4. Керування меню (CRUD: додати / змінити / видалити)");
            System.out.println("5. Фільтр страв та розрахунок знижок (Record + Поліморфізм)");
            System.out.println("6. Демонстрація ЛР4 (Pattern Matching, Shallow/Deep Copy, Object)");
            System.out.println("7. Демонстрація ЛР5 (Generics, Optional, Власні винятки, Wildcard)");
            System.out.println("8. Демонстрація ЛР6 (CSV-імпорт, Regex, StringBuilder, Бенчмарк)");
            System.out.println("9. Демонстрація ЛР7 (NIO.2, Текст/Бінарні файли, ZIP-бекап, Логи)");
            System.out.println("10. Демонстрація ЛР8 (Колекції, Ітератор, Сортування, TreeSet, BST)");
            System.out.println("11. Демонстрація ЛР9 (Патерни GoF: Builder, Singleton, Factory Method)");
            System.out.println("12. Демонстрація ЛР10 (Патерни GoF: Observer та Strategy)");
            System.out.println("13. Демонстрація ЛР11 (Патерни GoF: Flyweight для 2 класів та Facade)");
            System.out.println("14. Демонстрація ЛР12 (Лямбди, Stream API, Функц. інтерфейси, Потоки)");
            System.out.println("0. Зберегти дані та вийти");
            System.out.print("Оберіть опцію: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showMenu();
                case "2" -> createNewOrder();
                case "3" -> showOrderHistory();
                case "4" -> manageMenuCrud();
                case "5" -> filterAndDiscountMenu();
                case "6" -> runLab4Demo();
                case "7" -> runLab5Demo();
                case "8" -> runLab6Demo();
                case "9" -> runLab7Demo();
                case "10" -> runLab8Demo();
                case "11" -> runLab9Demo();
                case "12" -> runLab10Demo();
                case "13" -> runLab11Demo();
                case "14" -> runLab12Demo();
                case "0" -> {
                    saveAllData();
                    AppLogger.log("Завершення роботи програми користувачем.");
                    System.out.println("Дані успішно збережено у бінарному та текстовому форматах. До побачення!");
                    running = false;
                }
                default -> System.out.println("Невірний вибір. Спробуйте ще раз.");
            }
        }
    }

    private static void saveAllData() {
        DataManager.saveMenu(menuRepo.getAll());
        DataManager.saveMenuText(menuRepo.getAll());
        DataManager.saveOrders(orderRepo.getAll());
        DataManager.saveOrdersText(orderRepo.getAll());
    }

    // 1. Пагінація меню
    private static void showMenu() {
        AppLogger.log("Перегляд меню ресторану.");
        List<Dish> menu = menuRepo.getAll();
        if (menu.isEmpty()) {
            System.out.println("\nМеню наразі порожнє.");
            return;
        }
        final int pageSize = 4;
        int totalPages = (int) Math.ceil((double) menu.size() / pageSize);
        int currentPage = 1;

        while (true) {
            int startIndex = (currentPage - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, menu.size());

            System.out.printf("\n--- МЕНЮ РЕСТОРАНУ (Сторінка %d з %d) ---\n", currentPage, totalPages);
            for (int i = startIndex; i < endIndex; i++) {
                menu.get(i).displayInfo();
            }
            System.out.println("------------------------------------------");
            System.out.println("[N] Наступна | [P] Попередня | [0] Повернутися в головне меню");
            System.out.print("Ваша дія: ");
            String action = scanner.nextLine().trim().toUpperCase();

            if (action.equals("N")) {
                if (currentPage < totalPages) currentPage++;
                else System.out.println("Ви вже на останній сторінці.");
            } else if (action.equals("P")) {
                if (currentPage > 1) currentPage--;
                else System.out.println("Ви вже на першій сторінці.");
            } else if (action.equals("0")) {
                break;
            } else {
                System.out.println("Невідома команда.");
            }
        }
    }

    // 2. Оформлення замовлення
    private static void createNewOrder() {
        if (menuRepo.isEmpty()) {
            System.out.println("Меню порожнє. Додайте страви перед створенням замовлення.");
            return;
        }

        Order order = new Order(orderRepo.generateNextId());
        System.out.println("\n--- СТВОРЕННЯ НОВОГО ЗАМОВЛЕННЯ #" + order.getOrderId() + " ---");

        while (true) {
            System.out.println("\nДоступні страви в меню:");
            for (Dish dish : menuRepo.getAll()) {
                System.out.printf("  ID: %-2d | %-18s | %7.2f грн\n", dish.getId(), dish.getName(), dish.getPrice());
            }
            System.out.print("\nВведіть ID страви для додавання (або 0 для завершення набору): ");
            int id = readInt();

            if (id == 0) {
                break;
            }

            menuRepo.findById(id).ifPresentOrElse(
                    dish -> {
                        order.addDish(dish);
                        System.out.println("Додано: " + dish.getName());
                    },
                    () -> System.out.println("Страву з таким ID не знайдено.")
            );
        }

        if (order.getItems().isEmpty()) {
            System.out.println("Замовлення скасовано (не обрано жодної страви).");
            return;
        }

        System.out.print("Введіть телефон клієнта (+380XXXXXXXXX): ");
        String phone = scanner.nextLine().trim();
        if (!TextService.isValidPhone(phone)) {
            System.out.println("Формат телефону некоректний, встановлено стандартний: +380000000000");
            phone = "+380000000000";
        }

        System.out.print("Введіть email клієнта: ");
        String email = scanner.nextLine().trim();
        if (!TextService.isValidEmail(email)) {
            System.out.println("Формат email некоректний, встановлено стандартний: guest@restaurant.ua");
            email = "guest@restaurant.ua";
        }

        TextService.printAndSaveReceipt(order, phone, email);

        orderRepo.add(order);
        saveAllData();
        AppLogger.log("Створено нове замовлення #" + order.getOrderId() + " на суму " + order.calculateTotalCost() + " грн.");
        System.out.println("Замовлення зареєстровано та збережено в системі.");
    }

    // 3. Історія замовлень
    private static void showOrderHistory() {
        if (orderRepo.isEmpty()) {
            System.out.println("\nІсторія замовлень порожня.");
            return;
        }

        System.out.println("\n--- КОРОТКЕ ЗВЕДЕННЯ ЗАМОВЛЕНЬ (Record OrderSummary) ---");
        for (Order o : orderRepo.getAll()) {
            o.toSummary().printBrief();
        }

        System.out.println("\n================ ПОВНІ ЧЕКИ ЗАМОВЛЕНЬ ================");
        for (Order o : orderRepo.getAll()) {
            o.printReceipt();
        }

        System.out.print("Бажаєте змінити статус замовлення? (1 - так, 0 - ні): ");
        int action = readInt();
        if (action == 1) {
            System.out.print("Введіть номер замовлення (ID): ");
            int id = readInt();

            try {
                Order target = orderRepo.getByIdOrThrow(id);
                if (target.getStatus().isFinished()) {
                    System.out.println("Увага: замовлення вже має фінальний статус (" + target.getStatus().getDescription() + ").");
                }
                System.out.println("Оберіть новий статус:");
                System.out.println("1. " + OrderStatus.COOKING.getDescription());
                System.out.println("2. " + OrderStatus.READY.getDescription());
                System.out.println("3. " + OrderStatus.COMPLETED.getDescription());
                System.out.println("4. " + OrderStatus.CANCELLED.getDescription());
                System.out.print("Ваш вибір: ");
                int stChoice = readInt();
                switch (stChoice) {
                    case 1 -> target.setStatus(OrderStatus.COOKING);
                    case 2 -> target.setStatus(OrderStatus.READY);
                    case 3 -> target.setStatus(OrderStatus.COMPLETED);
                    case 4 -> target.setStatus(OrderStatus.CANCELLED);
                    default -> System.out.println("Невірний статус.");
                }
                saveAllData();
                AppLogger.log("Оновлено статус замовлення #" + id + " -> " + target.getStatus().name());
                System.out.println("Статус замовлення #" + id + " оновлено!");
            } catch (EntityNotFoundException e) {
                System.out.println("Помилка пошуку: " + e.getMessage());
            }
        }
    }

    // 4. Керування меню (CRUD)
    private static void manageMenuCrud() {
        System.out.println("\n--- КЕРУВАННЯ КАТАЛОГОМ СТРАВ (CRUD) ---");
        System.out.println("1. Додати нову страву (Create)");
        System.out.println("2. Редагувати існуючу страву (Update)");
        System.out.println("3. Видалити страву (Delete)");
        System.out.println("0. Повернутися назад");
        System.out.print("Оберіть дію: ");

        String op = scanner.nextLine().trim();
        switch (op) {
            case "1" -> addDishPrompt();
            case "2" -> updateDishPrompt();
            case "3" -> deleteDishPrompt();
            case "0" -> {}
            default -> System.out.println("Невірний пункт меню.");
        }
    }

    private static void addDishPrompt() {
        try {
            System.out.println("\nОберіть тип нової позиції:");
            System.out.println("1. Звичайна страва (десерт/салат/суп)");
            System.out.println("2. Гаряча страва (HotDish)");
            System.out.println("3. Напій (Drink)");
            System.out.print("Вибір: ");
            int type = readInt();

            int newId = menuRepo.generateNextId();

            System.out.print("Введіть назву: ");
            String name = scanner.nextLine().trim();

            System.out.print("Введіть ціну (грн): ");
            double price = readDouble();

            System.out.print("Час приготування (хв): ");
            int time = readInt();

            if (type == 2) {
                System.out.print("Вага порції (грами): ");
                int weight = readInt();
                System.out.print("Рівень гостроти (0 - не гостре, 1..3 - гостре): ");
                int spice = readInt();
                menuRepo.add(new HotDish(newId, name, price, time, weight, spice));
            } else if (type == 3) {
                System.out.print("Об'єм напою (мл): ");
                int volume = readInt();
                System.out.print("Чи містить алкоголь? (1 - так, 0 - ні): ");
                boolean isAlc = readInt() == 1;
                menuRepo.add(new Drink(newId, name, price, time, volume, isAlc));
            } else {
                System.out.print("Введіть назву категорії: ");
                String cat = scanner.nextLine().trim();
                menuRepo.add(new StandardDish(newId, name, cat, price, time));
            }

            saveAllData();
            AppLogger.log("Додано нову страву в меню: " + name + " (ID #" + newId + ")");
            System.out.println("Страву успішно додано до меню та збережено!");
        } catch (InvalidMenuDataException e) {
            System.out.println("Помилка валідації даних: " + e.getMessage());
        }
    }

    private static void updateDishPrompt() {
        System.out.print("\nВведіть ID страви для редагування: ");
        int id = readInt();

        try {
            Dish dish = menuRepo.getByIdOrThrow(id);
            System.out.println("Редагування страви: " + dish.getName());

            System.out.print("Нова назва (залиште порожнім, щоб не змінювати): ");
            String newName = scanner.nextLine().trim();
            if (!newName.isEmpty()) dish.setName(newName);

            System.out.print("Нова ціна (введіть 0, щоб не змінювати): ");
            double newPrice = readDouble();
            if (newPrice != 0) dish.setPrice(newPrice);

            System.out.print("Новий час приготування (введіть 0, щоб не змінювати): ");
            int newTime = readInt();
            if (newTime != 0) dish.setCookingTimeMinutes(newTime);

            saveAllData();
            AppLogger.log("Відредаговано страву ID #" + id);
            System.out.println("Дані страви оновлено та збережено!");
        } catch (EntityNotFoundException | InvalidMenuDataException e) {
            System.out.println("Помилка оновлення: " + e.getMessage());
        }
    }

    private static void deleteDishPrompt() {
        System.out.print("\nВведіть ID страви для видалення: ");
        int id = readInt();

        if (menuRepo.removeById(id)) {
            saveAllData();
            AppLogger.log("Видалено страву ID #" + id);
            System.out.println("Страву з ID #" + id + " видалено з меню.");
        } else {
            System.out.println("Страву з таким ID не знайдено.");
        }
    }

    // 5. Фільтрація через Record DishFilter та Stream API (Завдання 1 ЛР12)
    private static void filterAndDiscountMenu() {
        System.out.println("\n--- ФІЛЬТРАЦІЯ МЕНЮ ТА АКЦІЙНІ ЦІНИ ---");
        System.out.print("Введіть категорію для пошуку (або Enter для всіх): ");
        String category = scanner.nextLine().trim();

        System.out.print("Введіть максимальну ціну (або -1 без обмежень): ");
        double maxPrice = readDouble();

        System.out.print("Введіть відсоток знижки для розрахунку (наприклад, 20): ");
        double discount = readDouble();

        DishFilter filter = new DishFilter(category, maxPrice);
        System.out.println("\nЗастосовано фільтр: " + filter);

        List<Dish> matchedDishes = menuRepo.getAll().stream()
                .filter(filter::matches)
                .toList();

        if (matchedDishes.isEmpty()) {
            System.out.println("За вашим фільтром жодної страви не знайдено.");
        } else {
            matchedDishes.forEach(dish -> {
                double discountedPrice = dish.calculateDiscountPrice(discount);
                System.out.printf("  [%d] %-18s | Базова: %6.2f грн -> Зі знижкою: %6.2f грн | (%s)\n",
                        dish.getId(), dish.getName(), dish.getPrice(), discountedPrice, dish.getDetails());
            });
        }
    }

    // 6. Демонстрація ЛР4
    private static void runLab4Demo() {
        List<Dish> menu = menuRepo.getAll();
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 4 ================");

        System.out.println("\n1) Обробка списку Dish через instanceof з Pattern Matching:");
        for (Dish dish : menu) {
            if (dish instanceof HotDish hot) {
                String warn = hot.getSpiceLevel() >= 2 ? " [УВАГА: Дуже гостра страва!]" : "";
                System.out.printf("   [Гаряча страва] %-18s | Вага: %d г | Гострота: %d/3%s\n",
                        hot.getName(), hot.getWeightGrams(), hot.getSpiceLevel(), warn);
            } else if (dish instanceof Drink drink) {
                String ageCheck = drink.isAlcoholic() ? " [Тільки 18+]" : " [Для всіх]";
                System.out.printf("   [Напій]         %-18s | Об'єм: %d мл%s\n",
                        drink.getName(), drink.getVolumeMl(), ageCheck);
            } else if (dish instanceof StandardDish std) {
                System.out.printf("   [Стандартна]    %-18s | Категорія: %s\n",
                        std.getName(), std.getCategory());
            }
        }

        System.out.println("\n2) Демонстрація поверхневого (Shallow) та глибокого (Deep) копіювання Order:");
        Order original = new Order(999);
        if (!menu.isEmpty()) original.addDish(menu.get(0));

        Order shallowCopy = new Order(original, false);
        Order deepCopy = new Order(original, true);

        if (menu.size() > 1) original.addDish(menu.get(1));
        System.out.println("   Оригінал має страв:         " + original.getItems().size());
        System.out.println("   Поверхнева копія (змінена): " + shallowCopy.getItems().size());
        System.out.println("   Глибока копія (ізольована): " + deepCopy.getItems().size());

        System.out.println("\n3) Перевірка методів Object (toString, equals, hashCode):");
        if (!menu.isEmpty()) {
            Dish first = menu.get(0);
            Dish duplicate = new StandardDish(first.getId(), first.getName(), first.getCategory(), 999.0, 50);
            System.out.println("   toString(): " + first);
            System.out.println("   equals():   " + first.equals(duplicate));
            System.out.println("   hashCode(): " + first.hashCode() + " == " + duplicate.hashCode());
        }
        System.out.println("===========================================================");
    }

    // 7. Демонстрація ЛР5
    private static void runLab5Demo() {
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 5 ================");

        List<Drink> onlyDrinks = new ArrayList<>();
        for (Dish d : menuRepo.getAll()) {
            if (d instanceof Drink drink) onlyDrinks.add(drink);
        }
        System.out.printf("1) Wildcard (? extends Dish): середня ціна усіх страв = %.2f грн, напоїв = %.2f грн\n",
                calculateAveragePrice(menuRepo.getAll()), calculateAveragePrice(onlyDrinks));

        Optional<Dish> expensiveDish = menuRepo.findFirst(d -> d.getPrice() > 300);
        System.out.println("2) Optional.findFirst (ціна > 300): " +
                expensiveDish.map(Dish::getName).orElse("Не знайдено"));

        System.out.println("3) Тест checked-винятку EntityNotFoundException (пошук ID = 9999):");
        try {
            menuRepo.getByIdOrThrow(9999);
        } catch (EntityNotFoundException e) {
            System.out.println("   [Спіймано EntityNotFoundException] Сутність: " + e.getEntityName() +
                    ", ID: " + e.getEntityId() + " -> " + e.getMessage());
        }

        System.out.println("4) Тест unchecked-винятку InvalidMenuDataException (спроба задати ціну -50):");
        try {
            new StandardDish(100, "Тест", "Тест", -50.0, 10);
        } catch (InvalidMenuDataException e) {
            System.out.println("   [Спіймано InvalidMenuDataException] Поле: " + e.getFieldName() +
                    ", Значення: " + e.getInvalidValue() + " -> " + e.getMessage());
        }
        System.out.println("===========================================================");
    }

    public static double calculateAveragePrice(List<? extends Dish> dishes) {
        return dishes.stream()
                .mapToDouble(Dish::getPrice)
                .average()
                .orElse(0.0);
    }

    // 8. Демонстрація ЛР6
    private static void runLab6Demo() {
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 6 ================");

        System.out.println("\n1) Імпорт страв із CSV-рядків:");
        String[] csvSamples = {
                "  HOT; Стейк Нью-Йорк; 395,50; 25; 350; 2 # фірмова страва ",
                "DRINK; Мохіто Полуничний; 115,00; 5; 350; false"
        };
        for (String line : csvSamples) {
            Dish imported = TextService.parseDishFromCsv(line, menuRepo.generateNextId());
            menuRepo.add(imported);
            System.out.println("   Імпортовано об'єкт: " + imported);
        }
        saveAllData();

        System.out.println("\n2) Перевірка регулярних виразів (коректні та некоректні дані):");
        System.out.println("   Телефон '+380971234567' (коректний)   -> " + TextService.isValidPhone("+380971234567"));
        System.out.println("   Телефон '0971234567' (некоректний)    -> " + TextService.isValidPhone("0971234567"));

        System.out.println("   Email 'client@ukr.net' (коректний)    -> " + TextService.isValidEmail("client@ukr.net"));
        System.out.println("   Email 'client@@ukr' (некоректний)     -> " + TextService.isValidEmail("client@@ukr"));

        System.out.println("   Промокод 'VIP-2026' (коректний)       -> " + TextService.isValidPromoCode("VIP-2026"));
        System.out.println("   Промокод 'vip26' (некоректний)        -> " + TextService.isValidPromoCode("vip26"));

        System.out.println("\n3) Формування чека через StringBuilder та запис у файл PrintWriter:");
        Order sampleOrder = orderRepo.isEmpty() ? new Order(777) : orderRepo.getAll().get(0);
        if (sampleOrder.getItems().isEmpty() && !menuRepo.isEmpty()) {
            sampleOrder.addDish(menuRepo.getAll().get(0));
        }
        TextService.printAndSaveReceipt(sampleOrder, "+380971234567", "client@ukr.net");

        TextService.runConcatenationBenchmark();
        System.out.println("===========================================================");
    }

    // 9. Демонстрація ЛР7
    private static void runLab7Demo() {
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 7 ================");

        saveAllData();
        DataManager.printStorageFilesInfo();

        List<Dish> textMenu = DataManager.loadMenuText();
        List<Order> textOrders = DataManager.loadOrdersText(textMenu);
        System.out.printf("\n1) Текстове завантаження (BufferedReader): прочитано %d страв та %d замовлень.\n",
                textMenu.size(), textOrders.size());

        System.out.println("\n2) Тест системи логування з ротацією (по 5 рядків на файл):");
        for (int i = 1; i <= 6; i++) {
            AppLogger.log("Тестова подія для перевірки ротації #" + i);
        }
        System.out.println("   Активний файл логів після ротації: " + AppLogger.getCurrentLogPath());
        int deletedLogs = AppLogger.deleteOldLogs();
        System.out.println("   Видалено застарілих файлів логів через Files.deleteIfExists: " + deletedLogs);

        System.out.println("\n3) Створення ZIP-бекапу та імітація перезапуску програми:");
        try {
            Path backupZip = DataManager.createZipBackup();
            System.out.println("   Створено ZIP-архів: " + backupZip);

            menuRepo = new Repository<>("Страва", new ArrayList<>());
            orderRepo = new Repository<>("Замовлення", new ArrayList<>());
            System.out.println("   [Симуляція перезапуску] Пам'ять очищено: страв = " + menuRepo.size() +
                    ", замовлень = " + orderRepo.size());

            boolean restored = DataManager.restoreLatestZipBackup();
            if (restored) {
                menuRepo = new Repository<>("Страва", DataManager.loadMenu());
                orderRepo = new Repository<>("Замовлення", DataManager.loadOrders());
                System.out.println("   [Після відновлення з ZIP] Успішно завантажено: страв = " + menuRepo.size() +
                        ", замовлень = " + orderRepo.size());
            }
        } catch (IOException e) {
            System.err.println("Помилка роботи з ZIP-архівом: " + e.getMessage());
        }
        System.out.println("===========================================================");
    }

    // 10. Демонстрація ЛР8 (Колекції, Ітератор, Сортування, TreeSet, BST, Бенчмарк)
    private static void runLab8Demo() {
        List<Dish> menu = menuRepo.getAll();
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 8 ================");

        // 1. List, Set, Map, Queue
        CollectionsService.demonstrateCollections(menu, orderRepo.getAll());

        // 2. Демонстрація власного Iterator<Dish> у циклі for-each
        System.out.println("\n--- Власний Iterator<Dish> (обхід Order через for-each) ---");
        Order demoOrder = orderRepo.isEmpty() ? new Order(801) : orderRepo.getAll().get(0);
        if (demoOrder.getItems().isEmpty()) {
            for (int i = 0; i < Math.min(3, menu.size()); i++) {
                demoOrder.addDish(menu.get(i));
            }
        }
        for (Dish dish : demoOrder) {
            System.out.printf("   -> %s (%.2f грн)\n", dish.getName(), dish.getPrice());
        }

        // 3. Сортування через Comparable та 2 Comparator
        CollectionsService.demonstrateSorting(menu);

        // 4. NavigableSet / TreeSet
        CollectionsService.demonstrateNavigableSet(menu);

        // 5. Власне бінарне дерево пошуку (DishBinaryTree)
        System.out.println("\n--- Власне бінарне дерево пошуку (DishBinaryTree) ---");
        DishBinaryTree bst = new DishBinaryTree();
        for (Dish d : menu) {
            bst.insert(d);
        }
        bst.printInOrder();
        bst.printPreOrder();

        // 6. Бенчмарк ArrayList vs LinkedList
        CollectionsService.runListBenchmark();

        System.out.println("===========================================================");
    }
    // 11. Демонстрація ЛР9 (Породжувальні шаблони GoF: Singleton, Builder, Factory Method)
    private static void runLab9Demo() {
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 9 ================");

        // 1. Потокостійкий Одинак (Thread-Safe Singleton)
        System.out.println("\n1) Патерн Singleton (RestaurantConfig):");
        RestaurantConfig cfg1 = RestaurantConfig.getInstance();
        RestaurantConfig cfg2 = RestaurantConfig.getInstance();
        System.out.println("   Конфігурація: " + cfg1);
        System.out.println("   cfg1 == cfg2 (один екземпляр у пам'яті): " + (cfg1 == cfg2));

        // 2. Будівельник (Builder) для всіх кінцевих класів страв та замовлення
        System.out.println("\n2) Патерн Builder (покрокове конструювання об'єктів):");
        HotDish customSteak = new HotDish.Builder()
                .id(menuRepo.generateNextId())
                .name("Філе-міньйон")
                .price(420.0)
                .cookingTime(22)
                .weightGrams(280)
                .spiceLevel(1)
                .build();

        Drink customLemonade = new Drink.Builder()
                .id(menuRepo.generateNextId() + 1)
                .name("Лимонад Манго-Маракуйя")
                .price(85.0)
                .cookingTime(4)
                .volumeMl(450)
                .alcoholic(false)
                .build();

        StandardDish customDessert = new StandardDish.Builder()
                .id(menuRepo.generateNextId() + 2)
                .name("Чизкейк Нью-Йорк")
                .category("Десерти")
                .price(135.0)
                .cookingTime(5)
                .build();

        System.out.println("   - Зібрано HotDish:      " + customSteak);
        System.out.println("   - Зібрано Drink:        " + customLemonade);
        System.out.println("   - Зібрано StandardDish: " + customDessert);

        // Збирання замовлення через Order.Builder
        Order builtOrder = new Order.Builder()
                .orderId(901)
                .status(OrderStatus.READY)
                .addDish(customSteak)
                .addDish(customLemonade)
                .addDish(customDessert)
                .build();
        System.out.println("   - Зібрано Order:        " + builtOrder);

        // 3. Фабричний метод (Factory Method)
        System.out.println("\n3) Патерн Factory Method (DishFactory):");
        Dish factoryDish = DishFactory.createDish(
                "HOT",
                menuRepo.generateNextId(),
                "Бограч Закарпатський",
                175.0,
                20,
                "400",
                "3"
        );
        menuRepo.add(factoryDish);
        saveAllData();
        AppLogger.log("ЛР9: Створено та додано в меню страву через DishFactory -> " + factoryDish.getName());
        System.out.println("   Створено фабрикою та додано в меню: " + factoryDish);

        // Демонстрація інтеграції Singleton + Builder у формуванні чека
        System.out.println(TextService.buildFormattedReceipt(builtOrder, "+380931112233", "vip@restaurant.ua"));
        System.out.println("===========================================================");
    }
    // 12. Демонстрація ЛР10 (Поведінкові шаблони GoF: Observer та Strategy)
    private static void runLab10Demo() {
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 10 ================");

        List<Dish> menu = menuRepo.getAll();
        Order order = new Order(1001);
        for (int i = 0; i < Math.min(4, menu.size()); i++) {
            order.addDish(menu.get(i));
        }

        // 1. Патерн Спостерігач (Observer) для власної ієрархії
        System.out.println("\n1) Патерн Observer (підписка на зміну статусу замовлення #" + order.getOrderId() + "):");
        OrderObserver kitchen = new KitchenObserver();
        OrderObserver sms = new ClientSmsObserver("+380671234567");
        OrderObserver audit = new AuditLogObserver();

        order.addObserver(kitchen);
        order.addObserver(sms);
        order.addObserver(audit);

        System.out.println("   -> Змінюємо статус на READY:");
        order.setStatus(OrderStatus.READY);

        System.out.println("\n   -> Відписуємо KitchenObserver та змінюємо статус на COMPLETED:");
        order.removeObserver(kitchen);
        order.setStatus(OrderStatus.COMPLETED);

        // 2. Патерн Стратегія (Strategy) — 3 різні алгоритми розрахунку вартості
        System.out.printf("\n2) Патерн Strategy (базова сума замовлення: %.2f грн):\n", order.calculateTotalCost());
        PricingStrategy[] strategies = {
                new RegularPricingStrategy(),
                new HappyHourPricingStrategy(),
                new VipPricingStrategy()
        };

        for (PricingStrategy strategy : strategies) {
            order.setPricingStrategy(strategy);
            System.out.printf("   - %-48s -> До сплати: %7.2f грн\n",
                    strategy.getStrategyName(), order.calculateFinalPriceWithStrategy());
        }

        System.out.println("============================================================");
    }
    // 13. Демонстрація ЛР11 (Структурні шаблони GoF: Flyweight для 2 класів та Facade)[cite: 30]
    private static void runLab11Demo() {
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 11 ================");

        // 1. Патерн Легковаговик (Flyweight) для класу Dish[cite: 30]
        System.out.println("\n1) Патерн Flyweight для класу Dish (спільні метадані категорій):");
        Dish hot1 = new HotDish(101, "Борщ Український", 130.0, 15, 350, 1);
        Dish hot2 = new HotDish(102, "Бограч", 165.0, 20, 400, 3);
        Dish drink1 = new Drink(103, "Еспресо", 45.0, 2, 50, false);

        System.out.println("   - " + hot1.getCategoryFlyweight().formatServingInfo(hot1.getName()));
        System.out.println("   - " + hot2.getCategoryFlyweight().formatServingInfo(hot2.getName()));
        System.out.println("   - " + drink1.getCategoryFlyweight().formatServingInfo(drink1.getName()));
        System.out.println("   Чи посилаються дві гарячі страви на ОДИН об'єкт у пам'яті (==): " +
                (hot1.getCategoryFlyweight() == hot2.getCategoryFlyweight()));
        System.out.println("   Кількість об'єктів категорій у кеші FlyweightFactory: " +
                FlyweightFactory.getCategoryCacheSize());

        // 2. Патерн Легковаговик (Flyweight) для класу Order[cite: 30]
        System.out.println("\n2) Патерн Flyweight для класу Order (спільні параметри обслуговування):");
        Order ord1 = new Order(1101);
        ord1.setServiceType("Доставка");
        ord1.addDish(hot1);

        Order ord2 = new Order(1102);
        ord2.setServiceType("Доставка");
        ord2.addDish(hot2);

        Order ord3 = new Order(1103);
        ord3.setServiceType("Самовивіз");
        ord3.addDish(drink1);

        System.out.println("   - " + ord1.getServiceFlyweight().formatOrderService(ord1.getOrderId(), ord1.calculateTotalCost()));
        System.out.println("   - " + ord2.getServiceFlyweight().formatOrderService(ord2.getOrderId(), ord2.calculateTotalCost()));
        System.out.println("   - " + ord3.getServiceFlyweight().formatOrderService(ord3.getOrderId(), ord3.calculateTotalCost()));
        System.out.println("   Чи посилаються два замовлення з доставкою на ОДИН об'єкт у пам'яті (==): " +
                (ord1.getServiceFlyweight() == ord2.getServiceFlyweight()));
        System.out.println("   Кількість типів сервісу у кеші FlyweightFactory: " +
                FlyweightFactory.getServiceCacheSize());

        // 3. Патерн Фасад (Facade) — спрощений API для роботи з системою[cite: 30]
        System.out.println("\n3) Патерн Facade (RestaurantFacade — комплексні дії в один виклик):");
        RestaurantFacade facade = new RestaurantFacade(menuRepo, orderRepo);

        Dish imported = facade.importDishViaFacade("STD; Пана-кота; Десерти; 110,00; 5");
        System.out.println("   Фасад імпортував нову страву: " + imported.getName());

        Order facadeOrder = facade.placeCompleteOrder(
                List.of(1, imported.getId()),
                "Доставка",
                "+380991112233",
                "facade_client@ukr.net"
        );
        System.out.println("   Фасад оформив замовлення #" + facadeOrder.getOrderId() +
                " (" + facadeOrder.getServiceFlyweight().getServiceName() + ")");

        System.out.println("============================================================");
    }
    // Друге місце використання власного @FunctionalInterface DishPromotionRule (Завдання 2 ЛР12)
    private static double calculateBundlePromoTotal(List<Dish> dishes, DishPromotionRule rule) {
        return dishes.stream()
                .mapToDouble(rule::calculatePromoPrice)
                .sum();
    }

    // 14. Демонстрація ЛР12 (Stream API, Функціональні інтерфейси, Багатопотоковість)
    private static void runLab12Demo() {
        System.out.println("\n================ ДЕМОНСТРАЦІЯ ЗАВДАНЬ ЛР 12 ================");
        List<Dish> menu = menuRepo.getAll();
        StreamMultithreadingService.demonstrateStreamsAndBuiltInInterfaces(menu);
        System.out.println("\n--- Власний @FunctionalInterface DishPromotionRule (2 сценарії) ---");
        // Місце 1: форматування прайс-листа зі знижкою 15% на дорогі страви (> 150 грн)
        List<String> promoLines = StreamMultithreadingService.formatMenuWithPromotion(
                menu,
                dish -> dish.getPrice() > 150.0 ? dish.getPrice() * 0.85 : dish.getPrice()
        );
        promoLines.forEach(System.out::println);

        List<Dish> combo = menu.stream().limit(3).toList();
        double comboPromoSum = calculateBundlePromoTotal(
                combo,
                dish -> Math.max(10.0, dish.getPrice() - 20.0)
        );
        System.out.printf("   Сума комбо-набору з 3 страв за спецправилом (-20 грн/страва): %.2f грн\n", comboPromoSum);
        StreamMultithreadingService.runParallelOrderProcessing(menu);
        StreamMultithreadingService.demonstrateSynchronization();

        System.out.println("============================================================");
    }

    private static int readInt() {
        while (true) {
            try {
                String line = scanner.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Помилка! Введіть ціле число: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            try {
                String line = scanner.nextLine().trim().replace(',', '.');
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.print("Помилка! Введіть число: ");
            }
        }
    }
}