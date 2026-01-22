package org.example.config;

import org.example.entity.Role;
import org.example.entity.User;
import org.example.repository.RoleRepository;
import org.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;

@Configuration
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {

        Role adminRole = roles.findByName("ADMIN")
                .orElseGet(() -> roles.save(new Role(null, "ADMIN")));

        Role userRole = roles.findByName("USER")
                .orElseGet(() -> roles.save(new Role(null, "USER")));


        if (users.findByEmail("admin@flowershop.local").isEmpty()) {
            User admin = User.builder()
                    .firstName("Admin")
                    .lastName("User")
                    .email("admin@flowershop.local")
                    .password(encoder.encode("admin123"))
                    .roles(new HashSet<>())
                    .build();

            admin.getRoles().add(adminRole);
            users.save(admin);
            System.out.println(" Kreiran admin nalog: admin@flowershop.local / admin123");
        } else {
            System.out.println("ℹ Admin korisnik već postoji.");
        }


        System.out.println("✅ Role i početni podaci su uspešno inicijalizovani.");
    }
}
