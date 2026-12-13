import java.util.List;

public class RestaurantFacade {
    private final Repository<Dish> menuRepo;
    private final Repository<Order> orderRepo;

    public RestaurantFacade(Repository<Dish> menuRepo, Repository<Order> orderRepo) {
        this.menuRepo = menuRepo;
        this.orderRepo = orderRepo;
    }

    public Order placeCompleteOrder(List<Integer> dishIds, String serviceType, String phone, String email) {
        Order order = new Order(orderRepo.generateNextId());
        order.setServiceType(serviceType);

        for (Integer id : dishIds) {
            menuRepo.findById(id).ifPresent(order::addDish);
        }

        // Підключаємо спостерігачів та змінюємо статус
        order.addObserver(new KitchenObserver());
        order.addObserver(new AuditLogObserver());
        order.setStatus(OrderStatus.READY);

        // Зберігаємо у бінарний та текстовий формати, друкуємо чек і логуємо
        orderRepo.add(order);
        DataManager.saveOrders(orderRepo.getAll());
        DataManager.saveOrdersText(orderRepo.getAll());
        TextService.printAndSaveReceipt(order, phone, email);
        AppLogger.log("Facade: оформлено замовлення #" + order.getOrderId() + " (" + serviceType + ")");

        return order;
    }

    public Dish importDishViaFacade(String csvLine) {
        Dish dish = TextService.parseDishFromCsv(csvLine, menuRepo.generateNextId());
        menuRepo.add(dish);
        DataManager.saveMenu(menuRepo.getAll());
        DataManager.saveMenuText(menuRepo.getAll());
        AppLogger.log("Facade: імпортовано страву " + dish.getName());
        return dish;
    }
}