package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class MultiPersonReservationPanel extends MakeReservation {
    private JTextField arrivalDateField;
    private JTextField departureDateField;
    private JComboBox<String> roomTypeComboBox;
    private JComboBox<Integer> roomNumberComboBox;
    private List<GuestInputPanel> guestInputPanels;
    private Integer selectedRoomNumber;

    public MultiPersonReservationPanel() {
        HotelLogger.getLogger().log("Initializing Multi-Person Reservation Panel");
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
        roomTypeComboBox.addActionListener(e -> {
            String selectedType = (String) roomTypeComboBox.getSelectedItem();
            HotelLogger.getLogger().log("Room type changed to: " + selectedType);
            populateRoomNumbers();
            updateGuestFields();
        });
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

        // Add listeners to date fields to trigger room population
        arrivalDateField.addActionListener(e -> populateRoomNumbers());
        departureDateField.addActionListener(e -> populateRoomNumbers());

        updateGuestFields();

        // Row 4 - Reserve Button
        JButton reserveButton = new JButton("Reserve for Group");
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(reserveButton, gbc);

        reserveButton.addActionListener(e -> {
            HotelLogger.getLogger().log("Group reservation button clicked");
            makeGroupReservation();
        });

        // Set default room type and populate room numbers initially
        roomTypeComboBox.setSelectedItem("Double");
        populateRoomNumbers();
    }

    private void populateRoomNumbers() {
        populateRoomNumbers(roomNumberComboBox, roomTypeComboBox, arrivalDateField, departureDateField, selectedRoomNumber);
    }

    public static List<Integer> getAvailableRooms(Date arrivalDate, Date departureDate, String roomType) {
        return MakeReservation.getAvailableRooms(arrivalDate, departureDate, roomType);
    }

    private void updateGuestFields() {
        HotelLogger.getLogger().log("Updating guest input fields for room type: " + roomTypeComboBox.getSelectedItem());
        List<GuestInputPanel> currentGuestInputPanels = new ArrayList<>(guestInputPanels);
        removeGuestFields();
        guestInputPanels.clear();

        int guestCount = roomTypeComboBox.getSelectedItem().equals("Suite") ? 3 : 2;

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < guestCount; i++) {
            GuestInputPanel guestPanel;
            if (i < currentGuestInputPanels.size()) {
                guestPanel = currentGuestInputPanels.get(i);
            } else {
                guestPanel = new GuestInputPanel(i + 1);
            }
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

    private void makeGroupReservation() {
        try {
            List<Guest> guests = new ArrayList<>();
            String reservationID = UUID.randomUUID().toString(); // Generate a single reservation ID for all guests
            Date arrivalDate = new SimpleDateFormat("yyyy-MM-dd").parse(arrivalDateField.getText());
            Date departureDate = new SimpleDateFormat("yyyy-MM-dd").parse(departureDateField.getText());

            for (GuestInputPanel guestPanel : guestInputPanels) {
                String firstName = guestPanel.getFirstNameField().getText();
                String lastName = guestPanel.getLastNameField().getText();
                int age = Integer.parseInt(guestPanel.getAgeField().getText());
                String gender = (String) guestPanel.getGenderComboBox().getSelectedItem();
                String peselNumber = guestPanel.getPeselField().getText();

                // Validate inputs
                validateInputs(firstName, lastName, age, peselNumber);
                validateDates(arrivalDate, departureDate);

                guests.add(new Guest(firstName, lastName, age, reservationID, gender, arrivalDate, departureDate, peselNumber));
            }

            // Create and save the reservation for each guest
            int roomNumber = (Integer) roomNumberComboBox.getSelectedItem();
            for (Guest guest : guests) {
                saveReservation(roomNumber, guest);
            }

            HotelLogger.getLogger().log("Group reservation completed successfully for room " + roomNumber + " with ID: " + reservationID);
            // Show a single notification after all reservations are made
            JOptionPane.showMessageDialog(this, "Reservation created successfully for all guests!");
        } catch (NumberFormatException e) {
            HotelLogger.getLogger().log("Error in group reservation: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Please enter a valid number for age.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (ParseException e) {
            HotelLogger.getLogger().log("Error in group reservation: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Please enter valid dates in the format YYYY-MM-DD.", "Invalid Date Format", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            HotelLogger.getLogger().log("Error in group reservation: " + e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "Input Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            HotelLogger.getLogger().log("Error in group reservation: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Reservation Error", JOptionPane.ERROR_MESSAGE);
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

        public JTextField getFirstNameField() {
            return firstNameField;
        }

        public JTextField getLastNameField() {
            return lastNameField;
        }

        public JTextField getAgeField() {
            return ageField;
        }

        public JComboBox<String> getGenderComboBox() {
            return genderComboBox;
        }

        public JTextField getPeselField() {
            return peselField;
        }
    }
}