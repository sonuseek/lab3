package lab3;
import java.util.List;

public class Restaurant {
    public static void main(String[] args) {
        Order order = new Order(1, List.of(Dish.SOUP, Dish.PIZZA));

        System.out.printf("Order #%d%n", order.id());
        for (Dish dish : order.dishes()) {
            System.out.printf("- %s (%s, %d ms)%n",
                    dish.displayName(), dish.equipment(), dish.cookingMillis());
        }
        System.out.printf("Total cooking time: %d ms%n", order.totalCookingMillis());
    }
}