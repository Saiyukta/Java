package concurrency;
//Exercise 11:   (3) Create a class containing two data fields, and a method that manipulates
//those fields in a multistep process so that, during the execution of that method, those fields
//are in an "improper state" (according to some definition that you establish). Add methods to
//read the fields, and create multiple threads to call the various methods and show that the
//data is visible in its "improper state." Fix the problem using the synchronized keyword.

import java.util.concurrent.ExecutionException;

public class Exercise11 {

    public static class BankAccount {
        private int balance = 1000;
        private int transactionCount = 5;

        public synchronized void deposit(){
            balance += 100;
            Thread.yield(); //Simulate some processing time
            transactionCount++;
        }

        public  void readAccount(){
            System.out.println(
                    Thread.currentThread().getName()
                    + " | Balance: " + balance
                    + " | Transaction count: " + transactionCount
            );
        }

        public synchronized void checkAccount() {

            int expectedBalance =
                    1000 + (transactionCount - 5) * 100;

            if (balance != expectedBalance) {

                System.out.println(
                        "IMPROPER STATE DETECTED!"
                                + " | Balance: " + balance
                                + " | Transactions: " + transactionCount
                );

            } else {
                System.out.println("NO IMPROPER STATE DETECTED!" + " | Balance: " + balance + " | Transactions: " + transactionCount);
            }

        }
    }

    public static  void main(String[] args)
            throws InterruptedException, ExecutionException {

        BankAccount account = new BankAccount();
        Thread depositor = new Thread(() -> {
            for(int i = 0; i < 1000; i++){
                account.deposit();
            }
        }, "Depositor");

        Thread reader = new Thread(() -> {

            for (int i = 0; i < 5; i++) {
                account.checkAccount();
            }

        }, "Reader");

        depositor.start();
        reader.start();

    }
}
