package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class RoomPanel extends JPanel {
    private List<Room> rooms;
    private int floorNumber;
    private Map<Integer, JButton> roomButtons; // Map room numbers to buttons for easy access

    public RoomPanel(int floorNumber) {
        this.floorNumber = floorNumber;
        rooms = new ArrayList<>();
        roomButtons = new HashMap<>();
        initializeRooms();
        initializePanel();
    }

    private void initializeRooms() {
        for (int i = 1; i <= 10; i++) {
            if (floorNumber == 1) {
                rooms.add(new Room.StandardRoom(i));
            } else if (floorNumber == 2) {
                rooms.add(new Room.ExecutiveRoom(i + 10));
            } else if (floorNumber == 3) {
                rooms.add(new Room.SuiteRoom(i + 20));
            }
        }
    }

    private void initializePanel() {
        setLayout(new GridLayout(2, 5));
        for (Room room : rooms) {
            JButton roomButton = new JButton("Room " + room.getRoomNumber());
            roomButton.setBackground(room.isReserved() ? Color.RED : Color.GREEN);
            roomButton.setToolTipText(room.getDescription() + " | Price: $" + room.getPrice());

            // Add action listener for reservation handling
            roomButton.addActionListener(e -> openMakeReservationPanel(room.getRoomNumber()));

            // Add room button to the panel and store it in the roomButtons map
            add(roomButton);
            roomButtons.put(room.getRoomNumber(), roomButton);
        }

        // Check for rooms that should be emptied today
        checkRoomsForToday();
    }

    private void checkRoomsForToday() {
        Date today = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Set<Integer> occupiedRooms = new HashSet<>();
        Set<Integer> notifyRoomsToBeEmptied = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int roomNumber = Integer.parseInt(parts[0]);
                Date arrivalDate = dateFormat.parse(parts[4]);
                Date departureDate = dateFormat.parse(parts[5]);

                if (!today.before(arrivalDate) && !today.after(departureDate)) {
                    occupiedRooms.add(roomNumber);
                }
                if (departureDate.equals(today)) {
                    notifyRoomsToBeEmptied.add(roomNumber);
                }
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }

        updateRoomColors(occupiedRooms, notifyRoomsToBeEmptied);
    }

    public void updateRoomColors(Set<Integer> occupiedRooms, Set<Integer> notifyRoomsToBeEmptied) {
        Date today = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        for (Component component : getComponents()) {
            if (component instanceof JButton) {
                JButton roomButton = (JButton) component;
                String roomText = roomButton.getText();
                int roomNumber = Integer.parseInt(roomText.replaceAll("\\D+", ""));

                boolean isOccupiedToday = false;
                try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split(",");
                        int fileRoomNumber = Integer.parseInt(parts[0]);
                        Date arrivalDate = dateFormat.parse(parts[4]);
                        Date departureDate = dateFormat.parse(parts[5]);

                        if (fileRoomNumber == roomNumber && !today.before(arrivalDate) && !today.after(departureDate)) {
                            isOccupiedToday = true;
                            break;
                        }
                    }
                } catch (IOException | ParseException e) {
                    e.printStackTrace();
                }

                if (isOccupiedToday) {
                    roomButton.setBackground(Color.RED);
                    roomButton.setEnabled(false); // Disable button for reserved rooms
                } else if (notifyRoomsToBeEmptied.contains(roomNumber)) {
                    roomButton.setBackground(Color.ORANGE);
                    roomButton.setEnabled(true); // Enable button for rooms to be emptied today
                } else {
                    roomButton.setBackground(Color.GREEN);
                    roomButton.setEnabled(true); // Enable button for available rooms
                }
            }
        }
    }

    private void openMakeReservationPanel(int roomNumber) {
        if (floorNumber == 2 || floorNumber == 3) {
            JDialog reservationDialog = new JDialog((Frame) null, "Make Group Reservation", true);
            reservationDialog.setSize(1000, 700);
            reservationDialog.setLocationRelativeTo(null);
            reservationDialog.add(new MultiPersonReservationPanel());
            reservationDialog.setVisible(true);
        } else {
            JFrame reservationFrame = new JFrame("Make Reservation");
            reservationFrame.setSize(1000, 700);
            reservationFrame.getContentPane().add(new MakeReservationPanel(roomNumber));
            reservationFrame.setLocationRelativeTo(null);
            reservationFrame.setVisible(true);
        }
    }
}