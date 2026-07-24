package john.restaurant.controller;

import jakarta.servlet.http.HttpSession;
import john.restaurant.model.Cart;
import john.restaurant.repository.UserRepository;

import john.restaurant.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;


@Controller
public class HomeController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RestaurantService restaurantService;

    @ModelAttribute
    public void addUserAttributes(Model model, Authentication authentication, HttpSession session){
        if(authentication != null && authentication.isAuthenticated()){
            String email = authentication.getName();
            userRepository.findByEmail(email).ifPresent(u -> {
                model.addAttribute("currentUserName", u.getName());
                model.addAttribute("currentUserRole", u.getRole().name());
            });
        }
        Cart cart = (Cart) session.getAttribute("cart");
        model.addAttribute("cartSize", cart == null ? 0 : cart.getItems().size());
        restaurantService.getPrimaryRestaurant().ifPresent(r -> {
            model.addAttribute("restaurant", r);
        });
    }

    @GetMapping("/")
    public String home(Model model){
        return "home";
    } 
    @GetMapping("/login")
    public String login(Model model){
        return "login";
    }
     @GetMapping("/register")
    public String Register(Model model){
        return "register";
    }
    @GetMapping("/db-console")
    public String dbConsole(Model model){
        return "db-console";
    }
    
}
