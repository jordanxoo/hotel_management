package hotel.management;

import java.util.Date;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public abstract class Room {
    protected int roomNumber;
    protected boolean isReserved;
    protected Minibar minibar;

    public Room(int roomNumber) {
        this.roomNumber = roomNumber;
        this.isReserved = false;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public boolean isReserved() {
        return isReserved;
    }

    public void reserve() {
        isReserved = true;
    }

    public void freeRoom() {
        isReserved = false;
    }

    public abstract String getDescription();
    public abstract double getPrice();

    public static boolean isRoomFreeOnDate(int roomNumber, Date arrivalDate, Date departureDate) {
        try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int fileRoomNumber = Integer.parseInt(parts[0]);
                Date fileArrival = dateFormat.parse(parts[4]);
                Date fileDeparture = dateFormat.parse(parts[5]);

                if (fileRoomNumber == roomNumber && (
                        (arrivalDate.before(fileDeparture) && departureDate.after(fileArrival)) ||
                                arrivalDate.equals(fileArrival) || departureDate.equals(fileDeparture))) {
                    return false;
                }
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
        return true;
    }

    public static class Minibar {
        private String type;

        public Minibar(String type) {
            this.type = type;
        }

        public String getType() {
            return type;
        }
    }

    public static class StandardRoom extends Room {
        public StandardRoom(int roomNumber) {
            super(roomNumber);
            this.minibar = new Minibar("Standard");
        }

        @Override
        public String getDescription() {
            return "Standard Room - Room No. " + roomNumber + " with " + minibar.getType() + " minibar";
        }

        @Override
        public double getPrice() {
            return 100.0;
        }
    }

    public static class ExecutiveRoom extends Room {
        public ExecutiveRoom(int roomNumber) {
            super(roomNumber);
            this.minibar = new Minibar("Exclusive");
        }

        @Override
        public String getDescription() {
            return "Executive Room - Room No. " + roomNumber + " with " + minibar.getType() + " minibar";
        }

        @Override
        public double getPrice() {
            return 200.0;
        }
    }

    public static class SuiteRoom extends Room {
        public SuiteRoom(int roomNumber) {
            super(roomNumber);
            this.minibar = new Minibar("All Inclusive");
        }

        @Override
        public String getDescription() {
            return "Suite Room - Room No. " + roomNumber + " with " + minibar.getType() + " minibar";
        }

        @Override
        public double getPrice() {
            return 300.0;
        }
    }
}