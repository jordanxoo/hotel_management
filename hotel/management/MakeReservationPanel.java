package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class MakeReservationPanel extends JPanel {
    private JTextField nameField;
    private JTextField surnameField;
    private JTextField arrivalDateField;
    private JTextField departureDateField;
    private JTextField ageField;
    private JTextField peselField;
    private JComboBox<String> genderComboBox;
    private JComboBox<String> roomTypeComboBox;
    private JComboBox<Integer> roomNumberComboBox;
    private Integer selectedRoomNumber;

    public MakeReservationPanel(Integer roomNumber) {
        this.selectedRoomNumber = roomNumber;
        initializeUI();
    }

    public MakeReservationPanel() {
        this(null); // Default constructor calls the main constructor with null room number
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Add padding around each component
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0 - First Name
        JLabel nameLabel = new JLabel("First Name:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        add(nameLabel, gbc);

        nameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        add(nameField, gbc);

        // Row 1 - Last Name
        JLabel surnameLabel = new JLabel("Last Name:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(surnameLabel, gbc);

        surnameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(surnameField, gbc);

        // Row 2 - Age
        JLabel ageLabel = new JLabel("Age:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        add(ageLabel, gbc);

        ageField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        add(ageField, gbc);

        // Row 3 - Gender
        JLabel genderLabel = new JLabel("Gender:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        add(genderLabel, gbc);

        genderComboBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        add(genderComboBox, gbc);

        // Row 4 - Arrival Date
        JLabel arrivalDateLabel = new JLabel("Arrival Date (yyyy-MM-dd):");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.EAST;
        add(arrivalDateLabel, gbc);

        arrivalDateField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.WEST;
        add(arrivalDateField, gbc);

        // Row 5 - Departure Date
        JLabel departureDateLabel = new JLabel("Departure Date (yyyy-MM-dd):");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        add(departureDateLabel, gbc);

        departureDateField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.WEST;
        add(departureDateField, gbc);

        // Row 6 - PESEL Number
        JLabel peselLabel = new JLabel("PESEL Number:");
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.EAST;
        add(peselLabel, gbc);

        peselField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.WEST;
        add(peselField, gbc);

        // Row 7 - Room Type
        JLabel roomTypeLabel = new JLabel("Room Type:");
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.EAST;
        add(roomTypeLabel, gbc);

        roomTypeComboBox = new JComboBox<>(new String[]{"Single", "Double", "Suite"});
        roomTypeComboBox.addActionListener(e -> populateRoomNumbers());
        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.WEST;
        add(roomTypeComboBox, gbc);

        // Row 8 - Room Number
        JLabel roomNumberLabel = new JLabel("Room Number:");
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.anchor = GridBagConstraints.EAST;
        add(roomNumberLabel, gbc);

        roomNumberComboBox = new JComboBox<>();
        gbc.gridx = 1;
        gbc.gridy = 8;
        gbc.anchor = GridBagConstraints.WEST;
        add(roomNumberComboBox, gbc);

        populateRoomNumbers();

        // Row 9 - Make Reservation Button
        JButton makeReservationButton = new JButton("Make Reservation");
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(makeReservationButton, gbc);

        makeReservationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                makeReservation();
            }
        });
    }

    private void populateRoomNumbers() {
        roomNumberComboBox.removeAllItems();
        String roomType = (String) roomTypeComboBox.getSelectedItem();
        List<Integer> availableRooms = getAvailableRooms(roomType);
        for (int roomNumber : availableRooms) {
            roomNumberComboBox.addItem(roomNumber);
        }

        if (selectedRoomNumber != null && availableRooms.contains(selectedRoomNumber)) {
            roomNumberComboBox.setSelectedItem(selectedRoomNumber);
        }
    }

    private List<Integer> getAvailableRooms(String roomType) {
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
            availableRooms.add(roomNumber);
        }
        return availableRooms;
    }

    private void makeReservation() {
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

            Guest guest = new Guest(firstName, lastName, age, reservationID, gender, arrivalDate, departureDate, peselNumber);
            saveReservation(roomNumber, guest);

            JOptionPane.showMessageDialog(this, "Reservation created successfully!");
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
        if (firstName.isEmpty() || lastName.isEmpty() || age <= 0 || peselNumber.isEmpty()) {
            throw new IllegalArgumentException("Please fill in all the fields.");
        }
        if (peselNumber.length() != 11) {
            throw new IllegalArgumentException("PESEL number must be 11 digits long.");
        }
    }
    private List<Integer> getAvailableRooms(Date arrivalDate, Date departureDate, String roomType) {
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

    private void validateDates(Date arrivalDate, Date departureDate) {
        Date today = new Date();
        if (arrivalDate.before(today)) {
            throw new IllegalArgumentException("Arrival date cannot be before the current date.");
        }
        if (!arrivalDate.before(departureDate)) {
            throw new IllegalArgumentException("Departure date must be after arrival date.");
        }
    }

    private void saveReservation(int roomNumber, Guest guest) {
        try (FileWriter writer = new FileWriter("reservations.txt", true)) {
            writer.write(roomNumber + "," + guest.getReservationID() + "," + guest.getFirstName() + "," + guest.getLastName() + ","
                    + new SimpleDateFormat("yyyy-MM-dd").format(guest.getArrivalDate()) + ","
                    + new SimpleDateFormat("yyyy-MM-dd").format(guest.getDepartureDate()) + "," + guest.getGender() + "," + guest.getPeselNumber() + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}