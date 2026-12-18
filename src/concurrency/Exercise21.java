package concurrency;

//Exercise 21:   (2) Create two Runnable, one with a run( ) that starts and calls wait( ).
//The second class should capture the reference of the first Runnable object. Its run( )
//should call notifyAll( ) for the first task after some number of seconds have passed so that
//the first task can display a message. Test your classes using an Executor.

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Exercise21 {
static class Task1 implements Runnable {

    @Override
    public synchronized void run() {
        try {
            System.out.println("WaitingTask: Going to wait...");

            wait();

            System.out.println("WaitingTask: I have been notified!");
        } catch (InterruptedException e) {
            System.out.println("WaitingTask: Interrupted!");
            Thread.currentThread().interrupt();
        }
    }
}

static class Task2 implements Runnable {

    private final Task1 task1;

    public Task2(Task1 task) {
        this.task1 = task;
    }

    @Override
    public void run() {
        try {
            TimeUnit.SECONDS.sleep(3);

            synchronized (task1) {
                System.out.println("Task2: Sending notification...");
                task1.notifyAll();
            }

        } catch (InterruptedException e) {
            System.out.println("Task2: Interrupted!");
            Thread.currentThread().interrupt();
        }
    }
}

    public static void main(String[] args) {

        ExecutorService exec = Executors.newCachedThreadPool();

        Task1 task = new Task1();

        exec.execute(task);
        exec.execute(new Task2(task));

        exec.shutdown();
    }
}
