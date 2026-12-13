public record DishFilter(String category, double maxPrice) {

    public DishFilter {
        if (maxPrice < 0) {
            maxPrice = Double.MAX_VALUE;
        }
    }

    public boolean matches(Dish dish) {
        boolean matchCategory = (category == null || category.isBlank() || dish.getCategory().equalsIgnoreCase(category));
        boolean matchPrice = dish.getPrice() <= maxPrice;
        return matchCategory && matchPrice;
    }
}
