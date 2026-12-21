package hu.yourname.quoteforge.quote;
import java.util.List;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteRepository extends JpaRepository<Quote, Long>  {
	List<Quote> findByStatusAndValidUntilBefore(
	        QuoteStatus status,
	        LocalDate date
	);
	
	List<Quote> findByProjectId(Long projectId);
	
}
