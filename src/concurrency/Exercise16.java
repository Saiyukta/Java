
package concurrency;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Exercise16 {

    private final Lock sharedLock = new ReentrantLock();

    private final Lock lockA = new ReentrantLock();
    private final Lock lockB = new ReentrantLock();
    private final Lock lockC = new ReentrantLock();

    private final boolean useSameLock;

    private final AtomicInteger activeMethods = new AtomicInteger(0);
    private final AtomicInteger maxConcurrent = new AtomicInteger(0);

    public Exercise16(boolean useSameLock) {
        this.useSameLock = useSameLock;
    }

    public void methodA() {
        execute("Method A", useSameLock ? sharedLock : lockA);
    }

    public void methodB() {
        execute("Method B", useSameLock ? sharedLock : lockB);
    }

    public void methodC() {
        execute("Method C", useSameLock ? sharedLock : lockC);
    }

    private void execute(String methodName, Lock lock) {

        lock.lock();

        try {
            int active = activeMethods.incrementAndGet();

            maxConcurrent.accumulateAndGet(active, Math::max);

            System.out.println(
                    methodName + " STARTED | Active methods: " + active
            );

            TimeUnit.MILLISECONDS.sleep(1000);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            System.out.println(methodName + " FINISHED");

            activeMethods.decrementAndGet();

            lock.unlock();
        }
    }

    public int getMaxConcurrent() {
        return maxConcurrent.get();
    }

    public static void test(boolean useSameLock)
            throws InterruptedException {

        Exercise16 ex = new Exercise16(useSameLock);

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        CountDownLatch ready = new CountDownLatch(3);
        CountDownLatch start = new CountDownLatch(1);

        executor.execute(() -> {
            ready.countDown();
            try {
                start.await();
                ex.methodA();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        executor.execute(() -> {
            ready.countDown();
            try {
                start.await();
                ex.methodB();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        executor.execute(() -> {
            ready.countDown();
            try {
                start.await();
                ex.methodC();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        ready.await();

        System.out.println("All threads are ready!");
        System.out.println("Starting execution...\n");

        start.countDown();

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println(
                "\nMaximum concurrent methods: "
                        + ex.getMaxConcurrent()
        );
    }

    public static void main(String[] args)
            throws InterruptedException {

        System.out.println("========== SAME LOCK ==========");
        test(true);

        System.out.println("\n========== DIFFERENT LOCKS ==========");
        test(false);
    }
}
