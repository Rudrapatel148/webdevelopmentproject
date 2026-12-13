package ca.college.monitor;

import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MonitorApplication {
    public static void main(String[] args) {
        SpringApplication.run(MonitorApplication.class, args);
    }

    @Bean
    CommandLineRunner samples(StockRepository stocks) {
        return args -> {
            if (stocks.count() == 0) {
                stocks.save(new Stock("EL-1002", "USB-C Hub", 7, 10));
                stocks.save(new Stock("EL-1001", "Wireless Mouse", 34, 10));
            }
        };
    }
}
