// live.HeavyDiet.repository.OrderRepository.java
package live.HeavyDiet.repository;

import live.HeavyDiet.entity.Order;
import live.HeavyDiet.entity.Store;
import live.HeavyDiet.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByUser(User user); // For user's order history
    List<Order> findByStore(Store store); // For admin to get orders of their store
}