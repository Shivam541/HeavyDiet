// live.HeavyDiet.controller.AdminController.java
package live.HeavyDiet.controller;

import live.HeavyDiet.dto.DishCreateRequest;
import live.HeavyDiet.dto.DishUpdateRequest;
import live.HeavyDiet.dto.OrderUpdateStatusRequest;
import live.HeavyDiet.entity.Dish;
import live.HeavyDiet.entity.Order;
import live.HeavyDiet.entity.Role;
import live.HeavyDiet.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')") // All methods in this controller require ADMIN role
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Helper to get current admin's store ID (mock for now, replace with actual SecurityContext logic)
    private UUID getCurrentAdminStoreId() {
        // In a real application, after authenticating an ADMIN, you'd associate them with a store.
        // This could be via a custom UserDetails object or a lookup based on their identity.
        // For simplicity, let's hardcode a store ID for now or derive it from the authenticated principal.
        // In a production setup, the authenticated admin's user object would have a reference to their store.
        return UUID.fromString("00000000-0000-0000-0000-000000000002"); // Example: Replace with actual admin's store ID
    }


    @GetMapping("/dishes")
    public ResponseEntity<List<Dish>> getAllDishesForAdminStore() {
        UUID storeId = getCurrentAdminStoreId();
        List<Dish> dishes = adminService.getAllDishesForStore(storeId);
        return ResponseEntity.ok(dishes);
    }

    @PostMapping("/dishes")
    public ResponseEntity<Dish> createDish(@Valid @RequestBody DishCreateRequest request) {
        UUID storeId = getCurrentAdminStoreId();
        Dish createdDish = adminService.createDish(storeId, request);
        return new ResponseEntity<>(createdDish, HttpStatus.CREATED);
    }

    @PutMapping("/dishes/{id}")
    public ResponseEntity<Dish> updateDish(@PathVariable UUID id, @Valid @RequestBody DishUpdateRequest request) {
        UUID storeId = getCurrentAdminStoreId();
        Dish updatedDish = adminService.updateDish(id, storeId, request);
        return ResponseEntity.ok(updatedDish);
    }

    @DeleteMapping("/dishes/{id}")
    public ResponseEntity<Void> deleteDish(@PathVariable UUID id) {
        UUID storeId = getCurrentAdminStoreId();
        adminService.deleteDish(id, storeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrdersForAdminStore() {
        UUID storeId = getCurrentAdminStoreId();
        List<Order> orders = adminService.getAllOrdersForStore(storeId);
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable UUID id, @Valid @RequestBody OrderUpdateStatusRequest request) {
        UUID storeId = getCurrentAdminStoreId();
        Order updatedOrder = adminService.updateOrderStatus(id, storeId, request.getNewStatus());
        return ResponseEntity.ok(updatedOrder);
    }

    @GetMapping("/dashboard-stats")
    public ResponseEntity<Map<String, BigDecimal>> getDashboardStats(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        UUID storeId = getCurrentAdminStoreId();
        BigDecimal totalRevenue = adminService.getTotalRevenue(storeId);
        BigDecimal monthlyRevenue = BigDecimal.ZERO;

        if (year != null && month != null) {
            monthlyRevenue = adminService.getMonthlyRevenue(storeId, year, month);
        } else {
            // If month/year not specified, default to current month/year
            LocalDateTime now = LocalDateTime.now();
            monthlyRevenue = adminService.getMonthlyRevenue(storeId, now.getYear(), now.getMonthValue());
        }

        return ResponseEntity.ok(Map.of(
                "totalRevenue", totalRevenue,
                "monthlyRevenue", monthlyRevenue
        ));
    }
}