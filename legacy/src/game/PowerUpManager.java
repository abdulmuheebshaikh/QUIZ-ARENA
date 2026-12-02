
package game;

import model.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PowerUpManager {

    private Map<Player, Set<String>> usedPowerUps;

    public PowerUpManager() {
        usedPowerUps = new HashMap<>();
    }

    // Register a player
    public void registerPlayer(Player player) {

        if (player != null) {
            usedPowerUps.putIfAbsent(
                player, new HashSet<>()
            );
        }
    }

    // Check whether a power-up can be used
    public boolean canUsePowerUp(Player player, String powerUpName) {

        if (player == null || powerUpName == null) {
            return false;
        }

        Set<String> used = usedPowerUps.get(player);

        return used != null && !used.contains(powerUpName);
    }

    // Mark a power-up as used
    public boolean usePowerUp(Player player, PowerUp powerUp) {

        if (player == null || powerUp == null) {
            return false;
        }

        registerPlayer(player);

        String name = powerUp.getName();

        Set<String> used = usedPowerUps.get(player);

        if (used.contains(name)) {
            System.out.println(
                player.getUsername()
                + " has already used " + name + "!"
            );
            return false;
        }

        used.add(name);

        powerUp.activate();

        return true;
    }

    // Check how many power-ups a player has used
    public int getUsedPowerUpCount(Player player) {

        Set<String> used = usedPowerUps.get(player);

        return used == null ? 0 : used.size();
    }
}
