package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class RoomPanelScreen extends JFrame {
    private RoomPanel roomPanel;
    private int currentFloor = 1;

    public RoomPanelScreen() {
        setTitle("Room Panel - Floor " + currentFloor);
        setSize(600, 500);
        setLayout(new BorderLayout());

        // Initialize RoomPanel for the first floor
        roomPanel = new RoomPanel(currentFloor);
        add(roomPanel, BorderLayout.CENTER);

        // Floor selection panel
        JPanel floorPanel = new JPanel();
        JButton floor1Button = new JButton("Floor 1");
        JButton floor2Button = new JButton("Floor 2");
        JButton floor3Button = new JButton("Floor 3");

        floor1Button.addActionListener(e -> switchFloor(1));
        floor2Button.addActionListener(e -> switchFloor(2));
        floor3Button.addActionListener(e -> switchFloor(3));

        floorPanel.add(floor1Button);
        floorPanel.add(floor2Button);
        floorPanel.add(floor3Button);

        add(floorPanel, BorderLayout.SOUTH);

        // Update room colors based on reservations at the start
        updateRoomColors();

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void updateRoomColors() {
        // Read room numbers from reservations file
        Set<Integer> occupiedRooms = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int roomNumber = Integer.parseInt(parts[0]);
                occupiedRooms.add(roomNumber);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Update the room colors on the current floor
        roomPanel.updateRoomColors(occupiedRooms);
    }

    private void switchFloor(int floorNumber) {
        currentFloor = floorNumber;
        setTitle("Room Panel - Floor " + currentFloor);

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
