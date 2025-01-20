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

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("Add Worker button clicked");
                addWorker();
            }
        });

        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("Remove Worker button clicked");
                removeWorker();
            }
        });

        frame.setVisible(true);
    }

    private void addWorker() {
        JTextField firstNameField = new JTextField(10);
        JTextField lastNameField = new JTextField(10);
        JTextField ageField = new JTextField(5);
        JTextField passwordField = new JTextField(10);
        JTextField workerIDField = new JTextField(5);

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
        inputPanel.add(new JLabel("Worker ID:"));
        inputPanel.add(workerIDField);

        int result = JOptionPane.showConfirmDialog(frame, inputPanel, "Add Worker", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String firstName = firstNameField.getText();
                String lastName = lastNameField.getText();
                int age = Integer.parseInt(ageField.getText());
                String password = passwordField.getText();
                int workerID = Integer.parseInt(workerIDField.getText());

                Worker newWorker = new Worker(firstName, lastName, age, password, workerID);
                workers.add(newWorker);
                workerListModel.addElement(newWorker);
                HotelLogger.getLogger().log("New worker added: " + firstName + " " + lastName + " (ID: " + workerID + ")");
                try (BufferedWriter writer = new BufferedWriter(new FileWriter("workers.txt", true))) {
                    writer.write(firstName + " " + lastName + " " + age + " " + workerID + " " + password);
                    writer.newLine();
                } catch (IOException e) {
                    HotelLogger.getLogger().log("Failed to save new worker to file: " + e.getMessage());
                    JOptionPane.showMessageDialog(frame, "Failed to save new worker to file.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                HotelLogger.getLogger().log("Failed to add worker: Invalid input data");
                JOptionPane.showMessageDialog(frame, "Invalid input. Please enter valid data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeWorker() {
        int selectedIndex = workerList.getSelectedIndex();
        if (selectedIndex != -1) {
            Person selectedWorker = workerListModel.getElementAt(selectedIndex);
            workers.remove(selectedWorker);
            workerListModel.remove(selectedIndex);
            HotelLogger.getLogger().log("Worker removed: " + selectedWorker.getFirstName() + " " + selectedWorker.getLastName());

            try (BufferedWriter writer = new BufferedWriter(new FileWriter("workers_temp.txt"))) {
                for (Person worker : workers) {
                    if (worker instanceof Worker) {
                        Worker w = (Worker) worker;
                        writer.write(w.getFirstName() + " " + w.getLastName() + " " + w.getAge() + " " + w.getID() + " " + w.getPassword());
                        writer.newLine();
                    }
                }
            } catch (IOException e) {
                HotelLogger.getLogger().log("Failed to update workers file: " + e.getMessage());
                JOptionPane.showMessageDialog(frame, "Failed to update workers file.", "Error", JOptionPane.ERROR_MESSAGE);
            }

            File originalFile = new File("workers.txt");
            File tempFile = new File("workers_temp.txt");
            if (originalFile.delete()) {
                tempFile.renameTo(originalFile);
            } else {
                HotelLogger.getLogger().log("Failed to delete original workers file.");
                JOptionPane.showMessageDialog(frame, "Failed to delete original workers file.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            HotelLogger.getLogger().log("Failed to remove worker: No worker selected");
            JOptionPane.showMessageDialog(frame, "Please select a worker to remove.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}