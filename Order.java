package lab3;

import java.util.List;

public final class Order {
    private final int id;
    private final List<Dish> dishes;
    private final long createdAtNanos;

    public Order(int id, List<Dish> dishes) {
        this.id = id;
        this.dishes = List.copyOf(dishes);
        this.createdAtNanos = System.nanoTime();
    }

    public int id() {
        return id;
    }

    public List<Dish> dishes() {
        return dishes;
    }

    public long createdAtNanos() {
        return createdAtNanos;
    }

    public int totalCookingMillis() {
        int total = 0;
        for (Dish dish : dishes) {
            total += dish.cookingMillis();
        }
        return total;
    }
}