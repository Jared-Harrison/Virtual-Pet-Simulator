package petgame;

import javafx.scene.control.Button;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.json.simple.JSONObject;

class LoadGameMenuTest {

    private LoadGameMenu loadGameMenu;

    @BeforeAll
    static void initJfx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(() -> {
            latch.countDown();
        });
        if (!latch.await(5, TimeUnit.SECONDS)) {
            throw new ExceptionInInitializerError("JavaFX failed to initialize");
        }
    }

    @Test
    void testGetSetStatus() {
        loadGameMenu = new LoadGameMenu();
        loadGameMenu.setStatus(true);
        assertTrue(loadGameMenu.getStatus());
        
        loadGameMenu.setStatus(false);
        assertFalse(loadGameMenu.getStatus());
    }

    @Test
    void testWriteToCurrent(@TempDir Path tempDir) throws Exception {
        AtomicReference<Exception> exception = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        Platform.runLater(() -> {
            try {
                loadGameMenu = new LoadGameMenu();
                File tempFile = tempDir.resolve("petSelection.json").toFile();
                String petName = "TestPet";
                long petType = 1;
                vitals testVitals = new vitals(80, 70, 90, 85);
                
                loadGameMenu.writeToCurrent(petName, petType, testVitals);
                assertTrue(tempFile.exists());
            } catch (Exception e) {
                exception.set(e);
            } finally {
                latch.countDown();
            }
        });
        
        latch.await(5, TimeUnit.SECONDS);
        if (exception.get() != null) {
            throw exception.get();
        }
    }

    @Test
    void testReadPetSelectionValidFile(@TempDir Path tempDir) throws Exception {
        AtomicReference<Exception> exception = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        Platform.runLater(() -> {
            try {
                loadGameMenu = new LoadGameMenu();
                File tempFile = tempDir.resolve("testSaves.json").toFile();
                
                JSONObject saveData = new JSONObject();
                JSONObject petData = new JSONObject();
                petData.put("health", 80L);
                petData.put("sleep", 70L);
                petData.put("fullness", 90L);
                petData.put("happiness", 85L);
                petData.put("petName", "TestPet");
                petData.put("petType", 1L);
                petData.put("score", 100L);
                
                saveData.put("1", petData);
                
                try (FileWriter file = new FileWriter(tempFile)) {
                    file.write(saveData.toJSONString());
                }
                
                loadGameMenu.readPetSelection(tempFile.getAbsolutePath(), 1);
                assertTrue(loadGameMenu.getStatus());
            } catch (Exception e) {
                exception.set(e);
            } finally {
                latch.countDown();
            }
        });
        
        latch.await(5, TimeUnit.SECONDS);
        if (exception.get() != null) {
            throw exception.get();
        }
    }

    @Test
    void testReadFileValidSelection() throws Exception {
        AtomicReference<Exception> exception = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        Platform.runLater(() -> {
            try {
                loadGameMenu = new LoadGameMenu();
                Button testButton = new Button("SAVE 1");
                assertDoesNotThrow(() -> loadGameMenu.readFile(testButton));
            } catch (Exception e) {
                exception.set(e);
            } finally {
                latch.countDown();
            }
        });
        
        latch.await(5, TimeUnit.SECONDS);
        if (exception.get() != null) {
            throw exception.get();
        }
    }
}