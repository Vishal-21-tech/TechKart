package techkart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import techkart.entity.CartItem;
import techkart.entity.Product;
import techkart.entity.User;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUser(User user);

    Optional<CartItem> findByUserAndProduct(User user, Product product);

    void deleteByUser(User user);
}