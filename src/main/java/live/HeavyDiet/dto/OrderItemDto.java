// live.HeavyDiet.dto.OrderItemDto.java
package live.HeavyDiet.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class OrderItemDto {
    @NotNull(message = "Dish ID cannot be null")
    private UUID dishId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}