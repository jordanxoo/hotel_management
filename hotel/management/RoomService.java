package hotel.management;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RoomService {
    private List<Room> rooms;
    private List<RoomServiceRequest> serviceRequests;

    public RoomService(List<Room> rooms) {
        HotelLogger.getLogger().log("Initializing Room Service");
        this.rooms = rooms;
        this.serviceRequests = new ArrayList<>();
    }

    public void addServiceRequest(int roomNumber, String requestType, Double requestPrice, LocalDate date) {
        HotelLogger.getLogger().log("Adding service request for room " + roomNumber + ": " + requestType + " (Price: $" + requestPrice + ")");
        RoomServiceRequest request = new RoomServiceRequest(roomNumber, requestType, requestPrice, date);
        serviceRequests.add(request);
    }

    public void updateServiceRequestStatus(int roomNumber, String requestType, String newStatus) {
        // Remove redundant logging here since RoomServiceRequestPanel already logs this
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