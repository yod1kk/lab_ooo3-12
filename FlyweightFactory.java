import java.util.HashMap;
import java.util.Map;

// Фабрика легковаговиків: кешує спільні об'єкти та економить пам'ять
public class FlyweightFactory {
    private static final Map<String, DishCategoryFlyweight> categoryCache = new HashMap<>();
    private static final Map<String, ServiceTypeFlyweight> serviceCache = new HashMap<>();

    public static DishCategoryFlyweight getCategoryFlyweight(String category) {
        String key = (category == null || category.isBlank()) ? "Загальне" : category.trim();
        return categoryCache.computeIfAbsent(key, cat -> switch (cat.toLowerCase()) {
            case "гаряче" -> new DishCategoryFlyweight(cat, "Гаряча (65–75°C)", "Керамічна тарілка з підігрівом");
            case "напої" -> new DishCategoryFlyweight(cat, "Охолоджена / Тепла", "Скляний келих або чашка");
            case "десерти" -> new DishCategoryFlyweight(cat, "Кімнатна / Прохолодна", "Десертна тарілка");
            case "салати" -> new DishCategoryFlyweight(cat, "Охолоджена (8–12°C)", "Глибока салатниця");
            default -> new DishCategoryFlyweight(cat, "Стандартна подача", "Класичний столовий посуд");
        });
    }

    public static ServiceTypeFlyweight getServiceFlyweight(String serviceType) {
        String key = (serviceType == null || serviceType.isBlank()) ? "У залі" : serviceType.trim();
        return serviceCache.computeIfAbsent(key, type -> switch (type.toLowerCase()) {
            case "доставка" -> new ServiceTypeFlyweight("Доставка кур'єром", "Термосумка + еко-бокси", 50.0);
            case "самовивіз" -> new ServiceTypeFlyweight("Самовивіз (To-Go)", "Крафтовий пакет + прибори", 10.0);
            default -> new ServiceTypeFlyweight("У залі ресторану", "Сервірування столу офіціантом", 0.0);
        });
    }
    public static int getCategoryCacheSize() {
        return categoryCache.size();
    }
    public static int getServiceCacheSize() {
        return serviceCache.size();
    }
}