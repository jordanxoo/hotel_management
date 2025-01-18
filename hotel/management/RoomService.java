package hotel.management;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.spi.LocaleServiceProvider;

public class RoomService {
    private List<Room> rooms;
    private List<RoomServiceRequest> serviceRequests;

    public RoomService(List<Room> rooms) {
        this.rooms = rooms;
        this.serviceRequests = new ArrayList<>();
    }

    public void addServiceRequest(int roomNumber, String requestType, Double requestPrice, LocalDate date) {
        RoomServiceRequest request = new RoomServiceRequest(roomNumber, requestType, requestPrice, date);
        serviceRequests.add(request);
    }

    public void updateServiceRequestStatus(int roomNumber, String requestType, String newStatus) {
        for (RoomServiceRequest request : serviceRequests) {
            if (request.getRoomNumber() == roomNumber && request.getRequestType().equals(requestType)) {
                request.setStatus(newStatus);
                return;
            }
        }
        System.out.println("Service request not found for room " + roomNumber + " with type " + requestType);
    }

    public List<RoomServiceRequest> getServiceRequests() {
        return serviceRequests;
    }
}