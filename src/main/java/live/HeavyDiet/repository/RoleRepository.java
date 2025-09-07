package live.HeavyDiet.repository; // Should be in the repository package, e.g., live.HeavyDiet.repository

import live.HeavyDiet.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(String name);
}