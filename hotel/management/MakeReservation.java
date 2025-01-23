package hotel.management;

import javax.swing.*;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;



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
        DataManager.saveReservation(roomNumber, guest);
    }

    protected void populateRoomNumbers(JComboBox<Integer> roomNumberComboBox, JComboBox<String> roomTypeComboBox, JTextField arrivalDateField, JTextField departureDateField, Integer selectedRoomNumber) {
        roomNumberComboBox.removeAllItems();
        String roomType = (String) roomTypeComboBox.getSelectedItem();
        String arrivalDateText = arrivalDateField.getText();
        String departureDateText = departureDateField.getText();

        if (arrivalDateText.isEmpty() || departureDateText.isEmpty()) {
            return;
        }

        try {
            Date arrivalDate = new SimpleDateFormat("yyyy-MM-dd").parse(arrivalDateText);
            Date departureDate = new SimpleDateFormat("yyyy-MM-dd").parse(departureDateText);
            List<Integer> availableRooms = getAvailableRooms(arrivalDate, departureDate, roomType);
            for (int roomNumber : availableRooms) {
                roomNumberComboBox.addItem(roomNumber);
            }
            if (selectedRoomNumber != null && availableRooms.contains(selectedRoomNumber)) {
                roomNumberComboBox.setSelectedItem(selectedRoomNumber);
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid dates in the format YYYY-MM-DD.", "Invalid Date Format", JOptionPane.ERROR_MESSAGE);
        }
    }

    protected void makeReservation(JTextField nameField, JTextField surnameField, JTextField ageField, JComboBox<String> genderComboBox,
                                   JTextField arrivalDateField, JTextField departureDateField, JTextField peselField,
                                   JComboBox<String> roomTypeComboBox, JComboBox<Integer> roomNumberComboBox) {
        try {
            String firstName = nameField.getText();
            String lastName = surnameField.getText();
            int age = Integer.parseInt(ageField.getText());
            String gender = (String) genderComboBox.getSelectedItem();
            Date arrivalDate = new SimpleDateFormat("yyyy-MM-dd").parse(arrivalDateField.getText());
            Date departureDate = new SimpleDateFormat("yyyy-MM-dd").parse(departureDateField.getText());
            String peselNumber = peselField.getText();
            String roomType = (String) roomTypeComboBox.getSelectedItem();
            int roomNumber = (Integer) roomNumberComboBox.getSelectedItem();
            String reservationID = UUID.randomUUID().toString();

            validateInputs(firstName, lastName, age, peselNumber);
            validateDates(arrivalDate, departureDate);

            Guest guest = new Guest(firstName, lastName, age, reservationID, gender, arrivalDate, departureDate, peselNumber);
            saveReservation(roomNumber, guest);
            HotelLogger.getLogger().log("Reservation created successfully for " + firstName + " " + lastName + " with ID: " + reservationID);
            JOptionPane.showMessageDialog(this, "Reservation created successfully!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for age.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid dates in the format YYYY-MM-DD.", "Invalid Date Format", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Input Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            HotelLogger.getLogger().log("Error creating reservation: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Reservation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    public void changeReservation(String reservationID, Date newArrivalDate, Date newDepartureDate, String newRoomType) {
        HotelLogger.getLogger().log("Attempting to change reservation: " + reservationID);
        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        List<DataManager.ReservationEntry> updatedReservations = new ArrayList<>();
        boolean reservationFound = false;
        boolean roomChanged = false;
        int newRoomNumber = -1;

        for (DataManager.ReservationEntry entry : reservations) {
            Guest guest = entry.getGuest();
            if (guest.getReservationID().equals(reservationID)) {
                reservationFound = true;
                int currentRoomNumber = entry.getRoomNumber();

                if (Room.isRoomFreeOnDate(currentRoomNumber, newArrivalDate, newDepartureDate)) {
                    newRoomNumber = currentRoomNumber;
                } else {
                    List<Integer> availableRooms = getAvailableRooms(newArrivalDate, newDepartureDate, newRoomType);
                    if (!availableRooms.isEmpty()) {
                        newRoomNumber = availableRooms.get(0);
                        roomChanged = true;
                    } else {
                        JOptionPane.showMessageDialog(this, "No free rooms available for the new period.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                guest.setArrivalDate(newArrivalDate);
                guest.setDepartureDate(newDepartureDate);
                updatedReservations.add(new DataManager.ReservationEntry(newRoomNumber, guest));
            } else {
                updatedReservations.add(entry);
            }
        }

        if (reservationFound) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DataManager.RESERVATIONS_FILE))) {
                oos.writeObject(updatedReservations);
                if (roomChanged) {
                    HotelLogger.getLogger().log("Reservation " + reservationID + " changed successfully with new room: " + newRoomNumber);
                    JOptionPane.showMessageDialog(this, "Reservation changed successfully! New room number: " + newRoomNumber, "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    HotelLogger.getLogger().log("Reservation " + reservationID + " changed successfully");
                    JOptionPane.showMessageDialog(this, "Reservation changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (IOException e) {
                HotelLogger.getLogger().log("Error updating reservation: " + e.getMessage());
                JOptionPane.showMessageDialog(this, "Failed to update reservation.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            HotelLogger.getLogger().log("Reservation ID not found: " + reservationID);
            JOptionPane.showMessageDialog(this, "Reservation ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getRoomType(int roomNumber) {
        if (roomNumber >= 1 && roomNumber <= 10) {
            return "Single";
        } else if (roomNumber >= 11 && roomNumber <= 20) {
            return "Double";
        } else if (roomNumber >= 21 && roomNumber <= 30) {
            return "Suite";
        }
        return "Unknown";
    }

    private double getRoomPrice(int roomNumber) {
        if (roomNumber >= 1 && roomNumber <= 10) {
            return 100.0;
        } else if (roomNumber >= 11 && roomNumber <= 20) {
            return 200.0;
        } else if (roomNumber >= 21 && roomNumber <= 30) {
            return 300.0;
        }
        return 0.0;
    }

    public boolean confirmReservationRemoval(String reservationID) {
        StringBuilder reservationDetails = new StringBuilder();
        boolean reservationFound = false;

        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        for (DataManager.ReservationEntry entry : reservations) {
            Guest guest = entry.getGuest();
            if (guest.getReservationID().equals(reservationID)) {
                reservationDetails.append("Room Number: ").append(entry.getRoomNumber()).append("\n")
                        .append("Reservation ID: ").append(guest.getReservationID()).append("\n")
                        .append("Guest Name: ").append(guest.getFirstName()).append(" ").append(guest.getLastName()).append("\n")
                        .append("Arrival Date: ").append(guest.getArrivalDateString()).append("\n")
                        .append("Departure Date: ").append(guest.getDepartureDateString()).append("\n")
                        .append("Gender: ").append(guest.getGender()).append("\n")
                        .append("PESEL: ").append(guest.getPeselNumber()).append("\n\n");
                reservationFound = true;
                break;
            }
        }

        if (reservationFound) {
            int response = JOptionPane.showConfirmDialog(this, reservationDetails.toString(), "Confirm Reservation Removal", JOptionPane.YES_NO_OPTION);
            return response == JOptionPane.YES_OPTION;
        } else {
            JOptionPane.showMessageDialog(this, "Reservation ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public void removeReservation(String reservationID) {
        HotelLogger.getLogger().log("Attempting to remove reservation: " + reservationID);
        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        List<DataManager.ReservationEntry> updatedReservations = new ArrayList<>();
        boolean reservationFound = false;

        for (DataManager.ReservationEntry entry : reservations) {
            if (!entry.getGuest().getReservationID().equals(reservationID)) {
                updatedReservations.add(entry);
            } else {
                reservationFound = true;
            }
        }

        if (reservationFound) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DataManager.RESERVATIONS_FILE))) {
                oos.writeObject(updatedReservations);
                HotelLogger.getLogger().log("Reservation " + reservationID + " removed successfully");
                JOptionPane.showMessageDialog(this, "Reservation removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                HotelLogger.getLogger().log("Failed to remove reservation: " + e.getMessage());
                JOptionPane.showMessageDialog(this, "Failed to remove reservation.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            HotelLogger.getLogger().log("Reservation ID not found: " + reservationID);
            JOptionPane.showMessageDialog(this, "Reservation ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void generateInvoice(String reservationID) {
        HotelLogger.getLogger().log("Generating invoice for reservation: " + reservationID);
        boolean reservationFound = false;
        String guestName = "";
        int roomNumber = -1;
        double totalCost = -1.0;
        String roomType = "";
        long duration = -1;
        double roomPrice = -1.0;
        double totalServicePrice = 0.0;
        List<RoomServiceRequest> roomServiceRequests = new ArrayList<>();

        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        for (DataManager.ReservationEntry entry : reservations) {
            Guest guest = entry.getGuest();
            if (guest.getReservationID().equals(reservationID)) {
                roomNumber = entry.getRoomNumber();
                guestName = guest.getFirstName() + " " + guest.getLastName();
                Date arrivalDate = guest.getArrivalDate();
                Date departureDate = guest.getDepartureDate();
                duration = (departureDate.getTime() - arrivalDate.getTime()) / (1000 * 60 * 60 * 24);
                roomPrice = getRoomPrice(roomNumber);
                totalCost = duration * roomPrice;
                roomType = getRoomType(roomNumber);
                reservationFound = true;
                break;
            }
        }

        if (!reservationFound) {
            HotelLogger.getLogger().log("Reservation ID not found for invoice generation: " + reservationID);
            JOptionPane.showMessageDialog(this, "Reservation ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<RoomServiceRequest> serviceRequests = DataManager.loadServiceRequests();
        for (RoomServiceRequest request : serviceRequests) {
            if (request.getRoomNumber() == roomNumber && "Finished".equals(request.getStatus())) {
                roomServiceRequests.add(new RoomServiceRequest(request.getRequestType(), request.getPrice()));
                totalServicePrice += request.getPrice();
            }
        }

        InvoiceGenerator invoiceGenerator = new InvoiceGenerator();
        invoiceGenerator.generateInvoice(reservationID, guestName, roomNumber, totalCost, roomType, duration, roomPrice, roomServiceRequests);
    }

}