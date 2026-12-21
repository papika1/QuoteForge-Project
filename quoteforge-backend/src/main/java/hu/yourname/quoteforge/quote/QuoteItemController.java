package hu.yourname.quoteforge.quote;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/quote-items")
public class QuoteItemController {

    private final QuoteItemService quoteItemService;

    public QuoteItemController(QuoteItemService quoteItemService) {
        this.quoteItemService = quoteItemService;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        quoteItemService.delete(id);
    }
    
    @PatchMapping("/{id}/quantity")
    public QuoteItem updateQuantity(
            @PathVariable Long id,
            @RequestBody BigDecimal quantity) {

        return quoteItemService.updateQuantity(id, quantity);
    }
    
    @GetMapping("/{id}")
    public QuoteItem findById(@PathVariable Long id) {
        return quoteItemService.findById(id);
    }
    
    @GetMapping("/quote/{quoteId}/total")
    public BigDecimal getQuoteTotal(@PathVariable Long quoteId) {
        return quoteItemService.calculateQuoteTotal(quoteId);
    }
    
    @PostMapping("/quote/{quoteId}")
    public QuoteItem create(
            @PathVariable Long quoteId,
            @Valid @RequestBody QuoteItemCreateRequest request) {

        return quoteItemService.create(quoteId, request);
    }

    @GetMapping("/quote/{quoteId}")
    public List<QuoteItem> findByQuoteId(@PathVariable Long quoteId) {
        return quoteItemService.findByQuoteId(quoteId);
    }
}