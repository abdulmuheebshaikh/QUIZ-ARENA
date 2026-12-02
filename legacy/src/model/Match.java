
package model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Match {

    private String matchId;
    private Map<Player, Integer> playerScores;
    private Player winner;
    private boolean completed;

    public Match(String matchId, Room room) {

        this.matchId = matchId;
        this.playerScores = new LinkedHashMap<>();
        this.winner = null;
        this.completed = false;

        // Initialize scores for all players
        for (Player player : room.getPlayers()) {
            playerScores.put(player, 0);
        }
    }

    public void updateScore(Player player, int points) {

        if (completed) {
            System.out.println("Match is already completed!");
            return;
        }

        if (points < 0) {
            throw new IllegalArgumentException(
                "Points cannot be negative."
            );
        }

        if (playerScores.containsKey(player)) {
            playerScores.put(
                player,
                playerScores.get(player) + points
            );
        }
    }

    public void finishMatch() {

        if (completed) {
            return;
        }

        int highestScore = -1;

        for (Map.Entry<Player, Integer> entry
                : playerScores.entrySet()) {

            if (entry.getValue() > highestScore) {
                highestScore = entry.getValue();
                winner = entry.getKey();
            }
        }

        completed = true;

        if (winner != null) {
            System.out.println(
                "Winner: " + winner.getUsername()
            );
        }
    }

    public String getMatchId() {
        return matchId;
    }

    public Player getWinner() {
        return winner;
    }

    public boolean isCompleted() {
        return completed;
    }

    public Map<Player, Integer> getPlayerScores() {
        return new LinkedHashMap<>(playerScores);
    }
}
