package com.queueless.config;

import com.queueless.model.*;
import com.queueless.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin, a demo staff account and sample services. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final ServiceRepository services;
    private final PasswordEncoder encoder;

    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;
    @Value("${app.staff.email}") private String staffEmail;
    @Value("${app.staff.password}") private String staffPassword;

    public DataSeeder(UserRepository users, ServiceRepository services, PasswordEncoder encoder) {
        this.users = users;
        this.services = services;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        addUser("Admin", adminEmail, adminPassword, Role.ADMIN);
        addUser("Front Desk", staffEmail, staffPassword, Role.STAFF);
        if (services.count() == 0) {
            services.save(new ServiceItem("General Consultation", "Meet a consultant", 15));
            services.save(new ServiceItem("Document Verification", "Verify your documents", 10));
            services.save(new ServiceItem("Billing", "Payments and invoices", 5));
        }
    }

    private void addUser(String name, String email, String password, Role role) {
        String normalized = email.trim().toLowerCase();
        if (!users.existsByEmail(normalized)) {
            users.save(new User(name, normalized, encoder.encode(password), role));
        }
    }
}
