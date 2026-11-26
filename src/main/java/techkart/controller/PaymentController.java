package techkart.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import techkart.entity.Payment;
import techkart.entity.User;
import techkart.repository.UserRepository;
import techkart.service.PaymentService;
import jakarta.validation.Valid;
import techkart.dto.PaymentRequest;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;

    public PaymentController(PaymentService paymentService,
                             UserRepository userRepository) {
        this.paymentService = paymentService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{orderId}")
    public Payment makePayment(
            @PathVariable Long orderId,
            @Valid @RequestBody PaymentRequest request) {

        User user = getLoggedInUser();

        return paymentService.makePayment(
                orderId,
                request.getPaymentMethod(),
                user
        );
    }

    @GetMapping("/order/{orderId}")
    public Payment getPaymentByOrder(
            @PathVariable Long orderId) {

        User user = getLoggedInUser();

        return paymentService.getPaymentByOrderId(
                orderId,
                user
        );
    }

    @GetMapping
    public List<Payment> getAllPayments() {

        User user = getLoggedInUser();

        if (!"ADMIN".equals(user.getRole())) {
            throw new RuntimeException(
                    "Only ADMIN can view all payments"
            );
        }

        return paymentService.getAllPayments();
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }
}