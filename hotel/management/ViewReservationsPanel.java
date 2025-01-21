package hotel.management;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ViewReservationsPanel extends JPanel {
    public ViewReservationsPanel() {
        HotelLogger.getLogger().log("Initializing View Reservations Panel");
        setLayout(new BorderLayout());

        String[] columnNames = {"Room Number", "Reservation ID", "First Name", "Last Name", "Arrival Date", "Departure Date", "Gender", "PESEL"};
        Object[][] data = loadCurrentReservations("reservations.txt");

        DefaultTableModel model = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger() || (e.getButton() == MouseEvent.BUTTON1 && e.isControlDown())) {
                    showPopup(e);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger() || (e.getButton() == MouseEvent.BUTTON1 && e.isControlDown())) {
                    showPopup(e);
                }
            }

            private void showPopup(MouseEvent e) {
                if (table.getSelectedRow() != -1) {
                    JPopupMenu popupMenu = new JPopupMenu();
                    JMenuItem copyItem = new JMenuItem("Copy Reservation ID");
                    copyItem.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent event) {
                            int selectedRow = table.getSelectedRow();
                            String reservationID = table.getValueAt(selectedRow, 1).toString();
                            HotelLogger.getLogger().log("Copying reservation ID to clipboard: " + reservationID);
                            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(reservationID), null);
                            JOptionPane.showMessageDialog(null, "Reservation ID copied to clipboard.");
                        }
                    });
                    popupMenu.add(copyItem);
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }

    private Object[][] loadCurrentReservations(String fileName) {
        HotelLogger.getLogger().log("Loading current reservations from file: " + fileName);
        List<Object[]> reservations = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date currentDate = new Date();

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 8) {
                    try {
                        Date departureDate = dateFormat.parse(parts[5]);
                        if (departureDate.after(currentDate)) {
                            reservations.add(parts);
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error loading reservations: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading reservations from file.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
        HotelLogger.getLogger().log("Loaded " + reservations.size() + " current reservations");
        return reservations.toArray(new Object[0][]);
    }
}