package hotel.management;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    static final String RESERVATIONS_FILE = "reservations.ser";
    private static final String SERVICE_REQUESTS_FILE = "service_requests.ser";

    public static void saveReservations(List<ReservationEntry> reservations) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(RESERVATIONS_FILE))) {
            oos.writeObject(reservations);
            HotelLogger.getLogger().log("Saved " + reservations.size() + " reservations");
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error saving reservations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static List<ReservationEntry> loadReservations() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(RESERVATIONS_FILE))) {
            return (List<ReservationEntry>) ois.readObject();
        } catch (FileNotFoundException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            HotelLogger.getLogger().log("Error loading reservations: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static void saveReservation(int roomNumber, Guest guest) {
        List<ReservationEntry> reservations = loadReservations();
        reservations.add(new ReservationEntry(roomNumber, guest));
        saveReservations(reservations);
    }

    public static void saveServiceRequests(List<RoomServiceRequest> requests) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(SERVICE_REQUESTS_FILE))) {
            oos.writeObject(requests);
            HotelLogger.getLogger().log("Saved " + requests.size() + " service requests");
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error saving service requests: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public static List<RoomServiceRequest> loadServiceRequests() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(SERVICE_REQUESTS_FILE))) {
            return (List<RoomServiceRequest>) ois.readObject();
        } catch (FileNotFoundException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            HotelLogger.getLogger().log("Error loading service requests: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static class ReservationEntry implements Serializable {
        private static final long serialVersionUID = 1L;
        private final int roomNumber;
        private final Guest guest;

        public ReservationEntry(int roomNumber, Guest guest) {
            this.roomNumber = roomNumber;
            this.guest = guest;
        }

        public int getRoomNumber() { return roomNumber; }
        public Guest getGuest() { return guest; }
    }
}