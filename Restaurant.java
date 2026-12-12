package lab3;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Restaurant {
    public static void main(String[] args) throws InterruptedException {
        int waiterCount = 2;
        int ordersPerWaiter = 3;
        int queueCapacity = 2;

        BlockingQueue<Order> orders = new ArrayBlockingQueue<>(queueCapacity);
        AtomicInteger nextOrderId = new AtomicInteger(1);
        Thread[] waiters = new Thread[waiterCount];

        for (int i = 0; i < waiterCount; i++) {
            Waiter waiter = new Waiter(orders, nextOrderId, ordersPerWaiter);
            waiters[i] = new Thread(waiter, "Waiter-" + (i + 1));
            waiters[i].start();
        }

        int expectedOrders = waiterCount * ordersPerWaiter;
        for (int i = 0; i < expectedOrders; i++) {
            Order order = orders.take();
            System.out.printf("Order #%d: %s (%d ms)%n",
                    order.id(), order.dishes(), order.totalCookingMillis());
        }

        for (Thread waiter : waiters) {
            waiter.join();
        }

        System.out.printf("Orders received: %d%n", expectedOrders);
    }
}