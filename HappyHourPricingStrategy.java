public class HappyHourPricingStrategy implements PricingStrategy {
    @Override
    public double calculateFinalPrice(Order order) {
        // Знижка 15% на все замовлення у щасливі години
        return order.calculateTotalCost() * 0.85;
    }

    @Override
    public String getStrategyName() {
        return "Акція «Щасливі години» (-15%)";
    }
}