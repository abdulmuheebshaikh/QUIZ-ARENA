
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FiftyFiftyPowerUp extends PowerUp {

    public FiftyFiftyPowerUp() {
        super("50/50", "Removes two incorrect options.");
    }

    public List<String> activate(List<String> options,
                                 String correctAnswer) {

        if (options == null || options.size() != 4
                || correctAnswer == null
                || !options.contains(correctAnswer)) {
            throw new IllegalArgumentException(
                "Invalid options or correct answer."
            );
        }

        List<String> remaining = new ArrayList<>();
        remaining.add(correctAnswer);

        List<String> incorrect = new ArrayList<>();

        for (String option : options) {
            if (!option.equals(correctAnswer)) {
                incorrect.add(option);
            }
        }

        Collections.shuffle(incorrect);

        // Keep only one incorrect option
        remaining.add(incorrect.get(0));

        // Randomize the final two options
        Collections.shuffle(remaining);

        return remaining;
    }

    @Override
    public void activate() {
        System.out.println("50/50 Power-up activated!");
    }
}
