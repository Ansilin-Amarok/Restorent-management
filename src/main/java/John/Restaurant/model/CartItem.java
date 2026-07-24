package John.Restaurant.model;

public class CartItem {

    private Dish dish;
    private int quantity;

    public CartItem() {}

    public CartItem(Dish dish, int quantity) {
        this.dish = dish;
        this.quantity = Math.max(quantity, 1);
    }

    public Dish getDish() {
        return dish;
    }

    public void setDish(Dish dish) {
        this.dish = dish;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(quantity, 1);
    }

    public double getSubTotal() {
        return dish != null ? dish.getPrice() * quantity : 0;
    }
}
