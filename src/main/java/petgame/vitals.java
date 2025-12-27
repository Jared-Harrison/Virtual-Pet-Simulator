/**
 * The PetSprite class represents a virtual pet sprite in the pet game.
 * It maintains the pet's state, such as normal, hungry, angry, sleeping, or dead.
 * The class follows a Singleton pattern to ensure only one instance of a pet sprite exists.
 * It also updates the pet's sprite icon based on its state and manages recovery behavior.
 * 
 * @authors Jenusan, Jared
 * @version 1.0
 */

package petgame;

import petgame.PetSprite.PetState;

/**
 * Represents the vital stats of a pet, including health, sleep, fullness, and happiness.
 */
public class vitals {
    private int health;
    private int maxHealth;
    private int sleep;
    private int maxSleep;
    private int fullness;
    private int maxFullness;
    private int happiness;
    private int maxHappiness;

    /**
     * Constructs a vitals object with initial values for health, sleep, fullness, and happiness.
     *
     * @param startHealth    Initial health value
     * @param startSleep     Initial sleep value
     * @param startFullness  Initial fullness value
     * @param startHappiness Initial happiness value
     */
    public vitals(int startHealth, int startSleep, int startFullness, int startHappiness) {
        this.health = startHealth;
        this.maxHealth = startHealth;
        this.sleep = startSleep;
        this.maxSleep = startSleep;
        this.fullness = startFullness;
        this.maxFullness = startFullness;
        this.happiness = startHappiness;
        this.maxHappiness = startHappiness;
    }

    /**
     * Decreases health by a specified amount.
     *
     * @param damage The amount to decrease health by.
     */
    public void decreaseHealth(int damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
        }
    }

    /**
     * Increases health by a specified amount, up to the maximum health.
     *
     * @param amount The amount to increase health by.
     */
    public void increaseHealth(int amount) {
        health += amount;
        if (health > maxHealth) health = maxHealth;
    }

    /**
     * Restores sleep to the maximum level.
     */
    public void increaseSleep() {
        sleep = maxSleep;
    }

    /**
     * Decreases sleep by a specified amount.
     *
     * @param amount The amount to decrease sleep by.
     */
    public void decreaseSleep(int amount) {
        sleep -= amount;
        if (sleep <= 0) {
            sleep = 0;
        }
    }

    /**
     * Increases fullness by a specified amount, up to the maximum fullness.
     *
     * @param amount The amount to increase fullness by.
     */
    public void increaseFullness(int amount) {
        fullness += amount;
        if (fullness >= maxFullness) {
            fullness = maxFullness;
        }
    }

    /**
     * Decreases fullness by a specified amount. If fullness reaches zero, health and happiness decrease.
     *
     * @param amount The amount to decrease fullness by.
     */
    public void decreaseFullness(int amount) {
        fullness -= amount;
        if (fullness <= 0) {
            fullness = 0;
            if (isAlive()) {
                health -= 5;
                happiness -= 5;
            }
        }
    }

    /**
     * Decreases happiness by a specified amount.
     *
     * @param amount The amount to decrease happiness by.
     */
    public void decreaseHappiness(int amount) {
        happiness -= amount;
        if (happiness <= 0) {
            happiness = 0;
        }
    }

    /**
     * Increases happiness by a specified amount, up to the maximum happiness.
     *
     * @param amount The amount to increase happiness by.
     */
    public void increaseHappiness(int amount) {
        happiness += amount;
        if (happiness >= maxHappiness) {
            happiness = maxHappiness;
        }
    }

    /**
     * Sets sleep to a specified value.
     *
     * @param amount The new sleep value.
     */
    public void setSleep(int amount) {
        sleep = amount;
    }

    /**
     * Checks if the pet is alive.
     *
     * @return True if health is greater than zero, false otherwise.
     */
    public boolean isAlive() {
        return health > 0;
    }

    /**
     * Gets the current sleep level.
     *
     * @return The current sleep value.
     */
    public int getSleep() {
        return sleep;
    }

    /**
     * Gets the maximum sleep level.
     *
     * @return The maximum sleep value.
     */
    public int getMaxSleep() {
        return maxSleep;
    }

    /**
     * Gets the current health level.
     *
     * @return The current health value.
     */
    public int getHealth() {
        return health;
    }

    /**
     * Gets the maximum health level.
     *
     * @return The maximum health value.
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /**
     * Gets the current fullness level.
     *
     * @return The current fullness value.
     */
    public int getFullness() {
        return fullness;
    }

    /**
     * Gets the maximum fullness level.
     *
     * @return The maximum fullness value.
     */
    public int getMaxFullness() {
        return maxFullness;
    }

    /**
     * Gets the current happiness level.
     *
     * @return The current happiness value.
     */
    public int getHappiness() {
        return happiness;
    }

    /**
     * Gets the maximum happiness level.
     *
     * @return The maximum happiness value.
     */
    public int getMaxHappiness() {
        return maxHappiness;
    }

     /**
     * Sets the maximum fullness level.
     *
     * @param The maximum fullness value.
     */
    public void setMaxFullness(int maxFullness){
        this.maxFullness = maxFullness;
    }
    
     /**
     * Sets the maximum sleep level.
     *
     * @param The maximum sleep value.
     */
    public void setMaxSleep(int maxSleep){
        this.maxSleep = maxSleep;
    }

     /**
     * Sets the maximum happiness level.
     *
     * @param The maximum happiness value.
     */
    public void setMaxHappiness(int maxHappiness){
        this.maxHappiness = maxHappiness;
    }

     /**
     * Sets the maximum health level.
     *
     * @param The maximum health value.
     */
    public void setMaxHealth(int maxHealth){
        this.maxHealth = maxHealth;
    }
}
