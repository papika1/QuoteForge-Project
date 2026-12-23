package hu.yourname.quoteforge.invoice;

import java.util.List;

import org.springframework.stereotype.Service;
import hu.yourname.quoteforge.quote.Quote;
import hu.yourname.quoteforge.quote.QuoteStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import hu.yourname.quoteforge.quote.QuoteService;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import hu.yourname.quoteforge.quote.QuoteSummary;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final QuoteService quoteService;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            QuoteService quoteService) {

        this.invoiceRepository = invoiceRepository;
        this.quoteService = quoteService;
    }

    public Invoice findById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException(id));
    }
    
    @Transactional
    public Invoice markAsPaid(Long id) {
        Invoice invoice = findById(id);

        if (invoice.getStatus() != InvoiceStatus.UNPAID) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invoice is already paid"
            );
        }

        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaidAt(LocalDate.now());

        return invoiceRepository.save(invoice);
    }
    
    @Transactional
    public Invoice create(Long quoteId) {

        Quote quote = quoteService.findById(quoteId);

        validateQuoteForInvoice(quote);

        QuoteSummary summary = quoteService.getSummary(quoteId);

        BigDecimal net = summary.getNetTotal()
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal vat = summary.getVat()
                .setScale(2, RoundingMode.HALF_UP);

        Invoice invoice = new Invoice();

        invoice.setQuote(quote);
        invoice.setIssuedAt(LocalDate.now());
        invoice.setStatus(InvoiceStatus.UNPAID);

        invoice.setNetTotal(net);
        invoice.setVat(vat);
        invoice.setGrossTotal(net.add(vat));

        return invoiceRepository.save(invoice);
    }
    
    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }
    
    private void validateQuoteForInvoice(Quote quote) {

        if (quote.getStatus() != QuoteStatus.ACCEPTED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only accepted quotes can be invoiced"
            );
        }

        if (invoiceRepository.existsByQuoteId(quote.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invoice already exists for this quote"
            );
        }
    }
}