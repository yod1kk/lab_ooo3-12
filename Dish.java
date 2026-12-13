import java.io.Serializable;
import java.util.Objects;

public abstract class Dish implements Identifiable, Comparable<Dish> {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String category;
    private double price;
    private int cookingTimeMinutes;
    private transient DishCategoryFlyweight categoryFlyweight;

    public Dish(int id, String name, String category, double price, int cookingTimeMinutes) {

        this.id = id;
        setName(name);
        this.category = category;
        setPrice(price);
        setCookingTimeMinutes(cookingTimeMinutes);
    }


    // абстрактні методи
    public abstract String getDetails();
    public abstract double calculateDiscountPrice(double discountPercent);

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidMenuDataException("name", name, "Назва страви не може бути порожньою");
        }
        this.name = name;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = category;
        this.categoryFlyweight = FlyweightFactory.getCategoryFlyweight(category);
    }


    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (price <= 0) {
            throw new InvalidMenuDataException("price", price, "Ціна має бути більшою за 0");
        }
        this.price = price;
    }

    public int getCookingTimeMinutes() { return cookingTimeMinutes; }
    public void setCookingTimeMinutes(int cookingTimeMinutes) {
        if (cookingTimeMinutes <= 0) {
            throw new InvalidMenuDataException("cookingTimeMinutes", cookingTimeMinutes, "Час приготування має бути більшим за 0");
        }
        this.cookingTimeMinutes = cookingTimeMinutes;
    }
    public DishCategoryFlyweight getCategoryFlyweight() {
        if (categoryFlyweight == null) {
            categoryFlyweight = FlyweightFactory.getCategoryFlyweight(category);
        }
        return categoryFlyweight;
    }

    public void displayInfo() {
        System.out.printf("[%d] %-18s | Категорія: %-10s | Ціна: %7.2f грн | Час: %2d хв | %s\n",
                id, name, category, price, cookingTimeMinutes, getDetails());
    }

    // Об'єкти порівнюються за унікальним id та назвою страви
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Dish dish = (Dish) o;
        return id == dish.id && Objects.equals(name, dish.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return String.format("Dish{id=%d, name='%s', category='%s', price=%.2f, time=%d}",
                id, name, category, price, cookingTimeMinutes);
    }
    @Override
    public int compareTo(Dish other) {
        return this.name.compareToIgnoreCase(other.name);
    }
}
