package concurrency;

//Exercise 24:   (1) Solve a single-producer, single-consumer problem using wait( ) and
//notifyAll( ). The producer must not overflow the receiver’s buffer, which can happen if the
//producer is faster than the consumer. If the consumer is faster than the producer, then it
//must not read the same data more than once. Do not assume anything about the relative
//speeds of the producer or consumer.

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Exercise24 {

    static class Buffer {
        //FIFO behaviour
        private final Queue<Integer> queue = new ArrayDeque<>();
        private final int capacity;
        private boolean finished = false;

        public Buffer(int capacity) {
            this.capacity = capacity;
        }

        //Procuder adds data
        public synchronized void put(int value) throws InterruptedException {

            //Preventing overflow
            while(queue.size() == capacity) {
                wait();
            }

            queue.add(value);

            System.out.println("Produced : " + value);

            notifyAll();
        }

        //producer announces that it has finished
        public synchronized void finish(){
            finished = true;
            notifyAll();
        }

        //consumer receives data
        public synchronized Integer take() throws InterruptedException {

            while(queue.isEmpty() && !finished) {
                wait();
            }

            if(queue.isEmpty() && finished) {
                return null;
            }

            //Preventing duplicate consumption
            int value = queue.remove();

            System.out.println("Consumed : " + value);

            notifyAll();
            return value;
        }
    }

    static class Producer implements Runnable {
        private final Buffer buffer;

        public Producer(Buffer buffer) {
            this.buffer = buffer;
        }

        public void run() {
            try {
                for (int i = 0; i < 10; i++) {
                    buffer.put(i);
                    Thread.sleep(100);
                }
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }finally {
                buffer.finish();
            }
        }
    }

    static class Consumer implements Runnable {
        private final Buffer buffer;

        public Consumer(Buffer buffer) {
            this.buffer = buffer;
        }

        public void run() {
            try {
                Integer value;

                while ((value = buffer.take()) != null) {
                    Thread.sleep(200);
                }

                System.out.println("Consumer finished");

            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {

        Buffer buffer = new Buffer(3);

        ExecutorService executor = Executors.newFixedThreadPool(3);

        executor.execute(new Producer(buffer));
        executor.execute(new Consumer(buffer));

        executor.shutdown();
    }
}
