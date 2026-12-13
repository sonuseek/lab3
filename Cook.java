package lab3;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Semaphore;

public final class Cook implements Runnable {
    private final BlockingQueue<Order> orders;
    private final Order closingSignal;
    private final Map<Equipment, Semaphore> equipment;

    private int completedOrders;
    private long totalOrderWaitNanos;
    private long maxOrderWaitNanos;
    private long equipmentWaitNanos;
    private long cookingNanos;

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

                long orderWait = System.nanoTime() - order.createdAtNanos();
                System.out.printf("%s started order #%d: %s (%d ms)%n",
                        cookName, order.id(), order.dishes(), order.totalCookingMillis());

                for (Dish dish : order.dishes()) {
                    cookDish(cookName, order.id(), dish);
                }

                totalOrderWaitNanos += orderWait;
                maxOrderWaitNanos = Math.max(maxOrderWaitNanos, orderWait);
                completedOrders++;
                System.out.printf("%s completed order #%d%n", cookName, order.id());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void cookDish(String cookName, int orderId, Dish dish)
            throws InterruptedException {
        Equipment requiredEquipment = dish.equipment();
        Semaphore station = equipment.get(requiredEquipment);

        long waitingStarted = System.nanoTime();
        station.acquire();
        try {
            equipmentWaitNanos += System.nanoTime() - waitingStarted;
            System.out.printf("%s uses %s for %s in order #%d%n",
                    cookName, requiredEquipment, dish.displayName(), orderId);

            long cookingStarted = System.nanoTime();
            Thread.sleep(dish.cookingMillis());
            cookingNanos += System.nanoTime() - cookingStarted;
        } finally {
            System.out.printf("%s releases %s for order #%d%n",
                    cookName, requiredEquipment, orderId);
            station.release();
        }
    }

    public int completedOrders() {
        return completedOrders;
    }

    public long totalOrderWaitNanos() {
        return totalOrderWaitNanos;
    }

    public long maxOrderWaitNanos() {
        return maxOrderWaitNanos;
    }

    public long equipmentWaitNanos() {
        return equipmentWaitNanos;
    }

    public long cookingNanos() {
        return cookingNanos;
    }
}