package lab3;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Semaphore;

public final class Cook implements Runnable {
    private final BlockingQueue<Order> orders;
    private final Order closingSignal;
    private final Map<Equipment, Semaphore> equipment;
    private int completedOrders;

    public Cook(BlockingQueue<Order> orders, Order closingSignal,
                Map<Equipment, Semaphore> equipment) {
        this.orders = orders;
        this.closingSignal = closingSignal;
        this.equipment = equipment;
    }

    @Override
    public void run() {
        String cookName = Thread.currentThread().getName();

        try {
            while (true) {
                Order order = orders.take();
                if (order == closingSignal) {
                    return;
                }

                System.out.printf("%s started order #%d: %s (%d ms)%n",
                        cookName, order.id(), order.dishes(), order.totalCookingMillis());

                for (Dish dish : order.dishes()) {
                    Equipment requiredEquipment = dish.equipment();
                    Semaphore station = equipment.get(requiredEquipment);

                    station.acquire();
                    try {
                        System.out.printf("%s uses %s for %s in order #%d%n",
                                cookName, requiredEquipment, dish.displayName(), order.id());
                        Thread.sleep(dish.cookingMillis());
                    } finally {
                        System.out.printf("%s releases %s for order #%d%n",
                                cookName, requiredEquipment, order.id());
                        station.release();
                    }
                }

                completedOrders++;
                System.out.printf("%s completed order #%d%n", cookName, order.id());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int completedOrders() {
        return completedOrders;
    }
}