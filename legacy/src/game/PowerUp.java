
package game;

public abstract class PowerUp {

    private final String name;
    private final String description;

    // Constructor
    public PowerUp(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Get power-up name
    public String getName() {
        return name;
    }

    // Get power-up description
    public String getDescription() {
        return description;
    }

    // Every power-up must define its own behaviour
    public abstract void activate();
}
