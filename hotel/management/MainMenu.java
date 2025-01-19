package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenu {

    public MainMenu() {
        HotelLogger.getLogger().log("Initializing Main Menu");
        showMainMenu();
    }

    private void showMainMenu() {
        JFrame frame = new JFrame("Hotel Management - Main Menu");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon imageIcon = new ImageIcon("fortnite.jpg");
                Image image = imageIcon.getImage();
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());

        JButton adminLoginButton = new JButton("Login as Admin");
        JButton normalLoginButton = new JButton("Normal Login");

        Font buttonFont = new Font("SansSerif", Font.BOLD, 18);
        adminLoginButton.setFont(buttonFont);
        normalLoginButton.setFont(buttonFont);

        adminLoginButton.setPreferredSize(new Dimension(200, 50));
        normalLoginButton.setPreferredSize(new Dimension(200, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        gbc.gridy = 0;
        backgroundPanel.add(adminLoginButton, gbc);

        gbc.gridy = 1;
        backgroundPanel.add(normalLoginButton, gbc);

        frame.add(backgroundPanel);
        frame.setVisible(true);

        normalLoginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("User selected normal login");
                frame.dispose();
                new DisplayScreen(false);
            }
        });

        adminLoginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("User selected admin login");
                frame.dispose();
                new DisplayScreen(true);
            }
        });
    }

    public static void main(String[] args) {
        HotelLogger.getLogger().log("Starting Hotel Management System");
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            HotelLogger.getLogger().log("Failed to set Nimbus Look and Feel: " + e.getMessage());
            e.printStackTrace();
            System.out.println("Nimbus Look and Feel not found, using default.");
        }

        SwingUtilities.invokeLater(MainMenu::new);
    }
}