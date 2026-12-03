package hu.yourname.quoteforge;

import org.springframework.boot.SpringApplication;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class QuoteforgeBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuoteforgeBackendApplication.class, args);
	}

}
