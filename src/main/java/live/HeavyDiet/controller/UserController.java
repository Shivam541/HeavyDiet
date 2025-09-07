// live.HeavyDiet.controller.UserController.java
package live.HeavyDiet.controller;

import live.HeavyDiet.dto.OrderRequest;
import live.HeavyDiet.entity.Dish;
import live.HeavyDiet.entity.DishCategory;
import live.HeavyDiet.entity.Order;
import live.HeavyDiet.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    // Helper to get current user ID (mock for now, replace with actual SecurityContext logic)
    private UUID getCurrentUserId() {
        // In a real OAuth2 flow with JWT, you'd extract user ID from the JWT or principal
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof OAuth2AuthenticatedPrincipal) {
            OAuth2AuthenticatedPrincipal principal = (OAuth2AuthenticatedPrincipal) authentication.getPrincipal();
            // Assuming 'sub' or a custom claim holds the user's UUID or a way to derive it
            // For Google OAuth, 'sub' is Google ID, you'd map it to your internal User ID
            // For simplicity, we'll return a fixed UUID or derive it from email for now.
            // In a real app, you would have a UserDetailsService or similar to load your internal User entity.
            // For now, let's assume you have a way to resolve googleId to your internal UUID.
            String googleId = principal.getAttribute("sub");
            // You'd ideally look up the User by googleId and return its UUID
            // For this example, let's just use a hardcoded UUID or a derived one.
            return UUID.fromString("00000000-0000-0000-0000-000000000001"); // Example: Replace with actual user ID lookup
        }
        throw new IllegalStateException("User not authenticated or user ID not found.");
    }

    @GetMapping("/dishes")
    public ResponseEntity<List<Dish>> getAllDishes(@RequestParam(required = false) DishCategory category) {
        List<Dish> dishes = userService.getAllAvailableDishes(category);
        return ResponseEntity.ok(dishes);
    }

    @GetMapping("/dishes/{id}")
    public ResponseEntity<Dish> getDishDetails(@PathVariable UUID id) {
        Dish dish = userService.getDishDetails(id);
        return ResponseEntity.ok(dish);
    }

    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder(@Valid @RequestBody OrderRequest orderRequest) {
        UUID currentUserId = getCurrentUserId();
        Order createdOrder = userService.createOrder(currentUserId, orderRequest);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    @GetMapping("/orders/my-orders")
    public ResponseEntity<List<Order>> getUserOrderHistory() {
        UUID currentUserId = getCurrentUserId();
        List<Order> orders = userService.getUserOrderHistory(currentUserId);
        return ResponseEntity.ok(orders);
    }
}