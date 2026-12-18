package concurrency;
//Exercise 10:   (4) Modify Exercise 5 following the example of the ThreadMethod class,
//so that runTask( ) takes an argument of the number of Fibonacci numbers to sum, and each
//time you call runTask( ) it returns the Future produced by the call to submit( ).

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.*;

public class Exercise10 {
    static class Fibonacci {
        private int x = 0;
        private int y = 1;

        public int next() {
            int result = y;
            y = x + y;
            x = result;
            return result;
        }
    }

    public static class ThreadMethod implements Iterable<Integer>, Callable<Integer> {
        private final int n;

        public ThreadMethod(int count) {
            if (count < 0) {
                throw new IllegalArgumentException("Count cannot be negative");
            }
            n = count;
        }

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<>() {
                final Fibonacci fibonacci = new Fibonacci();
                private int remaining = n;

                @Override
                public boolean hasNext() {

                    return remaining > 0;
                }

                @Override
                public Integer next() {

                    if(!hasNext()){
                        throw new NoSuchElementException();
                    }

                    remaining--;
                    return fibonacci.next();
                }

                @Override
                public void remove() {

                    throw new UnsupportedOperationException();
                }


            };
        }

        @Override
        public Integer call() {
            System.out.println(
                    "Task started: " +
                            Thread.currentThread().getName()
            );

            int sum = 0;

            for (int i : this) {

                System.out.println(
                        Thread.currentThread().getName() +
                                " - Fibonacci: " + i
                );

                sum += i;
            }

            System.out.println(
                    "Task completed: " +
                            Thread.currentThread().getName()
            );

            return sum;

        }
    }

    public static Future<Integer> runTask(
            ExecutorService executor, int count) {

        ThreadMethod task = new ThreadMethod(count);

        return executor.submit(task);
    }

    public static void main(String[] args)
            throws ExecutionException, InterruptedException {

        try (ExecutorService executor =
                     Executors.newFixedThreadPool(
                             Runtime.getRuntime().availableProcessors())) {

            Future<Integer> futureA = runTask(executor, 10);
            Future<Integer> futureB = runTask(executor, 5);
            Future<Integer> futureC = runTask(executor, 7);

            System.out.println("Sum A: " + futureA.get());
            System.out.println("Sum B: " + futureB.get());
            System.out.println("Sum C: " + futureC.get());

        }
    }
}
