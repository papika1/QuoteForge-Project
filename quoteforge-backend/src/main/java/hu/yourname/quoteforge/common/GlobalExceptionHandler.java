package hu.yourname.quoteforge.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import hu.yourname.quoteforge.customer.CustomerNotFoundException;
import hu.yourname.quoteforge.project.ProjectNotFoundException;
import hu.yourname.quoteforge.quote.QuoteNotFoundException;
import hu.yourname.quoteforge.quote.QuoteItemNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(QuoteItemNotFoundException.class)
	public ResponseEntity<ApiError> handleQuoteItemNotFound(
	        QuoteItemNotFoundException exception) {

	    ApiError error = new ApiError(
	            404,
	            "Not Found",
	            exception.getMessage()
	    );

	    return ResponseEntity
	            .status(HttpStatus.NOT_FOUND)
	            .body(error);
	}
	
	@ExceptionHandler(QuoteNotFoundException.class)
	public ResponseEntity<ApiError> handleQuoteNotFound(
	        QuoteNotFoundException exception) {

	    ApiError error = new ApiError(
	            404,
	            "Not Found",
	            exception.getMessage()
	    );

	    return ResponseEntity
	            .status(HttpStatus.NOT_FOUND)
	            .body(error);
	}

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ApiError> handleCustomerNotFound(
            CustomerNotFoundException exception) {

        ApiError error = new ApiError(
                404,
                "Not Found",
                exception.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }
    
    @ExceptionHandler(ProjectNotFoundException.class)
    public ResponseEntity<ApiError> handleProjectNotFound(
            ProjectNotFoundException exception) {

        ApiError error = new ApiError(
                404,
                "Not Found",
                exception.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }
}