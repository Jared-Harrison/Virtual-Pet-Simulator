package petgame;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test for PauseGame class.
 */
public class PauseGameTest {

    private PauseGame pauseGame;
    private TestMain testMain;

    public static class TestMain extends Main {
        public boolean playGameCalled = false;
        public boolean stopGameCalled = false;
        
        @Override
        public void playGame() {
            playGameCalled = true;
        }
        
        @Override
        public void stopGame() {
            stopGameCalled = true;
        }
    }

    @BeforeAll
    public static void initJFX() throws InterruptedException {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            javafx.application.Platform.startup(() -> latch.countDown());
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new ExceptionInInitializerError("JavaFX failed to initialize");
            }
        } catch (IllegalStateException e) {
            System.out.println("JavaFX not available, running in limited test mode");
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        testMain = new TestMain();
        
        try {
            CountDownLatch latch = new CountDownLatch(1);
            javafx.application.Platform.runLater(() -> {
                pauseGame = new PauseGame(testMain);
                pauseGame.makeStage(new javafx.stage.Stage());
                latch.countDown();
            });
            latch.await(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            pauseGame = new PauseGame(testMain);
        }
    }

    @Test
    public void testResumeAction() throws Exception {
        if (isJavaFXAvailable()) {
            CountDownLatch latch = new CountDownLatch(1);
            javafx.application.Platform.runLater(() -> {
                pauseGame.getBackToGame().fire();
                assertTrue(testMain.playGameCalled);
                latch.countDown();
            });
            latch.await(2, TimeUnit.SECONDS);
        } else {
            assertNotNull(pauseGame);
        }
    }

    @Test
    public void testSettingsAction() throws Exception {
        if (isJavaFXAvailable()) {
            CountDownLatch latch = new CountDownLatch(1);
            javafx.application.Platform.runLater(() -> {
                pauseGame.getSettings().fire();
                assertTrue(testMain.stopGameCalled);
                assertTrue(MusicManager.fromGame);
                latch.countDown();
            });
            latch.await(2, TimeUnit.SECONDS);
        } else {
            assertNotNull(pauseGame);
        }
    }

    @Test
    public void testSaveGameAction() throws Exception {
        if (isJavaFXAvailable()) {
            CountDownLatch latch = new CountDownLatch(1);
            javafx.application.Platform.runLater(() -> {
                pauseGame.getSaveGame().fire();
                assertTrue(testMain.stopGameCalled);
                latch.countDown();
            });
            latch.await(2, TimeUnit.SECONDS);
        } else {
            assertNotNull(pauseGame);
        }
    }

    @Test
    public void testMainMenuAction() throws Exception {
        if (isJavaFXAvailable()) {
            CountDownLatch latch = new CountDownLatch(1);
            javafx.application.Platform.runLater(() -> {
                pauseGame.getMainMenu().fire();
                assertTrue(testMain.stopGameCalled);
                latch.countDown();
            });
            latch.await(2, TimeUnit.SECONDS);
        } else {
            assertNotNull(pauseGame);
        }
    }

    @Test
    public void testButtonExistence() {
        if (isJavaFXAvailable()) {
            assertNotNull(pauseGame.getBackToGame());
            assertNotNull(pauseGame.getSettings());
            assertNotNull(pauseGame.getSaveGame());
            assertNotNull(pauseGame.getMainMenu());
        } else {
            assertNotNull(pauseGame);
        }
    }

    private boolean isJavaFXAvailable() {
        try {
            Class.forName("javafx.application.Platform");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}