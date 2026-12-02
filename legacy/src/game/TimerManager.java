
package game;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class TimerManager {

    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> timerTask;

    private int remainingSeconds;
    private boolean running;

    // Constructor
    public TimerManager() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        remainingSeconds = 0;
        running = false;
    }

    // Start countdown
    public synchronized void startTimer(
            int seconds, Runnable onTimeout) {

        if (seconds <= 0) {
            throw new IllegalArgumentException(
                "Timer duration must be greater than zero."
            );
        }

        if (onTimeout == null) {
            throw new IllegalArgumentException(
                "Timeout action cannot be null."
            );
        }

        stopTimer();

        remainingSeconds = seconds;
        running = true;

        System.out.println("Timer Started: " + seconds + " seconds");

        timerTask = scheduler.scheduleAtFixedRate(() -> {

            synchronized (TimerManager.this) {

                if (!running) {
                    return;
                }

                if (remainingSeconds > 0) {
                    remainingSeconds--;
                    System.out.println(
                        "Time Remaining: " + remainingSeconds
                    );
                }

                if (remainingSeconds == 0) {
                    running = false;

                    if (timerTask != null) {
                        timerTask.cancel(false);
                        timerTask = null;
                    }

                    System.out.println("Time Up!");

                    onTimeout.run();
                }
            }

        }, 1, 1, TimeUnit.SECONDS);
    }

    // Stop timer
    public synchronized void stopTimer() {

        running = false;

        if (timerTask != null) {
            timerTask.cancel(false);
            timerTask = null;
        }
    }

    // Reset timer
    public synchronized void resetTimer(int seconds) {

        stopTimer();

        if (seconds < 0) {
            throw new IllegalArgumentException(
                "Timer cannot be negative."
            );
        }

        remainingSeconds = seconds;
    }

    // Get remaining time
    public synchronized int getRemainingSeconds() {
        return remainingSeconds;
    }

    // Check timer status
    public synchronized boolean isRunning() {
        return running;
    }

    // Close timer resources
    public synchronized void shutdown() {

        stopTimer();
        scheduler.shutdownNow();
    }
}
