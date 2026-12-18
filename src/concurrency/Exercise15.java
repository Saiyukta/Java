package concurrency;

//Exercise 15:   (1) Create a class with three methods containing critical sections that all
//synchronize on the same object. Create multiple tasks to demonstrate that only one of these
//methods can run at a time. Now modify the methods so that each one synchronizes on a
//different object and show that all three methods can be running at once.

//Exercise 16:   (1) Modify Exercise 15 to use explicit Lock objects.
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Exercise15 {
    private final Object sharedLock = new Object();

    private final Object lockA = new Object();
    private final Object lockB = new Object();
    private final Object lockC = new Object();

    private final boolean useSameLock;

    private final AtomicInteger activeMethods = new AtomicInteger(0);

    private final AtomicInteger maxConcurrent =
            new AtomicInteger(0);

    public Exercise15(boolean useSameLock) {
        this.useSameLock = useSameLock;
    }

    public void methodA() {

        execute("Method A",  (useSameLock ? sharedLock : lockA));
    }

    public void methodB() {

        execute("Method B", (useSameLock ? sharedLock : lockB));
    }

    public void methodC() {

        execute("Method C", (useSameLock ? sharedLock : lockC));
    }

    private void execute(String methodName, Object lock) {
        synchronized (lock) {
            int active = activeMethods.incrementAndGet();

            maxConcurrent.accumulateAndGet(
                    active, Math::max
            );

            System.out.println(
                    methodName + " STARTED | Active methods: " + active
            );

            try{
                TimeUnit.MILLISECONDS.sleep(1000);
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }finally {
                System.out.println(
                        methodName + " FINISHED"
                );

                activeMethods.decrementAndGet();
            }
        }
    }

    public int getMaxConcurrent() {
        return maxConcurrent.get();
    }

    public static void test(boolean useSameLock)
        throws InterruptedException {
        Exercise15 ex = new Exercise15(useSameLock);

        ExecutorService executor = Executors.newFixedThreadPool(3);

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

        if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
            executor.shutdownNow();
            System.out.println("Tasks did not finish within 10 seconds.");
            return;
        }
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
