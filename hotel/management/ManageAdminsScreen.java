package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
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

        addButton.addActionListener(e -> showAddAdminDialog());
        removeButton.addActionListener(e -> removeSelectedAdmin());

        frame.setVisible(true);
    }

    private void showAddAdminDialog() {
        JTextField firstNameField = new JTextField();
        JTextField lastNameField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField idField = new JTextField();
        JTextField passwordField = new JTextField();

        Object[] message = {
            "First Name:", firstNameField,
            "Last Name:", lastNameField,
            "Age:", ageField,
            "ID:", idField,
            "Password:", passwordField
        };

        int option = JOptionPane.showConfirmDialog(frame, message, "Add Admin", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String firstName = firstNameField.getText();
                String lastName = lastNameField.getText();
                int age = Integer.parseInt(ageField.getText());
                int id = Integer.parseInt(idField.getText());
                String password = passwordField.getText();

                Admin newAdmin = new Admin(firstName, lastName, age, password, id);
                admins.add(newAdmin);
                adminListModel.addElement(newAdmin);
                saveAdminsToFile();
                HotelLogger.getLogger().log("Added new admin: " + firstName + " " + lastName);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter valid numbers for age and ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeSelectedAdmin() {
        Person selectedAdmin = adminList.getSelectedValue();
        if (selectedAdmin != null) {
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to remove this admin?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                admins.remove(selectedAdmin);
                adminListModel.removeElement(selectedAdmin);
                saveAdminsToFile();
                HotelLogger.getLogger().log("Removed admin: " + selectedAdmin);
            }
        }
    }

    private void saveAdminsToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("admins.ser"))) {
            oos.writeObject(admins);
            HotelLogger.getLogger().log("Admins saved successfully");
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error saving admins: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error saving admins.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}