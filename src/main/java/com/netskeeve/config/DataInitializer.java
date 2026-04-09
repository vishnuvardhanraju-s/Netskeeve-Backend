package com.netskeeve.config;

import com.netskeeve.user.User;
import com.netskeeve.user.UserRepository;
import com.netskeeve.user.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                User guest = new User();
                guest.setId(1L);
                guest.setUsername("GuestCitizen");
                guest.setPassword("no-password");
                guest.setFullName("Public Guest User");
                guest.setEmail("guest@netskeeve.com");
                guest.setRole(Role.CITIZEN);
                userRepository.save(guest);
                System.out.println("Initialized Guest Citizen with ID 1");
            }
        };
    }
}
