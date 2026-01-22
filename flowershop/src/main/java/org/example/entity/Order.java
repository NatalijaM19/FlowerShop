package org.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // koliko je koštala porudžbina
    @Column(nullable = false)
    private double totalAmount;

    // PENDING / PAID / CANCELLED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    // timestamp kada je napravljena porudžbina
    @Column(nullable = false)
    private Instant createdAt;

    // adresa dostave
    @Column(nullable = false)
    private String address;

    // ko je poručio
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"password", "roles", "orders"}) // da ne šaljemo sve nazad u krug
    private User user;

    // stavke porudžbine
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"order"}) // da ne napravi rekurziju order -> item -> order...
    private List<OrderItem> items = new ArrayList<>();

    // automatski popuni default vrednosti
    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (status == null) {
            status = Status.PENDING;
        }
    }

    // enum statusa porudžbine
    public enum Status {
        PENDING,
        PAID,
        CANCELLED
    }
}
