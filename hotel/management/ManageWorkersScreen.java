package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ManageWorkersScreen {
    private JFrame frame;
    private JList<Person> workerList;
    private DefaultListModel<Person> workerListModel;
    private List<Person> workers;

    public ManageWorkersScreen(List<Person> workers) {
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
                addWorker();
            }
        });

        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
            } catch (NumberFormatException e) {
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
        } else {
            JOptionPane.showMessageDialog(frame, "Please select a worker to remove.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}