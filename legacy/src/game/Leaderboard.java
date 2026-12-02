
package game;

import model.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class Leaderboard {

    // Store player rankings
    private List<Map.Entry<Player, Integer>> rankings;

    // Constructor
    public Leaderboard() {
        rankings = new ArrayList<>();
    }

    // Generate leaderboard from quiz scores
    public void generateLeaderboard(Map<Player, Integer> scores) {

        rankings.clear();

        if (scores == null) {
            return;
        }

        rankings.addAll(scores.entrySet());

        // Sort players by highest score
        rankings.sort(
            Map.Entry.<Player, Integer>comparingByValue()
                .reversed()
        );
    }

    // Display leaderboard
    public void displayLeaderboard() {

        System.out.println("\n========== QUIZ ARENA LEADERBOARD ==========");

        if (rankings.isEmpty()) {
            System.out.println("No players available.");
            return;
        }

        int rank = 1;

        for (Map.Entry<Player, Integer> entry : rankings) {

            String medal;

            if (rank == 1) {
                medal = " [1st]";
            } else if (rank == 2) {
                medal = " [2nd]";
            } else if (rank == 3) {
                medal = " [3rd]";
            } else {
                medal = "";
            }

            System.out.println(
                rank + "." + medal + " "
                + entry.getKey().getUsername()
                + " - " + entry.getValue() + " points"
            );

            rank++;
        }

        System.out.println("============================================");
    }

    // Get leaderboard data
    public List<Map.Entry<Player, Integer>> getRankings() {

        return new ArrayList<>(rankings);
    }
}
