package pos.util;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import pos.model.Customer;
import pos.model.Sale;
import pos.model.SaleItem;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class InvoiceGenerator {

    public static String generateInvoice(Sale sale, List<SaleItem> items, Customer customer) throws IOException {
        float margin = 10;
        float fontSize = 10;
        float leading = fontSize + 2;
        float width = 210;
        float contentWidth = width - 2 * margin;

        // 1️⃣ — Font ve satır hesaplaması için geçici belge
        PDDocument tempDoc = new PDDocument();
        InputStream fontStream = InvoiceGenerator.class.getResourceAsStream("/fonts/Arial.ttf");
        if (fontStream == null) {
            throw new IOException("Font dosyası bulunamadı!");
        }
        PDType0Font tempFont = PDType0Font.load(tempDoc, fontStream);

        // 2️⃣ — Ürün satırlarının kaç satıra sığacağını hesapla
        int productLines = 0;
        for (SaleItem item : items) {
            double itemTotal = item.getTotalPrice();
            double itemDiscount = item.getDiscount();
            double itemNet = itemTotal + itemDiscount;
            double itemTax = itemNet * (sale.getTaxRate() / (100 + sale.getTaxRate()));

            String line = "- " + item.getProductName() + " x" + item.getQuantity() +
                    " = " + String.format("%.2f", itemTotal) + " TL " +
                    "(KDV: " + String.format("%.2f", itemTax) +
                    "/ İskonto: %" + String.format("%.2f", itemDiscount) + ")";
            productLines += drawWrappedTextSimulate(tempFont, fontSize, line, contentWidth);
        }
        tempDoc.close();

        // 3️⃣ — Diğer satırlar
        int staticLines = 12; // başlık, müşteri, tarih, başlıklar
        int footerLines = 5 + 2; // toplam, ödenen, teşekkür
        int totalLines = staticLines + productLines + footerLines;

        float requiredHeight = margin * 2 + totalLines * leading;
        float height = Math.max(requiredHeight, 300);
        PDRectangle receiptSize = new PDRectangle(width, height);

        double total = sale.getTotalAmount();
        double tax = sale.getTaxRate();
        double totalItemDiscount = 0.0;
        for (SaleItem item : items) {
            double unitPrice = item.getUnitPrice(); // Birim fiyat (indirim öncesi fiyat olmalı)
            int quantity = item.getQuantity();
            double discountPercent = item.getDiscount();

            // İskonto TL olarak hesaplanıyor
            double discountTL = unitPrice * quantity * (discountPercent / 100.0);
            totalItemDiscount += discountTL;
        }

        double generalDiscount = sale.getDiscount(); // Genel iskonto TL
        double totalDiscount = totalItemDiscount + generalDiscount;


        double netAmount = total - tax;
        double grossAmount = total + totalDiscount;

        // 4️⃣ — PDF oluşturma
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(receiptSize);
            document.addPage(page);

            PDType0Font font = PDType0Font.load(document, InvoiceGenerator.class.getResourceAsStream("/fonts/Arial.ttf"));
            PDPageContentStream content = new PDPageContentStream(document, page);

            content.beginText();
            content.setFont(font, fontSize);
            content.setLeading(leading);
            content.newLineAtOffset(margin, receiptSize.getHeight() - margin - fontSize);

            content.showText("Satıcı: Algül Kırtasiye");
            content.newLine();
            drawWrappedText(content, font, fontSize, "Adres: Balıkyolu mah.,512. sk.,no:13 dükkan 1,Esenyurt/İstanbul", contentWidth);
            content.newLine();
            content.newLine();
            content.showText("Müşteri: " + customer.getName());
            content.newLine();
            content.showText("Tarih: " + sale.getDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            content.newLine();
            content.newLine();
            content.showText("Ürünler:");
            content.newLine();

            for (SaleItem item : items) {
                double itemTotal = item.getTotalPrice();
                double itemDiscount = item.getDiscount();
                double itemNet = itemTotal + itemDiscount;
                double itemTax = itemNet * (sale.getTaxRate() / (100 + sale.getTaxRate()));

                String line = "- " + item.getProductName() + " x" + item.getQuantity() +
                        " = " + String.format("%.2f", itemTotal) + " TL " +
                        "(KDV: " + String.format("%.2f", itemTax) +
                        "/ İskonto: %" + String.format("%.2f", itemDiscount) + ")";
                drawWrappedText(content, font, fontSize, line, contentWidth);
            }

            content.endText();
            content.close();

            // 5️⃣ — Ayraç çizgisi
            content = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, false);
            float lineY = receiptSize.getHeight() - margin - (staticLines + productLines) * leading;
            content.setStrokingColor(0);
            content.moveTo(margin, lineY);
            content.lineTo(width - margin, lineY);
            content.stroke();
            content.close();

            // 6️⃣ — Alt kısım: toplamlar
            content = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, false);
            content.beginText();
            content.setFont(font, fontSize);
            content.setLeading(leading);
            content.newLineAtOffset(margin, lineY - leading * 2);

            content.showText("KDV'siz Tutar: " + String.format("%.2f", netAmount) + " TL");
            content.newLine();
            content.showText("Toplam İskonto: " + String.format("%.2f", totalDiscount) + " TL");
            content.newLine();
            content.showText("Toplam KDV: " + String.format("%.2f", tax) + " TL");
            content.newLine();
            content.showText("Genel Toplam: " + String.format("%.2f", total) + " TL");
            content.newLine();
            content.showText("Ödenen: " + String.format("%.2f", sale.getPaidAmount()) + " TL");
            content.newLine();
            content.showText("İskontosuz Tutar: " + String.format("%.2f", grossAmount) + " TL");
            content.newLine();
            content.newLine();
            content.showText("Alışverişiniz için teşekkür ederiz, yine bekleriz.");
            content.endText();
            content.close();

            // 7️⃣ — Dosya kaydet
            File invoiceDir = new File("faturalar");
            if (!invoiceDir.exists()) invoiceDir.mkdir();
            String fileName = "faturalar/Fatura_" + sale.getId() + ".pdf";
            document.save(new File(fileName));
            System.out.println("Fatura oluşturuldu: " + fileName);
            return fileName;
        }
    }

    private static int drawWrappedText(PDPageContentStream content, PDType0Font font, float fontSize,
                                       String text, float maxWidth) throws IOException {
        content.setFont(font, fontSize);
        int start = 0;
        int linesDrawn = 0;
        while (start < text.length()) {
            int end = findWrapPosition(text, start, maxWidth, font, fontSize);
            String line = text.substring(start, end).trim();
            content.showText(line);
            content.newLine();
            linesDrawn++;
            start = end;
            while (start < text.length() && text.charAt(start) == ' ') {
                start++;
            }
        }
        return linesDrawn;
    }

    private static int drawWrappedTextSimulate(PDType0Font font, float fontSize,
                                               String text, float maxWidth) throws IOException {
        int start = 0;
        int linesDrawn = 0;
        while (start < text.length()) {
            int end = findWrapPosition(text, start, maxWidth, font, fontSize);
            linesDrawn++;
            start = end;
            while (start < text.length() && text.charAt(start) == ' ') {
                start++;
            }
        }
        return linesDrawn;
    }

    private static int findWrapPosition(String text, int start, float maxWidth, PDType0Font font, float fontSize) throws IOException {
        int lastSpace = -1;
        int end = start;
        while (end < text.length()) {
            char c = text.charAt(end);
            if (c == ' ') lastSpace = end;
            String substr = text.substring(start, end + 1);
            float width = font.getStringWidth(substr) / 1000 * fontSize;
            if (width >= maxWidth) break;
            end++;
        }
        if (lastSpace != -1 && lastSpace > start) {
            return lastSpace + 1;
        } else {
            return end;
        }
    }

    public static String getInvoiceFileName(Sale sale) {
        return "faturalar/Fatura_" + sale.getId() + ".pdf";
    }

}
