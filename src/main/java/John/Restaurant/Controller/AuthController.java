package john.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import john.restaurant.model.User;
import john.restaurant.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(){
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String handleForgotPassword(@RequestParam String email,
                                       @RequestParam String password,
                                       @RequestParam String confirm,
                                       Model model,
                                       RedirectAttributes redirectAttributes){
        logger.info("Forgot-password request for email={}", email);
        if(!password.equals(confirm)){
            model.addAttribute("error","Passwords do not match.");
            return "forgot-password";
        }
        try{
            userService.resetPassword(email, password);
            logger.info("Password reset successful for email={}", email);
        }catch(Exception e){
            logger.warn("Failed to reset password for email={}. err={}", email, e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "forgot-password";
        }
        redirectAttributes.addFlashAttribute("message","Password updated successfully. Please login.");
        return "redirect:/login";
    }

    @PostMapping("/register")
    public String handleRegister(@RequestParam String name,
                                 @RequestParam String email,
                                 @RequestParam String password,
                                 @RequestParam String confirm,
                                 RedirectAttributes redirectAttributes,
                                 Model model){
        if(!password.equals(confirm)){
            model.addAttribute("error","Passwords do not match");
            return "Register";
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        try{
            userService.registerNewUser(user);
        }catch(Exception e){
            model.addAttribute("error", e.getMessage());
            return "Register";
        }

        redirectAttributes.addFlashAttribute("message","Registration successful. Please login.");
        return "redirect:/login";
    }
}
