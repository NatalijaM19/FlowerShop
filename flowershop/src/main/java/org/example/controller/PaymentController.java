package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.OrderItemDto;
import org.example.dto.OrderRequest;
import org.example.entity.Order;
import org.example.entity.OrderItem;
import org.example.entity.User;
import org.example.repository.OrderRepository;
import org.example.repository.ProductRepository;
import org.example.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    /**
     *  Potvrda plaćanja i čuvanje porudžbine
     */
    @PostMapping("/confirm")
    public ResponseEntity<?> confirmOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody OrderRequest orderRequest
    ) {
        try {
            if (userDetails == null) {
                return ResponseEntity.status(401).body("❌ Niste prijavljeni (token nije pronađen).");
            }


            String email = userDetails.getUsername();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new NoSuchElementException("❌ Korisnik nije pronađen: " + email));


            Order order = Order.builder()
                    .user(user)
                    .totalAmount(orderRequest.getTotalAmount())
                    .address(orderRequest.getAddress())
                    .status(Order.Status.PAID)
                    .build();


            List<OrderItem> items = orderRequest.getItems().stream()
                    .map(dto -> {
                        var product = productRepository.findById(dto.getProductId())
                                .orElseThrow(() -> new NoSuchElementException(
                                        "❌ Proizvod nije pronađen (ID: " + dto.getProductId() + ")"));

                        int novaKolicina = product.getStock() - dto.getQuantity();
                        if (novaKolicina < 0) {
                            throw new IllegalStateException("Nema dovoljno proizvoda na lageru za: " + product.getName());
                        }
                        product.setStock(novaKolicina);
                        productRepository.save(product);

                        return OrderItem.builder()
                                .order(order)
                                .product(product)
                                .quantity(dto.getQuantity())
                                .price(dto.getPrice())
                                .build();
                    })
                    .collect(Collectors.toList());

            order.setItems(items);


            orderRepository.save(order);

            return ResponseEntity.ok("✅ Porudžbina uspešno sačuvana i plaćena.");
        } catch (NoSuchElementException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("❌ Greška prilikom obrade porudžbine: " + e.getMessage());
        }
    }

    /**
     *  Dummy endpoint za simulaciju Stripe PaymentIntent-a
     */
    @PostMapping("/create-payment-intent")
    public ResponseEntity<?> createPaymentIntent(@RequestBody(required = false) OrderRequest req) {
        return ResponseEntity.ok().body("🧾 PaymentIntent simuliran uspešno.");
    }
}
