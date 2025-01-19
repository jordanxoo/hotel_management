package hotel.management;

import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;

public class HotelLogger {
    private static final Logger logger = new Logger() {
        @Override
        public void log(String message) {
            System.out.println("LOG: " + message);
            LogEntry logEntry = new LogEntry(message);
            logToTextFile(logEntry);
            logToSerializedFile(logEntry);
        }

        private void logToTextFile(LogEntry logEntry) {
            try (PrintWriter out = new PrintWriter(new FileWriter("applicationLog.txt", true))) {
                out.println(logEntry.getTimestamp() + " - " + logEntry.getMessage());
            } catch (IOException e) {
                e.printStackTrace();
            }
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