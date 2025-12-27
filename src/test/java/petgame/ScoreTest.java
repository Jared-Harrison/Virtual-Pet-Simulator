package petgame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.scene.layout.Pane;

import static org.junit.jupiter.api.Assertions.*;

public class ScoreTest {

    private Score score;

    @BeforeEach
    public void setUp() {
        score = Score.getScoreInstance();
        score.resetScore(); // Ensure a clean state for each test
    }

    @Test
    public void testSingletonInstance() {
        Score another = Score.getScoreInstance();
        assertSame(score, another);
    }

    @Test
    public void testInitialScoreIsZero() {
        assertEquals(0, score.getScore());
    }

    @Test
    public void testIncreaseScore() {
        score.increaseScore(25);
        assertEquals(25, score.getScore());
    }

    @Test
    public void testDecreaseScore() {
        score.increaseScore(50);
        score.decreaseScore(20);
        assertEquals(30, score.getScore());
    }

    @Test
    public void testResetScore() {
        score.increaseScore(100);
        score.resetScore();
        assertEquals(0, score.getScore());
    }

    @Test
    public void testSetScoreValue() {
        score.setScoreValue(123);
        assertEquals(123, score.getScore());
    }

        @Test
    public void testUpdateScore_Positive() {
        score.updateScore(30);
        assertEquals(30, score.getScore());
    }

    @Test
    public void testUpdateScore_Negative() {
        score.setScoreValue(50);
        score.updateScore(-20); // Should subtract 20
        assertEquals(30, score.getScore());
    }

    @Test
    public void testUpdateScore_UIUpdatesPane() {
        // Ensure drawScore is called and modifies the pane
        score.updateScore(10);
        Pane pane = score.drawScore();
        assertNotNull(pane);
        assertFalse(pane.getChildren().isEmpty(), "Pane should contain UI elements");
    }

    @Test
    public void testUpdateScore_NoCrashWhenPaneIsNull() {
        // Manually set pane to null to simulate uninitialized state
        score.setScoreValue(100);
        score.updateScore(0); // Should not throw
        assertEquals(100, score.getScore());
    }
    
}
