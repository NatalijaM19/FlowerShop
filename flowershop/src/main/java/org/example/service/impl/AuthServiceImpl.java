package org.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.dto.AuthResponse;
import org.example.dto.LoginRequest;
import org.example.dto.RegisterRequest;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.repository.RoleRepository;
import org.example.repository.UserRepository;
import org.example.security.JwtService;
import org.example.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse register(RegisterRequest req) {
        // ✅ Provere
        if (userRepository.existsByUsername(req.username())) {
            throw new RuntimeException("Korisničko ime već postoji!");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new RuntimeException("Email već postoji!");
        }

        // ✅ Default rola USER
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Uloga USER nije pronađena u bazi."));

        Set<Role> roles = new HashSet<>();
        roles.add(userRole);

        // ✅ Novi korisnik
        User user = User.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .username(req.username())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .roles(roles)
                .build();

        userRepository.save(user);

        // ✅ JWT token
        String token = jwtService.generateToken(user);

        return new AuthResponse(token, user.getUsername(), "USER");
    }

    @Override
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password())
        );

        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        String token = jwtService.generateToken(user);

        // 🔹 vraćamo prvu rolu (ako ih ima više)
        String roleName = user.getRoles().stream()
                .findFirst()
                .map(Role::getName)
                .orElse("USER");

        return new AuthResponse(token, user.getUsername(), roleName);
    }
}
