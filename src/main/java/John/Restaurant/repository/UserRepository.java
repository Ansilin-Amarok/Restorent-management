package john.restaurant.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import john.restaurant.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
