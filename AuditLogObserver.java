// Конкретний спостерігач: автоматично фіксує зміну статусу у файл логів AppLogger
public class AuditLogObserver implements OrderObserver {
    @Override
    public void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        String message = String.format("Observer -> Замовлення #%d змінило статус із %s на %s",
                order.getOrderId(), oldStatus.name(), newStatus.name());
        AppLogger.log(message);
        System.out.println("   [Журнал аудиту] Подію автоматично записано в лог.");
    }
}