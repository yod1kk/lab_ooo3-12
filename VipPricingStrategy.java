public class VipPricingStrategy implements PricingStrategy {
    @Override
    public double calculateFinalPrice(Order order) {
        double base = order.calculateTotalCost();
        // Знижка 20%, а при замовленні понад 500 грн — додатковий бонус -50 грн
        double discounted = base * 0.80;
        return base > 500.0 ? Math.max(0, discounted - 50.0) : discounted;
    }

    @Override
    public String getStrategyName() {
        return "VIP-картка (-20% та бонус -50 грн від 500 грн)";
    }
}