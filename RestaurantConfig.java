// Шаблон GoF: Потокостійкий Одинак (Thread-Safe Singleton через Double-Checked Locking)
public class RestaurantConfig {
    private static volatile RestaurantConfig instance;

    private String restaurantName;
    private String address;
    private String currency;
    private double maxAlcoholDiscount;

    private RestaurantConfig() {
        this.restaurantName = "СМАЧНО & ШВИДКО";
        this.address = "м. Черкаси, бульв. Шевченка, 100";
        this.currency = "грн";
        this.maxAlcoholDiscount = 10.0;
    }

    public static RestaurantConfig getInstance() {
        if (instance == null) {
            synchronized (RestaurantConfig.class) {
                if (instance == null) {
                    instance = new RestaurantConfig();
                }
            }
        }
        return instance;
    }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCurrency() { return currency; }
    public double getMaxAlcoholDiscount() { return maxAlcoholDiscount; }

    @Override
    public String toString() {
        return String.format("Ресторан \"%s\" (%s) | Валюта: %s | Макс. знижка на алкоголь: %.0f%%",
                restaurantName, address, currency, maxAlcoholDiscount);
    }
}