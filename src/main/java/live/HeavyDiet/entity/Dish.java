// live.HeavyDiet.entity.Dish.java
package live.HeavyDiet.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "dishes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dish {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "image_path")
    private String imagePath; // Path to the image file, e.g., "/images/pizza.jpg"

    @Column(name = "protein", precision = 10, scale = 2)
    private BigDecimal protein;

    @Column(name = "carbs", precision = 10, scale = 2)
    private BigDecimal carbs;

    @Column(name = "fats", precision = 10, scale = 2)
    private BigDecimal fats;

    @Column(name = "ingredients", columnDefinition = "TEXT")
    private String ingredients; // JSON string or simple text list

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private DishCategory category;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable;
}