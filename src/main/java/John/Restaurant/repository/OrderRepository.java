package john.restaurant.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import john.restaurant.model.Order;
import john.restaurant.model.User;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}
