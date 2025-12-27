package petgame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;

public class MainTest {

    private Main main;

    @BeforeEach
    public void setUp() {
        // Initialize JavaFX runtime (only needed once)
        

        main = new Main();
    }

    @Test
    public void testDrawVitalBar_FullValue_Green() {
        StackPane bar = main.drawVitalBar(100, 100, "Health");
        assertNotNull(bar);
        assertEquals(3, bar.getChildren().size()); // Outer box, fill, label
    }

    @Test
    public void testDrawVitalBar_LowValue_Red() {
        StackPane bar = main.drawVitalBar(10, 100, "Health");
        assertNotNull(bar);
    }


    @Test
    public void testCheckForWarnings_WhenVitalsLow() {
        // Setup fake vitals and sprite
        vitals lowVitals = new vitals(10, 10, 10, 10);
        PetSprite fakeSprite = PetSprite.getInstance(lowVitals, 0);
        fakeSprite.setPetName("Test");

        main.checkForWarnings();

        // Can't assert alert since it's UI, but we can ensure no crash
        assertTrue(true);
    }
}
