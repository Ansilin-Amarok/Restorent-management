package john.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import john.restaurant.model.Role;
import john.restaurant.model.User;
import john.restaurant.repository.UserRepository;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Optional<User> findByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public User registerNewUser(User user){
        if(user.getEmail() == null) throw new IllegalArgumentException("Email required");
        if(userRepository.findByEmail(user.getEmail()).isPresent()){
            throw new IllegalStateException("Email already registered");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if(user.getRole() == null) user.setRole(Role.USER);
        return userRepository.save(user);
    }

    public User resetPassword(String email, String newPassword){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No account found for that email."));
        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }
}
