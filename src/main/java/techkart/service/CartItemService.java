package techkart.service;

import org.springframework.stereotype.Service;
import techkart.entity.CartItem;
import techkart.entity.Product;
import techkart.entity.User;
import techkart.repository.CartItemRepository;
import techkart.repository.ProductRepository;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartItemService(CartItemRepository cartItemRepository,
                           ProductRepository productRepository) {

        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    // ADD PRODUCT TO CART
    public CartItem addToCart(User user, Long productId, Integer quantity) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than 0"
            );
        }

        if (quantity > product.getStock()) {
            throw new RuntimeException(
                    "Insufficient stock for product: "
                            + product.getName()
            );
        }

        // Check if product already exists in cart
        CartItem existingItem =
                cartItemRepository
                        .findByUserAndProduct(user, product)
                        .orElse(null);

        if (existingItem != null) {

            int newQuantity =
                    existingItem.getQuantity() + quantity;

            if (newQuantity > product.getStock()) {
                throw new RuntimeException(
                        "Insufficient stock for product: "
                                + product.getName()
                );
            }

            existingItem.setQuantity(newQuantity);

            existingItem.setPrice(product.getPrice());

            return cartItemRepository.save(existingItem);
        }

        // Create new cart item
        CartItem cartItem = new CartItem();

        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(quantity);
        cartItem.setPrice(product.getPrice());

        return cartItemRepository.save(cartItem);
    }

    // GET USER CART
    public List<CartItem> getUserCart(User user) {
        return cartItemRepository.findByUser(user);
    }

    // UPDATE CART ITEM QUANTITY
    public CartItem updateQuantity(
            User user,
            Long cartItemId,
            Integer quantity) {

        CartItem cartItem =
                cartItemRepository.findById(cartItemId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Cart item not found"
                                ));

        // Make sure item belongs to logged-in user
        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "You can only modify your own cart"
            );
        }

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException(
                    "Quantity must be greater than 0"
            );
        }

        Product product = cartItem.getProduct();

        if (quantity > product.getStock()) {
            throw new RuntimeException(
                    "Insufficient stock for product: "
                            + product.getName()
            );
        }

        cartItem.setQuantity(quantity);
        cartItem.setPrice(product.getPrice());

        return cartItemRepository.save(cartItem);
    }

    // REMOVE ITEM FROM CART
    public void removeFromCart(User user, Long cartItemId) {

        CartItem cartItem =
                cartItemRepository.findById(cartItemId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Cart item not found"
                                ));

        // Make sure item belongs to logged-in user
        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "You can only modify your own cart"
            );
        }

        cartItemRepository.delete(cartItem);
    }

    // CLEAR USER CART
    @Transactional
    public void clearCart(User user) {
        cartItemRepository.deleteByUser(user);
    }

    // CALCULATE CART TOTAL
    public BigDecimal getCartTotal(User user) {

        List<CartItem> cartItems =
                cartItemRepository.findByUser(user);

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cartItems) {

            BigDecimal itemTotal =
                    item.getPrice().multiply(
                            BigDecimal.valueOf(
                                    item.getQuantity()
                            )
                    );

            total = total.add(itemTotal);
        }

        return total;
    }
}