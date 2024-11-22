package hotel.management;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Guest extends Person {
    private String reservationID;
    private String gender;
    private Date arrivalDate;
    private Date departureDate;
    private String peselNumber;
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    // Constructor
    public Guest(String firstName, String lastName, int age, String reservationID, String gender, Date arrivalDate, Date departureDate, String peselNumber) {
        super(firstName, lastName, age);
        this.reservationID = reservationID;
        this.gender = gender;
        this.arrivalDate = arrivalDate;
        this.departureDate = departureDate;
        this.peselNumber = peselNumber;
    }

    // Getter and Setter for reservationID
    public String getReservationID() {
        return reservationID;
    }

    public void setReservationID(String reservationID) {
        this.reservationID = reservationID;
    }

    // Getter and Setter for gender
    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    // Getter and Setter for arrivalDate
    public Date getArrivalDate() {
        return arrivalDate;
    }

    public void setArrivalDate(Date arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    // Getter and Setter for departureDate
    public Date getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(Date departureDate) {
        this.departureDate = departureDate;
    }

    // Getter and Setter for peselNumber
    public String getPeselNumber() {
        return peselNumber;
    }

    public void setPeselNumber(String peselNumber) {
        this.peselNumber = peselNumber;
    }

    // Method to get arrival date as a formatted string
    public String getArrivalDateString() {
        return dateFormat.format(arrivalDate);
    }

    // Method to get departure date as a formatted string
    public String getDepartureDateString() {
        return dateFormat.format(departureDate);
    }
}