
package concurrency;

// Exercise 19: Modify OrnamentalGarden.java to use interrupt().

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Exercise19 {

    static class Count {

        private int count;
        private Random rand = new Random(47);

        public synchronized int increment() {

            int temp = count;

            if (rand.nextBoolean())
                Thread.yield();

            return (count = ++temp);
        }

        public synchronized int value() {
            return count;
        }
    }

    static class Entrance implements Runnable {

        private static Count count = new Count();

        private static List<Entrance> entrances =
                new ArrayList<Entrance>();

        private int number = 0;

        private final int id;

        public Entrance(int id) {
            this.id = id;
            entrances.add(this);
        }

        public void run() {

            while (!Thread.currentThread().isInterrupted()) {

                synchronized (this) {
                    ++number;
                }

                System.out.println(
                        this + " Total: " + count.increment()
                );

                try {
                    TimeUnit.MILLISECONDS.sleep(100);

                } catch (InterruptedException e) {

                    System.out.println("Sleep interrupted");

                    Thread.currentThread().interrupt();
                }
            }

            System.out.println("Stopping " + this);
        }

        public synchronized int getValue() {
            return number;
        }

        public String toString() {
            return "Entrance " + id + ": " + getValue();
        }

        public static int getTotalCount() {
            return count.value();
        }

        public static int sumEntrances() {

            int sum = 0;

            for (Entrance entrance : entrances) {
                sum += entrance.getValue();
            }

            return sum;
        }
    }

    public static void main(String[] args) throws Exception {

        ExecutorService exec =
                Executors.newCachedThreadPool();

        for (int i = 0; i < 5; i++) {
            exec.execute(new Entrance(i));
        }

        TimeUnit.SECONDS.sleep(3);

        exec.shutdownNow();

        if (!exec.awaitTermination(5, TimeUnit.SECONDS)) {
            System.out.println("Some tasks were not terminated!");
            return;
        }

        System.out.println(
                "Total: " + Entrance.getTotalCount()
        );

        System.out.println(
                "Sum of Entrances: " + Entrance.sumEntrances()
        );
    }
}
