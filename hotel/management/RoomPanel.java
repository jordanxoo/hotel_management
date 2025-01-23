package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class RoomPanel extends JPanel {
    private List<Room> rooms;
    private int floorNumber;
    private Map<Integer, JButton> roomButtons;

    public RoomPanel(int floorNumber) {
        HotelLogger.getLogger().log("Initializing Room Panel for floor " + floorNumber);
        this.floorNumber = floorNumber;
        rooms = new ArrayList<>();
        roomButtons = new HashMap<>();
        initializeRooms();
        initializePanel();
    }

    public void updateRoomColors(Set<Integer> occupiedRooms, Set<Integer> notifyRoomsToBeEmptied) {
        Date today = new Date();
        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();

        for (Component component : getComponents()) {
            if (component instanceof JButton) {
                JButton roomButton = (JButton) component;
                String roomText = roomButton.getText();
                int roomNumber = Integer.parseInt(roomText.replaceAll("\\D+", ""));

                boolean isOccupiedToday = false;
                for (DataManager.ReservationEntry entry : reservations) {
                    if (entry.getRoomNumber() == roomNumber) {
                        Guest guest = entry.getGuest();
                        Date arrivalDate = guest.getArrivalDate();
                        Date departureDate = guest.getDepartureDate();

                        if (!today.before(arrivalDate) && !today.after(departureDate)) {
                            isOccupiedToday = true;
                            break;
                        }
                    }
                }

                if (isOccupiedToday) {
                    roomButton.setBackground(Color.RED);
                    roomButton.setEnabled(false);
                    roomButton.setToolTipText(getGuestInfo(roomNumber));
                } else if (notifyRoomsToBeEmptied.contains(roomNumber)) {
                    roomButton.setBackground(Color.BLACK);
                    roomButton.setEnabled(true);
                    addRemoveReservationListener(roomButton, roomNumber);
                } else {
                    roomButton.setBackground(Color.GREEN);
                    roomButton.setEnabled(true);
                }
            }
        }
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
            roomButton.setToolTipText(room.getDescription() + " | Price: $" + room.getPrice());

            roomButton.addActionListener(e -> {
                HotelLogger.getLogger().log("Room " + room.getRoomNumber() + " selected for reservation");
                openMakeReservationPanel(room.getRoomNumber());
            });

            add(roomButton);
            roomButtons.put(room.getRoomNumber(), roomButton);
        }

        checkRoomsForToday();
    }

    private void checkRoomsForToday() {
        Date today = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Set<Integer> occupiedRooms = new HashSet<>();
        Set<Integer> notifyRoomsToBeEmptied = new HashSet<>();

        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        try {
            String todayStr = dateFormat.format(today);
            Date todayDate = dateFormat.parse(todayStr);

            for (DataManager.ReservationEntry entry : reservations) {
                int roomNumber = entry.getRoomNumber();
                Guest guest = entry.getGuest();
                Date departureDate = guest.getDepartureDate();

                if (departureDate.equals(todayDate)) {
                    System.out.println("Room " + roomNumber + " should be emptied today.");
                    notifyRoomsToBeEmptied.add(roomNumber);
                } else if (!today.before(departureDate)) {
                    occupiedRooms.add(roomNumber);
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        updateRoomColors(occupiedRooms, notifyRoomsToBeEmptied);
    }

    private String getGuestInfo(int roomNumber) {
        StringBuilder guestInfo = new StringBuilder("<html>");
        Date today = new Date();
        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        
        for (DataManager.ReservationEntry entry : reservations) {
            if (entry.getRoomNumber() == roomNumber) {
                Guest guest = entry.getGuest();
                Date arrivalDate = guest.getArrivalDate();
                Date departureDate = guest.getDepartureDate();
                
                if (!today.before(arrivalDate) && !today.after(departureDate)) {
                    guestInfo.append("<b>Name:</b> ").append(guest.getFirstName()).append("<br>");
                    guestInfo.append("<b>Surname:</b> ").append(guest.getLastName()).append("<br>");
                    guestInfo.append("<b>Reservation ID:</b> ").append(guest.getReservationID()).append("<br>");
                    guestInfo.append("<b>Arrival Date:</b> ").append(guest.getArrivalDateString()).append("<br>");
                    guestInfo.append("<b>Departure Date:</b> ").append(guest.getDepartureDateString()).append("<br>");
                    guestInfo.append("<b>PESEL Number:</b> ").append(guest.getPeselNumber()).append("<br>");
                    guestInfo.append("<b>Gender:</b> ").append(guest.getGender()).append("<br><br>");
                }
            }
        }

        guestInfo.append("</html>");
        return guestInfo.toString();
    }

    private void openMakeReservationPanel(int roomNumber) {
        HotelLogger.getLogger().log("Opening reservation panel for room " + roomNumber);
        if (floorNumber == 2 || floorNumber == 3) {
            JDialog reservationDialog = new JDialog((Frame) null, "Make Group Reservation", true);
            reservationDialog.setSize(1200, 800);
            reservationDialog.setLocationRelativeTo(null);
            reservationDialog.add(new MultiPersonReservationPanel());
            reservationDialog.setVisible(true);
        } else {
            JFrame reservationFrame = new JFrame("Make Reservation");
            reservationFrame.setSize(1200, 800);
            reservationFrame.getContentPane().add(new MakeReservationPanel(roomNumber));
            reservationFrame.setLocationRelativeTo(null);
            reservationFrame.setVisible(true);
        }
    }

    public void updateRoomStatus(int roomNumber, boolean isReserved) {
        HotelLogger.getLogger().log("Updating status for room " + roomNumber + " - Reserved: " + isReserved);
        JButton roomButton = roomButtons.get(roomNumber);
        if (roomButton != null) {
            roomButton.setBackground(isReserved ? Color.RED : Color.GREEN);
            roomButton.setEnabled(!isReserved);
        }
    }

    private void addRemoveReservationListener(JButton roomButton, int roomNumber) {
        for (MouseListener listener : roomButton.getMouseListeners()) {
            if (listener instanceof RemoveReservationListener) {
                return;
            }
        }
        roomButton.addMouseListener(new RemoveReservationListener(roomNumber));
    }

    private class RemoveReservationListener extends MouseAdapter {
        private final int roomNumber;

        public RemoveReservationListener(int roomNumber) {
            this.roomNumber = roomNumber;
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            if (SwingUtilities.isRightMouseButton(e)) {
                int confirm = JOptionPane.showConfirmDialog(null, "Do you want to remove the reservation for Room " + roomNumber + "?", "Remove Reservation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    removeReservation(roomNumber);
                }
            }
        }
    }

    private void removeReservation(int roomNumber) {
        HotelLogger.getLogger().log("Attempting to remove reservation for room " + roomNumber);
        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        List<DataManager.ReservationEntry> updatedReservations = new ArrayList<>();

        for (DataManager.ReservationEntry entry : reservations) {
            if (entry.getRoomNumber() != roomNumber) {
                updatedReservations.add(entry);
            }
        }

        DataManager.saveReservations(updatedReservations);
        HotelLogger.getLogger().log("Successfully removed reservation for room " + roomNumber);

        checkRoomsForToday();
    }
}