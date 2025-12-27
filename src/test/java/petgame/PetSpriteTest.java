package petgame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PetSpriteTest {
    
    private PetSprite petSprite;
    private vitals petVitals;

    @BeforeEach
    void setUp() {
        petVitals = new vitals(100, 50, 50, 50);
        petSprite = PetSprite.getInstance(petVitals, 1);
    }

    @Test
    void testGetCurrentState() {
        assertEquals(PetSprite.PetState.NORMAL, petSprite.getCurrentState());
    }

    @Test
    void testGetInstance() {
        assertNotNull(PetSprite.getInstance());
    }

    @Test
    void testGetInstance2() {
        assertSame(petSprite, PetSprite.getInstance());
    }

    @Test
    void testGetPetName() {
        petSprite.setPetName("Fluffy");
        assertEquals("Fluffy", petSprite.getPetName());
    }

    @Test
    void testGetSpritePic() {
        assertNotNull(petSprite.getSpritePic());
    }

    @Test
    void testGetType() {
        assertEquals(1, petSprite.getType());
    }

    @Test
    void testGetVitals() {
        assertSame(petVitals, petSprite.getVitals());
    }

    @Test
    void testIsSleeping() {
        petSprite.setStateSleep();
        assertTrue(petSprite.isSleeping());
    }

    @Test
    void testSetPetName() {
        petSprite.setPetName("Buddy");
        assertEquals("Buddy", petSprite.getPetName());
    }

    @Test
    void testSetSpritePic() {
        petSprite.setSpritePic("newSprite.png");
        assertEquals("newSprite.png", petSprite.getSpritePic());
    }

    @Test
    void testSetStateNormal() {
        petSprite.setStateNormal();
        assertEquals(PetSprite.PetState.NORMAL, petSprite.getCurrentState());
    }

    @Test
    void testSetStateSleep() {
        petSprite.setStateSleep();
        assertEquals(PetSprite.PetState.SLEEPING, petSprite.getCurrentState());
    }

    @Test
    void testUpdateSpriteIcon() {
        petSprite.updateSpriteIcon(2);
        assertTrue(petSprite.getSpritePic().contains("2"));
    }

    @Test
    void testUpdateState() {
        petVitals.decreaseHealth(100);
        petSprite.updateState();
        assertEquals(PetSprite.PetState.DEAD, petSprite.getCurrentState());
    }
}
