package com.voting.config;

import com.voting.model.Admin;
import com.voting.repository.AdminRepository;
import com.voting.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private AdminRepository adminRepository;

    @Override
    public void run(String... args) {
        if (adminRepository.findByUsername("admin").isEmpty()) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPasswordHash(AuthService.hashPassword("admin123"));
            adminRepository.save(admin);
            System.out.println("✅ Default admin created: username=admin, password=admin123");
        }
    }
}
