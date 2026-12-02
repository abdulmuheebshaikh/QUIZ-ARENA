
package game;

import model.Player;
import java.util.Arrays;
import java.util.List;

public class PowerUpTest {

    public static void main(String[] args) {

        System.out.println("===== POWER-UP TEST =====");

        Player player = new Player(
            "Muheeb",
            "muheeb@gmail.com",
            "12345"
        );

        PowerUpManager manager = new PowerUpManager();

        // Create power-ups
        FiftyFiftyPowerUp fiftyFifty =
            new FiftyFiftyPowerUp();

        ExtraTimePowerUp extraTime =
            new ExtraTimePowerUp();

        DoublePointsPowerUp doublePoints =
            new DoublePointsPowerUp();

        // Register player
        manager.registerPlayer(player);

        // Test 1: 50/50
        System.out.println("\n1. Testing 50/50:");

        List<String> options = Arrays.asList(
            "Stack", "Queue", "Tree", "Graph"
        );

        List<String> result =
            fiftyFifty.activate(options, "Queue");

        System.out.println("Remaining options: " + result);
        System.out.println(
            "Correct answer retained: " + result.contains("Queue")
        );

        manager.usePowerUp(player, fiftyFifty);

        // Test 2: Extra Time
        System.out.println("\n2. Testing Extra Time:");

        int newTime = extraTime.activate(20);

        System.out.println("Original time: 20 seconds");
        System.out.println("Updated time: " + newTime + " seconds");

        manager.usePowerUp(player, extraTime);

        // Test 3: Double Points
        System.out.println("\n3. Testing Double Points:");

        int points = doublePoints.calculatePoints(100);

        System.out.println("Normal points: 100");
        System.out.println("Updated points: " + points);

        manager.usePowerUp(player, doublePoints);

        // Test 4: Prevent repeated use
        System.out.println("\n4. Testing repeated use:");

        boolean secondUse =
            manager.usePowerUp(player, fiftyFifty);

        System.out.println("Second use allowed: " + secondUse);

        System.out.println(
            "\nTotal power-ups used: "
            + manager.getUsedPowerUpCount(player)
        );

        System.out.println("\n===== TEST COMPLETED =====");
    }
}
