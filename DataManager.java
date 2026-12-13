import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class DataManager {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path BACKUP_DIR = Paths.get("backups");

    // Бінарні файли
    private static final Path MENU_BIN_PATH = DATA_DIR.resolve("menu.dat");
    private static final Path ORDERS_BIN_PATH = DATA_DIR.resolve("orders.dat");

    // Текстові файли
    private static final Path MENU_TXT_PATH = DATA_DIR.resolve("menu.txt");
    private static final Path ORDERS_TXT_PATH = DATA_DIR.resolve("orders.txt");

    private static void ensureDirectoriesExist() throws IOException {
        if (!Files.exists(DATA_DIR)) {
            Files.createDirectories(DATA_DIR);
        }
        if (!Files.exists(BACKUP_DIR)) {
            Files.createDirectories(BACKUP_DIR);
        }
    }

    // ЗАВДАННЯ 2: Бінарне збереження та завантаження (Серіалізація)
    public static void saveMenu(List<Dish> menu) {
        try {
            ensureDirectoriesExist();
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(MENU_BIN_PATH))) {
                oos.writeObject(menu);
            }
        } catch (IOException e) {
            System.err.println("Помилка під час бінарного збереження меню: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Dish> loadMenu() {
        if (!Files.exists(MENU_BIN_PATH)) {
            return createInitialMenu();
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(MENU_BIN_PATH))) {
            return (List<Dish>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Не вдалося прочитати бінарне меню. Завантажуються початкові дані.");
            return createInitialMenu();
        }
    }

    public static void saveOrders(List<Order> orders) {
        try {
            ensureDirectoriesExist();
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(ORDERS_BIN_PATH))) {
                oos.writeObject(orders);
            }
        } catch (IOException e) {
            System.err.println("Помилка під час бінарного збереження замовлень: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Order> loadOrders() {
        if (!Files.exists(ORDERS_BIN_PATH)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(ORDERS_BIN_PATH))) {
            return (List<Order>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Не вдалося прочитати бінарні замовлення. Створено порожній список.");
            return new ArrayList<>();
        }
    }

    // ЗАВДАННЯ 1: Текстове збереження та завантаження (BufferedWriter / BufferedReader)
    // для 2 сутностей: Dish та Order
    public static void saveMenuText(List<Dish> menu) {
        try {
            ensureDirectoriesExist();
            try (BufferedWriter writer = Files.newBufferedWriter(MENU_TXT_PATH)) {
                for (Dish d : menu) {
                    if (d instanceof HotDish hot) {
                        writer.write(String.format("HOT;%d;%s;%.2f;%d;%d;%d",
                                hot.getId(), hot.getName(), hot.getPrice(),
                                hot.getCookingTimeMinutes(), hot.getWeightGrams(), hot.getSpiceLevel()));
                    } else if (d instanceof Drink drink) {
                        writer.write(String.format("DRINK;%d;%s;%.2f;%d;%d;%b",
                                drink.getId(), drink.getName(), drink.getPrice(),
                                drink.getCookingTimeMinutes(), drink.getVolumeMl(), drink.isAlcoholic()));
                    } else {
                        writer.write(String.format("STD;%d;%s;%s;%.2f;%d",
                                d.getId(), d.getName(), d.getCategory(),
                                d.getPrice(), d.getCookingTimeMinutes()));
                    }
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Помилка текстового збереження меню: " + e.getMessage());
        }
    }

    public static List<Dish> loadMenuText() {
        List<Dish> loaded = new ArrayList<>();
        if (!Files.exists(MENU_TXT_PATH)) {
            return loaded;
        }
        try (BufferedReader reader = Files.newBufferedReader(MENU_TXT_PATH)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(";");
                String type = p[0];
                int id = Integer.parseInt(p[1]);
                String name = p[2];

                if (type.equals("HOT")) {
                    double price = Double.parseDouble(p[3].replace(',', '.'));
                    int time = Integer.parseInt(p[4]);
                    int weight = Integer.parseInt(p[5]);
                    int spice = Integer.parseInt(p[6]);
                    loaded.add(new HotDish(id, name, price, time, weight, spice));
                } else if (type.equals("DRINK")) {
                    double price = Double.parseDouble(p[3].replace(',', '.'));
                    int time = Integer.parseInt(p[4]);
                    int vol = Integer.parseInt(p[5]);
                    boolean alc = Boolean.parseBoolean(p[6]);
                    loaded.add(new Drink(id, name, price, time, vol, alc));
                } else if (type.equals("STD")) {
                    String cat = p[3];
                    double price = Double.parseDouble(p[4].replace(',', '.'));
                    int time = Integer.parseInt(p[5]);
                    loaded.add(new StandardDish(id, name, cat, price, time));
                }
            }
        } catch (IOException e) {
            System.err.println("Помилка читання текстового меню: " + e.getMessage());
        }
        return loaded;
    }

    public static void saveOrdersText(List<Order> orders) {
        try {
            ensureDirectoriesExist();
            try (BufferedWriter writer = Files.newBufferedWriter(ORDERS_TXT_PATH)) {
                for (Order o : orders) {
                    StringBuilder dishIds = new StringBuilder();
                    List<Dish> items = o.getItems();
                    for (int i = 0; i < items.size(); i++) {
                        dishIds.append(items.get(i).getId());
                        if (i < items.size() - 1) dishIds.append(",");
                    }
                    // Формат: orderId;ISO_DateTime;STATUS;id1,id2,id3
                    writer.write(String.format("%d;%s;%s;%s",
                            o.getOrderId(),
                            o.getCreatedAt().toString(),
                            o.getStatus().name(),
                            dishIds));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Помилка текстового збереження замовлень: " + e.getMessage());
        }
    }

    public static List<Order> loadOrdersText(List<Dish> availableMenu) {
        List<Order> loaded = new ArrayList<>();
        if (!Files.exists(ORDERS_TXT_PATH)) {
            return loaded;
        }
        try (BufferedReader reader = Files.newBufferedReader(ORDERS_TXT_PATH)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(";");
                int orderId = Integer.parseInt(p[0]);
                OrderStatus status = OrderStatus.valueOf(p[2]);

                Order order = new Order(orderId);
                order.setStatus(status);

                if (p.length >= 4 && !p[3].isBlank()) {
                    for (String idStr : p[3].split(",")) {
                        int dishId = Integer.parseInt(idStr.trim());
                        for (Dish d : availableMenu) {
                            if (d.getId() == dishId) {
                                order.addDish(d);
                                break;
                            }
                        }
                    }
                }
                loaded.add(order);
            }
        } catch (IOException e) {
            System.err.println("Помилка читання текстових замовлень: " + e.getMessage());
        }
        return loaded;
    }

    // ЗАВДАННЯ 3: Перевірка файлів та розмірів через NIO.2 (Path / Files)
    public static void printStorageFilesInfo() {
        System.out.println("\n--- СТАН ФАЙЛІВ СХОВИЩА (NIO.2 Path & Files) ---");
        Path[] paths = {MENU_BIN_PATH, ORDERS_BIN_PATH, MENU_TXT_PATH, ORDERS_TXT_PATH};
        for (Path path : paths) {
            try {
                if (Files.exists(path)) {
                    long size = Files.size(path);
                    System.out.printf("  [OK] %-22s | Розмір: %6d байт\n", path, size);
                } else {
                    System.out.printf("  [--] %-22s | Файл ще не створено\n", path);
                }
            } catch (IOException e) {
                System.err.println("Помилка отримання розміру " + path + ": " + e.getMessage());
            }
        }
    }


    // ЗАВДАННЯ 4: Створення ZIP-бекапу та відновлення з архіву
    public static Path createZipBackup() throws IOException {
        ensureDirectoriesExist();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path zipPath = BACKUP_DIR.resolve("backup_" + timestamp + ".zip");

        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath));
             Stream<Path> dataFiles = Files.list(DATA_DIR)) {

            for (Path file : dataFiles.toList()) {
                if (Files.isRegularFile(file)) {
                    ZipEntry entry = new ZipEntry(file.getFileName().toString());
                    zos.putNextEntry(entry);
                    Files.copy(file, zos);
                    zos.closeEntry();
                }
            }
        }
        return zipPath;
    }

    public static boolean restoreLatestZipBackup() throws IOException {
        if (!Files.exists(BACKUP_DIR)) {
            return false;
        }
        Optional<Path> latestZip;
        try (Stream<Path> backups = Files.list(BACKUP_DIR)) {
            latestZip = backups
                    .filter(p -> p.toString().endsWith(".zip"))
                    .max(Comparator.comparing(p -> p.getFileName().toString()));
        }

        if (latestZip.isEmpty()) {
            return false;
        }

        ensureDirectoriesExist();
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(latestZip.get()))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path targetFile = DATA_DIR.resolve(entry.getName());
                Files.copy(zis, targetFile, StandardCopyOption.REPLACE_EXISTING);
                zis.closeEntry();
            }
        }
        System.out.println("Відновлено з архіву: " + latestZip.get());
        return true;
    }

    private static List<Dish> createInitialMenu() {
        List<Dish> initial = new ArrayList<>();

        initial.add(new StandardDish(1, "Борщ", "Перші страви", 120.0, 15));
        initial.add(new StandardDish(2, "Салат Цезар", "Салати", 160.0, 10));
        initial.add(new StandardDish(3, "Тірамісу", "Десерти", 95.0, 5));

        initial.add(new HotDish(4, "Стейк Рібай", 350.0, 25, 300, 1));
        initial.add(new HotDish(5, "Крильця Баффало", 180.0, 20, 250, 3));
        initial.add(new HotDish(6, "Паста Карбонара", 190.0, 18, 280, 0));

        initial.add(new Drink(7, "Лимонад М'ятний", 65.0, 5, 400, false));
        initial.add(new Drink(8, "Капучино", 55.0, 5, 250, false));
        initial.add(new Drink(9, "Пиво Крафтове", 90.0, 3, 500, true));

        saveMenu(initial);
        saveMenuText(initial);
        return initial;
    }
}