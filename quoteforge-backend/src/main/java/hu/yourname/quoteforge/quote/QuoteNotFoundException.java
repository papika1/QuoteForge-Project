package hu.yourname.quoteforge.quote;

public class QuoteNotFoundException extends RuntimeException {

    public QuoteNotFoundException(Long id) {
        super("Quote not found with id: " + id);
    }
}