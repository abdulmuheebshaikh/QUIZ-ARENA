
package model;

public class Player extends User {

    private int totalScore;
    private int matchesPlayed;

    public Player(String username, String email, String password) {
        super(username, email, password);
        this.totalScore = 0;
        this.matchesPlayed = 0;
    }

    public void addScore(int points) {
        totalScore += points;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getMatchesPlayed() {
        return matchesPlayed;
    }

    public void playMatch() {
        matchesPlayed++;
    }

    @Override
    public void displayRole() {
        System.out.println("Role: Quiz Player");
    }
}
