package hotel.management;

import javax.swing.*;
import java.awt.*;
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
        setLayout(new BorderLayout());

        String[] columnNames = {"Room Number", "Reservation ID", "First Name", "Last Name", "Arrival Date", "Departure Date", "Gender", "PESEL"};
        Object[][] data = loadCurrentReservations("reservations.txt");

        JTable table = new JTable(data, columnNames);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private Object[][] loadCurrentReservations(String fileName) {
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
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading reservations from file.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
        return reservations.toArray(new Object[0][]);
    }
}