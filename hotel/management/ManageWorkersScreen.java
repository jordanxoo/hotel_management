package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.List;

public class ManageWorkersScreen {
    private JFrame frame;
    private JList<Person> workerList;
    private DefaultListModel<Person> workerListModel;
    private List<Person> workers;

    public ManageWorkersScreen(List<Person> workers) {
        HotelLogger.getLogger().log("Initializing Manage Workers Screen");
        this.workers = workers;
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Manage Workers");
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout());
        frame.add(panel);

        workerListModel = new DefaultListModel<>();
        for (Person worker : workers) {
            workerListModel.addElement(worker);
        }
        workerList = new JList<>(workerListModel);
        panel.add(new JScrollPane(workerList), BorderLayout.CENTER);

        JButton addButton = new JButton("Add Worker");
        JButton removeButton = new JButton("Remove Worker");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> showAddWorkerDialog());
        removeButton.addActionListener(e -> removeSelectedWorker());

        frame.setVisible(true);
    }

    private void showAddWorkerDialog() {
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

        int option = JOptionPane.showConfirmDialog(frame, message, "Add Worker", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String firstName = firstNameField.getText();
                String lastName = lastNameField.getText();
                int age = Integer.parseInt(ageField.getText());
                int id = Integer.parseInt(idField.getText());
                String password = passwordField.getText();

                Worker newWorker = new Worker(firstName, lastName, age, password, id);
                workers.add(newWorker);
                workerListModel.addElement(newWorker);
                saveWorkersToFile();
                HotelLogger.getLogger().log("Added new worker: " + firstName + " " + lastName);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter valid numbers for age and ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeSelectedWorker() {
        Person selectedWorker = workerList.getSelectedValue();
        if (selectedWorker != null) {
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to remove this worker?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                workers.remove(selectedWorker);
                workerListModel.removeElement(selectedWorker);
                saveWorkersToFile();
                HotelLogger.getLogger().log("Removed worker: " + selectedWorker);
            }
        }
    }

    private void saveWorkersToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("workers.ser"))) {
            oos.writeObject(workers);
            HotelLogger.getLogger().log("Workers saved successfully");
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error saving workers: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error saving workers.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}