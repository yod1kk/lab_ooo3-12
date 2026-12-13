import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record OrderSummary(int orderId, LocalDateTime time, int itemsCount, double totalSum) implements Serializable {
    public void printBrief() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        System.out.printf("Зведення чека #%d | Дата: %s | Страв: %d | Сума: %.2f грн\n",
                orderId, time.format(fmt), itemsCount, totalSum);
    }
}