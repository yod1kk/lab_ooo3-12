// Шаблон GoF: Фабричний метод (Factory Method) для створення кінцевих класів ієрархії Dish
public class DishFactory {

    public static Dish createDish(String type, int id, String name, double price,
                                  int cookingTime, String extra1, String extra2) {
        if (type == null || type.isBlank()) {
            throw new InvalidMenuDataException("type", type, "Тип страви не може бути порожнім");
        }

        return switch (type.trim().toUpperCase()) {
            case "HOT" -> {
                int weight = Integer.parseInt(extra1.trim());
                int spice = Integer.parseInt(extra2.trim());
                yield new HotDish(id, name, price, cookingTime, weight, spice);
            }
            case "DRINK" -> {
                int volume = Integer.parseInt(extra1.trim());
                boolean isAlcoholic = Boolean.parseBoolean(extra2.trim());
                yield new Drink(id, name, price, cookingTime, volume, isAlcoholic);
            }
            case "STD", "STANDARD" -> {
                String category = (extra1 == null || extra1.isBlank()) ? "Основні страви" : extra1.trim();
                yield new StandardDish(id, name, category, price, cookingTime);
            }
            default -> throw new InvalidMenuDataException("type", type, "Невідомий тип страви для фабрики");
        };
    }
}