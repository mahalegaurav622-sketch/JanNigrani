
package com.jannigrani.jannigrani.config;

import com.jannigrani.jannigrani.entity.Role;
import com.jannigrani.jannigrani.entity.User;
import com.jannigrani.jannigrani.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Value("${app.bootstrap.admin.username:}")
    private String adminUsername;

    @Value("${app.bootstrap.admin.email:}")
    private String adminEmail;

    @Value("${app.bootstrap.admin.password:}")
    private String adminPassword;

    @Value("${app.bootstrap.department.username:}")
    private String departmentUsername;

    @Value("${app.bootstrap.department.email:}")
    private String departmentEmail;

    @Value("${app.bootstrap.department.password:}")
    private String departmentPassword;

    @Bean
    public CommandLineRunner initializeAccounts(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (!adminUsername.isBlank()
                    && !adminEmail.isBlank()
                    && !adminPassword.isBlank()
                    && !userRepository.existsByUsername(adminUsername)
                    && !userRepository.existsByEmail(adminEmail)) {

                User admin = new User();
                admin.setUsername(adminUsername);
                admin.setEmail(adminEmail);
                admin.setFullName("System Administrator");
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRole(Role.ADMIN);
                admin.setEnabled(true);

                userRepository.save(admin);
                System.out.println("Admin account created successfully.");
            }

            if (!departmentUsername.isBlank()
                    && !departmentEmail.isBlank()
                    && !departmentPassword.isBlank()
                    && !userRepository.existsByUsername(departmentUsername)
                    && !userRepository.existsByEmail(departmentEmail)) {

                User department = new User();
                department.setUsername(departmentUsername);
                department.setEmail(departmentEmail);
                department.setFullName("Department Officer");
                department.setPassword(passwordEncoder.encode(departmentPassword));
                department.setRole(Role.DEPARTMENT);
                department.setEnabled(true);

                userRepository.save(department);
                System.out.println("Department account created successfully.");
            }
        };
    }
}
