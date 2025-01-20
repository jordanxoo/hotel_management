// RoomPanel.java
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
    private Map<Integer, JButton> roomButtons; // Map room numbers to buttons for easy access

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
                    roomButton.setToolTipText(getGuestInfo(roomNumber)); // Set tooltip with guest info
                } else if (notifyRoomsToBeEmptied.contains(roomNumber)) {
                    roomButton.setBackground(Color.BLACK);
                    roomButton.setEnabled(true); // Enable button for rooms to be emptied today
                    addRemoveReservationListener(roomButton, roomNumber); // Add listener for removing reservation
                } else {
                    roomButton.setBackground(Color.GREEN);
                    roomButton.setEnabled(true); // Enable button for available rooms
                }

                //FIX ROOM COLORS AFTER OPENING CALENDAR
                roomButton.setOpaque(true);
                roomButton.setContentAreaFilled(true);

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

            // Add action listener for reservation handling
            roomButton.addActionListener(e -> {
                HotelLogger.getLogger().log("Room " + room.getRoomNumber() + " selected for reservation");
                openMakeReservationPanel(room.getRoomNumber());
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
        Set<Integer> occupiedRooms = new HashSet<>();
        Set<Integer> notifyRoomsToBeEmptied = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int roomNumber = Integer.parseInt(parts[0]);
                Date departureDate = dateFormat.parse(parts[5]);

                if (departureDate.equals(dateFormat.parse(dateFormat.format(today)))) {
                    System.out.println("Room " + roomNumber + " should be emptied today.");
                    notifyRoomsToBeEmptied.add(roomNumber);
                } else if (!today.before(departureDate)) {
                    occupiedRooms.add(roomNumber);
                }
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }

        updateRoomColors(occupiedRooms, notifyRoomsToBeEmptied);
    }

    private String getGuestInfo(int roomNumber) {
        StringBuilder guestInfo = new StringBuilder("<html>");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date today = new Date();
        try (BufferedReader reader = new BufferedReader(new FileReader("reservations.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                Date arrivalDate = dateFormat.parse(parts[4]);
                Date departureDate = dateFormat.parse(parts[5]);
                int fileRoomNumber = Integer.parseInt(parts[0]);
                if (fileRoomNumber == roomNumber && !today.before(arrivalDate) && !today.after(departureDate)) {
                    guestInfo.append("<b>Name:</b> ").append(parts[2]).append("<br>");
                    guestInfo.append("<b>Surname:</b> ").append(parts[3]).append("<br>");
                    guestInfo.append("<b>Reservation ID:</b> ").append(parts[1]).append("<br>");
                    guestInfo.append("<b>Arrival Date:</b> ").append(parts[4]).append("<br>");
                    guestInfo.append("<b>Departure Date:</b> ").append(parts[5]).append("<br>");
                    guestInfo.append("<b>PESEL Number:</b> ").append(parts[7]).append("<br>");
                    guestInfo.append("<b>Gender:</b> ").append(parts[6]).append("<br><br>");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ParseException e) {
            throw new RuntimeException(e);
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
                return; // Listener already added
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
        File inputFile = new File("reservations.txt");
        File tempFile = new File("reservations_temp.txt");

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int fileRoomNumber = Integer.parseInt(parts[0]);
                if (fileRoomNumber != roomNumber) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error removing reservation: " + e.getMessage());
            e.printStackTrace();
        }

        if (!inputFile.delete()) {
            HotelLogger.getLogger().log("Could not delete reservation file");
            System.out.println("Could not delete file");
            return;
        }
        if (!tempFile.renameTo(inputFile)) {
            HotelLogger.getLogger().log("Could not rename temporary reservation file");
            System.out.println("Could not rename file");
        } else {
            HotelLogger.getLogger().log("Successfully removed reservation for room " + roomNumber);
        }

        // Update room colors after removing the reservation
        checkRoomsForToday();
    }
}