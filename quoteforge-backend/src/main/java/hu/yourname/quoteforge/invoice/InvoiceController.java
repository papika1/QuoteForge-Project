package hu.yourname.quoteforge.invoice;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PatchMapping("/{id}/pay")
    public Invoice markAsPaid(@PathVariable Long id) {
        return invoiceService.markAsPaid(id);
    }
    
    @GetMapping("/{id}")
    public Invoice findById(@PathVariable Long id) {
        return invoiceService.findById(id);
    }
    
    @GetMapping
    public List<Invoice> findAll() {
        return invoiceService.findAll();
    }

    @PostMapping("/quote/{quoteId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Invoice create(@PathVariable Long quoteId) {
        return invoiceService.create(quoteId);
    }
}