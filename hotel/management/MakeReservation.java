package hotel.management;

import javax.swing.*;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public abstract class MakeReservation extends JPanel {
    protected void validateInputs(String firstName, String lastName, int age, String peselNumber) {
        if (!firstName.matches("[a-zA-Z]+") || !lastName.matches("[a-zA-Z]+")) {
            throw new IllegalArgumentException("Names must contain only letters.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120.");
        }
        if (peselNumber.length() != 11 || !peselNumber.matches("\\d+")) {
            throw new IllegalArgumentException("PESEL number must be 11 digits long.");
        }
    }

    protected void validateDates(Date arrivalDate, Date departureDate) throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date today = sdf.parse(sdf.format(new Date()));

        if (arrivalDate.before(today)) {
            throw new Exception("Arrival date cannot be in the past.");
        }
        if (!departureDate.after(arrivalDate)) {
            throw new Exception("Departure date must be after arrival date.");
        }
    }

    public static List<Integer> getAvailableRooms(Date arrivalDate, Date departureDate, String roomType) {
        List<Integer> availableRooms = new ArrayList<>();
        int start = 1, end = 10;
        if (roomType.equals("Double")) {
            start = 11;
            end = 20;
        } else if (roomType.equals("Suite")) {
            start = 21;
            end = 30;
        }
        for (int roomNumber = start; roomNumber <= end; roomNumber++) {
            if (Room.isRoomFreeOnDate(roomNumber, arrivalDate, departureDate)) {
                availableRooms.add(roomNumber);
            }
        }
        return availableRooms;
    }

    protected void saveReservation(int roomNumber, Guest guest) {
        try (FileWriter writer = new FileWriter("reservations.txt", true)) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            writer.write(roomNumber + "," + guest.getReservationID() + "," + guest.getFirstName() + "," + guest.getLastName() + ","
                    + dateFormat.format(guest.getArrivalDate()) + ","
                    + dateFormat.format(guest.getDepartureDate()) + "," + guest.getGender() + "," + guest.getPeselNumber() + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}