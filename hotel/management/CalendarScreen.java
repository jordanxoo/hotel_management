package hotel.management;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.DateFormatSymbols;
import java.util.*;
import java.util.function.Consumer;

public class CalendarScreen {
    private JFrame frameMain;
    private JTable tableCalendar;
    private DefaultTableModel modelCalendar;
    private JLabel labelMonth, labelYear;
    private JButton buttonNext, buttonPrevious;
    private JComboBox<String> comboMonth;
    private JComboBox<String> comboYear;
    private Container pane;
    private JScrollPane scrollPane;
    private JPanel panelCalendar;
    private int currentMonth, currentYear;
    private int realDay, realMonth, realYear;
    private int numDays, startOfMonth;
    private Consumer<Date> dateSelectionListener;
    private int selectedDay = -1;

    public CalendarScreen() {
        HotelLogger.getLogger().log("Initializing CalendarScreen");
        Calendar_func();
    }

    void Calendar_func() {
        try {
            // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
            HotelLogger.getLogger().log("Failed to set look and feel: " + e.getMessage());
        }

        frameMain = new JFrame("Calendar");
        frameMain.setSize(400, 400);
        pane = frameMain.getContentPane();
        pane.setLayout(null);
        frameMain.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        labelMonth = new JLabel("Month");
        labelYear = new JLabel("Year");

        comboMonth = new JComboBox<>();
        comboYear = new JComboBox<>();

        buttonNext = new JButton("Next");
        buttonPrevious = new JButton("Previous");

        modelCalendar = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableCalendar = new JTable(modelCalendar);
        scrollPane = new JScrollPane(tableCalendar);

        panelCalendar = new JPanel(null);
        panelCalendar.setBorder(BorderFactory.createTitledBorder("Calendar"));

        labelMonth.setBounds(10, 10, 80, 20);
        comboMonth.setBounds(100, 10, 100, 20);
        labelYear.setBounds(220, 10, 80, 20);
        comboYear.setBounds(300, 10, 80, 20);
        buttonPrevious.setBounds(10, 330, 100, 30);
        buttonNext.setBounds(280, 330, 100, 30);
        scrollPane.setBounds(10, 50, 370, 270);

        pane.add(labelMonth);
        pane.add(comboMonth);
        pane.add(labelYear);
        pane.add(comboYear);
        pane.add(buttonPrevious);
        pane.add(buttonNext);
        pane.add(scrollPane);

        String[] headers = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        modelCalendar.setColumnIdentifiers(headers);

        tableCalendar.setRowHeight(40);
        tableCalendar.getTableHeader().setResizingAllowed(false);
        tableCalendar.getTableHeader().setReorderingAllowed(false);
        tableCalendar.setColumnSelectionAllowed(true);
        tableCalendar.setRowSelectionAllowed(true);
        tableCalendar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        GregorianCalendar cal = new GregorianCalendar();
        realDay = cal.get(Calendar.DAY_OF_MONTH);
        realMonth = cal.get(Calendar.MONTH);
        realYear = cal.get(Calendar.YEAR);
        currentMonth = realMonth;
        currentYear = realYear;

        for (int i = 0; i < 12; i++) {
            comboMonth.addItem(new DateFormatSymbols(Locale.ENGLISH).getMonths()[i]);
        }

        for (int i = realYear - 10; i <= realYear + 10; i++) {
            comboYear.addItem(String.valueOf(i));
        }

        comboMonth.setSelectedIndex(realMonth);
        comboYear.setSelectedItem(String.valueOf(realYear));

        refreshCalendar(realMonth, realYear);

        buttonPrevious.addActionListener(_ -> {
            if (currentMonth == 0) {
                currentMonth = 11;
                currentYear -= 1;
            } else {
                currentMonth -= 1;
            }
            comboMonth.setSelectedIndex(currentMonth);
            comboYear.setSelectedItem(String.valueOf(currentYear));
            refreshCalendar(currentMonth, currentYear);
            HotelLogger.getLogger().log("Previous month button clicked: " + currentMonth + "/" + currentYear);
        });

        buttonNext.addActionListener(_ -> {
            if (currentMonth == 11) {
                currentMonth = 0;
                currentYear += 1;
            } else {
                currentMonth += 1;
            }
            comboMonth.setSelectedIndex(currentMonth);
            comboYear.setSelectedItem(String.valueOf(currentYear));
            refreshCalendar(currentMonth, currentYear);
            HotelLogger.getLogger().log("Next month button clicked: " + currentMonth + "/" + currentYear);
        });

        comboMonth.addActionListener(_ -> {
            currentMonth = comboMonth.getSelectedIndex();
            refreshCalendar(currentMonth, currentYear);
            HotelLogger.getLogger().log("Month combo box changed: " + currentMonth);
        });

        comboYear.addActionListener(_ -> {
            currentYear = Integer.parseInt((String) Objects.requireNonNull(comboYear.getSelectedItem()));
            refreshCalendar(currentMonth, currentYear);
            HotelLogger.getLogger().log("Year combo box changed: " + currentYear);
        });

        tableCalendar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableCalendar.rowAtPoint(evt.getPoint());
                int col = tableCalendar.columnAtPoint(evt.getPoint());
                if (row >= 0 && col >= 0) {
                    Object value = tableCalendar.getValueAt(row, col);
                    if (value != null) {
                        selectedDay = (int) value;
                        GregorianCalendar cal = new GregorianCalendar(currentYear, currentMonth, selectedDay);
                        if (dateSelectionListener != null) {
                            dateSelectionListener.accept(cal.getTime());
                        }
                        HotelLogger.getLogger().log("Date selected: " + cal.getTime());
                        refreshCalendar(currentMonth, currentYear);
                        frameMain.dispose();
                    }
                }
            }
        });

        frameMain.setResizable(false);
        frameMain.setVisible(true);
        HotelLogger.getLogger().log("CalendarScreen initialized and visible");
    }

    public void refreshCalendar(int month, int year) {
        modelCalendar.setRowCount(0);
        modelCalendar.setRowCount(6);

        GregorianCalendar cal = new GregorianCalendar(year, month, 1);
        numDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        startOfMonth = cal.get(Calendar.DAY_OF_WEEK) - 1;

        for (int i = 1; i <= numDays; i++) {
            int row = (i + startOfMonth - 1) / 7;
            int column = (i + startOfMonth - 1) % 7;
            modelCalendar.setValueAt(i, row, column);
        }

        tableCalendar.setDefaultRenderer(tableCalendar.getColumnClass(0), new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    if (Integer.parseInt(value.toString()) == realDay && currentMonth == realMonth && currentYear == realYear) {
                        c.setBackground(Color.BLUE);
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                    if (Integer.parseInt(value.toString()) == selectedDay) {
                        c.setForeground(Color.RED);
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });
    }

    public void addDateSelectionListener(Consumer<Date> listener) {
        this.dateSelectionListener = listener;
    }

    public static void main(String[] args) {
        new CalendarScreen();
    }
}