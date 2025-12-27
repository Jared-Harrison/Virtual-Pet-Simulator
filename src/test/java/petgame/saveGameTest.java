package petgame;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.stage.Stage;

class saveGameTest {

    private static Main mockMain;
    private static PetSprite mockSprite;
    private static Stage primaryStage;

    @BeforeAll
    static void initJfx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(() -> {
            primaryStage = new Stage();
            latch.countDown();
        });
        if (!latch.await(5, TimeUnit.SECONDS)) {
            throw new ExceptionInInitializerError("JavaFX failed to initialize");
        }

        mockMain = new Main();
        mockSprite = PetSprite.getInstance(new vitals(80, 70, 90, 85), 1);
        mockSprite.setPetName("TestPet");
        mockMain.sprite = mockSprite;
    }

    @Test
    void testConstructor() {
        saveGame saveGame = new saveGame(mockMain);
        assertNotNull(saveGame);
        assertEquals(mockMain, saveGame.getMain());
    }

    @Test
    void testReadFileButtonSelection() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            saveGame saveGame = new saveGame(mockMain);
            Button testButton = new Button("SAVE 3");
            saveGame.readFile(testButton);
            assertEquals(3, saveGame.getSaveNum());
            latch.countDown();
        });
        latch.await(5, TimeUnit.SECONDS);
    }

    @Test
    void testWriteToSave(@TempDir Path tempDir) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        File tempFile = tempDir.resolve("petSaves.json").toFile();

        JSONObject initialData = new JSONObject();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(initialData.toJSONString());
        }

        Platform.runLater(() -> {
            try {
                saveGame saveGame = new saveGame(mockMain);
                saveGame.setSaveNum(1);
                
                saveGame.writeToSave(1);

                assertTrue(tempFile.exists());
                assertTrue(tempFile.length() > 0);

                JSONParser parser = new JSONParser();
                try (FileReader reader = new FileReader(tempFile)) {
                    JSONObject savedData = (JSONObject) parser.parse(reader);
                    JSONObject petData = (JSONObject) savedData.get("1");
                    
                    assertNotNull(petData);
                    assertEquals("TestPet", petData.get("petName"));
                    assertEquals(1L, petData.get("petType"));
                }
            } catch (Exception e) {
                fail("Exception occurred: " + e.getMessage());
            } finally {
                latch.countDown();
            }
        });
        latch.await(5, TimeUnit.SECONDS);
    }

    @Test
    void testWriteToCurrent(@TempDir Path tempDir) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        File tempFile = tempDir.resolve("petSelection.json").toFile();

        Platform.runLater(() -> {
            try {
                saveGame saveGame = new saveGame(mockMain);
                
                String petName = "TestPet";
                long petType = 1;
                vitals testVitals = new vitals(80, 70, 90, 85);
                
                saveGame.writeToCurrent(petName, petType, testVitals);

                assertTrue(tempFile.exists());
                assertTrue(tempFile.length() > 0);

                JSONParser parser = new JSONParser();
                try (FileReader reader = new FileReader(tempFile)) {
                    JSONObject petData = (JSONObject) parser.parse(reader);
                    
                    assertEquals("TestPet", petData.get("petName"));
                    assertEquals(1L, petData.get("petType"));
                    assertEquals(80L, petData.get("health"));
                    assertEquals(70L, petData.get("sleep"));
                    assertEquals(90L, petData.get("fullness"));
                    assertEquals(85L, petData.get("happiness"));
                }
            } catch (Exception e) {
                fail("Exception occurred: " + e.getMessage());
            } finally {
                latch.countDown();
            }
        });
        latch.await(5, TimeUnit.SECONDS);
    }

    @Test
    void testButtonInitialization() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                saveGame saveGame = new saveGame(mockMain);
                saveGame.start(primaryStage);
                
                assertNotNull(saveGame.getSelectedButton());
                assertNotNull(saveGame.getConfirmButton());
                assertTrue(saveGame.getConfirmButton().isDisabled());
                
                Button testButton = new Button("SAVE 1");
                testButton.fire();
                saveGame.setSelectedButton(testButton);
                saveGame.getConfirmButton().setDisable(false);
                
                assertFalse(saveGame.getConfirmButton().isDisabled());
            } catch (Exception e) {
                fail("Exception occurred: " + e.getMessage());
            } finally {
                latch.countDown();
            }
        });
        latch.await(5, TimeUnit.SECONDS);
    }
}