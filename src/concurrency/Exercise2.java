package concurrency;
//Exercise 2:   (2) Following the form of generics/Fibonacci.java, create a task that
//produces a sequence of n Fibonacci numbers, where n is provided to the constructor of the
//task. Create a number of these tasks and drive them using threads.
//Exercise 4:   (1) Repeat Exercise 2 using the different types of executors shown in this
//section.
//Exercise 5:   (2) Modify Exercise 2 so that the task is a Callable that sums the values of
//all the Fibonacci numbers. Create several tasks and display the results.

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.*;

public class Exercise2 {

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

    public static class IterableFibonacci
            implements Iterable<Integer>, Callable<Integer> {

        private final int n;

        public IterableFibonacci(int count) {
            if (count < 0) {
                throw new IllegalArgumentException("Count cannot be negative");
            }
            n = count;
        }

        @Override
        public Iterator<Integer> iterator() {

            return new Iterator<>() {

                private final Fibonacci fibonacci = new Fibonacci();
                private int remaining = n;

                @Override
                public boolean hasNext() {

                    return remaining > 0;
                }

                @Override
                public Integer next() {

                    if (!hasNext()) {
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

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        try (ExecutorService exec = Executors.newCachedThreadPool()) {

            IterableFibonacci a = new IterableFibonacci(1);
            IterableFibonacci b = new IterableFibonacci(2);
            IterableFibonacci c = new IterableFibonacci(6);

            Future<Integer> resultA = exec.submit(a);
            Future<Integer> resultB = exec.submit(b);
            Future<Integer> resultC = exec.submit(c);

            System.out.println("Sum A: " + resultA.get());
            System.out.println("Sum B: " + resultB.get());
            System.out.println("Sum C: " + resultC.get());
    }
}
}