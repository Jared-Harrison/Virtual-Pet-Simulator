package petgame;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Node;    
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class VirtualPetMainMenuTest {

    private static VirtualPetMainMenu mainMenu;
    private static Stage primaryStage;

    @BeforeAll
    public static void initJFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(() -> {
            latch.countDown();
        });
        if (!latch.await(5, TimeUnit.SECONDS)) {
            throw new ExceptionInInitializerError("JavaFX failed to initialize");
        }
    }

    @Test
    public void testStageInitialization() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        
        Platform.runLater(() -> {
            try {
                primaryStage = new Stage();
                mainMenu = new VirtualPetMainMenu();
                mainMenu.start(primaryStage);
                
                assertNotNull(mainMenu.getScene(), "Scene should not be null");
                assertNotNull(mainMenu.getScene().getRoot(), "Root pane should exist");
                
                latch.countDown();
            } catch (Exception e) {
                fail("Exception during test: " + e.getMessage());
            }
        });
        
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Test timed out");
    }

    @Test
public void testButtonExistence() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    
    Platform.runLater(() -> {
        try {
            primaryStage = new Stage();
            mainMenu = new VirtualPetMainMenu();
            mainMenu.start(primaryStage);
            Scene scene = mainMenu.getScene();
            
            System.out.println("Testing buttons in: " + scene.getRoot());
            
            assertTrue(containsButtonWithText(scene.getRoot(), "New Game"), 
                "New Game button missing");
            assertTrue(containsButtonWithText(scene.getRoot(), "Load Game"), 
                "Load Game button missing");
            assertTrue(containsButtonWithText(scene.getRoot(), "Exit"), 
                "Exit button missing");
            
            latch.countDown();
        } catch (Exception e) {
            fail("Exception during test: " + e.getMessage());
        }
    });
    
    assertTrue(latch.await(5, TimeUnit.SECONDS), "Test timed out");
}

private boolean containsButtonWithText(Parent parent, String text) {
    for (Node node : parent.getChildrenUnmodifiable()) {
        if (node instanceof Button && ((Button)node).getText().trim().equalsIgnoreCase(text)) {
            return true;
        }
        if (node instanceof Parent) {
            if (containsButtonWithText((Parent)node, text)) {
                return true;
            }
        }
    }
    return false;
}

    private boolean containsButtonWithText(Scene scene, String text) {
        return scene.getRoot().getChildrenUnmodifiable().stream()
            .filter(node -> node instanceof Button)
            .map(node -> (Button) node)
            .anyMatch(button -> text.equals(button.getText()));
    }

    @Test
    public void testSubtitleExists() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        
        Platform.runLater(() -> {
            try {
                primaryStage = new Stage();
                mainMenu = new VirtualPetMainMenu();
                mainMenu.start(primaryStage);
                Scene scene = mainMenu.getScene();
                
                boolean subtitleFound = scene.getRoot().getChildrenUnmodifiable().stream()
                    .filter(node -> node instanceof Text)
                    .map(node -> (Text) node)
                    .anyMatch(text -> text.getText().contains("By: Alex, Fayzan, Jared, Jenusan, and Tennyson"));
                
                assertTrue(subtitleFound, "Subtitle text not found");
                
                latch.countDown();
            } catch (Exception e) {
                fail("Exception during test: " + e.getMessage());
            }
        });
        
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Test timed out");
    }

    @AfterEach
    public void cleanup() {
        Platform.runLater(() -> {
            if (primaryStage != null) {
                primaryStage.close();
            }
        });
    }
}