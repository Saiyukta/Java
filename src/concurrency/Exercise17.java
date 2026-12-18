
package concurrency;

// Exercise 17: Create a radiation counter that can have any number of remote sensors.

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Exercise17 {

    static class RadiationCounter {

        private final AtomicInteger totalReadings =
                new AtomicInteger(0);

        public void recordReading() {
            totalReadings.incrementAndGet();
        }

        public int getTotalReadings() {
            return totalReadings.get();
        }
    }

    static class RadiationSensor implements Runnable {

        private final int sensorId;
        private final RadiationCounter counter;

        private volatile boolean running = true;

        public RadiationSensor(int sensorId,
                               RadiationCounter counter) {
            this.sensorId = sensorId;
            this.counter = counter;
        }

        @Override
        public void run() {

            try {
                while (running &&
                        !Thread.currentThread().isInterrupted()) {

                    int radiationLevel =
                            ThreadLocalRandom.current().nextInt(1, 10);

                    counter.recordReading();

                    System.out.println(
                            "Sensor " + sensorId
                                    + " | Radiation level: "
                                    + radiationLevel
                                    + " | Total readings: "
                                    + counter.getTotalReadings()
                    );

                    TimeUnit.MILLISECONDS.sleep(500);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

            } finally {
                System.out.println(
                        "Sensor " + sensorId + " stopped."
                );
            }
        }

        public void stop() {
            running = false;
        }
    }

    public static void main(String[] args)
            throws InterruptedException {

        RadiationCounter counter = new RadiationCounter();

        ExecutorService executor =
                Executors.newCachedThreadPool();

        int numberOfSensors = 5;

        List<RadiationSensor> sensors = new ArrayList<>();

        for (int i = 0; i < numberOfSensors; i++) {

            RadiationSensor sensor =
                    new RadiationSensor(i, counter);

            sensors.add(sensor);

            executor.execute(sensor);
        }

        TimeUnit.SECONDS.sleep(5);

        for (RadiationSensor sensor : sensors) {
            sensor.stop();
        }

        executor.shutdown();

        if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {

            executor.shutdownNow();

            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                System.out.println("Some sensors did not terminate.");
            }
        }

        System.out.println("\nAll sensors stopped.");

        System.out.println(
                "Total readings recorded: "
                        + counter.getTotalReadings()
        );
    }
}
