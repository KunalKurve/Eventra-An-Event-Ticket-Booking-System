package com.incubyte.booking;

import com.incubyte.booking.domain.User;
import com.incubyte.booking.domain.UserRole;
import com.incubyte.booking.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BookingApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads() {
    }

    @Test
    void seedAdminUser_whenApplicationStarts_persistsHashedAdminOnlyOnce() throws Exception {
        User admin = userRepository.findByEmail("admin@booking.test").orElseThrow();
        String originalPasswordHash = admin.getPasswordHash();

        CommandLineRunner runner = applicationContext.getBean(CommandLineRunner.class);
        runner.run();
        runner.run();

        Assertions.assertEquals(UserRole.ADMIN, admin.getRole());
        Assertions.assertTrue(passwordEncoder.matches("Admin@123", admin.getPasswordHash()));
        User persistedAdmin = userRepository.findByEmail("admin@booking.test").orElseThrow();
        Assertions.assertEquals(admin.getId(), persistedAdmin.getId());
        Assertions.assertEquals(originalPasswordHash, persistedAdmin.getPasswordHash());
    }
}
