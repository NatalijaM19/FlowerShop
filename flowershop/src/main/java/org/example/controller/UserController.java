package org.example.controller;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.example.entity.Order;
import org.example.entity.User;
import org.example.repository.OrderRepository;
import org.example.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;


    @GetMapping("/me")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).body("❌ Niste prijavljeni.");
        }

        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Korisnik nije pronađen."));

        List<Order> orders = orderRepository.findByUserId(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("orders", orders);

        return ResponseEntity.ok(response);
    }


    @PutMapping("/me")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    public ResponseEntity<?> updateCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateUserRequest updated
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(401).body("❌ Niste prijavljeni.");
        }

        String email = userDetails.getUsername();
        User existing = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Korisnik nije pronađen."));

        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());

        User saved = userRepository.save(existing);
        return ResponseEntity.ok(saved);
    }


    @PutMapping("/me/change-password")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    public ResponseEntity<?> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody PasswordChangeRequest req
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(401).body("❌ Niste prijavljeni.");
        }

        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Korisnik nije pronađen."));

        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body("❌ Stara lozinka nije tačna.");
        }

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);

        return ResponseEntity.ok("✅ Lozinka uspešno promenjena.");
    }


    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable("id") Long id) {
        try {
            if (!userRepository.existsById(id)) {
                return ResponseEntity.status(404).body("❌ Korisnik nije pronađen.");
            }

            // Ako korisnik ima porudžbine, možeš ih ručno obrisati ili staviti cascade
            userRepository.deleteById(id);
            return ResponseEntity.ok("✅ Korisnik uspešno obrisan.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("❌ Greška pri brisanju korisnika: " + e.getMessage());
        }
    }


    // DTO klase
    @Data
    public static class UpdateUserRequest {
        private String firstName;
        private String lastName;
        private String email;
    }

    @Data
    public static class PasswordChangeRequest {
        private String oldPassword;
        private String newPassword;
    }
}
