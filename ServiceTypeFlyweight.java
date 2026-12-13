// Шаблон GoF: Легковаговик (Flyweight) №2 — спільні параметри сервісу для об'єктів Order
public class ServiceTypeFlyweight {
    private final String serviceName;
    private final String packagingInfo;
    private final double serviceFee;

    public ServiceTypeFlyweight(String serviceName, String packagingInfo, double serviceFee) {
        this.serviceName = serviceName;
        this.packagingInfo = packagingInfo;
        this.serviceFee = serviceFee;
    }

    public String getServiceName() { return serviceName; }
    public String getPackagingInfo() { return packagingInfo; }
    public double getServiceFee() { return serviceFee; }

    public String formatOrderService(int orderId, double baseTotal) {
        return String.format("Замовлення #%d | Тип: %s (%s) | Разом із сервісом: %.2f грн",
                orderId, serviceName, packagingInfo, baseTotal + serviceFee);
    }
}