package concurrency;
//Exercise 6:   (2) Create a task that sleeps for a random amount of time between 1 and 10
//seconds, then displays its sleep time and exits. Create and run a quantity (given on the
//command line) of these tasks.
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.*;

public class Exercise6 {

    static class SleepingTask implements Runnable {

        private final int sleepTime;

        public SleepingTask() {
            Random random = new Random();
            sleepTime = random.nextInt(10) + 1;
        }

        @Override
        public void run() {

            try {
                System.out.println(
                        Thread.currentThread().getName()
                                + " sleeping for " + sleepTime + " seconds"
                );

                TimeUnit.SECONDS.sleep(sleepTime);

                System.out.println(
                        Thread.currentThread().getName()
                                + " finished sleeping after "
                                + sleepTime + " seconds"
                );

            } catch (InterruptedException e) {

                System.out.println("Task interrupted");

                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter the number of tasks: ");
        int numberOfTasks = sc.nextInt();

        ExecutorService exec = Executors.newCachedThreadPool();

        try {
            for (int i = 0; i < numberOfTasks; i++) {
                exec.execute(new SleepingTask());
            }
        } finally {
            exec.shutdown();
            sc.close();
        }
    }
}
