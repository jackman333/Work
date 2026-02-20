package zjc.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class OrderNoGenerator {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static String lastDate = "";
    private static final AtomicLong sequence = new AtomicLong(0);
    private static final int MAX_SEQUENCE = 9999;

    public static synchronized String generate(String prefix) {
        LocalDateTime now = LocalDateTime.now();
        String currentDate = now.format(DATE_FORMATTER);

        if (!currentDate.equals(lastDate)) {
            lastDate = currentDate;
            sequence.set(0);
        }

        long seq = sequence.incrementAndGet();
        if (seq > MAX_SEQUENCE) {
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return generate(prefix);
        }

        return prefix + currentDate + String.format("%04d", seq);
    }
}
