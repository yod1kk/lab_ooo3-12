public class Drink extends Dish {
    private static final long serialVersionUID = 1L;

    private int volumeMl;
    private boolean isAlcoholic;

    public Drink(int id, String name, double price, int cookingTimeMinutes, int volumeMl, boolean isAlcoholic) {
        super(id, name, "Напої", price, cookingTimeMinutes);
        this.volumeMl = volumeMl;
        this.isAlcoholic = isAlcoholic;
    }

    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }

    public boolean isAlcoholic() { return isAlcoholic; }
    public void setAlcoholic(boolean alcoholic) { isAlcoholic = alcoholic; }

    @Override
    public String getDetails() {
        String alcoholTag = isAlcoholic ? "Алкогольний" : "Безалкогольний";
        return String.format("%d мл (%s)", volumeMl, alcoholTag);
    }

    @Override
    public double calculateDiscountPrice(double discountPercent) {
        // На алкогольні напої знижка обмежена максимум 10%
        double actualDiscount = isAlcoholic ? Math.min(discountPercent, 10.0) : discountPercent;
        return getPrice() * (1.0 - (actualDiscount / 100.0));
    }
    // Обґрунтування equals/hashCode: напої порівнюються за полями базового класу Dish (id, name),
    // а також за об'ємом (volumeMl) та вмістом алкоголю (isAlcoholic).
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Drink drink)) return false;
        if (!super.equals(o)) return false;
        return volumeMl == drink.volumeMl && isAlcoholic == drink.isAlcoholic;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(super.hashCode(), volumeMl, isAlcoholic);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" -> Drink{volumeMl=%d, isAlcoholic=%s}", volumeMl, isAlcoholic);
    }
    // Шаблон GoF: Будівельник (Builder) для напоїв
    public static class Builder {
        private int id = 1;
        private String name = "Напій";
        private double price = 50.0;
        private int cookingTimeMinutes = 3;
        private int volumeMl = 250;
        private boolean isAlcoholic = false;

        public Builder id(int id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder price(double price) { this.price = price; return this; }
        public Builder cookingTime(int minutes) { this.cookingTimeMinutes = minutes; return this; }
        public Builder volumeMl(int volumeMl) { this.volumeMl = volumeMl; return this; }
        public Builder alcoholic(boolean isAlcoholic) { this.isAlcoholic = isAlcoholic; return this; }

        public Drink build() {
            return new Drink(id, name, price, cookingTimeMinutes, volumeMl, isAlcoholic);
        }
    }
}
