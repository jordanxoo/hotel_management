package hotel.management;

import javax.swing.*;
import java.awt.*;

public class RoomPanelScreen extends JFrame {
    private RoomPanel roomPanel;
    private int currentFloor = 1;

    public RoomPanelScreen() {
        setTitle("Room Panel - Floor " + currentFloor);
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Initialize room panel for the first floor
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
        setVisible(true);
    }

    private void switchFloor(int floorNumber) {
        currentFloor = floorNumber;
        setTitle("Room Panel - Floor " + currentFloor);
        remove(roomPanel);
        roomPanel = new RoomPanel(currentFloor);
        add(roomPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
