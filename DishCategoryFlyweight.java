// Шаблон GoF: Легковаговик (Flyweight) №1 — спільні метадані категорії для об'єктів Dish
public class DishCategoryFlyweight {
    private final String categoryName;
    private final String servingTemperature;
    private final String tableware;

    public DishCategoryFlyweight(String categoryName, String servingTemperature, String tableware) {
        this.categoryName = categoryName;
        this.servingTemperature = servingTemperature;
        this.tableware = tableware;
    }

    public String getCategoryName() { return categoryName; }
    public String getServingTemperature() { return servingTemperature; }
    public String getTableware() { return tableware; }

    public String formatServingInfo(String dishName) {
        return String.format("%s [Подача: %s, посуд: %s]", dishName, servingTemperature, tableware);
    }
}