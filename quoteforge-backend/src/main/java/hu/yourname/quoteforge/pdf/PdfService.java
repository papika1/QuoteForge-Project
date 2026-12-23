package hu.yourname.quoteforge.pdf;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import java.time.LocalDate;
import org.openpdf.text.Document;
import org.openpdf.text.Paragraph;
import hu.yourname.quoteforge.quote.Quote;
import org.openpdf.text.Font;
import org.openpdf.text.DocumentException;
import org.openpdf.text.pdf.BaseFont;
import java.util.List;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPTable;
import hu.yourname.quoteforge.quote.QuoteItem;

@Service
public class PdfService {

	private void addItemsTable(Document document, List<QuoteItem> items)
	        throws IOException, DocumentException {

	    Font headerFont = loadFont("DejaVuSans-Bold.ttf", 10);
	    Font textFont = loadFont("DejaVuSans.ttf", 10);

	    PdfPTable table = new PdfPTable(4);

	    table.setWidthPercentage(100);
	    table.setWidths(new float[] {4, 2, 2, 2});
	    table.setSpacingBefore(20);
	    table.getDefaultCell().setPadding(6);

	    table.addCell(new Phrase("Megnevezés", headerFont));
	    table.addCell(new Phrase("Mennyiség", headerFont));
	    table.addCell(new Phrase("Egységár (Ft)", headerFont));
	    table.addCell(new Phrase("Összeg (Ft)", headerFont));

	    table.setHeaderRows(1);

	    for (QuoteItem item : items) {

	        table.addCell(new Phrase(item.getDescription(), textFont));

	        table.addCell(new Phrase(
	                item.getQuantity().toPlainString(), textFont));

	        table.addCell(new Phrase(
	                item.getUnitPrice().toPlainString(), textFont));

	        table.addCell(new Phrase(
	                item.getTotalPrice().toPlainString(), textFont));
	    }

	    document.add(table);
	}
	
	private void addHeader(Document document, String title,
	        String reference, LocalDate date, Quote quote)
	        throws IOException, DocumentException {

	    Font titleFont = loadFont("DejaVuSans-Bold.ttf", 20);
	    Font textFont = loadFont("DejaVuSans.ttf", 11);

	    Paragraph heading = new Paragraph(title, titleFont);
	    heading.setSpacingAfter(15);

	    document.add(heading);

	    document.add(new Paragraph("Azonosító: " + reference, textFont));
	    document.add(new Paragraph("Dátum: " + date, textFont));

	    document.add(new Paragraph(
	            "Ügyfél: " + quote.getProject().getCustomer().getName(),
	            textFont));

	    document.add(new Paragraph(
	            "Projekt: " + quote.getProject().getName(),
	            textFont));
	}
	
    private Font loadFont(String fontName, float size)
            throws IOException, DocumentException {

        ClassPathResource resource =
                new ClassPathResource("fonts/" + fontName);

        try (InputStream input = resource.getInputStream()) {

            BaseFont baseFont = BaseFont.createFont(
                    fontName,
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,
                    true,
                    input.readAllBytes(),
                    null
            );

            return new Font(baseFont, size);
        }
    }
}