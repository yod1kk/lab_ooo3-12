// Шаблон GoF: Стратегія (Strategy) — змінний алгоритм розрахунку підсумкової вартості замовлення
public interface PricingStrategy {
    double calculateFinalPrice(Order order);
    String getStrategyName();
}