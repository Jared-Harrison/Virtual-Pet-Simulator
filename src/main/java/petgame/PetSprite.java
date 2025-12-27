/**
 * The PetSprite class represents a virtual pet sprite in the pet game.
 * It maintains the pet's state, such as normal, hungry, angry, sleeping, or dead.
 * The class follows a Singleton pattern to ensure only one instance of a pet sprite exists.
 * It also updates the pet's sprite icon based on its state and manages recovery behavior.
 * 
 * @author Jenusan
 * @version 1.0
 */
package petgame;

/**
 * Represents a pet sprite with different states and associated vitals.
 * Implements a singleton pattern to ensure a single instance of the pet.
 */
public class PetSprite {
    /**
     * Enumeration representing different states a pet can be in.
     */
    public enum PetState {
        NORMAL, HUNGRY, ANGRY, SLEEPING, DEAD
    }

    private static PetSprite instance; // Singleton instance
    private PetState currentState;
    private vitals petVitals;
    private int spriteNum;
    private String spritePic;
    private String petName;
    private boolean isRecovering;
    
    /**
     * Private constructor to enforce singleton pattern.
     *
     * @param petVitals The vitals associated with the pet.
     * @param num The sprite number representing the pet.
     */
    private PetSprite(vitals petVitals, int num) {
        this.petVitals = petVitals;
        this.currentState = PetState.NORMAL;
        this.spriteNum = num;
        updateSpriteIcon(spriteNum);
    }

    /**
     * Returns the singleton instance of PetSprite. If not initialized, creates a new instance.
     *
     * @param petVitals The vitals associated with the pet.
     * @param num The sprite number representing the pet.
     * @return The singleton instance of PetSprite.
     */
    public static PetSprite getInstance(vitals petVitals, int num) {
        if (instance == null) {
            instance = new PetSprite(petVitals, num);
        } else {
            instance.petVitals = petVitals; // Update vitals if already instantiated
            instance.spriteNum = num;
            instance.updateSpriteIcon(num);
        }
        return instance;
    }

    /**
     * Returns the existing instance of PetSprite.
     *
     * @return The singleton instance of PetSprite.
     */
    public static PetSprite getInstance() {
        return instance;
    }

    /**
     * Sets the pet state to sleeping.
     */
    public void setStateSleep() {
        currentState = PetState.SLEEPING;
    }

    /**
     * Checks if the pet is sleeping.
     *
     * @return True if the pet is sleeping, otherwise false.
     */
    public boolean isSleeping() {
        return currentState == PetState.SLEEPING;
    }

    /**
     * Sets the pet state to normal.
     */
    public void setStateNormal() {
        currentState = PetState.NORMAL;
    }

    /**
     * Updates the pet's state based on its vitals.
     */
    public void updateState() {
        if (!petVitals.isAlive()) {
            currentState = PetState.DEAD;
        } else if (petVitals.getSleep() == 0 && !isRecovering) {
            enterSleepState();
        } else if (petVitals.getFullness() == 0) {
            currentState = PetState.HUNGRY;
        } else if (petVitals.getHappiness() == 0) {
            currentState = PetState.ANGRY;
        } else {
            if (currentState != PetState.SLEEPING) {
                currentState = PetState.NORMAL;
            }
        }
        updateSpriteIcon(spriteNum);
    }

    /**
     * Puts the pet in a sleep state and recovers its sleep level after a delay.
     */
    private void enterSleepState() {
        currentState = PetState.SLEEPING;
        petVitals.decreaseHealth(petVitals.getHealth() / 2);
        isRecovering = true;

        new Thread(() -> {
            try {
                Thread.sleep(10000);
                petVitals.setSleep(petVitals.getMaxSleep());
                currentState = PetState.NORMAL;
                isRecovering = false;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * Updates the sprite icon based on the pet's current state.
     *
     * @param spriteNum The sprite number.
     */
    public void updateSpriteIcon(int spriteNum) {
        if (spriteNum < 0 || spriteNum > 2) {
            throw new IllegalArgumentException("Invalid spriteNum: must be 0, 1, or 2");
        }
    
        switch (currentState) {
            case NORMAL -> spritePic = "normal_" + spriteNum + ".png";
            case HUNGRY -> spritePic = "hungry_" + spriteNum + ".png";
            case ANGRY -> spritePic = "angry_" + spriteNum + ".png";
            case SLEEPING -> spritePic = "sleeping_" + spriteNum + ".png";
            case DEAD -> spritePic = "dead_" + spriteNum + ".png";
        }
    }
    
    /**
     * Gets the current sprite image file name.
     *
     * @return The sprite image file name.
     */
    public String getSpritePic() {
        return spritePic;
    }

    /**
     * Gets the current state of the pet.
     *
     * @return The current pet state.
     */
    public PetState getCurrentState() {
        return currentState;
    }

    /**
     * Gets the vitals associated with the pet.
     *
     * @return The pet's vitals.
     */
    public vitals getVitals() {
        return petVitals;
    }

    /**
     * Sets the name of the pet.
     *
     * @param name The pet's name.
     */
    public void setPetName(String name) {
        this.petName = name;
    }
    
    /**
     * Gets the name of the pet.
     *
     * @return The pet's name.
     */
    public String getPetName() {
        return petName;
    }
    
    /**
     * Gets the type (sprite number) of the pet.
     *
     * @return The sprite number.
     */
    public int getType() {
        return spriteNum;
    }

    /**
     * Sets the sprite image file name.
     *
     * @param str The sprite image file name.
     */
    public void setSpritePic(String str) {
        spritePic = str;
    }
}
