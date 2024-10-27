package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RoomPanel extends JPanel {
    final private List<Room> rooms;
    final private int floorNumber;

    public RoomPanel(int floorNumber) {
        this.floorNumber = floorNumber;
        rooms = new ArrayList<>();
        initializeRooms();
        initializePanel();
    }

    private void initializeRooms() {
        for (int i = 1; i <= 10; i++) {
            if (floorNumber == 1) rooms.add(new Room.StandardRoom(i));
            else if (floorNumber == 2) rooms.add(new Room.ExecutiveRoom(i + 10));
            else rooms.add(new Room.SuiteRoom(i + 20));
        }
    }

    private void initializePanel() {
        setLayout(new GridLayout(2, 5));
        for (Room room : rooms) {
            JButton roomButton = new JButton("Room " + room.getRoomNumber());
            roomButton.setBackground(room.isReserved() ? Color.RED : Color.GREEN);
            roomButton.setToolTipText(room.getDescription() + " | Price: $" + room.getPrice());
            roomButton.addActionListener(e -> toggleRoomStatus(room, roomButton));
            add(roomButton);
        }
    }

    private void toggleRoomStatus(Room room, JButton roomButton) {
        if (room.isReserved()) {
            room.freeRoom();
            roomButton.setBackground(Color.GREEN);
        } else {
            room.reserve();
            roomButton.setBackground(Color.RED);
        }
    }
}