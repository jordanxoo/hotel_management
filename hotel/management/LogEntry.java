package hotel.management;

import java.io.Serializable;
import java.time.LocalDateTime;

public class LogEntry implements Serializable {
    private final LocalDateTime timestamp;
    private final String message;

    public LogEntry(String message) {
        this.timestamp = LocalDateTime.now();
        this.message = message;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getMessage() { return message; }
}