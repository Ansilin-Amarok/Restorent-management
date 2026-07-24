package john.restaurant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import john.restaurant.model.Dish;
import john.restaurant.model.Restaurant;
import john.restaurant.repository.DishRepository;
import john.restaurant.repository.RestaurantRepository;

import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
public class RestaurantApplication {

	public static void main(String[] args) {
		// System.getProperties().put("server.port", 8080);
		SpringApplication.run(RestaurantApplication.class, args);
	}

	@Bean
	public CommandLineRunner seedRestaurant(RestaurantRepository restaurantRepository, DishRepository dishRepository){
		return args -> {
			if(restaurantRepository.findTopByOrderByIdAsc().isEmpty()){
				Restaurant r = new Restaurant();
				r.setName("FOODUNO");
				r.setDescription("Delicious food delivered fast.");
				r.setAddress("123 Main St, YourCity");
				r.setPhone("+1-555-0123");
				r.setLogoImage("/Images/111.jpg");
				restaurantRepository.save(r);
			}

			if(dishRepository.count() == 0){
				dishRepository.save(new Dish("Signature Breakfast", "Eggs, toast, fruit, and fresh juice.", 10.99, "/Images/Tiffon.jpeg", true));
				dishRepository.save(new Dish("Spicy Lunch Bowl", "Rice, vegetables, grilled chicken, and house sauce.", 12.99, "/Images/Lunch.jpeg", true));
				dishRepository.save(new Dish("Dinner Platter", "Steak or fish, salad, and seasoned potatoes.", 15.99, "/Images/Dinner.jpeg", true));
			}
		};
	}

}
