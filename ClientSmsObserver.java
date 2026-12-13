// Конкретний спостерігач: імітує надсилання SMS-сповіщення клієнту
public class ClientSmsObserver implements OrderObserver {
    private final String clientPhone;

    public ClientSmsObserver(String clientPhone) {
        this.clientPhone = clientPhone;
    }

    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        System.out.printf("   [SMS на %s] Статус вашого замовлення #%d змінено: '%s' -> '%s'.\n",
                clientPhone, order.getOrderId(), oldStatus.getDescription(), newStatus.getDescription());
    }
}