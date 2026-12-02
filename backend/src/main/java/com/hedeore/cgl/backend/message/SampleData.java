package com.hedeore.cgl.backend.message;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SampleData {
    @Bean
    CommandLineRunner seedMessages(MessageRepository messages) {
        return args -> {
            if (messages.count() == 0) {
                messages.save(new Message("CGL Automation services are up."));
                messages.save(new Message("This message is stored in PostgreSQL."));
            }
        };
    }
}
