// live.HeavyDiet.dto.DishCreateRequest.java (For admin POST /api/admin/dishes)
package live.HeavyDiet.dto;

import live.HeavyDiet.entity.DishCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class DishCreateRequest {
    @NotBlank(message = "Dish name cannot be empty")
    private String name;

    private String description;

    @NotNull(message = "Price cannot be null")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    private String imagePath; // Will likely be handled by a file upload endpoint separately

    private BigDecimal protein;
    private BigDecimal carbs;
    private BigDecimal fats;
    private String ingredients;

    @NotNull(message = "Category cannot be null")
    private DishCategory category;

    @NotNull(message = "Availability status cannot be null")
    private Boolean isAvailable;

    // storeId is implied by the authenticated admin's store
}