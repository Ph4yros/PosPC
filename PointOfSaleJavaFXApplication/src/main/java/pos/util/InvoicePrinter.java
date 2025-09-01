package pos.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.printing.PDFPageable;
import org.apache.pdfbox.printing.PDFPrintable;
import org.apache.pdfbox.printing.Scaling;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import java.awt.print.PageFormat;
import java.awt.print.PrinterJob;
import java.io.File;

public class InvoicePrinter {

    /**
     * Verilen PDF dosyasını varsayılan yazıcıya gönderir.
     * @param
     */
    public static void printInvoice(String pdfFilePath) {
        try (PDDocument docToPrint = PDDocument.load(new File(pdfFilePath))) {
            PrinterJob job = PrinterJob.getPrinterJob();

            PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
            if (printServices.length > 0) {
                job.setPrintService(printServices[0]);
            }

            job.setPageable(new PDFPageable(docToPrint));
            job.print();


            System.out.println("Fatura yazdırıldı: " + pdfFilePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
