package hu.yourname.quoteforge.invoice;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    boolean existsByQuoteId(Long quoteId);
}