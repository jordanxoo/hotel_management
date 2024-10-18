package hotel.management;

public class Guest extends Person {

    private String reservationID;
    private String gender;
    public Guest(String firstName, String lastName, int age, String reservationID, String gender)
    {
        super(firstName,lastName,age);

        this.reservationID = reservationID;

        this.gender = gender;
    }

    public String getReservationID() {return reservationID;}

    public String getGender() {return gender;}

    public void setReservationID(String reservationID) {this.reservationID = reservationID;}

    public void setGender(String gender) {this.gender = gender;}



}
