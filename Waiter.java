package lab3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public final class Waiter implements Runnable {
    private final BlockingQueue<Order> orders;
    private final AtomicInteger nextOrderId;
    private final int orderCount;

    public Waiter(BlockingQueue<Order> orders, AtomicInteger nextOrderId, int orderCount) {
        this.orders = orders;
        this.nextOrderId = nextOrderId;
        this.orderCount = orderCount;
    }

    @Override
    public void run() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Dish[] menu = Dish.values();

        try {
            for (int i = 0; i < orderCount; i++) {
                Thread.sleep(random.nextInt(200, 601));

                int dishCount = random.nextInt(1, 4);
                List<Dish> dishes = new ArrayList<>();
                for (int j = 0; j < dishCount; j++) {
                    dishes.add(menu[random.nextInt(menu.length)]);
                }

                Order order = new Order(nextOrderId.getAndIncrement(), dishes);
                orders.put(order);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}