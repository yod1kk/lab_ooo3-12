// Конкретний спостерігач: оповіщає екран кухарів про зміну статусу замовлення
public class KitchenObserver implements OrderObserver {
    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (newStatus == OrderStatus.COOKING) {
            System.out.printf("   [Екран кухні] Замовлення #%d прийнято в роботу! Страв до приготування: %d.\n",
                    order.getOrderId(), order.getItems().size());
        } else if (newStatus == OrderStatus.CANCELLED) {
            System.out.printf("   [Екран кухні] УВАГА! Замовлення #%d скасовано, припинити приготування!\n",
                    order.getOrderId());
        }
    }
}