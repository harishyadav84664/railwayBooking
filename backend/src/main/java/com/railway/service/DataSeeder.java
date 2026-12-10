package com.railway.service;

import com.railway.domain.Train;
import com.railway.domain.User;
import com.railway.repository.TrainRepository;
import com.railway.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.HexFormat;

/** Creates the admin account and the three sample trains on first start. */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final TrainRepository trains;
    private final AuthService auth;
    private final String adminUsername;
    private final String adminPassword;

    public DataSeeder(UserRepository users, TrainRepository trains, AuthService auth,
                      @Value("${app.admin-username}") String adminUsername,
                      @Value("${app.admin-password:}") String adminPassword) {
        this.users = users;
        this.trains = trains;
        this.auth = auth;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!users.existsByUsername(adminUsername)) {
            String password = adminPassword;
            boolean generated = password == null || password.isBlank();
            if (generated) {
                byte[] b = new byte[9];
                new SecureRandom().nextBytes(b);
                password = HexFormat.of().formatHex(b);
            }
            users.save(new User(adminUsername, auth.encode(password), "ADMIN"));
            if (generated) {
                log.warn("Created admin user '{}' with generated password: {}  (set ADMIN_PASSWORD to choose your own)",
                        adminUsername, password);
            } else {
                log.info("Created admin user '{}'", adminUsername);
            }
        }
        seed(101, "Rajdhani Express", "Hyderabad", "Delhi", 100, "1500");
        seed(102, "Duronto Express", "Hyderabad", "Mumbai", 80, "1200");
        seed(103, "Vande Bharat", "Hyderabad", "Bangalore", 60, "900");
    }

    private void seed(int no, String name, String from, String to, int seats, String fare) {
        if (!trains.existsById(no)) {
            trains.save(new Train(no, name, from, to, seats, new BigDecimal(fare)));
        }
    }
}
