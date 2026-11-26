package techkart.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import techkart.dto.OrderItemRequest;
import techkart.dto.OrderRequest;
import techkart.entity.CartItem;
import techkart.entity.Order;
import techkart.entity.OrderItem;
import techkart.entity.OrderStatus;
import techkart.entity.Product;
import techkart.entity.User;
import techkart.repository.CartItemRepository;
import techkart.repository.OrderItemRepository;
import techkart.repository.OrderRepository;
import techkart.repository.ProductRepository;
import techkart.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final PaymentService paymentService;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CartItemRepository cartItemRepository,
            PaymentService paymentService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
        this.paymentService = paymentService;
    }

    // CREATE ORDER

    @Transactional
    public Order createOrder(User loggedInUser, OrderRequest request) {

        if (request == null || request.getOrderItems() == null
                || request.getOrderItems().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order must contain at least one product");
        }

        Order order = new Order();
        order.setUser(loggedInUser);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderItems(new ArrayList<>());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getOrderItems()) {

            if (itemRequest == null
                    || itemRequest.getProductId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Product ID is required");
            }

            Product product = productRepository
                    .findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found with id: "
                                    + itemRequest.getProductId()));

            Integer quantity = itemRequest.getQuantity();

            if (quantity == null || quantity <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Quantity must be greater than zero");
            }

            if (product.getStock() == null
                    || product.getStock() < quantity) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock for product: "
                                + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(product.getPrice());

            order.getOrderItems().add(orderItem);

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            totalAmount = totalAmount.add(itemTotal);

            product.setStock(product.getStock() - quantity);
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);

        return orderRepository.save(order);
    }

    // CHECKOUT FROM CART

    @Transactional
    public Order checkout(User user) {

        List<CartItem> cartItems = cartItemRepository.findByUser(user);

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderItems(new ArrayList<>());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found"));

            Integer quantity = cartItem.getQuantity();

            if (quantity == null || quantity <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid quantity for product: "
                                + product.getName());
            }

            if (product.getStock() == null
                    || product.getStock() < quantity) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock for product: "
                                + product.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(product.getPrice());

            order.getOrderItems().add(orderItem);

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            totalAmount = totalAmount.add(itemTotal);

            product.setStock(product.getStock() - quantity);
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        // Clear cart only after the order is saved.
        cartItemRepository.deleteByUser(user);

        return savedOrder;
    }

    // GET ALL ORDERS - ADMIN

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // GET ORDERS BY USER

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findAllByUser(user);
    }

    // PAGINATED ORDER HISTORY

    public Page<Order> getOrdersByUser(
            User user, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return orderRepository.findByUser(user, pageable);
    }

    // ORDER HISTORY FILTERED BY STATUS

    public Page<Order> getOrdersByUserAndStatus(
            User user,
            OrderStatus status,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        return orderRepository.findByUserAndStatus(
                user, status, pageable);
    }

    // GET ORDER BY ID
    // ADMIN CAN VIEW ANY ORDER.
    // USER CAN VIEW ONLY THEIR OWN ORDER.

    public Order getOrderById(Long id, User loggedInUser) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        boolean isAdmin =
                loggedInUser != null
                        && "ADMIN".equalsIgnoreCase(
                        loggedInUser.getRole());

        if (loggedInUser == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        if (!isAdmin
                && (order.getUser() == null
                || !order.getUser().getId()
                .equals(loggedInUser.getId()))) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view your own orders");
        }

        return order;
    }

    // UPDATE ORDER STATUS - ADMIN ONLY

    @Transactional
    public Order updateOrderStatus(
            Long orderId, OrderStatus newStatus) {

        if (newStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order status is required");
        }

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can update order status");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        OrderStatus currentStatus = order.getStatus();

        if (currentStatus == newStatus) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order is already " + currentStatus);
        }

        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition: "
                            + currentStatus + " → " + newStatus);
        }

        if (newStatus == OrderStatus.CANCELLED) {

            // Restore stock when cancelling an order.
            for (OrderItem item : order.getOrderItems()) {

                Product product = productRepository
                        .findById(item.getProduct().getId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found"));

                product.setStock(
                        product.getStock() + item.getQuantity());

                productRepository.save(product);
            }

            // Refund a successful payment, if one exists.
            paymentService.refundPayment(order);
        }

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }

    // VALIDATE ORDER STATUS TRANSITIONS

    private boolean isValidStatusTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus) {

        switch (currentStatus) {

            case PENDING:
                return newStatus == OrderStatus.CONFIRMED
                        || newStatus == OrderStatus.CANCELLED;

            case CONFIRMED:
                return newStatus == OrderStatus.SHIPPED
                        || newStatus == OrderStatus.CANCELLED;

            case SHIPPED:
                return newStatus == OrderStatus.DELIVERED;

            case DELIVERED:
            case CANCELLED:
            default:
                return false;
        }
    }
}