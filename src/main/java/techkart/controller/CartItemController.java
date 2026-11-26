package techkart.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import techkart.entity.CartItem;
import techkart.entity.User;
import techkart.repository.UserRepository;
import techkart.service.CartItemService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartItemController {

    private final CartItemService cartItemService;
    private final UserRepository userRepository;

    public CartItemController(CartItemService cartItemService,
                              UserRepository userRepository) {

        this.cartItemService = cartItemService;
        this.userRepository = userRepository;
    }

    // ADD PRODUCT TO CART
    @PostMapping
    public CartItem addToCart(
            @RequestParam Long productId,
            @RequestParam Integer quantity) {

        User user = getLoggedInUser();

        return cartItemService.addToCart(
                user,
                productId,
                quantity
        );
    }

    // GET USER CART
    @GetMapping
    public List<CartItem> getCart() {

        User user = getLoggedInUser();

        return cartItemService.getUserCart(user);
    }

    // GET CART TOTAL
    @GetMapping("/total")
    public BigDecimal getCartTotal() {

        User user = getLoggedInUser();

        return cartItemService.getCartTotal(user);
    }

    // UPDATE CART ITEM QUANTITY
    @PutMapping("/{cartItemId}")
    public CartItem updateQuantity(
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity) {

        User user = getLoggedInUser();

        return cartItemService.updateQuantity(
                user,
                cartItemId,
                quantity
        );
    }

    // REMOVE ITEM FROM CART
    @DeleteMapping("/{cartItemId}")
    public String removeFromCart(
            @PathVariable Long cartItemId) {

        User user = getLoggedInUser();

        cartItemService.removeFromCart(
                user,
                cartItemId
        );

        return "Cart item removed successfully";
    }

    // CLEAR CART
    @DeleteMapping
    public String clearCart() {

        User user = getLoggedInUser();

        cartItemService.clearCart(user);

        return "Cart cleared successfully";
    }

    // GET LOGGED-IN USER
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