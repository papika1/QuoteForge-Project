package hu.yourname.quoteforge.quote;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import hu.yourname.quoteforge.project.Project;
import hu.yourname.quoteforge.project.ProjectService;
import jakarta.transaction.Transactional;

@Service
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final ProjectService projectService;
    private final QuoteItemService quoteItemService;
    private static final Logger logger = LoggerFactory.getLogger(QuoteService.class);

    public QuoteService(
            QuoteRepository quoteRepository,
            ProjectService projectService,
            QuoteItemService quoteItemService) {

        this.quoteRepository = quoteRepository;
        this.projectService = projectService;
		this.quoteItemService = quoteItemService;
    }
    
    @Transactional
    public void delete(Long id) {
        Quote quote = findById(id);

        if (quote.getStatus() != QuoteStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft quotes can be deleted"
            );
        }

        quoteItemService.deleteByQuoteId(id);

        quoteRepository.delete(quote);
    }
    
    public Quote update(Long id, QuoteCreateRequest request) {
        Quote quote = findById(id);

        if (quote.getStatus() != QuoteStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft quotes can be modified"
            );
        }

        quote.setName(request.getName());
        quote.setValidUntil(request.getValidUntil());

        return quoteRepository.save(quote);
    }
    
    public List<Quote> findByProjectId(Long projectId) {
        projectService.findById(projectId);

        return quoteRepository.findByProjectId(projectId);
    }
    
    public QuoteSummary getSummary(Long quoteId) {

        BigDecimal net = calculateNetTotal(quoteId);
        BigDecimal vat = calculateVat(quoteId);
        BigDecimal gross = calculateGrossTotal(quoteId);

        return new QuoteSummary(net, vat, gross);
    }
    
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 0 0 * * *")
    
    public void expireQuotes() {
    	
    	logger.info("Checking expired quotes...");
    	
        List<Quote> expiredQuotes =
                quoteRepository.findByStatusAndValidUntilBefore(
                        QuoteStatus.PENDING,
                        LocalDate.now()
                );

        for (Quote quote : expiredQuotes) {
            quote.setStatus(QuoteStatus.EXPIRED);
        }

        quoteRepository.saveAll(expiredQuotes);
        
        logger.info("{} quotes marked as EXPIRED.", expiredQuotes.size());
    }
    
    private boolean isExpired(Quote quote) {
        return quote.getValidUntil().isBefore(LocalDate.now());
    }
    
    public Quote rejectQuote(Long id) {
        Quote quote = findById(id);

        if (quote.getStatus() != QuoteStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending quotes can be rejected"
            );
        }

        quote.setStatus(QuoteStatus.REJECTED);

        return quoteRepository.save(quote);
    }
    
    public Quote acceptQuote(Long id) {
        Quote quote = findById(id);

        if (quote.getStatus() != QuoteStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending quotes can be accepted"
            );
        }
        
        if (isExpired(quote)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Quote has expired"
            );
        }

        quote.setStatus(QuoteStatus.ACCEPTED);

        return quoteRepository.save(quote);
    }
    
    public Quote markAsPending(Long id) {
        Quote quote = findById(id);

        if (quote.getStatus() != QuoteStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft quotes can be marked as pending"
            );
        }
        
        if (isExpired(quote)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Quote has expired"
            );
        }

        if (!quoteItemService.hasItems(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Quote must contain at least one item"
            );
        }
        
        quote.setStatus(QuoteStatus.PENDING);

        return quoteRepository.save(quote);
    }
    
    public Quote findById(Long id) {
        return quoteRepository.findById(id)
                .orElseThrow(() -> new QuoteNotFoundException(id));
    }
    
    public BigDecimal calculateNetTotal(Long quoteId) {
        return quoteItemService.calculateQuoteTotal(quoteId);
    }
    
    public BigDecimal calculateVat(Long quoteId) {
        BigDecimal net = calculateNetTotal(quoteId);

        return net.multiply(new BigDecimal("0.27"));
    }
    
    public BigDecimal calculateGrossTotal(Long quoteId) {
        BigDecimal net = calculateNetTotal(quoteId);
        BigDecimal vat = calculateVat(quoteId);

        return net.add(vat);
    }

    public BigDecimal calculateTotal(Long quoteId) {
        return quoteItemService.calculateQuoteTotal(quoteId);
    }
    
    public List<Quote> findAll() {
        return quoteRepository.findAll();
    }

    public Quote create(Long projectId, QuoteCreateRequest request) {

        Project project = projectService.findById(projectId);

        Quote quote = new Quote();

        quote.setName(request.getName());
        quote.setValidUntil(request.getValidUntil());

        if (quote.getValidUntil() == null || isExpired(quote)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid expiration date"
            );
        }

        quote.setProject(project);
        quote.setCreatedAt(LocalDate.now());
        quote.setStatus(QuoteStatus.DRAFT);

        return quoteRepository.save(quote);
    }
}