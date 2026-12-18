package concurrency;

//Exercise 28: Modify TestBlockingQueues.java by adding a new task that places
//LiftOff on the BlockingQueue, instead of doing it in main( ).

import java.util.concurrent.*;
import java.io.*;

class LiftOffProducer implements Runnable {

        private BlockingQueue<LiftOff> rockets;

        public LiftOffProducer(BlockingQueue<LiftOff> queue) {
            rockets = queue;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < 5; i++) {
                    LiftOff rocket = new LiftOff();
                    rockets.put(rocket);
                    System.out.println("Produced LiftOff: " +  (i + 1));
                }
            } catch (InterruptedException e) {
                System.out.println("Producer interrupted");

                Thread.currentThread().interrupt();
            }
        }
    }

    class LiftOffRunner implements Runnable {

        private BlockingQueue<LiftOff> rockets;

        public LiftOffRunner(BlockingQueue<LiftOff> queue) {
            rockets = queue;
        }

        @Override
        public void run() {
            try {
                while(!Thread.interrupted()) {
                    LiftOff rocket = rockets.take();
                    rocket.run();
                }
            }catch (InterruptedException e) {
                System.out.println("Waking from take()");
            }

            System.out.println("Exiting LiftOffRunner");
        }
    }

    public class TestingBlockingQueues {

        static void getkey(){

            try {
                new BufferedReader(new InputStreamReader(System.in)).readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        static void test(String msg, BlockingQueue<LiftOff> queue){
            System.out.println(msg);

            LiftOffRunner runner = new LiftOffRunner(queue);

            Thread consumerThread = new Thread(runner);

            LiftOffProducer producer = new LiftOffProducer(queue);;;

            Thread producerThread = new Thread(producer);

            consumerThread.start();

            producerThread.start();

            getkey();

            consumerThread.interrupt();

            producerThread.interrupt();

            try {

                consumerThread.join();

                producerThread.join();

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
            }

            System.out.println("Finished " + msg + " test");
        }
        public static void main(String[] args) {
//            test(
//                    "LinkedBlockingQueue",
//                    new LinkedBlockingQueue<LiftOff>()
//            );

//            test(
//                    "ArrayBlockingQu  eue",
//                    new ArrayBlockingQueue<LiftOff>(3)
//            );

            test(
                    "SynchronousQueue",
                    new SynchronousQueue<LiftOff>()
            );
        }

    }


