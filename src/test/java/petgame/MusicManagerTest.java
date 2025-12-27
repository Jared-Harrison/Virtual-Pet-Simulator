package petgame;


import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import javafx.application.Platform;
import java.util.concurrent.CountDownLatch;

/**
 * JUnit test class for MusicManager.
 * Tests logical functionality such as music toggling and autoplay setup.
 */
public class MusicManagerTest {
     // Ensures JavaFX is initialized before running tests
     @BeforeAll
    public static void init() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await();
        
    }
 
     /**
      * Test that autoPlayMusic correctly initializes the MediaPlayer and sets isPlaying to true.
      */
     @Test
     public void testAutoPlayMusic() {
         MusicManager manager = new MusicManager();
         manager.autoPlayMusic();
 
         assertNotNull(MusicManager.mediaPlayer, "MediaPlayer should be initialized.");
         assertTrue(MusicManager.isPlaying, "Music should be playing after autoPlayMusic is called.");
     }
 
     /**
      * Test toggling music from play to pause and back.
      */
     @Test
     public void testToggleMusic() {
         MusicManager manager = new MusicManager();
         manager.autoPlayMusic();
  
         manager.toggleMusic();
         assertFalse(MusicManager.isPlaying, "Music should be paused after first toggle.");
 
         manager.toggleMusic();
         assertTrue(MusicManager.isPlaying, "Music should resume playing after second toggle.");
 
         assertTrue(MusicManager.userInput, "User input flag should be true after toggling.");
     }
}
