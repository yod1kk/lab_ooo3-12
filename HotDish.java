public class HotDish extends Dish {
    private static final long serialVersionUID = 1L;

    private int weightGrams;
    private int spiceLevel; // 0..3

    public HotDish(int id, String name, double price, int cookingTimeMinutes, int weightGrams, int spiceLevel) {
        super(id, name, "Гаряче", price, cookingTimeMinutes);
        this.weightGrams = weightGrams;
        this.spiceLevel = Math.max(0, Math.min(spiceLevel, 3));
    }

    public int getWeightGrams() { return weightGrams; }
    public void setWeightGrams(int weightGrams) { this.weightGrams = weightGrams; }

    public int getSpiceLevel() { return spiceLevel; }
    public void setSpiceLevel(int spiceLevel) {
        this.spiceLevel = Math.max(0, Math.min(spiceLevel, 3));
    }

    @Override
    public String getDetails() {
        String peppers = "*".repeat(spiceLevel);
        String spiceStr = peppers.isEmpty() ? "не гостре" : spiceLevel + "/3 (" + peppers + ")";
        return String.format("%d г, гострота: %s", weightGrams, spiceStr);
    }

    @Override
    public double calculateDiscountPrice(double discountPercent) {
        // Повна знижка на гарячі страви
        return getPrice() * (1.0 - (discountPercent / 100.0));
    }
    // Шаблон GoF: Будівельник (Builder) для гарячих страв
    public static class Builder {
        private int id = 1;
        private String name = "Гаряча страва";
        private double price = 100.0;
        private int cookingTimeMinutes = 15;
        private int weightGrams = 250;
        private int spiceLevel = 0;

        public Builder id(int id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder price(double price) { this.price = price; return this; }
        public Builder cookingTime(int minutes) { this.cookingTimeMinutes = minutes; return this; }
        public Builder weightGrams(int grams) { this.weightGrams = grams; return this; }
        public Builder spiceLevel(int level) { this.spiceLevel = level; return this; }

        public HotDish build() {
            return new HotDish(id, name, price, cookingTimeMinutes, weightGrams, spiceLevel);
        }
    }
}