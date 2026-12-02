
package game;

public class ExtraTimePowerUp extends PowerUp {

    private static final int EXTRA_SECONDS = 10;

    public ExtraTimePowerUp() {
        super("Extra Time", "Adds 10 seconds to the timer.");
    }

    public int activate(int currentSeconds) {

        if (currentSeconds < 0) {
            throw new IllegalArgumentException(
                "Timer cannot be negative."
            );
        }

        return currentSeconds + EXTRA_SECONDS;
    }

    @Override
    public void activate() {
        System.out.println(
            "Extra Time Power-up activated! +10 seconds"
        );
    }
}
