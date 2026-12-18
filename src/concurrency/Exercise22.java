package concurrency;

//Exercise 22:   (4) Create an example of a busy wait. One task sleeps for a while and then
//sets a flag to true. The second task watches that flag inside a while loop (this is the busy
//wait) and when the flag becomes true, sets it back to false and reports the change to the
//console. Note how much wasted time the program spends inside the busy wait, and create a
//second version of the program that uses wait( ) instead of the busy wait.

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Exercise22 {

   static class SharedFlag {
       AtomicBoolean flag = new AtomicBoolean(false);
   }

   static class FlagSetter implements Runnable {

       private final SharedFlag shared;

       FlagSetter(SharedFlag shared) {

           this.shared = shared;
       }

       @Override
       public void run() {
           try{
               TimeUnit.SECONDS.sleep(3);

               shared.flag.set(true);

               System.out.println("FlagSetter: Flag changed to true");

               shared.notifyAll();

           }catch(InterruptedException e){
               Thread.currentThread().interrupt();
           }
       }
   }

   static class BusyWaiter implements Runnable {

       private final SharedFlag shared;

       BusyWaiter(SharedFlag shared) {
           this.shared = shared;
       }

       @Override
       public void run() {

           long start = System.nanoTime();

           try {
               synchronized (shared) {
                   while (!shared.flag.get()) {
                       shared.wait();
                   }
                   long end = System.nanoTime();
                   shared.flag.set(false);

                   System.out.println("Waiter: Flag detected!");
                   System.out.println("Waiting duration: " +
                           TimeUnit.NANOSECONDS.toMillis(end - start) + " ms");
                   System.out.println("Flag reset to false");

               }
               } catch (InterruptedException e){
                   Thread.currentThread().interrupt();
               }
           }

       }


   public static void main(String[] args) {
       SharedFlag shared = new SharedFlag();

       ExecutorService executor = Executors.newCachedThreadPool();
       executor.execute(new BusyWaiter(shared));
       executor.execute(new FlagSetter(shared));
       executor.shutdown();
   }

}
