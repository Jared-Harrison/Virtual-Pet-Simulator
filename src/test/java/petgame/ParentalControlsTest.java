package petgame;

import org.json.simple.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.json.simple.parser.JSONParser;
import java.io.FileReader;
import java.time.LocalTime;
import java.io.FileWriter;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;


class ParentalControlsTest {

    private ParentalControls parentalControls;

    @BeforeEach
    void setUp() {
        parentalControls = new ParentalControls();
    }

    @Test
    void testInitialState() {
        assertFalse(parentalControls.isTimeRestrictionEnabled());
        assertEquals(LocalTime.of(8, 0), parentalControls.getAllowedStartTime());
        assertEquals(LocalTime.of(20, 0), parentalControls.getAllowedEndTime());
        assertEquals(0, parentalControls.getTotalPlayTime());
        assertEquals(0, parentalControls.getPlaySessions());
    }

    @Test
    void testTimeRestrictions() {
        // Test with time restrictions disabled
        assertTrue(parentalControls.isPlayAllowed());

        // Test with time restrictions enabled
        parentalControls = new ParentalControls();

        parentalControls.setIsTimeRestrictionEnabled(true);


        // Test specific times
        assertTrue(parentalControls.isPlayAllowed(LocalTime.of(12, 0)));  // Within allowed time
        assertFalse(parentalControls.isPlayAllowed(LocalTime.of(7, 0)));  // Before start time
        assertFalse(parentalControls.isPlayAllowed(LocalTime.of(21, 0))); // After end time
    }



    @Test
    void testRestrictionMessage() {
        String message = parentalControls.getRestrictionMessage();
        assertTrue(message.contains("08:00"));
        assertTrue(message.contains("20:00"));
    }


}