// Шаблон GoF: Спостерігач (Observer) — власний інтерфейс підписника на зміни стану Order
public interface OrderObserver {
    void onOrderStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus);
}