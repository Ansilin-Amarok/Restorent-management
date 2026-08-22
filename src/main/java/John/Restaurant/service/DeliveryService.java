package john.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import john.restaurant.model.Order;
import john.restaurant.model.User;
import john.restaurant.model.Role;
import john.restaurant.repository.OrderRepository;
import john.restaurant.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    // Get all orders that need delivery assignment
    public List<Order> getUnassignedOrders() {
        return orderRepository.findAll().stream()
            .filter(order -> order.getDeliveryPerson() == null &&
                !("Cancelled".equals(order.getStatus()) || "Completed".equals(order.getStatus())))
            .toList();
    }

    public Order assignOrderToDelivery(Long orderId, Long deliveryPersonId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        User deliveryPerson = userRepository.findById(deliveryPersonId).orElse(null);

        if (order != null && deliveryPerson != null && deliveryPerson.getRole() == Role.DELIVERY) {
            order.setDeliveryPerson(deliveryPerson);
            order.setDeliveryStatus("Assigned");
            order.setAssignedAt(LocalDateTime.now());
            return orderRepository.save(order);
        }
        return null;
    }

    // Get orders assigned to a delivery person
    public List<Order> getDeliveryOrders(User deliveryPerson) {
        return orderRepository.findAll().stream()
                .filter(order -> order.getDeliveryPerson() != null && 
                        order.getDeliveryPerson().getId().equals(deliveryPerson.getId()))
                .toList();
    }

    // Update delivery status (Out for Delivery, Delivered)
    public Order updateDeliveryStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setDeliveryStatus(status);
            if ("Delivered".equals(status)) {
                order.setDeliveredAt(LocalDateTime.now());
                order.setStatus("Completed");
            } else if ("Out for Delivery".equals(status)) {
                order.setStatus("Processing");
            }
            return orderRepository.save(order);
        }
        return null;
    }

    // Get all delivery persons
    public List<User> getAllDeliveryPersons() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.DELIVERY)
                .toList();
    }

    // Get tracking information for order
    public String getTrackingStatus(Order order) {
        if (order.getDeliveryPerson() == null) {
            return "Waiting for delivery assignment";
        }
        return "Delivery Person: " + order.getDeliveryPerson().getName() + 
               " | Status: " + order.getDeliveryStatus() +
               " | Assigned at: " + order.getAssignedAt();
    }
}
