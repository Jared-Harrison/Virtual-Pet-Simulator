package petgame;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class vitalsTest {
    
    private vitals petVitals;

    @BeforeEach
    void setUp() {
        petVitals = new vitals(100, 50, 50, 50);
    }

    @Test
    void testDecreaseFullness() {
        petVitals.decreaseFullness(30);
        assertEquals(20, petVitals.getFullness());
    }

    @Test
    void testDecreaseHappiness() {
        petVitals.decreaseHappiness(30);
        assertEquals(20, petVitals.getHappiness());
    }

    @Test
    void testDecreaseHealth() {
        petVitals.decreaseHealth(20);
        assertEquals(80, petVitals.getHealth());
    }

    @Test
    void testDecreaseSleep() {
        petVitals.decreaseSleep(30);
        assertEquals(20, petVitals.getSleep());
    }

    @Test
    void testGetFullness() {
        assertEquals(50, petVitals.getFullness());
    }

    @Test
    void testGetHappiness() {
        assertEquals(50, petVitals.getHappiness());
    }

    @Test
    void testGetHealth() {
        assertEquals(100, petVitals.getHealth());
    }

    @Test
    void testGetMaxFullness() {
        assertEquals(50, petVitals.getMaxFullness());
    }

    @Test
    void testGetMaxHappiness() {
        assertEquals(50, petVitals.getMaxHappiness());
    }

    @Test
    void testGetMaxHealth() {
        assertEquals(100, petVitals.getMaxHealth());
    }

    @Test
    void testGetMaxSleep() {
        assertEquals(50, petVitals.getMaxSleep());
    }

    @Test
    void testGetSleep() {
        assertEquals(50, petVitals.getSleep());
    }

    @Test
    void testIncreaseFullness() {
        petVitals.increaseFullness(30);
        assertEquals(50, petVitals.getFullness()); // Should not exceed maxFullness
    }

    @Test
    void testIncreaseHappiness() {
        petVitals.increaseHappiness(30);
        assertEquals(50, petVitals.getHappiness()); // Should not exceed maxHappiness
    }

    @Test
    void testIncreaseHealth() {
        petVitals.increaseHealth(20);
        assertEquals(100, petVitals.getHealth()); // Should not exceed maxHealth
    }

    @Test
    void testIncreaseSleep() {
        petVitals.decreaseSleep(30);
        petVitals.increaseSleep();
        assertEquals(50, petVitals.getSleep()); // Should reset to maxSleep
    }

    @Test
    void testIsAlive() {
        assertTrue(petVitals.isAlive());
        petVitals.decreaseHealth(100);
        assertFalse(petVitals.isAlive());
    }

    @Test
    void testSetSleep() {
        petVitals.setSleep(30);
        assertEquals(30, petVitals.getSleep());
    }
}
