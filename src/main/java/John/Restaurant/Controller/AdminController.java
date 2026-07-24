package john.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import john.restaurant.model.Dish;
import john.restaurant.service.DishService;
import john.restaurant.service.OrderService;

@Controller
public class AdminController {

    @Autowired
    private DishService dishService;
    @Autowired
    private OrderService orderService;

    @GetMapping("/admin/dishes")
    public String dishManagement(Model model,
                                 @RequestParam(required = false) Long editDishId){
        model.addAttribute("dishes", dishService.listAllDishes());
        if(editDishId != null){
            dishService.getDish(editDishId).ifPresent(dish -> model.addAttribute("currentDish", dish));
        }
        return "admin-dishes";
    }

    @GetMapping("/admin")
    public String adminDashboard(Model model){
        long totalDishes = dishService.listAllDishes().size();
        long totalOrders = orderService.getAllOrders().size();
        model.addAttribute("totalDishes", totalDishes);
        model.addAttribute("totalOrders", totalOrders);
        return "admin-dashboard";
    }

    @PostMapping("/admin/dishes")
    public String saveDish(@RequestParam(required = false) Long dishId,
                           @RequestParam String name,
                           @RequestParam String description,
                           @RequestParam double price,
                           @RequestParam String imageUrl,
                           @RequestParam(required = false) boolean available,
                           RedirectAttributes redirectAttributes){
        Dish dish = dishId != null ? dishService.getDish(dishId).orElse(new Dish()) : new Dish();
        dish.setName(name);
        dish.setDescription(description);
        dish.setPrice(price);
        dish.setImageUrl(imageUrl);
        dish.setAvailable(available);
        dishService.saveDish(dish);
        redirectAttributes.addFlashAttribute("message","Dish saved successfully.");
        return "redirect:/admin/dishes";
    }

    @PostMapping("/admin/dishes/delete")
    public String deleteDish(@RequestParam Long dishId, RedirectAttributes redirectAttributes){
        dishService.deleteDish(dishId);
        redirectAttributes.addFlashAttribute("message","Dish removed.");
        return "redirect:/admin/dishes";
    }

    @GetMapping("/admin/orders")
    public String allOrders(Model model){
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin-orders";
    }

    @PostMapping("/admin/orders/cancel")
    public String cancelOrder(@RequestParam Long orderId, RedirectAttributes redirectAttributes){
        orderService.getOrderById(orderId).ifPresent(order -> {
            if(!"Completed".equals(order.getStatus()) && !"Cancelled".equals(order.getStatus())){
                order.cancel();
                orderService.saveOrder(order);
            }
        });
        redirectAttributes.addFlashAttribute("message","Order canceled successfully.");
        return "redirect:/admin/orders";
    }

    @PostMapping("/admin/orders/complete")
    public String completeOrder(@RequestParam Long orderId, RedirectAttributes redirectAttributes){
        orderService.getOrderById(orderId).ifPresent(order -> {
            if(!"Completed".equals(order.getStatus()) && !"Cancelled".equals(order.getStatus())){
                order.complete();
                orderService.saveOrder(order);
            }
        });
        redirectAttributes.addFlashAttribute("message","Order marked as completed.");
        return "redirect:/admin/orders";
    }
}
