import java.io.Serializable;

public enum OrderStatus implements Serializable {
    COOKING("Готується на кухні", 1),
    READY("Готово до видачі", 2),
    COMPLETED("Виконано (Сплачено)", 3),
    CANCELLED("Скасовано", 0);

    private final String description;
    private final int stepCode;

    OrderStatus(String description, int stepCode) {
        this.description = description;
        this.stepCode = stepCode;
    }

    public String getDescription() { return description; }
    public int getStepCode() { return stepCode; }

    public boolean isFinished() {
        return this == COMPLETED || this == CANCELLED;
    }
}