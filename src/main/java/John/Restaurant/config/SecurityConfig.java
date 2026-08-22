package john.restaurant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import john.restaurant.model.User;
import john.restaurant.repository.UserRepository;
import john.restaurant.service.UserService;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.boot.CommandLineRunner;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository){
        return username -> {
            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            return new org.springframework.security.core.userdetails.User(
                    user.getEmail(),
                    user.getPassword(),
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
            );
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http.csrf().disable();
        http.headers().frameOptions().sameOrigin();
        http.authorizeHttpRequests()
                .requestMatchers("/register", "/", "/login", "/forgot-password", "/menu", "/h2-console/**", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/delivery/**").hasRole("DELIVERY")
                .requestMatchers("/orders", "/order/**").authenticated()
                .anyRequest().authenticated();

        http.formLogin(form -> form
                .loginPage("/login")
                .permitAll()
                .successHandler((request, response, authentication) -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
                    boolean isDelivery = authentication.getAuthorities().stream()
                            .anyMatch(authority -> authority.getAuthority().equals("ROLE_DELIVERY"));

                    if (isAdmin) {
                        response.sendRedirect(request.getContextPath() + "/admin");
                    } else if (isDelivery) {
                        response.sendRedirect(request.getContextPath() + "/delivery/dashboard");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/");
                    }
                }));

        http.logout(logout -> logout.permitAll());

        return http.build();
    }

    @Bean
    public CommandLineRunner createDefaultAdmin(UserService userService){
        return args -> {
            try{
                if(userService.findByEmail("admin@local").isEmpty()){
                    User admin = new User();
                    admin.setName("Administrator");
                    admin.setEmail("admin@local");
                    admin.setPassword("adminpass");
                    admin.setRole(john.restaurant.model.Role.ADMIN);
                    userService.registerNewUser(admin);
                }
                
                if(userService.findByEmail("delivery@local").isEmpty()){
                    User delivery = new User();
                    delivery.setName("Delivery Person");
                    delivery.setEmail("delivery@local");
                    delivery.setPassword("deliverypass");
                    delivery.setRole(john.restaurant.model.Role.DELIVERY);
                    userService.registerNewUser(delivery);
                }
            }catch(Exception ignored){}
        };
    }
}
