package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

public class RoomPanelScreen extends JPanel {
    private RoomPanel roomPanel;
    private int currentFloor = 1;

    public RoomPanelScreen() {
        HotelLogger.getLogger().log("Initializing Room Panel Screen");
        setLayout(new BorderLayout());

        // Initialize RoomPanel for the first floor
        roomPanel = new RoomPanel(currentFloor);
        add(roomPanel, BorderLayout.CENTER);

        // Floor selection panel
        JPanel floorPanel = new JPanel();
        JButton floor1Button = new JButton("Floor 1");
        JButton floor2Button = new JButton("Floor 2");
        JButton floor3Button = new JButton("Floor 3");

        floor1Button.addActionListener(e -> {
            HotelLogger.getLogger().log("Switching to floor 1");
            switchFloor(1);
        });
        floor2Button.addActionListener(e -> {
            HotelLogger.getLogger().log("Switching to floor 2");
            switchFloor(2);
        });
        floor3Button.addActionListener(e -> {
            HotelLogger.getLogger().log("Switching to floor 3");
            switchFloor(3);
        });

        floorPanel.add(floor1Button);
        floorPanel.add(floor2Button);
        floorPanel.add(floor3Button);

        add(floorPanel, BorderLayout.SOUTH);

        // Update room colors based on reservations at the start
        updateRoomColors();
    }

    private void updateRoomColors() {
        HotelLogger.getLogger().log("Updating room colors for floor " + currentFloor);
        // Read room numbers from reservations file
        Set<Integer> occupiedRooms = new HashSet<>();
        Set<Integer> notifyRoomsToBeEmptied = new HashSet<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date today = new Date();

        try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int roomNumber = Integer.parseInt(parts[0]);
                Date departureDate = dateFormat.parse(parts[5]);

                if (dateFormat.format(departureDate).equals(dateFormat.format(today))) {
                    notifyRoomsToBeEmptied.add(roomNumber);
                } else if (!today.before(departureDate)) {
                    occupiedRooms.add(roomNumber);
                }
            }
        } catch (IOException | ParseException e) {
            HotelLogger.getLogger().log("Error updating room colors: " + e.getMessage());
            e.printStackTrace();
        }

        // Update the room colors on the current floor
        roomPanel.updateRoomColors(occupiedRooms, notifyRoomsToBeEmptied);
    }

    private void switchFloor(int floorNumber) {
        HotelLogger.getLogger().log("Switching from floor " + currentFloor + " to floor " + floorNumber);
        currentFloor = floorNumber;

        // Remove the old room panel and add the new one
        remove(roomPanel);
        roomPanel = new RoomPanel(currentFloor);
        add(roomPanel, BorderLayout.CENTER);

        // Update colors for rooms on the new floor
        updateRoomColors();

        revalidate();
        repaint();
    }
}