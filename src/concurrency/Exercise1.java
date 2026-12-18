package concurrency;
//Exercise 1: Implement a Runnable. Inside run( ), print a message, and then call
//yield( ). Repeat this three times, and then return from run( ). Put a startup message in the
//constructor and a shutdown message when the task terminates. Create a number of these
//tasks and drive them using threads.

//Exercise 3: (1) Repeat Exercise 1 using the different types of executors shown in this
//section.

import java.util.concurrent.*;

public class Exercise1
{
    static class MyRunnable implements Runnable {

        MyRunnable() {

            System.out.println("Task started: " + Thread.currentThread().getName());
        }

        @Override
        public void run() {

            for (int i = 1; i <= 3; i++) {

                System.out.println(
                        Thread.currentThread().getName() + " - Message " + i
                );

                Thread.yield();
            }

            System.out.println(
                    "Task completed: " + Thread.currentThread().getName()
            );
        }
    }

    public static void main(String[] args) {
        try (ExecutorService exec = Executors.newCachedThreadPool()) {

            MyRunnable task1 = new MyRunnable();
            MyRunnable task2 = new MyRunnable();
            MyRunnable task3 = new MyRunnable();

//            Thread t1 = new Thread(task1, "Thread-1");
//            Thread t2 = new Thread(task2, "Thread-2");
//            Thread t3 = new Thread(task3, "Thread-3");

//        t1.start();
//        t2.start();
//        t3.start();

            exec.execute(task1);
            exec.execute(task2);
            exec.execute(task3);
            exec.shutdown();
        } catch (Exception e) {
            System.err.println("Error: " + e);
        }
    }
}
