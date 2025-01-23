package hotel.management;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.io.Serializable;

public class Guest extends Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private String reservationID;
    private String gender;
    private Date arrivalDate;
    private Date departureDate;
    private String peselNumber;
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public Guest(String firstName, String lastName, int age, String reservationID, String gender, Date arrivalDate, Date departureDate, String peselNumber) {
        super(firstName, lastName, age);
        this.reservationID = reservationID;
        this.gender = gender;
        this.arrivalDate = arrivalDate;
        this.departureDate = departureDate;
        this.peselNumber = peselNumber;
    }

    public String getReservationID() { return reservationID; }
    public void setReservationID(String reservationID) { this.reservationID = reservationID; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Date getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(Date arrivalDate) { this.arrivalDate = arrivalDate; }
    public Date getDepartureDate() { return departureDate; }
    public void setDepartureDate(Date departureDate) { this.departureDate = departureDate; }
    public String getPeselNumber() { return peselNumber; }
    public void setPeselNumber(String peselNumber) { this.peselNumber = peselNumber; }

    public String getArrivalDateString() { return dateFormat.format(arrivalDate); }
    public String getDepartureDateString() { return dateFormat.format(departureDate); }

    @Override
    public int getID() {
        return 0;
    }

    @Override
    public String toString() {
        return "Guest: " + getFirstName() + " " + getLastName() + " (Reservation ID: " + reservationID + ")";
    }
}