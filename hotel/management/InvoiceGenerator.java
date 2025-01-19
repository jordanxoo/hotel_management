package hotel.management;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class InvoiceGenerator {

    public void generateInvoice(String reservationID, String guestName, int roomNumber, double totalCost, String roomType, long duration, double roomPrice, List<RoomServiceRequest> roomServiceRequests) {
        HotelLogger.getLogger().log("Starting invoice generation for reservation ID: " + reservationID + ", guest: " + guestName);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                final float MARGIN = 25;
                final float TABLE_TOP = 650;
                final float TABLE_LEFT = MARGIN;
                final float TABLE_WIDTH = page.getMediaBox().getWidth() - 2 * MARGIN;

                PDType1Font Helvetica_bold_font = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
                PDType1Font Helvetica_font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

                contentStream.setFont(Helvetica_bold_font, 18);
                contentStream.beginText();
                contentStream.newLineAtOffset(MARGIN, 750);
                contentStream.showText("Reservation Invoice");
                contentStream.endText();

                contentStream.setFont(Helvetica_font, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(MARGIN, 720);
                contentStream.showText("Guest Name: " + guestName);
                contentStream.newLineAtOffset(0, -15);
                contentStream.showText("Reservation ID: " + reservationID);
                contentStream.endText();

                contentStream.setFont(Helvetica_bold_font, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(TABLE_LEFT + 5, TABLE_TOP - 10);
                contentStream.showText("Room Type");
                contentStream.newLineAtOffset(150, 0);
                contentStream.showText("Days Stayed");
                contentStream.newLineAtOffset(150, 0);
                contentStream.showText("Price Per Day (USD)");
                contentStream.newLineAtOffset(150, 0);
                contentStream.showText("Room Total (USD)");
                contentStream.endText();

                contentStream.setFont(Helvetica_font, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(TABLE_LEFT + 5, TABLE_TOP - 30);
                contentStream.showText(roomType);
                contentStream.newLineAtOffset(150, 0);
                contentStream.showText(String.valueOf(duration));
                contentStream.newLineAtOffset(150, 0);
                contentStream.showText(String.valueOf(roomPrice));
                contentStream.newLineAtOffset(150, 0);
                contentStream.showText(String.valueOf(totalCost));
                contentStream.endText();

                contentStream.setStrokingColor(Color.BLACK);
                contentStream.setLineWidth(0.5f);

                float currentY = TABLE_TOP + 5;
                for (int i = 0; i <= 2; i++) {
                    contentStream.moveTo(TABLE_LEFT, currentY - i * 20);
                    contentStream.lineTo(TABLE_LEFT + TABLE_WIDTH, currentY - i * 20);
                    contentStream.stroke();
                }

                for (int i = 0; i <= 3; i++) {
                    contentStream.moveTo(TABLE_LEFT + i * 150, TABLE_TOP + 5);
                    contentStream.lineTo(TABLE_LEFT + i * 150, TABLE_TOP - 35);
                    contentStream.stroke();
                }

                contentStream.moveTo(TABLE_LEFT + TABLE_WIDTH, TABLE_TOP + 5);
                contentStream.lineTo(TABLE_LEFT + TABLE_WIDTH, TABLE_TOP - 35);
                contentStream.stroke();

                currentY -= 70;
                contentStream.setFont(Helvetica_bold_font, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(MARGIN, currentY);
                contentStream.showText("Room Service Requests:");
                contentStream.endText();

                contentStream.setFont(Helvetica_font, 12);
                currentY -= 20;

                double totalServicePrice = 0;

                for (RoomServiceRequest request : roomServiceRequests) {
                    contentStream.beginText();
                    contentStream.newLineAtOffset(MARGIN, currentY);
                    contentStream.showText(request.getRequestType() + " - " + request.getRequestPrice() + " USD");
                    contentStream.endText();
                    currentY -= 15;
                    totalServicePrice += request.getRequestPrice();
                }

                currentY -= 20;
                contentStream.setFont(Helvetica_font, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(MARGIN, currentY);
                contentStream.showText("Room Service Total Price: " + totalServicePrice + " USD");
                contentStream.endText();

                currentY -= 20;
                contentStream.setFont(Helvetica_bold_font, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(MARGIN, currentY);
                contentStream.showText("Grand Total Price: " + (totalCost + totalServicePrice) + " USD");
                contentStream.endText();


            }



            document.save("invoice_" + reservationID + ".pdf");
            HotelLogger.getLogger().log("Invoice PDF successfully generated for reservation ID: " + reservationID);
            JOptionPane.showMessageDialog(null, "Invoice generated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            String errorMessage = "Failed to generate invoice for reservation ID: " + reservationID + ". Error: " + e.getMessage();
            HotelLogger.getLogger().log(errorMessage);
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Failed to generate invoice.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}