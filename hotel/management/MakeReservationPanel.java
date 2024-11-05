package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class MakeReservationPanel extends JPanel {
    private JTextField nameField;
    private JTextField surnameField;
    private JTextField arrivalDateField;
    private JTextField departureDateField;
    private JTextField ageField;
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

        // Row 6 - Room Type
        JLabel roomTypeLabel = new JLabel("Room Type:");
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.EAST;
        add(roomTypeLabel, gbc);

        roomTypeComboBox = new JComboBox<>(new String[]{"Single", "Double", "Suite"});
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.WEST;
        add(roomTypeComboBox, gbc);

        // Row 7 - Room Number
        JLabel roomNumberLabel = new JLabel("Room Number:");
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.EAST;
        add(roomNumberLabel, gbc);

        roomNumberComboBox = new JComboBox<>();
        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.WEST;
        add(roomNumberComboBox, gbc);

        populateRoomNumbers();

        // Row 8 - Make Reservation Button
        JButton makeReservationButton = new JButton("Make Reservation");
        gbc.gridx = 0;
        gbc.gridy = 8;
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
        List<Integer> availableRooms = getAvailableRooms();
        for (int roomNumber : availableRooms) {
            roomNumberComboBox.addItem(roomNumber);
        }

        if (selectedRoomNumber != null && availableRooms.contains(selectedRoomNumber)) {
            roomNumberComboBox.setSelectedItem(selectedRoomNumber);
        }
    }

    private List<Integer> getAvailableRooms() {
        List<Integer> availableRooms = new ArrayList<>();
        for (int roomNumber = 1; roomNumber <= 30; roomNumber++) {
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
            String roomType = (String) roomTypeComboBox.getSelectedItem();
            int roomNumber = (Integer) roomNumberComboBox.getSelectedItem();
            String reservationID = UUID.randomUUID().toString();

            Guest guest = new Guest(firstName, lastName, age, reservationID, gender, arrivalDate, departureDate);
            saveReservation(roomNumber, guest);

            JOptionPane.showMessageDialog(this, "Reservation created successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Reservation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveReservation(int roomNumber, Guest guest) {
        try (FileWriter writer = new FileWriter("reservations.txt", true)) {
            writer.write(roomNumber + "," + guest.getReservationID() + "," + guest.getFirstName() + "," + guest.getLastName() + ","
                    + new SimpleDateFormat("yyyy-MM-dd").format(guest.getArrivalDate()) + ","
                    + new SimpleDateFormat("yyyy-MM-dd").format(guest.getDepartureDate()) + "," + guest.getGender() + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
