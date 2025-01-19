package hotel.management;

import java.time.LocalDate;

public class RoomServiceRequest {
    private int roomNumber;
    private String requestType;
    private Double requestPrice;
    private String status;
    private LocalDate date;

    public RoomServiceRequest(int roomNumber, String requestType, Double requestPrice, LocalDate date) {
        this.roomNumber = roomNumber;
        this.requestType = requestType;
        this.requestPrice = requestPrice;
        this.status = "Pending";
        this.date = date;
    }


    // Second constructor for invoice generation
    public RoomServiceRequest(String requestType, Double requestPrice){
        this.requestType = requestType;
        this.requestPrice = requestPrice;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getRequestType() {
        return requestType;
    }

    public Double getRequestPrice() {
        return requestPrice;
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
                ", requestPrice=" + requestPrice +
                ", status=" + status +
                ", date= " + date +
                " ]";
    }
}