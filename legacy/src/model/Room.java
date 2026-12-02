
package model;

import java.util.ArrayList;
import java.util.List;

public class Room {

    private String roomCode;
    private Player host;
    private List<Player> players;
    private int maxPlayers;
    private boolean gameStarted;

    public Room(String roomCode, Player host, int maxPlayers) {

        this.roomCode = roomCode;
        this.host = host;
        this.maxPlayers = maxPlayers;
        this.players = new ArrayList<>();
        this.gameStarted = false;

        players.add(host);
    }

    public boolean addPlayer(Player player) {

        if (gameStarted) {
            System.out.println("Game has already started!");
            return false;
        }

        if (players.size() >= maxPlayers) {
            System.out.println("Room is full!");
            return false;
        }

        if (players.contains(player)) {
            System.out.println("Player already joined!");
            return false;
        }

        players.add(player);
        return true;
    }

    public void removePlayer(Player player) {
        if (!player.equals(host)) {
            players.remove(player);
        }
    }

    public void startGame() {
        if (players.size() >= 2) {
            gameStarted = true;
            System.out.println("Quiz game started!");
        } else {
            System.out.println("At least 2 players are required.");
        }
    }

    public String getRoomCode() {
        return roomCode;
    }

    public Player getHost() {
        return host;
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }
}
