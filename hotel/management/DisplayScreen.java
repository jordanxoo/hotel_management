// DisplayScreen.java
package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DisplayScreen {
    private List<Person> workers;
    private List<Person> admins;
    private boolean isAdminLogin;
    private RoomService roomService;
    private AnalogClockPanel clockPanel;

    public DisplayScreen(boolean isAdminLogin) {
        HotelLogger.getLogger().log("Initializing DisplayScreen with adminLogin: " + isAdminLogin);
        this.isAdminLogin = isAdminLogin;
        workers = loadPersons("workers.txt", true);
        admins = loadPersons("admins.txt", false);
        roomService = new RoomService(loadRooms());
        showLoginScreen();
    }

    private List<Person> loadPersons(String fileName, boolean isWorker) {
        HotelLogger.getLogger().log("Loading persons from file: " + fileName);
        List<Person> personList = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(" ");
                if (parts.length == 5) {
                    String firstName = parts[0];
                    String lastName = parts[1];
                    int age = Integer.parseInt(parts[2]);
                    int id = Integer.parseInt(parts[3]);
                    String password = parts[4];

                    Person person;
                    if (isWorker) {
                        person = new Worker(firstName, lastName, age, password, id);
                    } else {
                        person = new Admin(firstName, lastName, age, password, id);
                    }
                    personList.add(person);
                }
            }
        } catch (IOException e) {
            HotelLogger.getLogger().log("Error loading persons from file: " + fileName + " - " + e.getMessage());
            throw new RuntimeException(e);
        }
        return personList;
    }

    private List<Room> loadRooms() {
        HotelLogger.getLogger().log("Initializing room list");
        List<Room> rooms = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            rooms.add(new Room.StandardRoom(i));
        }
        for (int i = 11; i <= 20; i++) {
            rooms.add(new Room.ExecutiveRoom(i));
        }
        for (int i = 21; i <= 30; i++) {
            rooms.add(new Room.SuiteRoom(i));
        }
        return rooms;
    }

    private void showLoginScreen() {
        JFrame frame = new JFrame("Welcome to Hotel Management - Login!");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon imageIcon = new ImageIcon("hotel_login.jpg");
                Image image = imageIcon.getImage();
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());

        Font labelFont = new Font("Arial", Font.BOLD, 20);
        Font inputFont = new Font("Arial", Font.PLAIN, 18);

        JLabel idLabel = new JLabel("ID:");
        idLabel.setFont(labelFont);
        idLabel.setForeground(Color.WHITE);

        JTextField idField = new JTextField(15);
        idField.setFont(inputFont);
        idField.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        idField.setBackground(new Color(240, 240, 240));

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(labelFont);
        passwordLabel.setForeground(Color.WHITE);

        JPasswordField passwordField = new JPasswordField(15);
        passwordField.setFont(inputFont);
        passwordField.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        passwordField.setBackground(new Color(240, 240, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        backgroundPanel.add(idLabel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        backgroundPanel.add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        backgroundPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        backgroundPanel.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("Bodoni MT", Font.BOLD, 18));
        loginButton.setBackground(new Color(51, 153, 255));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(200, 50));

        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(30, 130, 230));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(51, 153, 255));
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        backgroundPanel.add(loginButton, gbc);

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Bodoni MT", Font.BOLD, 18));
        backButton.setBackground(new Color(51, 153, 255));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setPreferredSize(new Dimension(200, 50));

        backButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                backButton.setBackground(new Color(30, 130, 230));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                backButton.setBackground(new Color(51, 153, 255));
            }
        });

        gbc.gridy = 3;
        backgroundPanel.add(backButton, gbc);

        JLabel messageLabel = new JLabel();
        messageLabel.setForeground(Color.RED);
        gbc.gridx = 1;
        gbc.gridy = 4;
        backgroundPanel.add(messageLabel, gbc);

        frame.add(backgroundPanel, BorderLayout.CENTER);
        frame.setVisible(true);

        ActionListener loginAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String idInput = idField.getText().trim();
                String passwordInput = new String(passwordField.getPassword()).trim();
                if (isAdminLogin) {
                    Admin admin = (Admin) validateCredentials(admins, idInput, passwordInput);
                    if (admin != null) {
                        frame.dispose();
                        showAdminScreen(admin);
                    } else {
                        messageLabel.setText("Invalid ID or Password");
                    }
                } else {
                    Worker worker = (Worker) validateCredentials(workers, idInput, passwordInput);
                    if (worker != null) {
                        frame.dispose();
                        showWelcomeScreen(worker);
                    } else {
                        messageLabel.setText("Invalid ID or Password");
                    }
                }
            }
        };

        loginButton.addActionListener(loginAction);
        idField.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                new MainMenu();
            }
        });
    }

    private Person validateCredentials(List<Person> persons, String idInput, String passwordInput) {
        HotelLogger.getLogger().log("Validating credentials for ID: " + idInput);
        try {
            int id = Integer.parseInt(idInput);
            for (Person person : persons) {
                if ((person instanceof Worker && ((Worker) person).getID() == id && ((Worker) person).getPassword().equals(passwordInput)) ||
                    (person instanceof Admin && ((Admin) person).getID() == id && ((Admin) person).getPassword().equals(passwordInput))) {
                    return person;
                }
            }
        } catch (NumberFormatException e) {
            HotelLogger.getLogger().log("Invalid ID format: " + idInput);
            return null;
        }
        return null;
    }

    private void showWelcomeScreen(Worker worker) {
        HotelLogger.getLogger().log("Showing welcome screen for worker: " + worker.getFirstName() + " " + worker.getLastName());
        JFrame welcomeFrame = new JFrame("Welcome to Hotel Management!");
        welcomeFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        welcomeFrame.setSize(800, 600);
        welcomeFrame.setLocationRelativeTo(null);

        JLabel welcomeLabel = new JLabel("Welcome, " + worker.getFirstName() + " " + worker.getLastName(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Bodoni MT", Font.BOLD, 24));
        welcomeFrame.add(welcomeLabel, BorderLayout.NORTH);

        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new GridBagLayout());
        actionPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        JButton calendarButton = new JButton("Open Calendar");
        JButton roomPanelButton = new JButton("Room Panel");
        JButton makeReservationButton = new JButton("Make Reservation");
        JButton groupReservationButton = new JButton("Make Group Reservation");
        JButton removeReservationButton = new JButton("Remove Reservation");
        JButton changeReservationButton = new JButton("Change Reservation");
        JButton roomServiceRequestButton = new JButton("Room Service Request");
        JButton viewReservationsButton = new JButton("View Reservations");
        JButton invoiceButton = new JButton("Generate Invoice");

        JButton logoutButton = new JButton("Logout");

        Dimension buttonSize = new Dimension(200, 50);
        calendarButton.setPreferredSize(buttonSize);
        roomPanelButton.setPreferredSize(buttonSize);
        makeReservationButton.setPreferredSize(buttonSize);
        groupReservationButton.setPreferredSize(buttonSize);
        removeReservationButton.setPreferredSize(buttonSize);
        changeReservationButton.setPreferredSize(buttonSize);
        roomServiceRequestButton.setPreferredSize(buttonSize);
        viewReservationsButton.setPreferredSize(buttonSize);
        invoiceButton.setPreferredSize(buttonSize);
        logoutButton.setPreferredSize(buttonSize);

        actionPanel.add(calendarButton, gbc);
        gbc.gridy++;
        actionPanel.add(roomPanelButton, gbc);
        gbc.gridy++;
        actionPanel.add(makeReservationButton, gbc);
        gbc.gridy++;
        actionPanel.add(groupReservationButton, gbc);
        gbc.gridy++;
        actionPanel.add(removeReservationButton, gbc);
        gbc.gridy++;
        actionPanel.add(changeReservationButton, gbc);
        gbc.gridy++;
        actionPanel.add(roomServiceRequestButton, gbc);
        gbc.gridy++;
        actionPanel.add(viewReservationsButton, gbc);
        gbc.gridy++;
        actionPanel.add(invoiceButton, gbc);
        gbc.gridy++;
        actionPanel.add(logoutButton, gbc);

        welcomeFrame.add(actionPanel, BorderLayout.WEST);

        clockPanel = new AnalogClockPanel();
        clockPanel.setOpaque(false);
        welcomeFrame.add(clockPanel, BorderLayout.EAST);

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon imageIcon = new ImageIcon("background.jpg");
                Image image = imageIcon.getImage();
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        backgroundPanel.add(welcomeLabel, BorderLayout.NORTH);
        backgroundPanel.add(actionPanel, BorderLayout.WEST);
        backgroundPanel.add(clockPanel, BorderLayout.EAST);

        welcomeFrame.setContentPane(backgroundPanel);
        welcomeFrame.setVisible(true);

        roomPanelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFrame roomPanelFrame = new JFrame("Room Panel");
                roomPanelFrame.setSize(800, 600);
                roomPanelFrame.setLocationRelativeTo(null);
                roomPanelFrame.getContentPane().add(new RoomPanelScreen());
                roomPanelFrame.setVisible(true);
            }
        });

        makeReservationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("Opening make reservation dialog");
                openMakeReservationDialog();
            }
        });

        groupReservationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openGroupReservationDialog();
            }
        });

        calendarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new CalendarScreen();
            }
        });

        removeReservationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String reservationID = JOptionPane.showInputDialog("Enter Reservation ID to remove:");
                HotelLogger.getLogger().log("Attempting to remove reservation: " + reservationID);
                if (reservationID != null && !reservationID.trim().isEmpty()) {
                    MakeReservation makeReservation = new MakeReservation() {};
                    if (makeReservation.confirmReservationRemoval(reservationID)) {
                        makeReservation.removeReservation(reservationID);
                    } else {
                        JOptionPane.showMessageDialog(welcomeFrame, "Reservation was not removed.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        changeReservationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String reservationID = JOptionPane.showInputDialog("Enter Reservation ID to change:");
                if (reservationID != null && !reservationID.trim().isEmpty()) {
                    String newArrivalDateStr = JOptionPane.showInputDialog("Enter new arrival date (yyyy-MM-dd):");
                    String newDepartureDateStr = JOptionPane.showInputDialog("Enter new departure date (yyyy-MM-dd):");
                    String newRoomType = JOptionPane.showInputDialog("Enter new room type (Single, Double, Suite):");

                    if (newArrivalDateStr != null && newDepartureDateStr != null && newRoomType != null) {
                        try {
                            Date newArrivalDate = new SimpleDateFormat("yyyy-MM-dd").parse(newArrivalDateStr);
                            Date newDepartureDate = new SimpleDateFormat("yyyy-MM-dd").parse(newDepartureDateStr);
                            MakeReservation makeReservation = new MakeReservation() {};
                            makeReservation.changeReservation(reservationID, newArrivalDate, newDepartureDate, newRoomType);
                        } catch (ParseException ex) {
                            JOptionPane.showMessageDialog(welcomeFrame, "Invalid date format. Please use yyyy-MM-dd.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });

        roomServiceRequestButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFrame roomServiceRequestFrame = new JFrame("Room Service Request Panel");
                roomServiceRequestFrame.setSize(800, 600);
                roomServiceRequestFrame.setLocationRelativeTo(null);
                roomServiceRequestFrame.getContentPane().add(new RoomServiceRequestPanel(roomService));
                roomServiceRequestFrame.setVisible(true);
            }
        });

        viewReservationsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFrame viewReservationsFrame = new JFrame("View Reservations");
                viewReservationsFrame.setSize(800, 600);
                viewReservationsFrame.setLocationRelativeTo(null);
                viewReservationsFrame.getContentPane().add(new ViewReservationsPanel());
                viewReservationsFrame.setVisible(true);
            }
        });

        invoiceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String reservationID = JOptionPane.showInputDialog("Enter Reservation ID to create an invoice:");
                if (reservationID != null && !reservationID.trim().isEmpty()) {
                    MakeReservation makeReservation = new MakeReservation() {};
                        makeReservation.generateInvoice(reservationID);
                } else {
                    JOptionPane.showMessageDialog(welcomeFrame, "Invalid Reservation ID", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("User logged out");
                welcomeFrame.dispose();
                new MainMenu();
            }
        });
    }


    private void openMakeReservationDialog() {
        JDialog reservationDialog = new JDialog((Frame) null, "Make Reservation", false); // Set modal to false
        reservationDialog.setSize(1200, 900);
        reservationDialog.setLocationRelativeTo(null);

        MakeReservationPanel reservationPanel = new MakeReservationPanel();
        reservationDialog.add(reservationPanel);
        reservationDialog.setVisible(true);
    }

    private void openGroupReservationDialog() {
        JDialog groupReservationDialog = new JDialog((Frame) null, "Make Group Reservation", true);
        groupReservationDialog.setSize(1200, 900);
        groupReservationDialog.setLocationRelativeTo(null);

        MultiPersonReservationPanel multiPersonReservationPanel = new MultiPersonReservationPanel();
        groupReservationDialog.add(multiPersonReservationPanel);
        groupReservationDialog.setVisible(true);
    }

    private void showAdminScreen(Admin admin) {
        HotelLogger.getLogger().log("Showing admin screen for: " + admin.getFirstName());
        JFrame adminFrame = new JFrame("Admin Panel");
        adminFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        adminFrame.setSize(600, 400);
        adminFrame.setLocationRelativeTo(null);

        JLabel adminLabel = new JLabel("Welcome, " + admin.getFirstName(), SwingConstants.CENTER);
        adminLabel.setFont(new Font("Bodoni MT", Font.BOLD, 24));
        adminFrame.add(adminLabel, BorderLayout.NORTH);

        JPanel adminPanel = new JPanel();
        adminPanel.setLayout(new FlowLayout());
        adminPanel.setOpaque(false);

        JButton manageWorkersButton = new JButton("Manage Workers");
        JButton manageAdminsButton = new JButton("Manage Admins");
        JButton viewReportsButton = new JButton("View Reports");
        JButton logoutButton = new JButton("Logout");

        adminPanel.add(manageWorkersButton);
        adminPanel.add(manageAdminsButton);
        adminPanel.add(viewReportsButton);
        adminPanel.add(logoutButton);

        adminFrame.add(adminPanel, BorderLayout.CENTER);
        adminFrame.setVisible(true);

        manageWorkersButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ManageWorkersScreen(workers);
            }
        });

        manageAdminsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ManageAdminsScreen(admins);
            }
        });

        viewReportsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Implement view reports functionality
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                HotelLogger.getLogger().log("Admin logged out");
                adminFrame.dispose();
                new MainMenu();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DisplayScreen(false));
    }
}