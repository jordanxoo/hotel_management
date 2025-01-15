// AnalogClockPanel.java
package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.util.Calendar;

public class AnalogClockPanel extends JPanel {
    private Timer timer;

    public AnalogClockPanel() {
        timer = new Timer(1000, e -> repaint());
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int radius = Math.min(centerX, centerY) - 10;

        // Draw clock face
        g2d.setColor(Color.WHITE);
        g2d.fillOval(centerX - radius, centerY - radius, 2 * radius, 2 * radius);
        g2d.setColor(Color.BLACK);
        g2d.drawOval(centerX - radius, centerY - radius, 2 * radius, 2 * radius);

        // Draw numbers
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        for (int i = 1; i <= 12; i++) {
            double angle = Math.toRadians(i * 30 - 90);
            int x = centerX + (int) (radius * 0.8 * Math.cos(angle));
            int y = centerY + (int) (radius * 0.8 * Math.sin(angle));
            String number = String.valueOf(i);
            int numberWidth = g2d.getFontMetrics().stringWidth(number);
            int numberHeight = g2d.getFontMetrics().getHeight();
            g2d.drawString(number, x - numberWidth / 2, y + numberHeight / 4);
        }

        // Get current time
        Calendar calendar = Calendar.getInstance();
        int hours = calendar.get(Calendar.HOUR);
        int minutes = calendar.get(Calendar.MINUTE);
        int seconds = calendar.get(Calendar.SECOND);

        // Draw hour hand
        double hourAngle = Math.toRadians((hours + minutes / 60.0) * 30 - 90);
        int hourHandLength = (int) (radius * 0.5);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawLine(centerX, centerY, centerX + (int) (hourHandLength * Math.cos(hourAngle)), centerY + (int) (hourHandLength * Math.sin(hourAngle)));

        // Draw minute hand
        double minuteAngle = Math.toRadians((minutes + seconds / 60.0) * 6 - 90);
        int minuteHandLength = (int) (radius * 0.75);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(centerX, centerY, centerX + (int) (minuteHandLength * Math.cos(minuteAngle)), centerY + (int) (minuteHandLength * Math.sin(minuteAngle)));

        // Draw second hand
        double secondAngle = Math.toRadians(seconds * 6 - 90);
        int secondHandLength = (int) (radius * 0.9);
        g2d.setColor(Color.RED);
        g2d.drawLine(centerX, centerY, centerX + (int) (secondHandLength * Math.cos(secondAngle)), centerY + (int) (secondHandLength * Math.sin(secondAngle)));
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, 200);
    }
}