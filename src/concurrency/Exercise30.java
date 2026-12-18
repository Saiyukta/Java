package concurrency;

import java.util.concurrent.*;
import java.io.*;
import java.util.*;
//Exercise 30:   (1) Modify PipedIO.java to use a BlockingQueue instead of a pipe.

public class Exercise30 {

    static class Sender implements  Runnable{

        private final BlockingQueue<Character> queue;
        private Random rand = new Random(47);
//        private PipedWriter out =  new PipedWriter();

//        public PipedWriter getPipedWriter(){
//            return out;
//        }

        public Sender(BlockingQueue<Character> queue){
            this.queue = queue;
        }

        public void run(){
            try{
                while(true){
                    for(char c = 'A'; c <= 'z' ; c++){
//                        out.write(c);
                        queue.put(c);
                        TimeUnit.MILLISECONDS.sleep(rand.nextInt(500));
                    }
                }
//            } catch (IOException e){
//                System.err.println("I/O Error === " + e);
            } catch (InterruptedException e) {
                System.err.println("InterruptedException === " + e);
            }

            System.out.println("Sender off");
        }

    }


    static class Receiver implements Runnable{

        private  final BlockingQueue<Character> queue;
//        private PipedReader in;

//        public Receiver(Sender sender) throws IOException{
//            in = new PipedReader( sender.getPipedWriter() );
//        }

        public Receiver(BlockingQueue<Character> queue){
            this.queue = queue;
        }

        public void run(){
            try{
//                while (true){
//                    System.out.println(
//                            "Read: " + (char)in.read() + " , "
//                    );
//                }
                while(!Thread.interrupted()){
                    char c = queue.take();
                    System.out.println(c);
                }
//            } catch (IOException e) {
//                System.err.println("I/O Error === " + e);
            } catch (InterruptedException e) {
               System.err.println("InterruptedException === " + e);
            }

            System.out.println("Receiver off");
        }
    }

    public static void main(String[] args) throws InterruptedException, IOException {

        BlockingQueue<Character> queue = new LinkedBlockingDeque<>();
        Sender sender = new Sender(queue);
        Receiver receiver = new Receiver(queue);

        ExecutorService executor = Executors.newCachedThreadPool();
        executor.execute(sender);
        executor.execute(receiver);

        TimeUnit.SECONDS.sleep(5);

        executor.shutdownNow();

        executor.awaitTermination(2, TimeUnit.SECONDS);

        System.out.println("Program Finished");
    }
}
