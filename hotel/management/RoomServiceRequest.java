package hotel.management;

import java.io.Serializable;
import java.time.LocalDate;

public class RoomServiceRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private int roomNumber;
    private String requestType;
    private double price;
    private String status;
    private LocalDate requestDate;

    public RoomServiceRequest(String requestType, double price) {
        this.requestType = requestType;
        this.price = price;
        this.status = "Pending";
        this.requestDate = LocalDate.now();
    }

    public RoomServiceRequest(int roomNumber, String requestType, double price, LocalDate requestDate) {
        this.roomNumber = roomNumber;
        this.requestType = requestType;
        this.price = price;
        this.status = "Pending";
        this.requestDate = requestDate;
    }

    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }
    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }

    @Override
    public String toString() {
        return "RSR[roomNumber=" + roomNumber + ", requestType=" + requestType + ", price=" + price + ", status=" + status + ", requestDate=" + requestDate + "]";
    }
}