package john.restaurant.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Cart {

    private List<CartItem> items = new ArrayList<>();

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public void add(Dish dish, int quantity) {
        if (dish == null || quantity < 1) {
            return;
        }
        for (CartItem item : items) {
            if (item.getDish().getId().equals(dish.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new CartItem(dish, quantity));
    }

    public void remove(Long dishId) {
        if (dishId == null) {
            return;
        }
        Iterator<CartItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item.getDish().getId().equals(dishId)) {
                iterator.remove();
                return;
            }
        }
    }

    public double getTotal() {
        return items.stream().mapToDouble(CartItem::getSubTotal).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
