// live.HeavyDiet.dto.OrderRequest.java
package live.HeavyDiet.dto;

import live.HeavyDiet.entity.OrderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderRequest {
    @NotNull(message = "Store ID cannot be null")
    private UUID storeId;

    @NotNull(message = "Order type cannot be null")
    private OrderType orderType;

    private LocalDateTime pickupTime; // Optional for EAT_IN, required for PICKUP

    @NotNull(message = "Order items cannot be null")
    @Size(min = 1, message = "Order must contain at least one item")
    @Valid // Important for validating items within the list
    private List<OrderItemDto> items;

    // Payment info would be here (e.g., paymentId, transactionToken)
    @NotNull(message = "Payment token cannot be null")
    private String paymentToken; // Placeholder for actual payment gateway token
}