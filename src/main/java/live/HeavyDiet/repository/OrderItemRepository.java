// live.HeavyDiet.repository.OrderItemRepository.java
package live.HeavyDiet.repository;

import live.HeavyDiet.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
}