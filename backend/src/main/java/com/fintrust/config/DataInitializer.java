package com.fintrust.config;

import com.fintrust.model.Admin;
import com.fintrust.model.User;
import com.fintrust.repository.AdminRepository;
import com.fintrust.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository, 
                          AdminRepository adminRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if not exists
        if (!userRepository.existsByUsername("admin")) {
            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setEmail("admin@fintrust.com");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setRole(User.Role.ADMIN);
            adminUser = userRepository.save(adminUser);
            
            Admin admin = new Admin();
            admin.setUser(adminUser);
            admin.setUsername("admin");
            admin.setEmail("admin@fintrust.com");
            adminRepository.save(admin);
            
            System.out.println("===========================================");
            System.out.println("Default admin user created:");
            System.out.println("Username: admin");
            System.out.println("Password: admin123");
            System.out.println("===========================================");
        } else {
            // Update existing admin password to ensure it's correct
            userRepository.findByUsername("admin").ifPresent(user -> {
                user.setPassword(passwordEncoder.encode("admin123"));
                userRepository.save(user);
                System.out.println("===========================================");
                System.out.println("Admin password updated to: admin123");
                System.out.println("===========================================");
            });
        }
    }
}
