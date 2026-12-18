package concurrency;

import java.util.concurrent.*;

class Toast {

    public enum Topping {
        DRY,
        PEANUT_BUTTER,
        JELLY
    }

    private final int id;
    private Topping topping = Topping.DRY;

    public Toast(int id) {
        this.id = id;
    }

    public void applyPeanutButter() {
        if (topping != Topping.DRY) {
            throw new IllegalStateException(
                    "Toast already has a topping: " + this);
        }

        topping = Topping.PEANUT_BUTTER;
    }

    public void applyJelly() {
        if (topping != Topping.DRY) {
            throw new IllegalStateException(
                    "Toast already has a topping: " + this);
        }

        topping = Topping.JELLY;
    }

    public int getId() {
        return id;
    }

    public Topping getTopping() {
        return topping;
    }

    @Override
    public String toString() {
        return "Toast " + id + ": " + topping;
    }
}


class Sandwich {

    private final int id;

    public Sandwich(Toast peanutToast, Toast jellyToast) {

        if (peanutToast.getId() != jellyToast.getId()) {
            throw new IllegalArgumentException(
                    "Toast IDs do not match!");
        }

        if (peanutToast.getTopping() != Toast.Topping.PEANUT_BUTTER) {
            throw new IllegalArgumentException(
                    "Peanut butter is missing!");
        }

        if (jellyToast.getTopping() != Toast.Topping.JELLY) {
            throw new IllegalArgumentException(
                    "Jelly is missing!");
        }

        id = peanutToast.getId();
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Sandwich " + id +
                ": Peanut Butter + Jelly";
    }
}


class ToastQueue extends LinkedBlockingQueue<Toast> {}

class SandwichQueue extends LinkedBlockingQueue<Sandwich> {}


class Toaster implements Runnable {

    private final ToastQueue peanutQueue;
    private final ToastQueue jellyQueue;

    private int count = 0;

    public Toaster(
            ToastQueue peanutQueue,
            ToastQueue jellyQueue) {

        this.peanutQueue = peanutQueue;
        this.jellyQueue = jellyQueue;
    }

    @Override
    public void run() {

        try {
            while (!Thread.interrupted()) {

                TimeUnit.MILLISECONDS.sleep(300);

                int id = count++;


                Toast peanutToast = new Toast(id);
                Toast jellyToast = new Toast(id);

                System.out.println(
                        "Toaster created dry toast: " + id);

                peanutQueue.put(peanutToast);
                jellyQueue.put(jellyToast);
            }

        } catch (InterruptedException e) {
            System.out.println("Toaster interrupted");
        }

        System.out.println("Toaster off");
    }
}

class PeanutButterer implements Runnable {

    private final ToastQueue dryQueue;
    private final ToastQueue finishedQueue;

    public PeanutButterer(
            ToastQueue dry,
            ToastQueue finished) {

        dryQueue = dry;
        finishedQueue = finished;
    }

    @Override
    public void run() {

        try {
            while (!Thread.interrupted()) {


                Toast t = dryQueue.take();

                t.applyPeanutButter();

                System.out.println(
                        "Peanut butter applied: " + t);

                finishedQueue.put(t);
            }

        } catch (InterruptedException e) {
            System.out.println("PeanutButterer interrupted");
        }

        System.out.println("PeanutButterer off");
    }
}

class JellyMaker implements Runnable {

    private final ToastQueue dryQueue;
    private final ToastQueue finishedQueue;

    public JellyMaker(
            ToastQueue dry,
            ToastQueue finished) {

        dryQueue = dry;
        finishedQueue = finished;
    }

    @Override
    public void run() {

        try {
            while (!Thread.interrupted()) {

                Toast t = dryQueue.take();

                t.applyJelly();

                System.out.println(
                        "Jelly applied: " + t);

                finishedQueue.put(t);
            }

        } catch (InterruptedException e) {
            System.out.println("JellyMaker interrupted");
        }

        System.out.println("JellyMaker off");
    }
}

class SandwichAssembler implements Runnable {

    private final ToastQueue peanutQueue;
    private final ToastQueue jellyQueue;

    private final SandwichQueue sandwichQueue;

    public SandwichAssembler(
            ToastQueue peanutQueue,
            ToastQueue jellyQueue,
            SandwichQueue sandwichQueue) {

        this.peanutQueue = peanutQueue;
        this.jellyQueue = jellyQueue;
        this.sandwichQueue = sandwichQueue;
    }

    @Override
    public void run() {

        try {
            while (!Thread.interrupted()) {

                Toast peanutToast = peanutQueue.take();
                Toast jellyToast = jellyQueue.take();

                Sandwich sandwich =
                        new Sandwich(peanutToast, jellyToast);

                System.out.println(
                        "Sandwich assembled: " + sandwich);

                sandwichQueue.put(sandwich);
            }

        } catch (InterruptedException e) {
            System.out.println("SandwichAssembler interrupted");
        }

        System.out.println("SandwichAssembler off");
    }
}

class Eater implements Runnable {

    private final SandwichQueue sandwichQueue;

    private int counter = 0;

    public Eater(SandwichQueue sandwichQueue) {
        this.sandwichQueue = sandwichQueue;
    }

    @Override
    public void run() {

        try {
            while (!Thread.interrupted()) {

                Sandwich sandwich = sandwichQueue.take();

                if (sandwich.getId() != counter) {
                    throw new IllegalStateException(
                            "Unexpected sandwich ID: " +
                                    sandwich.getId() +
                                    ", expected: " + counter);
                }

                System.out.println(
                        "Chomp! " + sandwich);

                counter++;
            }

        } catch (InterruptedException e) {
            System.out.println("Eater interrupted");
        }

        System.out.println(
                "Total sandwiches eaten: " + counter);

        System.out.println("Eater off");
    }
}

public class Exercise29 {

    public static void main(String[] args)
            throws InterruptedException {

        ToastQueue peanutDryQueue = new ToastQueue();
        ToastQueue jellyDryQueue = new ToastQueue();

        ToastQueue peanutFinishedQueue = new ToastQueue();
        ToastQueue jellyFinishedQueue = new ToastQueue();

        SandwichQueue sandwichQueue = new SandwichQueue();

        ExecutorService exec =
                Executors.newCachedThreadPool();

        exec.execute(new Toaster(
                peanutDryQueue,
                jellyDryQueue));

        exec.execute(new PeanutButterer(
                peanutDryQueue,
                peanutFinishedQueue));

        exec.execute(new JellyMaker(
                jellyDryQueue,
                jellyFinishedQueue));

        exec.execute(new SandwichAssembler(
                peanutFinishedQueue,
                jellyFinishedQueue,
                sandwichQueue));

        exec.execute(new Eater(sandwichQueue));

        TimeUnit.SECONDS.sleep(5);

        exec.shutdownNow();

        exec.awaitTermination(2, TimeUnit.SECONDS);

        System.out.println("Production stopped.");
    }
}