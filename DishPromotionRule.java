// Завдання 2 ЛР12: Власний функціональний інтерфейс для гнучкого розрахунку акційної ціни страви
@FunctionalInterface
public interface DishPromotionRule {
    double calculatePromoPrice(Dish dish);
}