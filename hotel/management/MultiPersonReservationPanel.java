package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class MultiPersonReservationPanel extends JPanel {
    private JTextField arrivalDateField;
    private JTextField departureDateField;
    private JComboBox<String> roomTypeComboBox;
    private JComboBox<Integer> roomNumberComboBox;
    private List<GuestInputPanel> guestInputPanels;

    public MultiPersonReservationPanel() {
        guestInputPanels = new ArrayList<>();
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0 - Room Type
        JLabel roomTypeLabel = new JLabel("Room Type:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        add(roomTypeLabel, gbc);

        roomTypeComboBox = new JComboBox<>(new String[]{"Double", "Suite"});
        roomTypeComboBox.addActionListener(e -> populateRoomNumbers());
        gbc.gridx = 1;
        add(roomTypeComboBox, gbc);

        // Row 1 - Room Number
        JLabel roomNumberLabel = new JLabel("Room Number:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(roomNumberLabel, gbc);

        roomNumberComboBox = new JComboBox<>();
        gbc.gridx = 1;
        add(roomNumberComboBox, gbc);

        // Row 2 - Arrival Date
        JLabel arrivalDateLabel = new JLabel("Arrival Date (yyyy-MM-dd):");
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(arrivalDateLabel, gbc);

        arrivalDateField = new JTextField(15);
        gbc.gridx = 1;
        add(arrivalDateField, gbc);

        // Row 3 - Departure Date
        JLabel departureDateLabel = new JLabel("Departure Date (yyyy-MM-dd):");
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(departureDateLabel, gbc);

        departureDateField = new JTextField(15);
        gbc.gridx = 1;
        add(departureDateField, gbc);

        updateGuestFields();

        // Row 4 - Reserve Button
        JButton reserveButton = new JButton("Reserve for Group");
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(reserveButton, gbc);

        reserveButton.addActionListener(e -> makeGroupReservation());
    }

    private void populateRoomNumbers() {
        roomNumberComboBox.removeAllItems();
        String roomType = (String) roomTypeComboBox.getSelectedItem();
        List<Integer> availableRooms = getAvailableRooms(roomType);
        for (int roomNumber : availableRooms) {
            roomNumberComboBox.addItem(roomNumber);
        }
    }

    private List<Integer> getAvailableRooms(String roomType) {
        List<Integer> availableRooms = new ArrayList<>();
        int start = 11, end = 20;
        if (roomType.equals("Double")) {
            start = 11;
            end = 20;
        } else if (roomType.equals("Suite")) {
            start = 21;
            end = 30;
        }
        for (int roomNumber = start; roomNumber <= end; roomNumber++) {
            availableRooms.add(roomNumber);
        }
        return availableRooms;
    }

    private void makeGroupReservation() {
        try {
            String roomType = (String) roomTypeComboBox.getSelectedItem();
            int roomNumber = (Integer) roomNumberComboBox.getSelectedItem();
            Date arrivalDate = new SimpleDateFormat("yyyy-MM-dd").parse(arrivalDateField.getText());
            Date departureDate = new SimpleDateFormat("yyyy-MM-dd").parse(departureDateField.getText());

            validateDates(arrivalDate, departureDate);

            List<Guest> guests = new ArrayList<>();
            for (GuestInputPanel guestPanel : guestInputPanels) {
                String firstName = guestPanel.getFirstName();
                String lastName = guestPanel.getLastName();
                int age = guestPanel.getAge();
                String gender = guestPanel.getGender();
                String peselNumber = guestPanel.getPeselNumber();
                String reservationID = UUID.randomUUID().toString();

                // Validate inputs
                validateInputs(firstName, lastName, age, peselNumber);

                guests.add(new Guest(firstName, lastName, age, reservationID, gender, arrivalDate, departureDate, peselNumber));
            }

            // Check if the room is free on the selected dates
            if (!Room.isRoomFreeOnDate(roomNumber, arrivalDate, departureDate)) {
                List<Integer> availableRooms = getAvailableRooms(arrivalDate, departureDate, roomType);
                String message = "Room is already reserved for the selected dates.";
                if (!availableRooms.isEmpty()) {
                    message += " Available room(s): " + availableRooms;
                }
                JOptionPane.showMessageDialog(this, message, "Reservation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            saveGroupReservation(roomNumber, guests);

            JOptionPane.showMessageDialog(this, "Group reservation created successfully!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for age.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid dates in the format YYYY-MM-DD.", "Invalid Date Format", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Input Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Reservation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void validateInputs(String firstName, String lastName, int age, String peselNumber) {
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

    private void validateDates(Date arrivalDate, Date departureDate) throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date today = sdf.parse(sdf.format(new Date()));

        if (arrivalDate.before(today)) {
            throw new Exception("Arrival date cannot be in the past.");
        }
        if (!departureDate.after(arrivalDate)) {
            throw new Exception("Departure date must be after arrival date.");
        }
    }

    private List<Integer> getAvailableRooms(Date arrivalDate, Date departureDate, String roomType) {
        List<Integer> availableRooms = new ArrayList<>();
        int start = 11, end = 20;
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

    private void updateGuestFields() {
        removeGuestFields();
        guestInputPanels.clear();

        int guestCount = roomTypeComboBox.getSelectedItem().equals("Suite") ? 3 : 2;

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < guestCount; i++) {
            GuestInputPanel guestPanel = new GuestInputPanel(i + 1);
            guestInputPanels.add(guestPanel);

            gbc.gridy = i + 4;
            gbc.gridx = 0;
            gbc.gridwidth = 2;
            add(guestPanel, gbc);
        }

        revalidate();
        repaint();
    }

    private void removeGuestFields() {
        for (GuestInputPanel panel : guestInputPanels) {
            remove(panel);
        }
    }

    private void saveGroupReservation(int roomNumber, List<Guest> guests) {
        try (FileWriter writer = new FileWriter("reservations.txt", true)) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            for (Guest guest : guests) {
                writer.write(roomNumber + "," + guest.getReservationID() + "," + guest.getFirstName() + "," + guest.getLastName() + ","
                        + dateFormat.format(guest.getArrivalDate()) + ","
                        + dateFormat.format(guest.getDepartureDate()) + "," + guest.getGender() + "," + guest.getPeselNumber() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class GuestInputPanel extends JPanel {
        private JTextField firstNameField;
        private JTextField lastNameField;
        private JTextField ageField;
        private JTextField peselField;
        private JComboBox<String> genderComboBox;

        public GuestInputPanel(int guestIndex) {
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JLabel firstNameLabel = new JLabel("Guest " + guestIndex + " First Name:");
            gbc.gridx = 0;
            gbc.gridy = 0;
            add(firstNameLabel, gbc);

            firstNameField = new JTextField(10);
            gbc.gridx = 1;
            add(firstNameField, gbc);

            JLabel lastNameLabel = new JLabel("Guest " + guestIndex + " Last Name:");
            gbc.gridx = 0;
            gbc.gridy = 1;
            add(lastNameLabel, gbc);

            lastNameField = new JTextField(10);
            gbc.gridx = 1;
            add(lastNameField, gbc);

            JLabel ageLabel = new JLabel("Guest " + guestIndex + " Age:");
            gbc.gridx = 0;
            gbc.gridy = 2;
            add(ageLabel, gbc);

            ageField = new JTextField(5);
            gbc.gridx = 1;
            add(ageField, gbc);

            JLabel peselLabel = new JLabel("Guest " + guestIndex + " PESEL:");
            gbc.gridx = 0;
            gbc.gridy = 3;
            add(peselLabel, gbc);

            peselField = new JTextField(10);
            gbc.gridx = 1;
            add(peselField, gbc);

            JLabel genderLabel = new JLabel("Guest " + guestIndex + " Gender:");
            gbc.gridx = 0;
            gbc.gridy = 4;
            add(genderLabel, gbc);

            genderComboBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
            gbc.gridx = 1;
            add(genderComboBox, gbc);
        }

        public String getFirstName() {
            return firstNameField.getText();
        }

        public String getLastName() {
            return lastNameField.getText();
        }

        public int getAge() {
            return Integer.parseInt(ageField.getText());
        }

        public String getPeselNumber() {
            return peselField.getText();
        }

        public String getGender() {
            return (String) genderComboBox.getSelectedItem();
        }
    }
}