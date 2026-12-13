package lab3;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Restaurant {
    private static final int MAX_STAFF_PER_ROLE = 100;
    private static final int ORDERS_PER_WAITER = 3;
    private static final int QUEUE_CAPACITY = 2;

    public static void main(String[] args) throws InterruptedException {
        int waiterCount;
        int cookCount;

        try (Scanner input = new Scanner(System.in)) {
            waiterCount = readStaffCount(input, "Waiters");
            if (waiterCount == 0) {
                return;
            }

            cookCount = readStaffCount(input, "Cooks");
            if (cookCount == 0) {
                return;
            }
        }

        BlockingQueue<Order> orders = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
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
        }

        Thread[] waiterThreads = new Thread[waiterCount];
        for (int i = 0; i < waiterCount; i++) {
            Waiter waiter = new Waiter(orders, nextOrderId, ORDERS_PER_WAITER);
            waiterThreads[i] = new Thread(waiter, "Waiter-" + (i + 1));
        }

        long simulationStarted = System.nanoTime();
        for (Thread cook : cookThreads) {
            cook.start();
        }
        for (Thread waiter : waiterThreads) {
            waiter.start();
        }
        for (Thread waiter : waiterThreads) {
            waiter.join();
        }

        System.out.println("Restaurant closed for new orders.");
        for (int i = 0; i < cookCount; i++) {
            orders.put(closingSignal);
        }
        for (Thread cook : cookThreads) {
            cook.join();
        }

        long simulationNanos = System.nanoTime() - simulationStarted;
        printReport(cooks, simulationNanos);
    }

    private static int readStaffCount(Scanner input, String role) {
        while (true) {
            System.out.printf("%s (1-%d): ", role, MAX_STAFF_PER_ROLE);
            if (!input.hasNext()) {
                return 0;
            }

            if (input.hasNextInt()) {
                int count = input.nextInt();
                if (count >= 1 && count <= MAX_STAFF_PER_ROLE) {
                    return count;
                }
            } else {
                input.next();
            }

            System.out.printf("Enter a whole number from 1 to %d.%n", MAX_STAFF_PER_ROLE);
        }
    }

    private static void printReport(Cook[] cooks, long simulationNanos) {
        int completedOrders = 0;
        long totalOrderWait = 0;
        long maxOrderWait = 0;

        for (Cook cook : cooks) {
            completedOrders += cook.completedOrders();
            totalOrderWait += cook.totalOrderWaitNanos();
            maxOrderWait = Math.max(maxOrderWait, cook.maxOrderWaitNanos());
        }

        double averageWaitMillis = completedOrders == 0
                ? 0
                : toMillis(totalOrderWait) / completedOrders;

        System.out.println("\n--- Restaurant report ---");
        System.out.printf("Orders completed: %d%n", completedOrders);
        System.out.printf("Simulation time: %.1f ms%n", toMillis(simulationNanos));
        System.out.printf("Average order wait: %.1f ms%n", averageWaitMillis);
        System.out.printf("Maximum order wait: %.1f ms%n", toMillis(maxOrderWait));

        for (int i = 0; i < cooks.length; i++) {
            Cook cook = cooks[i];
            double utilization = 100.0 * cook.cookingNanos() / simulationNanos;
            System.out.printf(
                    "Cook-%d: %d orders, cooking %.1f ms, equipment wait %.1f ms, load %.1f%%%n",
                    i + 1, cook.completedOrders(), toMillis(cook.cookingNanos()),
                    toMillis(cook.equipmentWaitNanos()), utilization
            );
        }
    }

    private static double toMillis(long nanos) {
        return nanos / 1_000_000.0;
    }
}