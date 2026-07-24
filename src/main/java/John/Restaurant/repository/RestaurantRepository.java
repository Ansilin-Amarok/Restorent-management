package John.Restaurant.repository;

import John.Restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    Optional<Restaurant> findTopByOrderByIdAsc();
}
