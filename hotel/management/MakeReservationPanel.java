package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;

public class MakeReservationPanel extends MakeReservation {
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
        HotelLogger.getLogger().log("Initializing MakeReservationPanel with room number: " + roomNumber);
        this.selectedRoomNumber = roomNumber;
        initializeUI();
    }

    public MakeReservationPanel() {
        this(null); // Default constructor calls the main constructor with null room number
    }

    private void initializeUI() {
        HotelLogger.getLogger().log("Setting up reservation panel UI");
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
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

        JButton arrivalDateButton = new JButton("Select Arrival Date");
        gbc.gridx = 2;
        gbc.gridy = 4;
        add(arrivalDateButton, gbc);

        arrivalDateButton.addActionListener(e -> {
            HotelLogger.getLogger().log("Opening arrival date calendar");
            openCalendar(arrivalDateField);
        });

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

        JButton departureDateButton = new JButton("Select Departure Date");
        gbc.gridx = 2;
        gbc.gridy = 5;
        add(departureDateButton, gbc);

        departureDateButton.addActionListener(e -> {
            HotelLogger.getLogger().log("Opening departure date calendar");
            openCalendar(departureDateField);
        });

        // Add listeners to date fields to trigger room population
        arrivalDateField.addActionListener(e -> populateRoomNumbers(roomNumberComboBox, roomTypeComboBox, arrivalDateField, departureDateField, selectedRoomNumber));
        departureDateField.addActionListener(e -> populateRoomNumbers(roomNumberComboBox, roomTypeComboBox, arrivalDateField, departureDateField, selectedRoomNumber));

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
        roomTypeComboBox.addActionListener(e -> {
            String selectedType = (String) roomTypeComboBox.getSelectedItem();
            HotelLogger.getLogger().log("Room type changed to: " + selectedType);
            populateRoomNumbers(roomNumberComboBox, roomTypeComboBox, arrivalDateField, departureDateField, selectedRoomNumber);
        });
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
                HotelLogger.getLogger().log("Make reservation button clicked");
                makeReservation(nameField, surnameField, ageField, genderComboBox, 
                    arrivalDateField, departureDateField, peselField, 
                    roomTypeComboBox, roomNumberComboBox);
            }
        });

        // Set default room type and populate room numbers initially
        roomTypeComboBox.setSelectedItem("Single");
        populateRoomNumbers(roomNumberComboBox, roomTypeComboBox, arrivalDateField, departureDateField, selectedRoomNumber);
    }

    private void openCalendar(JTextField dateField) {
        CalendarScreen calendarScreen = new CalendarScreen();
        calendarScreen.addDateSelectionListener(date -> {
            String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format(date);
            dateField.setText(formattedDate);
        });
    }
}