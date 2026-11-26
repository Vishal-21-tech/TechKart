package techkart.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import techkart.entity.Order;
import techkart.entity.User;
import techkart.repository.UserRepository;
import techkart.service.OrderService;
import jakarta.validation.Valid;
import techkart.dto.OrderRequest;
import java.util.List;
import org.springframework.data.domain.Page;
import techkart.entity.OrderStatus;
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public OrderController(OrderService orderService,
                           UserRepository userRepository) {

        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    // ============================================================
    // CREATE ORDER
    // Logged-in user only
    // ============================================================

    @PostMapping
    public Order createOrder(
            @Valid @RequestBody OrderRequest request) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                ));

        return orderService.createOrder(
                user,
                request
        );
    }
    // ============================================================
// ORDER HISTORY WITH OPTIONAL STATUS FILTER + PAGINATION
// ============================================================

    @GetMapping("/history")
    public Page<Order> getOrderHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) OrderStatus status) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (page < 0) {
            throw new RuntimeException("Page must be 0 or greater");
        }

        if (size < 1 || size > 100) {
            throw new RuntimeException(
                    "Page size must be between 1 and 100");
        }

        if (status != null) {
            return orderService.getOrdersByUserAndStatus(
                    user, status, page, size);
        }

        return orderService.getOrdersByUser(
                user, page, size);
    }

    // ============================================================
    // GET ORDERS
    // ADMIN -> All orders
    // USER  -> Only own orders
    // ============================================================

    @GetMapping
    public List<Order> getOrders() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        boolean isAdmin =
                authentication.getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_ADMIN"));

        if (isAdmin) {
            return orderService.getAllOrders();
        }

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                ));

        return orderService.getOrdersByUser(user);
    }

    // ============================================================
    // GET ORDER BY ID
    // ADMIN -> Any order
    // USER  -> Only own order
    // ============================================================

    @GetMapping("/{id}")
    public Order getOrderById(@PathVariable Long id) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                ));

        return orderService.getOrderById(id, user);
    }

    // ============================================================
    // CHECKOUT CART
    // ============================================================

    @PostMapping("/checkout")
    public Order checkout() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                ));

        return orderService.checkout(user);
    }

    // ============================================================
    // UPDATE ORDER STATUS
    // ADMIN ONLY
    // ============================================================

    @PutMapping("/{id}/status")
    public Order updateOrderStatus(
            @PathVariable Long id,
            @RequestBody techkart.entity.OrderStatus status) {

        return orderService.updateOrderStatus(
                id,
                status
        );
    }
}