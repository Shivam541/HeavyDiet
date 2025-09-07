// live.HeavyDiet.dto.OrderUpdateStatusRequest.java (For admin PUT /api/admin/orders/{id}/status)
package live.HeavyDiet.dto;

import live.HeavyDiet.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderUpdateStatusRequest {
    @NotNull(message = "Order status cannot be null")
    private OrderStatus newStatus;
}