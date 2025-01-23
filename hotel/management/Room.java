package hotel.management;

import java.util.Date;
import java.io.Serializable;
import java.util.List;

public abstract class Room implements Serializable {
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
        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        for (DataManager.ReservationEntry entry : reservations) {
            if (entry.getRoomNumber() == roomNumber) {
                Guest guest = entry.getGuest();
                Date fileArrival = guest.getArrivalDate();
                Date fileDeparture = guest.getDepartureDate();
                
                if ((arrivalDate.before(fileDeparture) && departureDate.after(fileArrival)) ||
                    arrivalDate.equals(fileArrival) || departureDate.equals(fileDeparture)) {
                    return false;
                }
            }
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