// live.HeavyDiet.repository.StoreRepository.java
package live.HeavyDiet.repository;

import live.HeavyDiet.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface StoreRepository extends JpaRepository<Store, UUID> {
}