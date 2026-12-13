package lab3;

import java.util.concurrent.BlockingQueue;

public final class Cook implements Runnable {
    private final BlockingQueue<Order> orders;
    private final Order closingSignal;
    private int completedOrders;

    public Cook(BlockingQueue<Order> orders, Order closingSignal) {
        this.orders = orders;
        this.closingSignal = closingSignal;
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
                    Thread.sleep(dish.cookingMillis());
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