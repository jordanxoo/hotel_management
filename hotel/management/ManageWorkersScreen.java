package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ManageWorkersScreen {
    private JFrame frame;
    private List<Worker> workers;

    public ManageWorkersScreen(List<Worker> workers) {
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

        JList<Worker> workerList = new JList<>(workers.toArray(new Worker[0]));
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
                // Implement add worker functionality
            }
        });

        removeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Implement remove worker functionality
            }
        });

        frame.setVisible(true);
    }
}