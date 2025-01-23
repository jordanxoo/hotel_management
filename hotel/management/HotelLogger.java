package hotel.management;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class HotelLogger {
    private static final Logger logger = new Logger() {
        @Override
        public void log(String message) {
            System.out.println("LOG: " + message);
            LogEntry logEntry = new LogEntry(message);
            logToSerializedFile(logEntry);
        }

        private void logToSerializedFile(LogEntry logEntry) {
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream("applicationLog.ser", true))) {
                oos.writeObject(logEntry);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    };

    public static Logger getLogger() {
        return logger;
    }
}