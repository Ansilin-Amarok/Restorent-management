package john.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import john.restaurant.model.Order;
import john.restaurant.model.User;
import john.restaurant.service.DeliveryService;
import john.restaurant.service.OrderService;

@Controller
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private OrderService orderService;

    @GetMapping("/delivery/dashboard")
    public String deliveryDashboard(HttpSession session, Model model) {
        User deliveryPerson = (User) session.getAttribute("user");
        if (deliveryPerson == null || !"DELIVERY".equals(deliveryPerson.getRole().toString())) {
            return "redirect:/login";
        }

        model.addAttribute("assignedOrders", deliveryService.getDeliveryOrders(deliveryPerson));
        model.addAttribute("deliveryPersonName", deliveryPerson.getName());
        return "delivery-dashboard";
    }

    @GetMapping("/delivery/track")
    public String trackOrder(@RequestParam Long orderId, HttpSession session, Model model) {
        User deliveryPerson = (User) session.getAttribute("user");
        if (deliveryPerson == null || !"DELIVERY".equals(deliveryPerson.getRole().toString())) {
            return "redirect:/login";
        }

        Order order = orderService.getOrderById(orderId).orElse(null);
        if (order == null || !order.getDeliveryPerson().getId().equals(deliveryPerson.getId())) {
            return "redirect:/delivery/dashboard";
        }

        model.addAttribute("order", order);
        model.addAttribute("trackingStatus", deliveryService.getTrackingStatus(order));
        return "delivery-track";
    }

    @PostMapping("/delivery/update-status")
    public String updateDeliveryStatus(@RequestParam Long orderId,
                                       @RequestParam String status,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        User deliveryPerson = (User) session.getAttribute("user");
        if (deliveryPerson == null || !"DELIVERY".equals(deliveryPerson.getRole().toString())) {
            return "redirect:/login";
        }

        Order order = orderService.getOrderById(orderId).orElse(null);
        if (order != null && order.getDeliveryPerson().getId().equals(deliveryPerson.getId())) {
            deliveryService.updateDeliveryStatus(orderId, status);
            redirectAttributes.addFlashAttribute("message", "Delivery status updated to: " + status);
        }

        return "redirect:/delivery/track?orderId=" + orderId;
    }

    @GetMapping("/admin/assign-delivery")
    public String assignDeliveryPage(Model model) {
        model.addAttribute("unassignedOrders", deliveryService.getUnassignedOrders());
        model.addAttribute("deliveryPersons", deliveryService.getAllDeliveryPersons());
        return "admin-assign-delivery";
    }

    @PostMapping("/admin/assign-delivery")
    public String assignDelivery(@RequestParam Long orderId,
                                 @RequestParam Long deliveryPersonId,
                                 RedirectAttributes redirectAttributes) {
        Order assignedOrder = deliveryService.assignOrderToDelivery(orderId, deliveryPersonId);
        if (assignedOrder != null) {
            redirectAttributes.addFlashAttribute("message", "Order assigned to delivery person successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to assign order");
        }
        return "redirect:/admin/assign-delivery";
    }
}
