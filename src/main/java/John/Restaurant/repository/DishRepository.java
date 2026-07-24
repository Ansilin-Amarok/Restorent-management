package john.restaurant.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import john.restaurant.model.Dish;

import java.util.List;

public interface DishRepository extends JpaRepository<Dish, Long> {
    List<Dish> findByAvailableTrueOrderByNameAsc();
}
