// hotel/management/RoomPanel.java
package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
            } else {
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
            roomButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (room.isReserved()) {
                        JOptionPane.showMessageDialog(null, "Room is already reserved.");
                    } else {
                        openMakeReservationPanel(room.getRoomNumber());
                    }
                }
            });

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

        try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 5) {
                    int roomNumber = Integer.parseInt(data[0]);
                    String departureDateStr = data[5];

                    Date departureDate = dateFormat.parse(departureDateStr);

                    if (!departureDate.after(today)) {
                        JButton roomButton = roomButtons.get(roomNumber);
                        if (roomButton != null) {
                            roomButton.setBackground(Color.ORANGE);
                            roomButton.setToolTipText(roomButton.getToolTipText() + " | Needs to be emptied today");
                        }
                    }
                }
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
    }

    public void updateRoomColors(Set<Integer> occupiedRooms, Set<Integer> notifyRoomsToBeEmptied) {
        for (Component component : getComponents()) {
            if (component instanceof JButton) {
                JButton roomButton = (JButton) component;
                String roomText = roomButton.getText();

                // Extract the numeric part from the button's text
                String roomNumberStr = roomText.replaceAll("\\D+", ""); // Remove non-digit characters
                if (roomNumberStr.isEmpty()) {
                    System.err.println("Invalid room button text: " + roomText);
                    continue;
                }

                int roomNumber = Integer.parseInt(roomNumberStr);

                // Update button color based on the room's status
                if (occupiedRooms.contains(roomNumber)) {
                    roomButton.setBackground(Color.RED); // Occupied
                } else if (notifyRoomsToBeEmptied.contains(roomNumber)) {
                    roomButton.setBackground(Color.ORANGE); // Needs to be emptied
                } else {
                    roomButton.setBackground(Color.GREEN); // Available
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