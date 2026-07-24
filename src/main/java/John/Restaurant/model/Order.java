package john.restaurant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<OrderItem> items = new HashSet<>();

    private double total;

    private String status;

    private LocalDateTime createdAt;

    public Order() {
        this.status = "Placed";
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Set<OrderItem> getItems() { return items; }
    public void setItems(Set<OrderItem> items) {
        this.items = items;
        calculateTotal();
    }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void addItem(OrderItem item) {
        if (item != null && item.getDish() != null && item.getDish().isAvailable()) {
            item.setOrder(this);
            this.items.add(item);
            this.total += item.getSubTotal();
        }
    }

    public void recalculateTotal() {
        calculateTotal();
    }

    public void cancel() {
        this.status = "Cancelled";
    }

    public void complete() {
        this.status = "Completed";
    }

    private void calculateTotal() {
        this.total = this.items.stream().mapToDouble(OrderItem::getSubTotal).sum();
    }
}
