package John.Restaurant.service;

import John.Restaurant.model.Restaurant;
import John.Restaurant.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    public Optional<Restaurant> getPrimaryRestaurant(){
        return restaurantRepository.findTopByOrderByIdAsc();
    }
}
