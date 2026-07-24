package John.Restaurant.service;

import John.Restaurant.model.Cart;
import John.Restaurant.model.CartItem;
import John.Restaurant.model.Dish;
import John.Restaurant.model.Order;
import John.Restaurant.model.OrderItem;
import John.Restaurant.model.User;
import John.Restaurant.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    public Order createOrder(User user, Dish dish, int quantity){
        Order order = new Order();
        order.setUser(user);
        if(dish != null && quantity > 0){
            OrderItem item = new OrderItem(dish, quantity);
            order.addItem(item);
        }
        return orderRepository.save(order);
    }

    public Order createOrder(User user, Cart cart){
        Order order = new Order();
        order.setUser(user);
        if(cart != null){
            for (CartItem item : cart.getItems()) {
                if (item.getDish() != null && item.getQuantity() > 0) {
                    order.addItem(new OrderItem(item.getDish(), item.getQuantity()));
                }
            }
        }
        return orderRepository.save(order);
    }

    public List<Order> getOrdersForUser(User user){
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Order> getAllOrders(){
        return orderRepository.findAll();
    }

    public java.util.Optional<Order> getOrderById(Long orderId){
        return orderRepository.findById(orderId);
    }

    public Order saveOrder(Order order){
        return orderRepository.save(order);
    }

    public Order updateOrderItemQuantity(Order order, Long itemId, int quantity){
        order.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(Math.max(quantity, 1)));
        order.recalculateTotal();
        return orderRepository.save(order);
    }

    public Order changeOrderStatus(Order order, String status){
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
