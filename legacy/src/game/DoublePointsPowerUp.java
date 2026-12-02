
package game;

public class DoublePointsPowerUp extends PowerUp {

    public DoublePointsPowerUp() {
        super(
            "Double Points",
            "Doubles points for the next correct answer."
        );
    }

    public int calculatePoints(int normalPoints) {

        if (normalPoints < 0) {
            throw new IllegalArgumentException(
                "Points cannot be negative."
            );
        }

        return normalPoints * 2;
    }

    @Override
    public void activate() {
        System.out.println(
            "Double Points activated! Next correct answer earns 2x points."
        );
    }
}
