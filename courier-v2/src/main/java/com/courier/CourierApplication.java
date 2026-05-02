package com.courier;

import com.courier.model.UserAccount;
import com.courier.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CourierApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourierApplication.class, args);
        System.out.println("====================================");
        System.out.println("  Courier Management System STARTED");
        System.out.println("  API Base URL: http://localhost:8080/api");
        System.out.println("  H2 Console  : http://localhost:8080/h2-console");
        System.out.println("====================================");
    }

    /**
     * Initializes the default ADMIN account on startup.
     * Mirrors the original AuthSystem static block:
     *   users.add(new UserAccount("admin", "admin123", "ADMIN"));
     */
    @Bean
    public CommandLineRunner initAdminAccount(UserAccountRepository userAccountRepository) {
        return args -> {
            if (!userAccountRepository.existsByUsername("admin")) {
                UserAccount admin = new UserAccount();
                admin.setUsername("admin");
                admin.setPassword("admin123");
                admin.setRole("ADMIN");
                userAccountRepository.save(admin);
                System.out.println("Default admin account created: admin / admin123");
            }
        };
    }
}
