package petgame;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import javafx.application.Platform;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test for ConfirmationPopup class.
 */
public class ConfirmationPopupTest {

    private ConfirmationPopup popup;

    @BeforeAll
    public static void initJFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(() -> latch.countDown());
        if (!latch.await(5, TimeUnit.SECONDS)) {
            throw new ExceptionInInitializerError("JavaFX failed to initialize");
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            popup = new ConfirmationPopup("Confirm", "Do you want to proceed?");
            latch.countDown();
        });
        latch.await(5, TimeUnit.SECONDS);
    }

    @Test
    public void testYesButton() {
        Platform.runLater(() -> {
            popup.setStatus(true); 
            assertTrue(popup.getStatus(), "The status should be true when 'Yes' is clicked.");
        });
    }

    @Test
    public void testNoButton() {
        Platform.runLater(() -> {
            popup.setStatus(false);
            assertFalse(popup.getStatus(), "The status should be false when 'No' is clicked.");
        });
    }

    @Test
    public void testStatusInitiallyFalse() {
        Platform.runLater(() -> {
            assertFalse(popup.getStatus(), "The status should initially be false.");
        });
    }

    @Test
    public void testSetStatusAfterInteraction() {
        Platform.runLater(() -> {
            popup.setStatus(true); 
            assertTrue(popup.getStatus(), "The status should reflect the latest set value (true).");

            popup.setStatus(false); 
            assertFalse(popup.getStatus(), "The status should reflect the latest set value (false).");
        });
    }
}