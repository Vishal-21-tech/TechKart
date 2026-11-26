package techkart.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import techkart.entity.Order;
import techkart.entity.OrderStatus;
import techkart.entity.Payment;
import techkart.entity.PaymentStatus;
import techkart.entity.User;
import techkart.repository.OrderRepository;
import techkart.repository.PaymentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // =========================================================
    // MAKE PAYMENT
    // =========================================================

    @Transactional
    public Payment makePayment(
            Long orderId,
            String paymentMethod,
            User user) {

        // ---------------------------------------------------------
        // Find order
        // ---------------------------------------------------------

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                )
                        );

        // ---------------------------------------------------------
        // Validate payment method
        // ---------------------------------------------------------

        if (paymentMethod == null ||
                paymentMethod.isBlank()) {

            throw new RuntimeException(
                    "Payment method is required"
            );
        }

        String method =
                paymentMethod.trim().toUpperCase();

        if (!method.equals("UPI")
                && !method.equals("CARD")
                && !method.equals("COD")
                && !method.equals("NET_BANKING")) {

            throw new RuntimeException(
                    "Invalid payment method. "
                            + "Allowed methods: "
                            + "UPI, CARD, COD, NET_BANKING"
            );
        }

        // ---------------------------------------------------------
        // Verify order belongs to logged-in user
        // ---------------------------------------------------------

        if (!order.getUser()
                .getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "You can only make payment for your own order"
            );
        }

        // ---------------------------------------------------------
        // Prevent duplicate payment
        // ---------------------------------------------------------

        if (paymentRepository.existsByOrder(order)) {

            throw new RuntimeException(
                    "Payment already exists for this order"
            );
        }

        // ---------------------------------------------------------
        // Payment allowed only for PENDING order
        // ---------------------------------------------------------

        if (order.getStatus() != OrderStatus.PENDING) {

            throw new RuntimeException(
                    "Payment can only be made for a PENDING order"
            );
        }

        // ---------------------------------------------------------
        // Create payment
        // ---------------------------------------------------------

        Payment payment = new Payment();

        payment.setOrder(order);

        // NEVER take amount from client
        // Always use order total from database
        payment.setAmount(
                order.getTotalAmount()
        );

        // Simulated successful payment
        payment.setStatus(
                PaymentStatus.SUCCESS
        );

        payment.setPaymentDate(
                LocalDateTime.now()
        );

        payment.setPaymentMethod(
                method
        );

        payment.setTransactionId(
                "TXN-" + UUID.randomUUID()
        );

        Payment savedPayment =
                paymentRepository.save(payment);

        // ---------------------------------------------------------
        // Automatically confirm order
        // ---------------------------------------------------------

        order.setStatus(
                OrderStatus.CONFIRMED
        );

        orderRepository.save(order);

        return savedPayment;
    }

    // =========================================================
    // GET PAYMENT BY ORDER ID
    // =========================================================

    public Payment getPaymentByOrderId(
            Long orderId,
            User user) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                )
                        );

        // User can view own payment
        // ADMIN can view any payment
        if (!order.getUser()
                .getId()
                .equals(user.getId())
                && !"ADMIN".equals(user.getRole())) {

            throw new RuntimeException(
                    "You can only view your own payment"
            );
        }

        return paymentRepository
                .findByOrder(order)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Payment not found for this order"
                        )
                );
    }

    // =========================================================
    // GET ALL PAYMENTS
    // ADMIN ONLY
    // =========================================================

    public List<Payment> getAllPayments() {

        return paymentRepository.findAll();
    }

    // =========================================================
    // REFUND PAYMENT
    // =========================================================

    @Transactional
    public Payment refundPayment(Order order) {

        Payment payment =
                paymentRepository
                        .findByOrder(order)
                        .orElse(null);

        // No payment exists
        if (payment == null) {
            return null;
        }

        // Only successful payments can be refunded
        if (payment.getStatus()
                != PaymentStatus.SUCCESS) {

            throw new RuntimeException(
                    "Only successful payments can be refunded"
            );
        }

        payment.setStatus(
                PaymentStatus.REFUNDED
        );

        return paymentRepository.save(payment);
    }
}