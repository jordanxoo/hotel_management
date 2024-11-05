package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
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
                        int response = JOptionPane.showConfirmDialog(null, "Room is reserved. Free this room?");
                        if (response == JOptionPane.YES_OPTION) {
                            room.freeRoom();
                            roomButton.setBackground(Color.GREEN);
                        }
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

    /**
     * Opens the MakeReservationPanel for a specific room number.
     *
     * @param roomNumber the room number to reserve.
     */
    private void openMakeReservationPanel(int roomNumber) {
        JFrame reservationFrame = new JFrame("Make Reservation");
        reservationFrame.setSize(600, 400);
        reservationFrame.add(new MakeReservationPanel(roomNumber));
        reservationFrame.setLocationRelativeTo(null);
        reservationFrame.setVisible(true);
    }

    /**
     * Checks the reservations file for any rooms with a past or today’s departure date.
     * Updates the panel with a notification for rooms that should be emptied today.
     */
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

                    // Check if the room's departure date is today or has passed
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

    /**
     * Updates room button colors based on occupied rooms.
     * Occupied rooms are set to RED; available rooms are GREEN.
     *
     * @param occupiedRooms A set of room numbers that are currently occupied.
     */
    public void updateRoomColors(Set<Integer> occupiedRooms) {
        for (Map.Entry<Integer, JButton> entry : roomButtons.entrySet()) {
            int roomNumber = entry.getKey();
            JButton roomButton = entry.getValue();

            if (occupiedRooms.contains(roomNumber)) {
                roomButton.setBackground(Color.RED); // Occupied
            } else {
                roomButton.setBackground(Color.GREEN); // Available
            }
        }
    }
}
