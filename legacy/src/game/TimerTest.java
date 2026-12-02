
package game;

public class TimerTest {

    public static void main(String[] args)
            throws InterruptedException {

        TimerManager timer = new TimerManager();

        System.out.println("===== QUIZ ARENA TIMER TEST =====");

        // Start a 5-second countdown
        timer.startTimer(5, () -> {
            System.out.println("Quiz question timed out!");
            timer.shutdown();
        });

        // Keep main thread alive for the test
        Thread.sleep(6500);

        System.out.println("Timer Test Completed.");
    }
}
