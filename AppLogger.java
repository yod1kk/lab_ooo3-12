import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

public class AppLogger {
    private static final Path LOGS_DIR = Paths.get("logs");
    private static final int MAX_LINES_PER_FILE = 5; // Ротація після кожних 5 рядків
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static int currentFileIndex = 1;
    private static int currentLineCount = 0;

    public static void log(String action) {
        try {
            if (!Files.exists(LOGS_DIR)) {
                Files.createDirectories(LOGS_DIR);
            }

            if (currentLineCount >= MAX_LINES_PER_FILE) {
                currentFileIndex++;
                currentLineCount = 0;
            }

            Path logFile = getCurrentLogPath();
            String logEntry = String.format("[%s] %s", LocalDateTime.now().format(TIME_FMT), action);

            try (BufferedWriter writer = Files.newBufferedWriter(
                    logFile,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                writer.write(logEntry);
                writer.newLine();
                currentLineCount++;
            }
        } catch (IOException e) {
            System.err.println("Помилка запису в лог-файл: " + e.getMessage());
        }
    }

    public static Path getCurrentLogPath() {
        return LOGS_DIR.resolve("app_log_" + currentFileIndex + ".txt");
    }

    public static int deleteOldLogs() {
        if (!Files.exists(LOGS_DIR)) {
            return 0;
        }
        int deletedCount = 0;
        Path activeLog = getCurrentLogPath().getFileName();

        try (Stream<Path> files = Files.list(LOGS_DIR)) {
            for (Path path : files.toList()) {
                if (!path.getFileName().equals(activeLog) && Files.deleteIfExists(path)) {
                    deletedCount++;
                }
            }
        } catch (IOException e) {
            System.err.println("Помилка очищення старих логів: " + e.getMessage());
        }
        return deletedCount;
    }
}