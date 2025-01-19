package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDate;
import java.util.List;

public class RoomServiceRequestPanel extends JPanel {
    private RoomService roomService;
    private JTextField roomNumberField;
    private JTextField requestTypeField;
    private JTextField requestPriceField;
    private JComboBox<String> statusComboBox;

    public RoomServiceRequestPanel(RoomService roomService) {
        HotelLogger.getLogger().log("Initializing Room Service Request Panel");
        this.roomService = roomService;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Arial", Font.BOLD, 16);
        Font inputFont = new Font("Arial", Font.PLAIN, 14);

        JLabel roomNumberLabel = new JLabel("Room Number:");
        roomNumberLabel.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(roomNumberLabel, gbc);

        roomNumberField = new JTextField(15);
        roomNumberField.setFont(inputFont);
        gbc.gridx = 1;
        add(roomNumberField, gbc);

        JLabel requestTypeLabel = new JLabel("Request Type:");
        requestTypeLabel.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(requestTypeLabel, gbc);

        requestTypeField = new JTextField(15);
        requestTypeField.setFont(inputFont);
        gbc.gridx = 1;
        add(requestTypeField, gbc);

        JLabel requestPrice = new JLabel("Request Price:");
        requestPrice.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(requestPrice, gbc);

        requestPriceField = new JTextField(15);
        requestPriceField.setFont(inputFont);
        gbc.gridx = 1;
        add(requestPriceField, gbc);

        JButton addRequestButton = new JButton("Add Request");
        addRequestButton.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(addRequestButton, gbc);

        addRequestButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addServiceRequest();
            }
        });

        JButton viewRequestsButton = new JButton("View Requests");
        viewRequestsButton.setFont(labelFont);
        gbc.gridy = 4;
        add(viewRequestsButton, gbc);

        viewRequestsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewServiceRequests();
            }
        });

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 5;
        add(statusLabel, gbc);

        statusComboBox = new JComboBox<>(new String[]{"Pending", "Finished"});
        statusComboBox.setFont(inputFont);
        gbc.gridx = 1;
        add(statusComboBox, gbc);

        JButton updateStatusButton = new JButton("Update Status");
        updateStatusButton.setFont(labelFont);
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        add(updateStatusButton, gbc);

        updateStatusButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateServiceRequestStatus();
            }
        });
    }

    private void addServiceRequest() {
        try {
            int roomNumber = Integer.parseInt(roomNumberField.getText());
            if (roomNumber < 1 || roomNumber > 30) {
                throw new IllegalArgumentException("Room number must be between 1 and 30.");
            }
            String requestType = requestTypeField.getText();
            Double requestPrice = Double.parseDouble(requestPriceField.getText());
            LocalDate date = LocalDate.now();
            
            HotelLogger.getLogger().log("Adding new service request - Room: " + roomNumber + ", Type: " + requestType);
            roomService.addServiceRequest(roomNumber, requestType, requestPrice, date);
            saveServiceRequestsToFile();
            JOptionPane.showMessageDialog(this, "Service request added successfully!");
        } catch (NumberFormatException e) {
            HotelLogger.getLogger().log("Error: Invalid number format in service request");
            JOptionPane.showMessageDialog(this, "Please enter a valid room number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            HotelLogger.getLogger().log("Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateServiceRequestStatus() {
        try {
            int roomNumber = Integer.parseInt(roomNumberField.getText());
            if (roomNumber < 1 || roomNumber > 30) {
                throw new IllegalArgumentException("Room number must be between 1 and 30.");
            }
            String requestType = requestTypeField.getText();
            String newStatus = (String) statusComboBox.getSelectedItem();
            
            HotelLogger.getLogger().log("Updating status for room " + roomNumber + " service request to: " + newStatus);
            roomService.updateServiceRequestStatus(roomNumber, requestType, newStatus);
            saveServiceRequestsToFile();
            JOptionPane.showMessageDialog(this, "Service request status updated successfully!");
        } catch (NumberFormatException e) {
            HotelLogger.getLogger().log("Error: Invalid room number format");
            JOptionPane.showMessageDialog(this, "Please enter a valid room number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            HotelLogger.getLogger().log("Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewServiceRequests() {
        HotelLogger.getLogger().log("Viewing pending service requests");
        List<RoomServiceRequest> requests = roomService.getServiceRequests().stream()
                .filter(request -> !request.getStatus().equalsIgnoreCase("Finished")).toList();

        StringBuilder requestList = new StringBuilder();
        for (RoomServiceRequest request : requests) {
            requestList.append(request.toString()).append("\n");
        }

        JTextArea textArea = new JTextArea(requestList.toString());
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        textArea.setEditable(false);
        textArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, "Service Requests", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveServiceRequestsToFile() {
        List<RoomServiceRequest> requests = roomService.getServiceRequests();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("service_requests.txt", true))) {
            for (RoomServiceRequest request : requests) {
                writer.write(request.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error saving service requests to file: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error saving service requests to file.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}