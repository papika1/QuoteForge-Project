package hu.yourname.quoteforge.invoice;

import java.time.LocalDate;
import java.util.Locale;

import hu.yourname.quoteforge.quote.Quote;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate issuedAt;

    @OneToOne
    @JoinColumn(name = "quote_id", unique = true, nullable = false)
    private Quote quote;
    
    @Column(precision = 19, scale = 2)
    private BigDecimal netTotal;

    @Column(precision = 19, scale = 2)
    private BigDecimal vat;

    @Column(precision = 19, scale = 2)
    private BigDecimal grossTotal;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status = InvoiceStatus.UNPAID;
    
    private LocalDate paidAt;
    
    public Invoice() {
    }

    public String getInvoiceNumber() {
        if (id == null || issuedAt == null) {
            return null;
        }

        return String.format(
                Locale.ROOT,
                "INV-%d-%06d",
                issuedAt.getYear(),
                id
        );
    }
    
    public LocalDate getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDate paidAt) {
        this.paidAt = paidAt;
    }
    
    public BigDecimal getNetTotal() {
        return netTotal;
    }

    public void setNetTotal(BigDecimal netTotal) {
        this.netTotal = netTotal;
    }

    public BigDecimal getVat() {
        return vat;
    }

    public void setVat(BigDecimal vat) {
        this.vat = vat;
    }

    public BigDecimal getGrossTotal() {
        return grossTotal;
    }

    public void setGrossTotal(BigDecimal grossTotal) {
        this.grossTotal = grossTotal;
    }
    
    public InvoiceStatus getStatus() {
        return status;
    }

    public void setStatus(InvoiceStatus status) {
        this.status = status;
    }
    
    public Long getId() {
        return id;
    }

    public LocalDate getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDate issuedAt) {
        this.issuedAt = issuedAt;
    }

    public Quote getQuote() {
        return quote;
    }

    public void setQuote(Quote quote) {
        this.quote = quote;
    }
}