
package techkart.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import techkart.entity.Order;
import techkart.entity.OrderStatus;
import techkart.entity.User;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Existing endpoint: return all orders for one user
    List<Order> findAllByUser(User user);

    // Order history with pagination
    Page<Order> findByUser(User user, Pageable pageable);

    // Order history with status filter and pagination
    Page<Order> findByUserAndStatus(
            User user,
            OrderStatus status,
            Pageable pageable
    );

    // Required by admin dashboard
    long countByStatus(OrderStatus status);
}
