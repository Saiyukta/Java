package concurrency;
// Exercise 27:
// Modify Restaurant.java to use explicit Lock and Condition objects.

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Exercise26 {

    static class Meal {
        private final int orderNum;

        public Meal(int orderNum) {
            this.orderNum = orderNum;
        }

        @Override
        public String toString() {
            return "Meal " + orderNum;
        }
    }

    static class Restaurant {

        private Meal meal;

        private final Lock lock = new ReentrantLock();

        private final Condition mealReady = lock.newCondition();
        private final Condition mealTaken = lock.newCondition();

        private final Chef chef = new Chef(this);
        private final WaitPerson waitPerson = new WaitPerson(this);

        private final ExecutorService exec =
                Executors.newCachedThreadPool();

        public Restaurant() {
            exec.execute(chef);
            exec.execute(waitPerson);
        }

        public void waitForMealToBeTaken() throws InterruptedException {

            lock.lock();

            try {
                while (meal != null) {
                    mealTaken.await();
                }
            } finally {
                lock.unlock();
            }
        }

        public void prepareMeal(Meal newMeal) {

            lock.lock();

            try {
                meal = newMeal;

                System.out.println("Meal prepared: " + meal);

                mealReady.signalAll();

            } finally {
                lock.unlock();
            }
        }

        public Meal takeMeal() throws InterruptedException {

            lock.lock();

            try {
                while (meal == null) {
                    mealReady.await();
                }

                Meal currentMeal = meal;

                meal = null;

                mealTaken.signalAll();

                return currentMeal;

            } finally {
                lock.unlock();
            }
        }

        public void shutdown() {
            exec.shutdownNow();
        }
    }

    static class Chef implements Runnable {

        private final Restaurant restaurant;

        private int count = 0;

        public Chef(Restaurant r) {
            restaurant = r;
        }

        @Override
        public void run() {

            try {

                while (!Thread.currentThread().isInterrupted()) {

                    restaurant.waitForMealToBeTaken();

                    if (++count == 10) {

                        System.out.println("Out of food, closing");

                        restaurant.shutdown();

                        return;
                    }

                    System.out.println("Order up!");

                    restaurant.prepareMeal(new Meal(count));

                    TimeUnit.MILLISECONDS.sleep(100);
                }

            } catch (InterruptedException e) {

                System.out.println("Chef interrupted");

                Thread.currentThread().interrupt();
            }
        }
    }

    static class WaitPerson implements Runnable {

        private final Restaurant restaurant;

        public WaitPerson(Restaurant r) {
            restaurant = r;
        }

        @Override
        public void run() {

            try {

                while (!Thread.currentThread().isInterrupted()) {

                    Meal meal = restaurant.takeMeal();

                    System.out.println("Waitperson got " + meal);
                }

            } catch (InterruptedException e) {

                System.out.println("WaitPerson interrupted");

                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {

        new Restaurant();
    }
}
