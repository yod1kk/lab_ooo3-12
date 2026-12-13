import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextService {

    // 1. Телефон клієнта: "+380" та рівно 9 цифр
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+380\\d{9}$");

    // 2. Email клієнта: локальна частина, '@', домен та зона (2..6 літер)
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$");

    // 3. Промокод ресторану: 3 великі латинські літери, '-', 4 цифри (VIP-2026)
    private static final Pattern PROMO_PATTERN = Pattern.compile("^[A-Z]{3}-\\d{4}$");

    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        Matcher matcher = PHONE_PATTERN.matcher(phone.trim());
        return matcher.matches();
    }

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPromoCode(String promo) {
        if (promo == null) return false;
        return PROMO_PATTERN.matcher(promo.trim()).matches();
    }

    // Розбір CSV-рядка через методи String + створення об'єкта через DishFactory (Factory Method)
    public static Dish parseDishFromCsv(String csvLine, int newId) {
        String cleaned = csvLine.trim();

        int commentIndex = cleaned.indexOf('#');
        if (commentIndex != -1) {
            cleaned = cleaned.substring(0, commentIndex).trim();
        }

        String[] parts = cleaned.split(";");
        if (parts.length < 5) {
            throw new IllegalArgumentException("Недостатньо даних у CSV-рядку: " + csvLine);
        }

        String type = parts[0].trim().toUpperCase();
        String name = parts[1].trim();

        if ((type.equals("HOT") || type.equals("DRINK")) && parts.length >= 6) {
            double price = Double.parseDouble(parts[2].trim().replace(',', '.'));
            int time = Integer.parseInt(parts[3].trim());
            String extra1 = parts[4].trim();
            String extra2 = type.equals("DRINK") ? parts[5].trim().toLowerCase() : parts[5].trim();
            return DishFactory.createDish(type, newId, name, price, time, extra1, extra2);
        } else {
            String category = parts[2].trim();
            double price = Double.parseDouble(parts[3].trim().replace(',', '.'));
            int time = Integer.parseInt(parts[4].trim());
            return DishFactory.createDish("STD", newId, name, price, time, category, "");
        }
    }

    // Формування чека через StringBuilder із використанням Singleton RestaurantConfig
    public static String buildFormattedReceipt(Order order, String clientPhone, String clientEmail) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        RestaurantConfig config = RestaurantConfig.getInstance();
        StringBuilder sb = new StringBuilder();

        sb.append("+----------------------------------------------------------+\n"); // 1
        sb.append("|                  ФІСКАЛЬНИЙ ЧЕК ЗАМОВЛЕННЯ               |\n"); // 2
        sb.append("+----------------------------------------------------------+\n"); // 3
        sb.append(String.format("| %-20s : #%-32d |\n", "Номер замовлення", order.getOrderId())); // 4
        sb.append(String.format("| %-20s : %-33s |\n", "Дата та час", order.getCreatedAt().format(fmt))); // 5
        sb.append(String.format("| %-20s : %-33s |\n", "Статус", order.getStatus().getDescription())); // 6
        sb.append(String.format("| %-20s : %-33s |\n", "Телефон клієнта", clientPhone)); // 7
        sb.append(String.format("| %-20s : %-33s |\n", "Email клієнта", clientEmail)); // 8
        sb.append("+----+----------------------+--------------+---------------+\n"); // 9
        sb.append(String.format("| %-2s | %-20s | %-12s | %-13s |\n", "№", "Назва страви", "Час (хв)", "Ціна (" + config.getCurrency() + ")")); // 10
        sb.append("+----+----------------------+--------------+---------------+\n"); // 11

        int index = 1;
        for (Dish dish : order.getItems()) {
            sb.append(String.format("| %2d | %-20s | %12d | %13.2f |\n",
                    index++, dish.getName(), dish.getCookingTimeMinutes(), dish.getPrice())); // 12+
        }

        sb.append("+----+----------------------+--------------+---------------+\n"); // 13
        sb.append(String.format("| %-41s | %13d |\n", "Орієнтовний час очікування (хв):", order.estimateCookingTime())); // 14
        sb.append(String.format("| %-41s | %13d |\n", "Загальна кількість позицій:", order.getItems().size())); // 15
        sb.append("+-------------------------------------------+--------------+\n"); // 16
        sb.append(String.format("| %-41s | %10.2f %s |\n", "РАЗОМ ДО СПЛАТИ:", order.calculateTotalCost(), config.getCurrency())); // 17
        sb.append("+----------------------------------------------------------+\n"); // 18
        sb.append("|              Дякуємо, що обрали наш ресторан!            |\n"); // 19
        sb.append("+----------------------------------------------------------+\n"); // 20

        sb.insert(0, "\n================ РЕСТОРАН \"" + config.getRestaurantName() + "\" ================\n"); // 21

        return sb.toString();
    }

    public static void printAndSaveReceipt(Order order, String clientPhone, String clientEmail) {
        String receiptText = buildFormattedReceipt(order, clientPhone, clientEmail);

        System.out.println(receiptText);
        String fileName = String.format("receipt_order_%d.txt", order.getOrderId());
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.printf("%s", receiptText);
            System.out.printf("Чек успішно експортовано у текстовий файл: %s\n", fileName);
        } catch (IOException e) {
            System.err.println("Помилка запису чека у файл: " + e.getMessage());
        }
    }

    public static void runConcatenationBenchmark() {
        final int iterations = 100_000;
        System.out.printf("\n--- БЕНЧМАРК КОНКАТЕНАЦІЇ (%d ітерацій) ---\n", iterations);

        long startPlus = System.currentTimeMillis();
        String resultPlus = "";
        for (int i = 0; i < iterations; i++) {
            resultPlus += "a";
        }
        long timePlus = System.currentTimeMillis() - startPlus;

        long startSb = System.currentTimeMillis();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < iterations; i++) {
            sb.append("a");
        }
        String resultSb = sb.toString();
        long timeSb = System.currentTimeMillis() - startSb;

        System.out.printf("Оператор '+'  : %5d мс (довжина рядка: %d)\n", timePlus, resultPlus.length());
        System.out.printf("StringBuilder : %5d мс (довжина рядка: %d)\n", timeSb, resultSb.length());

        // Висновок: String є незмінним (immutable), тому "+=" у циклі щоразу створює новий об'єкт у пам'яті (O(n^2)).
        // StringBuilder змінює внутрішній буфер символів (O(n)), тому працює у сотні разів швидше.
    }
}