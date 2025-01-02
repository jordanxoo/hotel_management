package hotel.management;

import java.time.LocalDate;

public class RoomServiceRequest {
    private int roomNumber;
    private String requestType;
    private String status;
    private LocalDate date;

    public RoomServiceRequest(int roomNumber, String requestType, LocalDate date) {
        this.roomNumber = roomNumber;
        this.requestType = requestType;
        this.status = "Pending";
        this.date = date;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getRequestType() {
        return requestType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "RSR[ " +
                "RoomN=" + roomNumber +
                ", requestType=" + requestType+
                ", status=" + status +
                ", date= " + date +
                " ]";
    }
}