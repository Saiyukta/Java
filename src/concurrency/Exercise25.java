package concurrency;

import java.util.concurrent.*;

//Exercise 25:   (1) In the Chef class in Restaurant.java, return from run( ) after
//calling shutdownNow( ) and observe the difference in behavior.

//Exercise 26:   (8) Add a BusBoy class to Restaurant.java. After the meal is delivered,
//the WaitPerson should notify the BusBoy to clean up.

public class Exercise25 {

    static class BusBoy implements Runnable {

        private boolean cleanupNeeded = false;

        public synchronized void requestCleanup() throws InterruptedException {

            cleanupNeeded = true;
            notifyAll();
            while (cleanupNeeded) {
                wait();
            }
        }

        @Override
        public void run() {
            try {
                while (!Thread.interrupted()) {
                    synchronized (this) {
                        while (!cleanupNeeded) {
                            wait();
                        }
                    }

                    System.out.println("BusBoy is cleaning");

                    Thread.sleep(100);

                    synchronized (this) {
                        cleanupNeeded = false;
                        notifyAll();
                    }
                }
            } catch (InterruptedException e) {
                System.out.println("BusBoy cleanup interrupted");
            }
        }
    }

    static class Meal {
        private final int orderNum;

        public Meal (int orderNum) {
            this.orderNum = orderNum;
        }

        public String toString() {
            return "Meal " + orderNum;
        }
    }

    static class WaitPerson implements Runnable {
        private Restaurant restaurant;

        public WaitPerson(Restaurant restaurant) {
           this.restaurant = restaurant;
        }

        public void run() {
            try {
                while (!Thread.interrupted()) {
                    synchronized (this) {
                        while (restaurant.meal == null)
                            wait();
                    }
                        System.out.println("Waitperson got " + restaurant.meal);

                    synchronized (restaurant.chef) {
                        restaurant.meal = null;
                        restaurant.chef.notifyAll();
                    }
                    restaurant.busBoy.requestCleanup();
                    }
                } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class Chef implements Runnable {
        private Restaurant restaurant;
        private int count = 0;
        public Chef(Restaurant r) { restaurant = r; }
        public void run() {
            try {
                while(!Thread.interrupted()) {
                    synchronized(this) {
                        while(restaurant.meal != null)
                            wait(); // ... for the meal to be taken
                    }
                    if(++count == 10) {
                        System.out.println("Out of food, closing");
                        restaurant.exec.shutdownNow();
                        return;
                    }
                    System.out.println("Order up! ");
                    synchronized(restaurant.waitPerson) {
                        restaurant.meal = new Meal(count);
                        restaurant.waitPerson.notifyAll();
                    }
                    TimeUnit.MILLISECONDS.sleep(100);
                }
            } catch(InterruptedException e) {
                System.out.println("Chef interrupted");
            }
        }
    }

    public static class Restaurant {
        Meal meal;
        Chef chef = new Chef(this);
        ExecutorService exec = Executors.newCachedThreadPool();
        WaitPerson waitPerson = new WaitPerson(this);
        BusBoy busBoy = new BusBoy();

        public Restaurant() {
            exec.execute(chef);
            exec.execute(waitPerson);
            exec.execute(busBoy);
        }
        }

    public static void main(String[] args) {
        new Restaurant();
    }
}
