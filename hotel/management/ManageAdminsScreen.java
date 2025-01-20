package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ManageAdminsScreen {
    private JFrame frame;
    private JList<Person> adminList;
    private DefaultListModel<Person> adminListModel;
    private List<Person> admins;

    public ManageAdminsScreen(List<Person> admins) {
        HotelLogger.getLogger().log("Initializing Manage Admins Screen");
        this.admins = admins;
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Manage Admins");
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        frame.add(panel);

        adminListModel = new DefaultListModel<>();
        for (Person admin : admins) {
            adminListModel.addElement(admin);
        }
        adminList = new JList<>(adminListModel);
        panel.add(new JScrollPane(adminList), BorderLayout.CENTER);

        JButton addButton = new JButton("Add Admin");
        JButton removeButton = new JButton("Remove Admin");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("Add Admin button clicked");
                addAdmin();
            }
        });

        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("Remove Admin button clicked");
                removeAdmin();
            }
        });

        frame.setVisible(true);
    }

    private void addAdmin() {
        JTextField firstNameField = new JTextField(10);
        JTextField lastNameField = new JTextField(10);
        JTextField ageField = new JTextField(5);
        JTextField passwordField = new JTextField(10);
        JTextField adminIDField = new JTextField(5);

        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("First Name:"));
        inputPanel.add(firstNameField);
        inputPanel.add(Box.createHorizontalStrut(15));
        inputPanel.add(new JLabel("Last Name:"));
        inputPanel.add(lastNameField);
        inputPanel.add(Box.createHorizontalStrut(15));
        inputPanel.add(new JLabel("Age:"));
        inputPanel.add(ageField);
        inputPanel.add(Box.createHorizontalStrut(15));
        inputPanel.add(new JLabel("Password:"));
        inputPanel.add(passwordField);
        inputPanel.add(Box.createHorizontalStrut(15));
        inputPanel.add(new JLabel("Admin ID:"));
        inputPanel.add(adminIDField);

        int result = JOptionPane.showConfirmDialog(frame, inputPanel, "Add Admin", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String firstName = firstNameField.getText();
                String lastName = lastNameField.getText();
                int age = Integer.parseInt(ageField.getText());
                String password = passwordField.getText();
                int adminID = Integer.parseInt(adminIDField.getText());

                Admin newAdmin = new Admin(firstName, lastName, age, password, adminID);
                admins.add(newAdmin);
                adminListModel.addElement(newAdmin);
                HotelLogger.getLogger().log("New admin added: " + firstName + " " + lastName + " (ID: " + adminID + ")");
                try (BufferedWriter writer = new BufferedWriter(new FileWriter("admins.txt", true))) {
                    writer.write(firstName + " " + lastName + " " + age + " " + adminID + " " + password);
                    writer.newLine();
                } catch (IOException e) {
                    HotelLogger.getLogger().log("Failed to save new admin to file: " + e.getMessage());
                    JOptionPane.showMessageDialog(frame, "Failed to save new admin to file.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                HotelLogger.getLogger().log("Failed to add admin: Invalid input data");
                JOptionPane.showMessageDialog(frame, "Invalid input. Please enter valid data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeAdmin() {
        int selectedIndex = adminList.getSelectedIndex();
        if (selectedIndex != -1) {
            Person selectedAdmin = adminListModel.getElementAt(selectedIndex);
            admins.remove(selectedAdmin);
            adminListModel.remove(selectedIndex);
            HotelLogger.getLogger().log("Admin removed: " + selectedAdmin.getFirstName() + " " + selectedAdmin.getLastName());

            try (BufferedWriter writer = new BufferedWriter(new FileWriter("admins_temp.txt"))) {
                for (Person admin : admins) {
                    if (admin instanceof Admin) {
                        Admin a = (Admin) admin;
                        writer.write(a.getFirstName() + " " + a.getLastName() + " " + a.getAge() + " " + a.getID() + " " + a.getPassword());
                        writer.newLine();
                    }
                }
            } catch (IOException e) {
                HotelLogger.getLogger().log("Failed to update admins file: " + e.getMessage());
                JOptionPane.showMessageDialog(frame, "Failed to update admins file.", "Error", JOptionPane.ERROR_MESSAGE);
            }

            File originalFile = new File("admins.txt");
            File tempFile = new File("admins_temp.txt");
            if (originalFile.delete()) {
                tempFile.renameTo(originalFile);
            } else {
                HotelLogger.getLogger().log("Failed to delete original admins file.");
                JOptionPane.showMessageDialog(frame, "Failed to delete original admins file.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            HotelLogger.getLogger().log("Failed to remove admin: No admin selected");
            JOptionPane.showMessageDialog(frame, "Please select an admin to remove.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}