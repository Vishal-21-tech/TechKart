package techkart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import techkart.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}