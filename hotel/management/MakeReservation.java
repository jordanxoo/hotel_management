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
        HotelLogger.getLogger().log("Saving reservation for guest: " + guest.getFirstName() + " " + guest.getLastName() + " in room: " + roomNumber);
        try (FileWriter writer = new FileWriter("reservations.txt", true)) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            writer.write(roomNumber + "," + guest.getReservationID() + "," + guest.getFirstName() + "," + guest.getLastName() + ","
                    + dateFormat.format(guest.getArrivalDate()) + ","
                    + dateFormat.format(guest.getDepartureDate()) + "," + guest.getGender() + "," + guest.getPeselNumber() + "\n");
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error saving reservation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    protected void populateRoomNumbers(JComboBox<Integer> roomNumberComboBox, JComboBox<String> roomTypeComboBox, JTextField arrivalDateField, JTextField departureDateField, Integer selectedRoomNumber) {
        roomNumberComboBox.removeAllItems();
        String roomType = (String) roomTypeComboBox.getSelectedItem();
        String arrivalDateText = arrivalDateField.getText();
        String departureDateText = departureDateField.getText();

        if (arrivalDateText.isEmpty() || departureDateText.isEmpty()) {
            return; // Do not attempt to parse dates if fields are empty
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

            // Validate inputs
            validateInputs(firstName, lastName, age, peselNumber);
            validateDates(arrivalDate, departureDate);

            // Create and save the reservation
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
        File inputFile = new File("reservations.txt");
        File tempFile = new File("reservations_temp.txt");
        boolean reservationFound = false;
        boolean roomChanged = false;
        int newRoomNumber = -1;

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[1].equals(reservationID)) {
                    reservationFound = true;
                    int currentRoomNumber = Integer.parseInt(parts[0]);
                    String currentRoomType = getRoomType(currentRoomNumber);

                    // Check if the current room is free for the new dates
                    if (Room.isRoomFreeOnDate(currentRoomNumber, newArrivalDate, newDepartureDate)) {
                        newRoomNumber = currentRoomNumber;
                    } else {
                        // Find a new room
                        List<Integer> availableRooms = getAvailableRooms(newArrivalDate, newDepartureDate, newRoomType);
                        if (!availableRooms.isEmpty()) {
                            newRoomNumber = availableRooms.get(0);
                            roomChanged = true;
                        } else {
                            JOptionPane.showMessageDialog(this, "No free rooms available for the new period.", "Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }

                    parts[0] = String.valueOf(newRoomNumber);
                    parts[4] = new SimpleDateFormat("yyyy-MM-dd").format(newArrivalDate);
                    parts[5] = new SimpleDateFormat("yyyy-MM-dd").format(newDepartureDate);
                    parts[6] = newRoomType;

                    writer.write(String.join(",", parts));
                    writer.newLine();
                } else {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (inputFile.delete()) {
            tempFile.renameTo(inputFile);
            if (reservationFound) {
                if (roomChanged) {
                    HotelLogger.getLogger().log("Reservation " + reservationID + " changed successfully with new room: " + newRoomNumber);
                    JOptionPane.showMessageDialog(this, "Reservation changed successfully! New room number: " + newRoomNumber, "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    HotelLogger.getLogger().log("Reservation " + reservationID + " changed successfully");
                    JOptionPane.showMessageDialog(this, "Reservation changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                HotelLogger.getLogger().log("Reservation ID not found: " + reservationID);
                JOptionPane.showMessageDialog(this, "Reservation ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update reservation.", "Error", JOptionPane.ERROR_MESSAGE);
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
        return 0.0; // Unknown room type
    }

    public boolean confirmReservationRemoval(String reservationID) {
        StringBuilder reservationDetails = new StringBuilder();
        boolean reservationFound = false;

        try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[1].equals(reservationID)) {
                    reservationDetails.append("Room Number: ").append(parts[0]).append("\n")
                            .append("Reservation ID: ").append(parts[1]).append("\n")
                            .append("Guest Name: ").append(parts[2]).append(" ").append(parts[3]).append("\n")
                            .append("Arrival Date: ").append(parts[4]).append("\n")
                            .append("Departure Date: ").append(parts[5]).append("\n")
                            .append("Gender: ").append(parts[6]).append("\n")
                            .append("PESEL: ").append(parts[7]).append("\n\n");
                    reservationFound = true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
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
        File inputFile = new File("reservations.txt");
        File tempFile = new File("reservations_temp.txt");

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (!parts[1].equals(reservationID)) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (inputFile.delete()) {
            tempFile.renameTo(inputFile);
            HotelLogger.getLogger().log("Reservation " + reservationID + " removed successfully");
            JOptionPane.showMessageDialog(this, "Reservation removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            HotelLogger.getLogger().log("Failed to remove reservation: " + reservationID);
            JOptionPane.showMessageDialog(this, "Failed to remove reservation.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void generateInvoice(String reservationID) {
        HotelLogger.getLogger().log("Generating invoice for reservation: " + reservationID);
        File reservationsFile = new File("reservations.txt");
        boolean reservationFound = false;
        File roomServiceFile = new File("service_requests.txt");
        String guestName = "";
        int roomNumber = -1;
        double totalCost = -1.0;
        String roomType = "";
        long duration = -1;
        double roomPrice = -1.0;
        List<RoomServiceRequest> roomServiceRequests = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(reservationsFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[1].equals(reservationID)) {
                    roomNumber = Integer.parseInt(parts[0]);
                    guestName = parts[2] + " " + parts[3];
                    Date arrivalDate = new SimpleDateFormat("yyyy-MM-dd").parse(parts[4]);
                    Date departureDate = new SimpleDateFormat("yyyy-MM-dd").parse(parts[5]);
                    duration = (departureDate.getTime() - arrivalDate.getTime()) / (1000 * 60 * 60 * 24);
                    roomPrice = getRoomPrice(roomNumber);
                    totalCost = duration * roomPrice;
                    roomType = getRoomType(roomNumber);

                    reservationFound = true;
                    break;
                }
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
        if (!reservationFound) {
            HotelLogger.getLogger().log("Reservation ID not found for invoice generation: " + reservationID);
            JOptionPane.showMessageDialog(this, "Reservation ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Read room service requests
        try (BufferedReader reader = new BufferedReader(new FileReader(roomServiceFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("RSR[")) {
                    String[] parts = line.substring(4, line.length() - 1).split(", ");
                    int serviceRoomNumber = Integer.parseInt(parts[0].split("=")[1]);
                    String requestType = parts[1].split("=")[1];
                    double requestPrice = Double.parseDouble(parts[2].split("=")[1]);
                    String status = parts[3].split("=")[1];
                    Date requestDate = new SimpleDateFormat("yyyy-MM-dd").parse(parts[4].split("=")[1]);

                    if (serviceRoomNumber == roomNumber && status.equals("Finished")) {
                        roomServiceRequests.add(new RoomServiceRequest(requestType, requestPrice));
                    }
                }
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }

        // Generate the invoice
        if (reservationFound) {
            InvoiceGenerator invoiceGenerator = new InvoiceGenerator();
            invoiceGenerator.generateInvoice(reservationID, guestName, roomNumber, totalCost, roomType, duration, roomPrice, roomServiceRequests);
        }
    }

}