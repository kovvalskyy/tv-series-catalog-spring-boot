package org.example.seriale;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootApplication
public class SerialeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SerialeApplication.class, args);
    }

    @Bean
    CommandLineRunner loadInitialSerials(SerialRepository repository, TransactionTemplate transaction) {
        return args -> transaction.executeWithoutResult(status -> {
            if (!repository.isEmpty()) {
                return;
            }

            repository.add("Breaking Bad", "Dramat", LocalDate.of(2008, 10, 11), 5, true);
            repository.add("Dark", "Science fiction", LocalDate.of(2017, 10, 5), 3, false);
            repository.add("Chernobyl", "Dramat historyczny", LocalDate.of(2019, 10, 1), 1, false);
        });
    }
}
