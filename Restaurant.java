package lab3;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Restaurant {
    public static void main(String[] args) throws InterruptedException {
        int waiterCount = 2;
        int cookCount = 2;
        int ordersPerWaiter = 3;
        int queueCapacity = 2;

        BlockingQueue<Order> orders = new ArrayBlockingQueue<>(queueCapacity);
        AtomicInteger nextOrderId = new AtomicInteger(1);
        Order closingSignal = new Order(0, List.of());

        Map<Equipment, Semaphore> equipment = new EnumMap<>(Equipment.class);
        equipment.put(Equipment.PREP_TABLE, new Semaphore(2, true));
        equipment.put(Equipment.STOVE, new Semaphore(1, true));
        equipment.put(Equipment.OVEN, new Semaphore(1, true));

        Cook[] cooks = new Cook[cookCount];
        Thread[] cookThreads = new Thread[cookCount];
        for (int i = 0; i < cookCount; i++) {
            cooks[i] = new Cook(orders, closingSignal, equipment);
            cookThreads[i] = new Thread(cooks[i], "Cook-" + (i + 1));
            cookThreads[i].start();
        }

        Thread[] waiters = new Thread[waiterCount];
        for (int i = 0; i < waiterCount; i++) {
            Waiter waiter = new Waiter(orders, nextOrderId, ordersPerWaiter);
            waiters[i] = new Thread(waiter, "Waiter-" + (i + 1));
            waiters[i].start();
        }

        for (Thread waiter : waiters) {
            waiter.join();
        }

        System.out.println("Restaurant closed for new orders.");

        for (int i = 0; i < cookCount; i++) {
            orders.put(closingSignal);
        }

        int completedOrders = 0;
        for (int i = 0; i < cookCount; i++) {
            cookThreads[i].join();
            completedOrders += cooks[i].completedOrders();
        }

        System.out.printf("Orders completed: %d%n", completedOrders);
    }
}