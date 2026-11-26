package techkart.service;

import org.springframework.stereotype.Service;
import techkart.dto.DashboardResponse;
import techkart.entity.OrderStatus;
import techkart.entity.PaymentStatus;
import techkart.repository.OrderRepository;
import techkart.repository.PaymentRepository;
import techkart.repository.ProductRepository;
import techkart.repository.UserRepository;

import java.math.BigDecimal;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public DashboardService(UserRepository userRepository,
                            ProductRepository productRepository,
                            OrderRepository orderRepository,
                            PaymentRepository paymentRepository) {

        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    public DashboardResponse getDashboard() {

        DashboardResponse response = new DashboardResponse();

        // Total counts
        response.setTotalUsers(userRepository.count());
        response.setTotalProducts(productRepository.count());
        response.setTotalOrders(orderRepository.count());

        // Order status counts
        response.setPendingOrders(
                orderRepository.countByStatus(OrderStatus.PENDING)
        );

        response.setConfirmedOrders(
                orderRepository.countByStatus(OrderStatus.CONFIRMED)
        );

        response.setShippedOrders(
                orderRepository.countByStatus(OrderStatus.SHIPPED)
        );

        response.setDeliveredOrders(
                orderRepository.countByStatus(OrderStatus.DELIVERED)
        );

        response.setCancelledOrders(
                orderRepository.countByStatus(OrderStatus.CANCELLED)
        );

        // Total revenue from successful payments
        BigDecimal revenue =
                paymentRepository.sumAmountByStatus(
                        PaymentStatus.SUCCESS
                );

        if (revenue == null) {
            revenue = BigDecimal.ZERO;
        }

        response.setTotalRevenue(revenue);

        return response;
    }
}