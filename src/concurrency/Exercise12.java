package concurrency;
//Exercise 12:   (3) Repair AtomicityTest.java using the synchronized keyword. Can
//you demonstrate that it is now correct?

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Exercise12 {
    public static class AtomicityTest implements Runnable {
        private int i = 0;

        public synchronized int getValue()
        {
            return i;
        }

        private synchronized void evenIncrement()
        {
            i++;
            i++;
        }

        public void run() {
            while(true)
                evenIncrement();
        }
    }

    public static void main(String[] args) {
        ExecutorService exec = Executors.newFixedThreadPool(3);

        AtomicityTest at = new AtomicityTest();

        exec.execute(at);

        while(true) {
            int val = at.getValue();
            if(val % 26 != 0) {
                System.out.println(val);
                System.exit(0);
            }
        }
    }
}
