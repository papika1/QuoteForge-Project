package hu.yourname.quoteforge.quote;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.stereotype.Service;

@Service
public class QuoteItemService {

    private final QuoteItemRepository quoteItemRepository;
    private final QuoteRepository quoteRepository;

    public QuoteItemService(
            QuoteItemRepository quoteItemRepository,
            QuoteRepository quoteRepository) {

        this.quoteItemRepository = quoteItemRepository;
        this.quoteRepository = quoteRepository;
    }
    
    void deleteByQuoteId(Long quoteId) {
        quoteItemRepository.deleteByQuoteId(quoteId);
    }
    
    public boolean hasItems(Long quoteId) {
        return !quoteItemRepository.findByQuoteId(quoteId).isEmpty();
    }
    
    public void delete(Long id) {
        QuoteItem item = findById(id);

        if (item.getQuote().getStatus() != QuoteStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft quotes can be modified"
            );
        }

        quoteItemRepository.delete(item);
    }
    
    public QuoteItem updateQuantity(Long id, BigDecimal quantity) {
        QuoteItem item = findById(id);

        if (item.getQuote().getStatus() != QuoteStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft quotes can be modified"
            );
        }

        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }
        
        item.setQuantity(quantity);

        return quoteItemRepository.save(item);
    }
    
    public QuoteItem findById(Long id) {
        return quoteItemRepository.findById(id)
                .orElseThrow(() -> new QuoteItemNotFoundException(id));
    }
    
    public BigDecimal calculateQuoteTotal(Long quoteId) {
        List<QuoteItem> items = quoteItemRepository.findByQuoteId(quoteId);

        return items.stream()
                .map(QuoteItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public QuoteItem create(Long quoteId, QuoteItemCreateRequest request) {

    	Quote quote = quoteRepository.findById(quoteId)
    	        .orElseThrow(() -> new QuoteNotFoundException(quoteId));

    	if (quote.getStatus() != QuoteStatus.DRAFT) {
    	    throw new ResponseStatusException(
    	            HttpStatus.CONFLICT,
    	            "Only draft quotes can be modified"
    	    );
    	}
    	
        Optional<QuoteItem> existingItem =
                quoteItemRepository.findByQuoteIdAndDescriptionAndUnitPrice(
                        quoteId,
                        request.getDescription(),
                        request.getUnitPrice()
                );

        if (existingItem.isPresent()) {
            QuoteItem item = existingItem.get();

            item.setQuantity(
                    item.getQuantity().add(request.getQuantity())
            );

            return quoteItemRepository.save(item);
        }

        QuoteItem quoteItem = new QuoteItem();

        quoteItem.setDescription(request.getDescription());
        quoteItem.setQuantity(request.getQuantity());
        quoteItem.setUnitPrice(request.getUnitPrice());
        quoteItem.setQuote(quote);

        return quoteItemRepository.save(quoteItem);
    }

    public List<QuoteItem> findByQuoteId(Long quoteId) {
        return quoteItemRepository.findByQuoteId(quoteId);
    }
}