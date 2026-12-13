import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Order implements Identifiable, Iterable<Dish> {
    private static final long serialVersionUID = 1L;

    private int orderId;
    private List<Dish> items;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private transient List<OrderObserver> observers = new ArrayList<>();
    private transient PricingStrategy pricingStrategy = new RegularPricingStrategy();
    private transient ServiceTypeFlyweight serviceFlyweight = FlyweightFactory.getServiceFlyweight("У залі");

    public Order(int orderId) {
        this.orderId = orderId;
        this.items = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.COOKING;
    }


    public Order(Order other, boolean deepCopy) {
        this.orderId = other.orderId;
        this.createdAt = other.createdAt;
        this.status = other.status;

        if (deepCopy) {

            this.items = new ArrayList<>(other.items);
        } else {
            this.items = other.items;
        }
    }

    public void addDish(Dish dish) {
        if (dish != null) items.add(dish);
    }

    public boolean removeDishById(int id) {
        return items.removeIf(dish -> dish.getId() == id);
    }

    public double calculateTotalCost() {
        return items.stream()
                .map(Dish::getPrice)
                .reduce(0.0, Double::sum);
    }

    public int estimateCookingTime() {
        return items.stream()
                .mapToInt(Dish::getCookingTimeMinutes)
                .max()
                .orElse(0);
    }

    public OrderSummary toSummary() {
        return new OrderSummary(orderId, createdAt, items.size(), calculateTotalCost());
    }

    public void printReceipt() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        System.out.println("\n==================================================");
        System.out.println("                РЕСТОРАН \"Смачно & Швидко\"        ");
        System.out.println("                     ЧЕК ЗАМОВЛЕННЯ               ");
        System.out.println("==================================================");
        System.out.printf("Номер замовлення: #%d\n", orderId);
        System.out.printf("Дата та час:      %s\n", createdAt.format(formatter));
        System.out.printf("Статус:           %s\n", status.getDescription());
        System.out.println("--------------------------------------------------");
        System.out.println("Позиції:");

        if (items.isEmpty()) {
            System.out.println("  (Замовлення порожнє)");
        } else {
            for (int i = 0; i < items.size(); i++) {
                Dish dish = items.get(i);
                System.out.printf(" %2d. %-24s %8.2f грн\n", (i + 1), dish.getName(), dish.getPrice());
            }
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Час очікування:   близько %d хв\n", estimateCookingTime());
        System.out.printf("РАЗОМ ДО СПЛАТИ:  %10.2f грн\n", calculateTotalCost());
        System.out.println("==================================================\n");
    }

    // Гетери та сетери
    public int getOrderId() { return orderId; }
    public List<Dish> getItems() { return items; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) {
        if (status != null && this.status != status) {
            OrderStatus oldStatus = this.status;
            this.status = status;
            notifyObservers(oldStatus, status);
        }
    }

    // Замовлення порівнюються за унікальним номером замовлення (orderId)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return orderId == order.orderId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    @Override
    public String toString() {
        return String.format("Order{id=%d, itemsCount=%d, status=%s, total=%.2f}",
                orderId, items.size(), status.name(), calculateTotalCost());
    }
    @Override
    public int getId() {
        return orderId;
    }
    @Override
    public Iterator<Dish> iterator() {
        return new OrderDishIterator();
    }

    private class OrderDishIterator implements Iterator<Dish> {
        private int currentIndex = 0;

        @Override
        public boolean hasNext() {
            return currentIndex < items.size();
        }

        @Override
        public Dish next() {
            if (!hasNext()) {
                throw new NoSuchElementException("Більше немає страв у цьому замовленні.");
            }
            return items.get(currentIndex++);
        }
    }
    // Шаблон GoF: Будівельник (Builder) для покрокового формування замовлення
    public static class Builder {
        private int orderId = 1;
        private OrderStatus status = OrderStatus.COOKING;
        private final List<Dish> items = new ArrayList<>();

        public Builder orderId(int orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder status(OrderStatus status) {
            this.status = status;
            return this;
        }

        public Builder addDish(Dish dish) {
            if (dish != null) {
                this.items.add(dish);
            }
            return this;
        }

        public Order build() {
            Order order = new Order(orderId);
            order.setStatus(status);
            for (Dish dish : items) {
                order.addDish(dish);
            }
            return order;
        }
    }
    public void addObserver(OrderObserver observer) {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(OrderObserver observer) {
        if (observers != null) {
            observers.remove(observer);
        }
    }

    private void notifyObservers(OrderStatus oldStatus, OrderStatus newStatus) {
        if (observers == null) return;
        for (OrderObserver observer : observers) {
            observer.onOrderStatusChanged(this, oldStatus, newStatus);
        }
    }

    // --- Методи патерну Стратегія (Strategy) ---
    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        if (pricingStrategy != null) {
            this.pricingStrategy = pricingStrategy;
        }
    }

    public PricingStrategy getPricingStrategy() {
        if (pricingStrategy == null) {
            pricingStrategy = new RegularPricingStrategy();
        }
        return pricingStrategy;
    }

    public double calculateFinalPriceWithStrategy() {
        return getPricingStrategy().calculateFinalPrice(this);
    }
    // --- Методи патерну Легковаговик (Flyweight) для класу Order ---
    public void setServiceType(String serviceType) {
        this.serviceFlyweight = FlyweightFactory.getServiceFlyweight(serviceType);
    }

    public ServiceTypeFlyweight getServiceFlyweight() {
        if (serviceFlyweight == null) {
            serviceFlyweight = FlyweightFactory.getServiceFlyweight("У залі");
        }
        return serviceFlyweight;
    }
}