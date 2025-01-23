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
import java.util.List;
import java.util.Set;

public class RoomPanelScreen extends JPanel {
    private RoomPanel roomPanel;
    private int currentFloor = 1;

    public RoomPanelScreen() {
        HotelLogger.getLogger().log("Initializing Room Panel Screen");
        setLayout(new BorderLayout());

        roomPanel = new RoomPanel(currentFloor);
        add(roomPanel, BorderLayout.CENTER);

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

        updateRoomColors();
    }

    private void updateRoomColors() {
        HotelLogger.getLogger().log("Updating room colors for floor " + currentFloor);
        Set<Integer> occupiedRooms = new HashSet<>();
        Set<Integer> notifyRoomsToBeEmptied = new HashSet<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date today = new Date();

        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        try {
            String todayStr = dateFormat.format(today);
            Date todayDate = dateFormat.parse(todayStr);

            for (DataManager.ReservationEntry entry : reservations) {
                int roomNumber = entry.getRoomNumber();
                Guest guest = entry.getGuest();
                Date departureDate = guest.getDepartureDate();

                if (departureDate.equals(todayDate)) {
                    notifyRoomsToBeEmptied.add(roomNumber);
                } else if (!today.before(departureDate)) {
                    occupiedRooms.add(roomNumber);
                }
            }
        } catch (ParseException e) {
            HotelLogger.getLogger().log("Error updating room colors: " + e.getMessage());
            e.printStackTrace();
        }

        roomPanel.updateRoomColors(occupiedRooms, notifyRoomsToBeEmptied);
    }

    private void switchFloor(int floorNumber) {
        HotelLogger.getLogger().log("Switching from floor " + currentFloor + " to floor " + floorNumber);
        currentFloor = floorNumber;

        remove(roomPanel);
        roomPanel = new RoomPanel(currentFloor);
        add(roomPanel, BorderLayout.CENTER);

        updateRoomColors();

        revalidate();
        repaint();
    }
}