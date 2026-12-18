package concurrency;

//Exercise 14:   (4) Demonstrate that java.util.Timer scales to large numbers by creating
//a program that generates many Timer objects that perform some simple task when the
//timeout completes.

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicInteger;

public class Exercise14 {

    public static void main(String[] args) {
        int numberOfTimers = 10000;

        AtomicInteger completedTasks = new AtomicInteger(0);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < numberOfTimers; i++) {
            final int timerNumber = i + 1;

            Timer timer = new Timer();

            timer.schedule(new TimerTask() {

                @Override
                public void run() {
                    int completed = completedTasks.incrementAndGet();

                    if(completed % 1000 == 0 || completed == numberOfTimers) {
                        System.out.println(
                                "Completed tasks: " + completed
                        );
                    }

                    cancel();
                }
            }, 2000);
        }

        System.out.println(
                "Created " + numberOfTimers + " Timer objects."
        );

        System.out.println(
                "Creation time: " +
                        (System.currentTimeMillis() - startTime) +
                        " ms"
        );


    }
}
