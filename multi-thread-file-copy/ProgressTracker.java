import java.util.concurrent.atomic.AtomicLong;

class ProgressTracker {
    static AtomicLong copied = new AtomicLong();

    static void start(long total) {
        new Thread(() -> {
            while(copied.get() < total) {
                double pct = copied.get() * 100.0 / total;
                System.out.printf("Progress: %.2f%%%n", pct);
                try {
                    Thread.sleep(1000);
                } catch (Exception ignored) {

                }
            }
        }).start();
    }
}