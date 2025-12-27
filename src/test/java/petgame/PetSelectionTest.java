package petgame;

import org.json.simple.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

class PetSelectionTest {

    private PetSelection petSelection;

    @BeforeEach
    void setUp() {
        petSelection = new PetSelection();
    }

    @Test
    void testInitialSelectionState() {
        assertEquals(-1, petSelection.getSelectedPetIndex(),
                "Should start with no pet selected");
    }

    @Test
    void testPetTypeConstants() {
        String[] names = PetSelection.getPetNames();
        assertEquals("DOG", names[0]);
        assertEquals("CHICKEN", names[1]);
        assertEquals("MONKEY", names[2]);

        assertEquals(3, PetSelection.getDescriptions().length);
        assertEquals(3, PetSelection.getPetImages().length);
    }

    @Test
    void testSaveSelection() throws Exception {
        // Test data
        String testPetName = "TestPet";
        String[] types = {"DOG", "CHICKEN", "MONKEY"};

        for (int i = 0; i < types.length; i++) {
            // Delete any existing test file
            Files.deleteIfExists(new File("petSelection.json").toPath());

            // Save selection
            petSelection.saveSelection(types[i], testPetName);

            // Verify file was created
            assertTrue(new File("petSelection.json").exists());

            // Verify content (simplified - would need JSON parsing in real test)
            assertTrue(Files.readString(new File("petSelection.json").toPath())
                    .contains(testPetName));
        }
    }

    @Test
    void testSaveSelectionData() {
        // Test dog stats
        JSONObject dogData = getSavedDataForType("DOG");
        assertEquals(100L, dogData.get("health"));
        assertEquals(100L, dogData.get("sleep"));
        assertEquals(150L, dogData.get("fullness"));
        assertEquals(200L, dogData.get("happiness"));

        // Test chicken stats
        JSONObject chickenData = getSavedDataForType("CHICKEN");
        assertEquals(200L, chickenData.get("health"));
        assertEquals(150L, chickenData.get("sleep"));
        assertEquals(100L, chickenData.get("fullness"));
        assertEquals(150L, chickenData.get("happiness"));

        // Test monkey stats
        JSONObject monkeyData = getSavedDataForType("MONKEY");
        assertEquals(160L, monkeyData.get("health"));
        assertEquals(150L, monkeyData.get("sleep"));
        assertEquals(150L, monkeyData.get("fullness"));
        assertEquals(200L, monkeyData.get("happiness"));
    }

    private JSONObject getSavedDataForType(String petType) {
        petSelection.saveSelection(petType, "TestPet");
        try {
            String content = Files.readString(new File("petSelection.json").toPath());
            return (JSONObject) new org.json.simple.parser.JSONParser().parse(content);
        } catch (Exception e) {
            fail("Failed to parse saved data");
            return null;
        }
    }

    @Test
    void testDefaultCaseInSaveSelection() {
        // Test unknown type defaults to DOG
        JSONObject data = getSavedDataForType("UNKNOWN");
        assertEquals(0L, data.get("petType")); // Defaults to DOG (0)
        assertEquals(100L, data.get("health")); // Dog stats
    }
}