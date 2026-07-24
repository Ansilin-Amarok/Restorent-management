package john.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import john.restaurant.model.Dish;
import john.restaurant.repository.DishRepository;

import java.util.List;
import java.util.Optional;

@Service
public class DishService {

    @Autowired
    private DishRepository dishRepository;

    public List<Dish> listAvailableDishes(){
        return dishRepository.findByAvailableTrueOrderByNameAsc();
    }

    public List<Dish> listAllDishes(){
        return dishRepository.findAll();
    }

    public Optional<Dish> getDish(Long id){
        return dishRepository.findById(id);
    }

    public Dish saveDish(Dish dish){
        return dishRepository.save(dish);
    }

    public void deleteDish(Long id){
        dishRepository.deleteById(id);
    }
}
