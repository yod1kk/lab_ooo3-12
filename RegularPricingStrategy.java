public class RegularPricingStrategy implements PricingStrategy {
    @Override
    public double calculateFinalPrice(Order order) {
        return order.calculateTotalCost();
    }

    @Override
    public String getStrategyName() {
        return "Стандартний тариф (без знижки)";
    }
}