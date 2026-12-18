package concurrency;
//Exercise 7:(2) Experiment with different sleep times in Daemons.java to see what
//happens.

import java.util.concurrent.*;

public class Exercise7 {
    public static class SimpleDaemons implements Runnable {
        public void run() {
            try {
                while(true) {
                    TimeUnit.MILLISECONDS.sleep(800);
                    System.out.println(Thread.currentThread() + " " + this);
                }
            } catch(InterruptedException e) {
                System.out.println("sleep() interrupted");
            }
        }
    }

    public static void main(String[] args) throws Exception {
        for(int i = 0; i < 10; i++) {
            Thread daemon = new Thread(new SimpleDaemons());
            daemon.setDaemon(true);
            daemon.start();
        }
        System.out.println("All daemons started");
        TimeUnit.MILLISECONDS.sleep(800);
    }
}
