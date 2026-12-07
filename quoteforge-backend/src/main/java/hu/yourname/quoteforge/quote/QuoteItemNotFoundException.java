package hu.yourname.quoteforge.quote;

public class QuoteItemNotFoundException extends RuntimeException {

    public QuoteItemNotFoundException(Long id) {
        super("Quote item not found with id: " + id);
    }
}