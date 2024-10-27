package hotel.management;

public abstract class Room {
    protected int roomNumber;
    protected boolean isReserved;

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

    // Inner classes for different room types
    public static class StandardRoom extends Room {
        public StandardRoom(int roomNumber) {
            super(roomNumber);
        }

        @Override
        public String getDescription() {
            return "Standard Room - Room No. " + roomNumber;
        }

        @Override
        public double getPrice() {
            return 100.0;
        }
    }

    public static class ExecutiveRoom extends Room {
        public ExecutiveRoom(int roomNumber) {
            super(roomNumber);
        }

        @Override
        public String getDescription() {
            return "Executive Room - Room No. " + roomNumber;
        }

        @Override
        public double getPrice() {
            return 200.0;
        }
    }

    public static class SuiteRoom extends Room {
        public SuiteRoom(int roomNumber) {
            super(roomNumber);
        }

        @Override
        public String getDescription() {
            return "Suite Room - Room No. " + roomNumber;
        }

        @Override
        public double getPrice() {
            return 300.0;
        }
    }
}
