package john.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import john.restaurant.model.Restaurant;
import john.restaurant.repository.RestaurantRepository;

import java.util.Optional;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    public Optional<Restaurant> getPrimaryRestaurant(){
        return restaurantRepository.findTopByOrderByIdAsc();
    }
}
