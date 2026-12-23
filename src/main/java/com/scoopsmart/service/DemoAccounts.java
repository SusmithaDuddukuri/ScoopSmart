package com.scoopsmart.service;

import com.scoopsmart.model.Role;
import com.scoopsmart.model.User;
import com.scoopsmart.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates demo staff and admin logins. Disable before any real deployment. */
@Component
@ConditionalOnProperty(name = "app.demo-accounts", havingValue = "true")
public class DemoAccounts implements CommandLineRunner {
    private final UserRepository users;

    public DemoAccounts(UserRepository users) { this.users = users; }

    @Override
    public void run(String... args) {
        create("Admin", "admin@scoopsmart.test", "Admin@123", Role.ADMIN);
        create("Owner", "owner@scoopsmart.test", "Owner@123", Role.OWNER);
        create("Delivery", "delivery@scoopsmart.test", "Delivery@123", Role.DELIVERY);
        create("Staff", "staff@scoopsmart.test", "Staff@123", Role.STAFF);
    }

    private void create(String name, String email, String password, Role role) {
        if (users.findByEmail(email).isEmpty()) {
            User user = new User(name, email, new BCryptPasswordEncoder().encode(password));
            user.setRole(role);
            users.save(user);
        }
    }
}
