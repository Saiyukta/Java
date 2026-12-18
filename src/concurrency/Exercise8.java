package concurrency;
//Exercise 8:   (1) Modify MoreBasicThreads.java so that all the threads are daemon
//threads, and verify that the program ends as soon as main( ) is able to exit.

public class Exercise8 {
        public static void main(String[] args) {
            for(int i = 0; i < 5; i++){
                Thread thread = new Thread(new LiftOff());
                thread.setDaemon(true);
                thread.start();
            }

            System.out.println("Waiting for LiftOff");
        }
    }

