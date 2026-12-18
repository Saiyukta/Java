package concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Exercise9 implements Runnable {

    private int countDown = 5;
    private volatile double d;

    @Override
    public String toString() {
        return Thread.currentThread() + ": " + countDown;
    }

    @Override
    public void run() {

        while (true) {

            for (int i = 1; i < 100000; i++) {

                d += (Math.PI + Math.E) / (double) i;

                if (i % 1000 == 0) {
                    Thread.yield();
                }
            }

            System.out.println(this);

            if (--countDown == 0) {
                return;
            }
        }
    }

    static class PriorityThreadFactory implements ThreadFactory {

        private final int priority;
        private final AtomicInteger threadNumber =
                new AtomicInteger(1);

        public PriorityThreadFactory(int priority) {
            this.priority = priority;
        }

        @Override
        public Thread newThread(Runnable r) {

            Thread thread = new Thread(
                    r,
                    "Priority-Thread-" + threadNumber.getAndIncrement()
            );

            thread.setPriority(priority);

            return thread;
        }
    }

    public static void main(String[] args) {

        ExecutorService lowPriorityExec =
                Executors.newCachedThreadPool(
                        new PriorityThreadFactory(Thread.MIN_PRIORITY)
                );

        ExecutorService highPriorityExec =
                Executors.newCachedThreadPool(
                        new PriorityThreadFactory(Thread.MAX_PRIORITY)
                );

        try {

            for (int i = 0; i < 5; i++) {
                lowPriorityExec.execute(new Exercise9());
            }

            highPriorityExec.execute(new Exercise9());

        } finally {

            lowPriorityExec.shutdown();
            highPriorityExec.shutdown();
        }
    }
}
