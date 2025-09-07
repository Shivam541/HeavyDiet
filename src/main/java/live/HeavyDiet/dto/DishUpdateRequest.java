// live.HeavyDiet.dto.DishUpdateRequest.java (For admin PUT /api/admin/dishes/{id})
package live.HeavyDiet.dto;

import live.HeavyDiet.entity.DishCategory;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DishUpdateRequest {
    private String name;
    private String description;
    @DecimalMin(value = "0.01", message = "Price must be greater than 0", inclusive = false)
    private BigDecimal price;
    private String imagePath;
    private BigDecimal protein;
    private BigDecimal carbs;
    private BigDecimal fats;
    private String ingredients;
    private DishCategory category;
    private Boolean isAvailable;
}