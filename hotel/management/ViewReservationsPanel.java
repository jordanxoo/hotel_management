package hotel.management;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ViewReservationsPanel extends JPanel {
    public ViewReservationsPanel() {
        HotelLogger.getLogger().log("Initializing View Reservations Panel");
        setLayout(new BorderLayout());

        String[] columnNames = {"Room Number", "Reservation ID", "First Name", "Last Name", "Arrival Date", "Departure Date", "Gender", "PESEL"};
        Object[][] data = loadCurrentReservations();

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
                JTable source = (JTable) e.getSource();
                int row = source.rowAtPoint(e.getPoint());
                if (row >= 0 && row < source.getRowCount()) {
                    source.setRowSelectionInterval(row, row);
                    JPopupMenu popup = new JPopupMenu();
                    JMenuItem copyItem = new JMenuItem("Copy Reservation ID");
                    copyItem.addActionListener(event -> {
                        String reservationId = (String) source.getValueAt(row, 1);
                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                                new StringSelection(reservationId), null);
                    });
                    popup.add(copyItem);
                    popup.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
    }

    private Object[][] loadCurrentReservations() {
        List<DataManager.ReservationEntry> reservations = DataManager.loadReservations();
        Object[][] data = new Object[reservations.size()][8];
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        for (int i = 0; i < reservations.size(); i++) {
            DataManager.ReservationEntry entry = reservations.get(i);
            Guest guest = entry.getGuest();
            data[i][0] = entry.getRoomNumber();
            data[i][1] = guest.getReservationID();
            data[i][2] = guest.getFirstName();
            data[i][3] = guest.getLastName();
            data[i][4] = dateFormat.format(guest.getArrivalDate());
            data[i][5] = dateFormat.format(guest.getDepartureDate());
            data[i][6] = guest.getGender();
            data[i][7] = guest.getPeselNumber();
        }

        return data;
    }
}