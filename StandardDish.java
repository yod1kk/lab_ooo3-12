public class StandardDish extends Dish {
    private static final long serialVersionUID = 1L;

    public StandardDish(int id, String name, String category, double price, int cookingTimeMinutes) {
        super(id, name, category, price, cookingTimeMinutes);

    }
    @Override
    public String getDetails() {
        return "Стандартна подача";
    }
    @Override
    public double calculateDiscountPrice(double discountPercent) {
        return getPrice() * (1.0 - discountPercent / 100.0);
    }
    // Шаблон GoF: Будівельник (Builder) для стандартних страв
    public static class Builder {
        private int id = 1;
        private String name = "Стандартна страва";
        private String category = "Основні страви";
        private double price = 90.0;
        private int cookingTimeMinutes = 10;

        public Builder id(int id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder price(double price) { this.price = price; return this; }
        public Builder cookingTime(int minutes) { this.cookingTimeMinutes = minutes; return this; }

        public StandardDish build() {
            return new StandardDish(id, name, category, price, cookingTimeMinutes);
        }
    }
}
