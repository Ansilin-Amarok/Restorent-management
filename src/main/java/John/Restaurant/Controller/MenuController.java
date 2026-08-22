package john.restaurant.controller;

import jakarta.servlet.http.HttpSession;
import john.restaurant.model.Cart;
import john.restaurant.model.Dish;
import john.restaurant.model.Order;
import john.restaurant.model.User;
import john.restaurant.repository.UserRepository;
import john.restaurant.service.DishService;
import john.restaurant.service.OrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class MenuController {

    @Autowired
    private DishService dishService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private UserRepository userRepository;

    private static final String CART_SESSION_KEY = "cart";

    private Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    @GetMapping("/menu")
    public String menu(Model model, Authentication authentication, HttpSession session){
        model.addAttribute("dishes", dishService.listAvailableDishes());
        model.addAttribute("menuMode", true);
        model.addAttribute("cartSize", getCart(session).getItems().size());
        if(authentication != null && authentication.isAuthenticated()){
            userRepository.findByEmail(authentication.getName()).ifPresent(u -> model.addAttribute("currentUser", u));
        }
        return "menu";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long dishId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttributes){
        Dish dish = dishService.getDish(dishId).orElse(null);
        if(dish == null || !dish.isAvailable()){
            redirectAttributes.addFlashAttribute("error","Dish not available.");
            return "redirect:/menu";
        }
        getCart(session).add(dish, Math.max(quantity, 1));
        redirectAttributes.addFlashAttribute("message", dish.getName() + " has been added to your cart.");
        return "redirect:/menu";
    }

    @GetMapping("/cart")
    public String viewCart(Model model, HttpSession session, Authentication authentication){
        Cart cart = getCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("cartSize", cart.getItems().size());
        if(authentication != null && authentication.isAuthenticated()){
            userRepository.findByEmail(authentication.getName()).ifPresent(u -> model.addAttribute("currentUser", u));
        }
        return "cart";
    }

    @PostMapping("/cart/remove")
    public String removeCartItem(@RequestParam Long dishId, HttpSession session,
                                 RedirectAttributes redirectAttributes){
        getCart(session).remove(dishId);
        redirectAttributes.addFlashAttribute("message","Item removed from cart.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkoutCart(HttpSession session,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes){
        if(authentication == null || !authentication.isAuthenticated()){
            redirectAttributes.addFlashAttribute("error","Please login to checkout.");
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if(user == null){
            redirectAttributes.addFlashAttribute("error","User not found.");
            return "redirect:/login";
        }
        Cart cart = getCart(session);
        if(cart.isEmpty()){
            redirectAttributes.addFlashAttribute("error","Your cart is empty.");
            return "redirect:/cart";
        }
        Order order = orderService.createOrder(user, cart);
        session.removeAttribute(CART_SESSION_KEY);
        redirectAttributes.addFlashAttribute("message","Order placed successfully. Order #" + order.getId());
        return "redirect:/orders";
    }

    @PostMapping("/order/checkout")
    public String checkout(@RequestParam Long dishId,
                           @RequestParam(defaultValue = "1") int quantity,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes){
        if(authentication == null || !authentication.isAuthenticated()){
            redirectAttributes.addFlashAttribute("error","Please login to place an order.");
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if(user == null){
            redirectAttributes.addFlashAttribute("error","User not found.");
            return "redirect:/login";
        }
        Dish dish = dishService.getDish(dishId).orElse(null);
        if(dish == null || !dish.isAvailable()){
            redirectAttributes.addFlashAttribute("error","Dish not available.");
            return "redirect:/menu";
        }
        if(quantity < 1) quantity = 1;
        Order order = orderService.createOrder(user, dish, quantity);
        redirectAttributes.addFlashAttribute("message","Order placed successfully. Order #" + order.getId());
        return "redirect:/orders";
    }

    @GetMapping("/orders/track")
    public String trackOrder(@RequestParam Long orderId, Authentication authentication, Model model){
        if(authentication == null || !authentication.isAuthenticated()){
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if(user == null){
            return "redirect:/login";
        }
        Order order = orderService.getOrderById(orderId).orElse(null);
        if(order == null || !order.getUser().getId().equals(user.getId())){
            return "redirect:/orders";
        }
        model.addAttribute("order", order);
        return "order-track";
    }

    @GetMapping("/orders")
    public String orders(Model model, Authentication authentication){
        if(authentication == null || !authentication.isAuthenticated()){
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if(user == null){
            return "redirect:/login";
        }
        List<Order> orders = orderService.getOrdersForUser(user);
        model.addAttribute("orders", orders);
        return "orders";
    }

    @PostMapping("/order/cancel")
    public String cancelOrder(@RequestParam Long orderId,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes){
        if(authentication == null || !authentication.isAuthenticated()){
            redirectAttributes.addFlashAttribute("error","Please login to cancel an order.");
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if(user == null){
            redirectAttributes.addFlashAttribute("error","User not found.");
            return "redirect:/login";
        }
        Order order = orderService.getOrderById(orderId).orElse(null);
        if(order == null || !order.getUser().getId().equals(user.getId())){
            redirectAttributes.addFlashAttribute("error","Order not found.");
            return "redirect:/orders";
        }
        if("Completed".equals(order.getStatus()) || "Cancelled".equals(order.getStatus())){
            redirectAttributes.addFlashAttribute("error","This order cannot be canceled.");
            return "redirect:/orders";
        }
        order.cancel();
        orderService.saveOrder(order);
        redirectAttributes.addFlashAttribute("message","Order #" + order.getId() + " has been canceled.");
        return "redirect:/orders";
    }

    @PostMapping("/order/item/update")
    public String updateOrderItem(@RequestParam Long orderId,
                                  @RequestParam Long itemId,
                                  @RequestParam(defaultValue = "1") int quantity,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes){
        if(authentication == null || !authentication.isAuthenticated()){
            redirectAttributes.addFlashAttribute("error","Please login to update your order.");
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if(user == null){
            redirectAttributes.addFlashAttribute("error","User not found.");
            return "redirect:/login";
        }
        Order order = orderService.getOrderById(orderId).orElse(null);
        if(order == null || !order.getUser().getId().equals(user.getId())){
            redirectAttributes.addFlashAttribute("error","Order not found.");
            return "redirect:/orders";
        }
        if(!"Placed".equals(order.getStatus())){
            redirectAttributes.addFlashAttribute("error","Only placed orders can be edited.");
            return "redirect:/orders";
        }
        if(quantity < 1) quantity = 1;
        orderService.updateOrderItemQuantity(order, itemId, quantity);
        redirectAttributes.addFlashAttribute("message","Order updated successfully.");
        return "redirect:/orders";
    }
}