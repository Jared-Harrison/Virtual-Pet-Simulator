package petgame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TutorialTest {

    private Tutorial tutorial;

    @BeforeEach
    void setUp() {
        tutorial = new Tutorial();
    }

    @Test
    void testInitialState() {
        assertEquals(0, tutorial.getCurrentStep());
        assertEquals(6, tutorial.getSteps().length);
        assertEquals(6, tutorial.getImagePaths().length);
    }

    @Test
    void testSetCurrentStep() {
        // Test valid steps
        tutorial.setCurrentStep(1);
        assertEquals(1, tutorial.getCurrentStep());

        tutorial.setCurrentStep(3);
        assertEquals(3, tutorial.getCurrentStep());

        // Test lower bound
        tutorial.setCurrentStep(-1);
        assertEquals(0, tutorial.getCurrentStep());

        // Test upper bound
        tutorial.setCurrentStep(tutorial.getSteps().length);
        assertEquals(tutorial.getSteps().length - 1, tutorial.getCurrentStep());
    }

    @Test
    void testStepContentUpdates() {
        for (int i = 0; i < tutorial.getSteps().length; i++) {
            tutorial.setCurrentStep(i);
            assertEquals(tutorial.getSteps()[i], tutorial.getCurrentStepContent());
        }
    }

    @Test
    void testImageLoading() {
        for (String path : tutorial.getImagePaths()) {
            assertNotNull(tutorial.loadImage(path), "Failed to load image: " + path);
        }
    }

    @Test
    void testNavigationLogic() {
        // Test initial state
        assertEquals(0, tutorial.getCurrentStep());

        // Test next step (would need nextStep() method)
        tutorial.nextStep();
        assertEquals(1, tutorial.getCurrentStep());

        // Test previous step (would need prevStep() method)
        tutorial.prevStep();
        assertEquals(0, tutorial.getCurrentStep());
    }
}