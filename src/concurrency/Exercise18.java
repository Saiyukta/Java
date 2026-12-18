package concurrency;

//Exercise 18:   (2) Create a non-task class with a method that calls sleep( ) for a long
//interval. Create a task that calls the method in the non-task class. In main( ), start the task,
//then call interrupt( ) to terminate it. Make sure that the task shuts down safely.

import java.util.concurrent.*;

public class Exercise18 {

     static class NonTask {
        public void pause(){
            try {
                System.out.println("NonTask method started...");
                Thread.sleep(10000);
                System.out.println("NonTask method finished...");
            } catch (InterruptedException e) {
                System.out.println("NonTask was interrupted.");
                Thread.currentThread().interrupt();
            }
        }
    }

    static class Task1 implements Runnable {

         private final NonTask nonTask = new NonTask();
         private final CountDownLatch started = new CountDownLatch(1);

        @Override
        public void run() {
            System.out.println("Task1 method started...");
            started.countDown();

            try {
                nonTask.pause();

                if (Thread.currentThread().isInterrupted()) {
                    System.out.println("Task1 shutting down safely...");
                    return;
                }

                System.out.println("Task1 method finished...");

            } finally {
                System.out.println("Task1 terminated.");
            }
        }

        public void awaitStart() throws InterruptedException {
            started.await();
        }
        }

        public static void main(String[] args) throws InterruptedException {
            ExecutorService executor =
                    Executors.newSingleThreadExecutor();

            Task1 task1 = new Task1();

            Future<?> future = executor.submit(task1);

            task1.awaitStart();

            System.out.println("Main: Interrupting Task1...");

            future.cancel(true);

            executor.shutdown();

            if (!executor.awaitTermination(3, TimeUnit.SECONDS)){
                executor.shutdownNow();
            }
            System.out.println("Main: Program finished.");
        }

    }



