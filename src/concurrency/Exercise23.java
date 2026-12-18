package concurrency;

//Exercise 23:   (7) Demonstrate that WaxOMatic.java works successfully when you use
//notify( ) instead of notifyAll( ).

import java.util.concurrent.*;

public class Exercise23 {
    static class Car {
        private boolean waxOn = false;

        public synchronized void waxed() {
            waxOn = true;
            notify();
        }

        public synchronized void buffed() {
            waxOn = false;
            notify();
        }

        public synchronized void waitForWaxing()
                throws InterruptedException {
            while(!waxOn)
                wait();
        }
        public synchronized void waitForBuffing()
                throws InterruptedException {
            while(waxOn)
                wait();
        }
    }

    static class WaxOn implements Runnable {
        private Car car;
        public WaxOn(Car c) {
            car = c;
        }
        public void run() {
            try {
                while (!Thread.interrupted()) {
                    System.out.println("Wax On! ");
                    TimeUnit.MILLISECONDS.sleep(500);
                    car.waxed();
                    car.waitForBuffing();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Wax On interrupted");
            }
            System.out.println("Ending Wax On task");
        }
    }

    static class WaxOff implements Runnable {
        private Car car;
        public WaxOff(Car c) {
            car = c;
        }

        public void run() {
            try {
                while (!Thread.interrupted()) {
                    car.waitForWaxing();
                    System.out.println("Wax Off! ");
                    TimeUnit.MILLISECONDS.sleep(200);
                    car.buffed();
                }
            }catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Wax Off interrupted");
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Car car = new Car();
        ExecutorService exec = Executors.newCachedThreadPool();
        exec.execute(new WaxOff(car));
        exec.execute(new WaxOn(car));
        TimeUnit.SECONDS.sleep(5);
        exec.shutdownNow();
    }
}
