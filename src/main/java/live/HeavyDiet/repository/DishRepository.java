// live.HeavyDiet.repository.DishRepository.java
package live.HeavyDiet.repository;

import live.HeavyDiet.entity.Dish;
import live.HeavyDiet.entity.DishCategory;
import live.HeavyDiet.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DishRepository extends JpaRepository<Dish, UUID> {
    List<Dish> findByIsAvailableTrue();
    List<Dish> findByIsAvailableTrueAndCategory(DishCategory category);
    List<Dish> findByStoreId(UUID storeId); // For admin to get dishes of their store
    List<Dish> findByStoreAndIsAvailableTrue(Store store);
}