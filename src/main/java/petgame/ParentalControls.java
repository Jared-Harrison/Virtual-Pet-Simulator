/**
 * The ParentalControls class provides functionality for managing parental control settings
 * in the pet game. It includes features for time restrictions, play time tracking,
 * and pet revival capabilities.
 */
package petgame;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ParentalControls {
    /** Hardcoded password for accessing parental controls */
    private static final String PASSWORD = "1234";

    /** Filename for storing parental control settings */
    private static final String SETTINGS_FILE = "parentalSettings.json";

    /** Flag indicating whether time restrictions are enabled */
    private boolean timeRestrictionEnabled = false;

    /** Start time of allowed play period */
    private LocalTime allowedStartTime;

    /** End time of allowed play period */
    private LocalTime allowedEndTime;

    /** Total accumulated play time in seconds */
    private long totalPlayTime = 0;

    /** Count of play sessions */
    private int playSessions = 0;

    /** Timestamp when current session started */
    private long sessionStartTime = 0;

    /** JSON object containing pet save data */
    private JSONObject petSaves;

    /** Dropdown for selecting pets to revive */
    private ComboBox<String> saveDropdown;

    /** List of pet saves that can be revived */
    List<String> savesToRevive = new ArrayList<>();

    /**
     * Constructs a new ParentalControls instance with default settings
     * and loads any saved settings from file.
     */
    public ParentalControls() {
        // Set reasonable defaults that will be overwritten by loadSettings()
        this.timeRestrictionEnabled = false;
        this.allowedStartTime = LocalTime.of(8, 0);
        this.allowedEndTime = LocalTime.of(20, 0);
        this.totalPlayTime = 0;
        this.playSessions = 0; // Reset play sessions to 0 on initialization

        readJSON("petSaves.json");
        loadSettings(); // This will preserve any existing settings except playSessions
    }

    /**
     * Displays a password dialog to authenticate parental control access.
     *
     * @param primaryStage The parent stage for dialog positioning
     * @param onSuccess Runnable to execute after successful authentication
     */
    public void showPasswordDialog(Stage primaryStage, Runnable onSuccess) {
        Stage passwordStage = new Stage();
        passwordStage.setTitle("Parental Controls - Enter Password");

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        Button submitButton = new Button("Submit");
        submitButton.setOnAction(e -> {
            if (passwordField.getText().equals(PASSWORD)) {
                passwordStage.close();
                showParentalControls(primaryStage);
                if (onSuccess != null) onSuccess.run();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Incorrect Password");
                alert.setContentText("Please enter the correct password.");
                alert.showAndWait();
            }
        });

        layout.getChildren().addAll(
                new Label("Enter Parental Controls Password:"),
                passwordField,
                submitButton
        );

        passwordStage.setScene(new Scene(layout, 300, 200));
        passwordStage.show();
    }

    /**
     * Displays the main parental controls interface with configuration tabs.
     *
     * @param stage The stage to display the controls on
     */
    private void showParentalControls(Stage stage) {
        Stage controlsStage = new Stage();
        controlsStage.setTitle("Parental Controls");

        // Load saved settings
        loadSettings();

        // Create tabs
        TabPane tabPane = new TabPane();

        // Time Restrictions Tab
        Tab restrictionsTab = new Tab("Time Restrictions");
        restrictionsTab.setClosable(false);
        restrictionsTab.setContent(createRestrictionsTab());

        // Statistics Tab
        Tab statsTab = new Tab("Play Statistics");
        statsTab.setClosable(false);
        statsTab.setContent(createStatisticsTab());

        // Time Restrictions Tab
        Tab reviveTab = new Tab("Revive Pet");
        reviveTab.setClosable(false);
        reviveTab.setContent(createReviveTab());

        tabPane.getTabs().addAll(restrictionsTab, statsTab, reviveTab);

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().add(tabPane);

        controlsStage.setScene(new Scene(layout, 500, 400));
        controlsStage.show();
    }

    /**
     * Creates the time restrictions configuration tab.
     *
     * @return VBox containing the restrictions UI components
     */
    private VBox createRestrictionsTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(15));

        // Time restriction toggle
        CheckBox enableRestrictions = new CheckBox("Enable Time Restrictions");
        enableRestrictions.setSelected(timeRestrictionEnabled);

        // Start time picker
        HBox startTimeBox = new HBox(10);
        startTimeBox.setAlignment(Pos.CENTER_LEFT);
        Label startLabel = new Label("Allowed Start Time:");
        Spinner<Integer> startHour = new Spinner<>(0, 23, allowedStartTime.getHour());
        Spinner<Integer> startMinute = new Spinner<>(0, 59, allowedStartTime.getMinute());
        startTimeBox.getChildren().addAll(startLabel, startHour, new Label(":"), startMinute);

        // End time picker
        HBox endTimeBox = new HBox(10);
        endTimeBox.setAlignment(Pos.CENTER_LEFT);
        Label endLabel = new Label("Allowed End Time:");
        Spinner<Integer> endHour = new Spinner<>(0, 23, allowedEndTime.getHour());
        Spinner<Integer> endMinute = new Spinner<>(0, 59, allowedEndTime.getMinute());
        endTimeBox.getChildren().addAll(endLabel, endHour, new Label(":"), endMinute);

        // Save button
        Button saveButton = new Button("Save Settings");
        saveButton.setOnAction(e -> {
            timeRestrictionEnabled = enableRestrictions.isSelected();
            allowedStartTime = LocalTime.of(startHour.getValue(), startMinute.getValue());
            allowedEndTime = LocalTime.of(endHour.getValue(), endMinute.getValue());
            saveSettings();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Settings Saved");
            alert.setContentText("Your parental control settings have been saved.");
            alert.showAndWait();
        });

        layout.getChildren().addAll(enableRestrictions, startTimeBox, endTimeBox, saveButton);
        return layout;
    }

    /**
     * Creates the play statistics display tab.
     *
     * @return VBox containing the statistics UI components
     */
    private VBox createStatisticsTab() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(15));

        // Calculate average
        double averagePlayTime = playSessions > 0 ? (double)totalPlayTime / playSessions : 0;

        // Display stats
        Label totalLabel = new Label(String.format("Total Play Time: %02d:%02d:%02d",
                totalPlayTime / 3600, (totalPlayTime % 3600) / 60, totalPlayTime % 60));
        totalLabel.setFont(Font.font(14));

        Label avgLabel = new Label(String.format("Average Play Time: %02d:%02d",
                (int)averagePlayTime / 60, (int)averagePlayTime % 60));
        avgLabel.setFont(Font.font(14));

        Label sessionsLabel = new Label("Total Play Sessions: " + playSessions);
        sessionsLabel.setFont(Font.font(14));

        // Reset button
        Button resetButton = new Button("Reset Statistics");
        resetButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        resetButton.setOnAction(e -> {
            totalPlayTime = 0;
            playSessions = 0;
            saveSettings();

            // Update displayed values
            totalLabel.setText(String.format("Total Play Time: %02d:%02d:%02d", 0, 0, 0));
            avgLabel.setText(String.format("Average Play Time: %02d:%02d", 0, 0));
            sessionsLabel.setText("Total Play Sessions: 0");
        });

        layout.getChildren().addAll(totalLabel, avgLabel, sessionsLabel, resetButton);
        return layout;
    }

    /**
     * Creates the pet revival tab.
     *
     * @return VBox containing the revival UI components
     */
    private VBox createReviveTab(){
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(15));

        Label instructionLabel = new Label("Select a pet to revive:");
        saveDropdown = new ComboBox<>();
        saveDropdown.getItems().addAll(savesToRevive);

        // Check if there are no pets to revive
        if (savesToRevive.isEmpty()) {
            instructionLabel.setText("There are no pets to revive.");
            saveDropdown.setDisable(true); // Disable dropdown if no pets to revive
        }

        Button reviveButton = new Button("Revive Pet");
        reviveButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        // Revive the selected pet when the button is clicked
        reviveButton.setOnAction(e -> {
            String selectedSave = saveDropdown.getValue();
            if (selectedSave != null) {
                revivePet(selectedSave); // Revive the selected pet
                saveDropdown.getItems().remove(selectedSave); // Remove from ComboBox
                savesToRevive.remove(selectedSave); // Remove from savesToRevive list

                // Re-check if no pets are left to revive
                if (savesToRevive.isEmpty()) {
                    instructionLabel.setText("There are no pets to revive.");
                    saveDropdown.setDisable(true); // Disable dropdown if no pets left
                }
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("No Pet Selected");
                alert.setHeaderText("Please select a pet to revive.");
                alert.showAndWait();
            }
        });

        layout.getChildren().addAll(instructionLabel, saveDropdown, reviveButton);
        return layout;
    }

    /**
     * Revives a pet by restoring its vital statistics to default values.
     *
     * @param saveNumber The save slot number of the pet to revive
     */
    public void revivePet(String saveNumber) {
        if (saveNumber == null || petSaves == null || !petSaves.containsKey(saveNumber)) {
            return;
        }

        JSONObject petData = (JSONObject) petSaves.get(saveNumber);
        if (petData == null || petData.get("petType") == null || petData.get("petName") == null) {
            return;
        }

        if (petData != null) {
            String petName = (String) petData.get("petName");
            long petType = (long) petData.get("petType");

            // Check for a valid petType
            if (petType < 0 || petType > 2) {
                System.out.println("Invalid pet type: " + petType);
                return;
            }

            // Revive logic
            switch ((int) petType) {
                case 0:
                    petData.put("health", 100);
                    petData.put("sleep", 100);
                    petData.put("fullness", 150);
                    petData.put("happiness", 200);
                    break;
                case 1:
                    petData.put("health", 200);
                    petData.put("sleep", 150);
                    petData.put("fullness", 100);
                    petData.put("happiness", 150);
                    break;
                case 2:
                    petData.put("health", 160);
                    petData.put("sleep", 150);
                    petData.put("fullness", 150);
                    petData.put("happiness", 200);
                    break;
                default:
                    System.out.println("Unknown pet type for save " + saveNumber);
                    return;
            }

            // Save changes to JSON file
            saveJSON();

            // Show success alert
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Pet Revived");
            alert.setHeaderText("Success!");
            alert.setContentText(petName + " has been successfully revived!");
            alert.showAndWait();
        }
    }

    /**
     * Starts tracking a new play session.
     */
    public synchronized void startPlaySession() {
        sessionStartTime = System.currentTimeMillis() / 1000;
        playSessions++;
        saveSettings();
    }

    /**
     * Ends the current play session and updates total play time.
     */
    public synchronized void endPlaySession() {
        if (sessionStartTime > 0) {
            long sessionEndTime = System.currentTimeMillis() / 1000;
            totalPlayTime += (sessionEndTime - sessionStartTime);
            sessionStartTime = 0;
            saveSettings();
        }
    }

    /**
     * Checks if play is currently allowed based on time restrictions.
     *
     * @return true if play is allowed, false otherwise
     */
    public boolean isPlayAllowed() {
        if (!timeRestrictionEnabled) return true;

        LocalTime now = LocalTime.now();
        return !now.isBefore(allowedStartTime) && !now.isAfter(allowedEndTime);
    }

    /**
     * Gets a formatted message describing the current time restrictions.
     *
     * @return String describing the allowed play times
     */
    public String getRestrictionMessage() {
        return String.format("Play time is restricted to between %s and %s",
                allowedStartTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                allowedEndTime.format(DateTimeFormatter.ofPattern("HH:mm")));
    }

    /**
     * Saves all parental control settings to the configuration file.
     */
    @SuppressWarnings("unchecked")
    private void saveSettings() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("timeRestrictionEnabled", timeRestrictionEnabled);
        jsonObject.put("allowedStartTime", allowedStartTime.toString());
        jsonObject.put("allowedEndTime", allowedEndTime.toString());
        jsonObject.put("totalPlayTime", totalPlayTime);
        jsonObject.put("playSessions", playSessions);

        try (FileWriter writer = new FileWriter(SETTINGS_FILE)) {
            writer.write(jsonObject.toJSONString());
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads parental control settings from the configuration file.
     */
    private void loadSettings() {
        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(SETTINGS_FILE)) {
            JSONObject settings = (JSONObject) parser.parse(reader);

            // Only overwrite values if they exist in the file
            if (settings.containsKey("timeRestrictionEnabled")) {
                timeRestrictionEnabled = (boolean) settings.get("timeRestrictionEnabled");
            }
            if (settings.containsKey("allowedStartTime")) {
                allowedStartTime = LocalTime.parse((String) settings.get("allowedStartTime"));
            }
            if (settings.containsKey("allowedEndTime")) {
                allowedEndTime = LocalTime.parse((String) settings.get("allowedEndTime"));
            }
            if (settings.containsKey("totalPlayTime")) {
                totalPlayTime = (long) settings.get("totalPlayTime");
            }
            // Don't load playSessions from file - always reset to 0 when game starts
            playSessions = 0;

        } catch (IOException | ParseException e) {
            // Only initialize defaults if file doesn't exist
            if (e instanceof IOException) {
                System.out.println("No settings file found, initializing new one");
                saveSettings(); // Save the defaults to create the file
            } else {
                System.err.println("Error parsing settings: " + e.getMessage());
            }
        }
    }

    /**
     * Reads pet save data from JSON file and identifies pets that can be revived.
     *
     * @param fname The filename of the pet saves JSON file
     */
    private void readJSON(String fname) {
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader(fname)) {
            // Parse the JSON file
            Object obj = parser.parse(reader);
            petSaves = (JSONObject) obj;
            for (Object key : petSaves.keySet()) {
                String saveNumber = (String) key; // The save number
                JSONObject petData = (JSONObject) petSaves.get(saveNumber);

                // Check if health is 0
                long health = (long) petData.get("health"); // JSON-simple treats numbers as Long
                if (health == 0) {
                    savesToRevive.add(saveNumber);
                }
            }

        } catch (IOException | ParseException e) {
            System.err.println("Error reading file: " + e.getMessage());
            petSaves = new JSONObject(); // Initialize empty if read fails
        }
    }

    /**
     * Saves pet data back to the JSON file.
     */
    private void saveJSON() {
        try (FileWriter writer = new FileWriter("petSaves.json")) {
            writer.write(petSaves.toJSONString());
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error saving pet data.");
        }
    }

    // Getters and Setters

    /**
     * Checks if time restrictions are enabled.
     *
     * @return true if time restrictions are enabled, false otherwise
     */
    public boolean isTimeRestrictionEnabled() {
        return timeRestrictionEnabled;
    }

    /**
     * Gets the allowed start time for play sessions.
     *
     * @return LocalTime representing the start of allowed play period
     */
    public LocalTime getAllowedStartTime() {
        return allowedStartTime;
    }

    /**
     * Gets the allowed end time for play sessions.
     *
     * @return LocalTime representing the end of allowed play period
     */
    public LocalTime getAllowedEndTime() {
        return allowedEndTime;
    }

    /**
     * Gets the total accumulated play time.
     *
     * @return Total play time in seconds
     */
    public long getTotalPlayTime() {
        return totalPlayTime;
    }

    /**
     * Gets the count of play sessions.
     *
     * @return Number of play sessions
     */
    public int getPlaySessions() {
        return playSessions;
    }

    /**
     * Gets the timestamp when the current session started.
     *
     * @return Unix timestamp in seconds of session start
     */
    public long getSessionStartTime() {
        return sessionStartTime;
    }

    /**
     * Gets the pet saves data.
     *
     * @return JSONObject containing all pet save data
     */
    public JSONObject getPetSaves() {
        return petSaves;
    }

    /**
     * Gets the list of saves that can be revived.
     *
     * @return List of save slot numbers that can be revived
     */
    public List<String> getSavesToRevive() {
        return savesToRevive;
    }

    /**
     * Gets the save selection dropdown.
     *
     * @return ComboBox for selecting saves to revive
     */
    public ComboBox<String> getSaveDropdown() {
        return saveDropdown;
    }

    /**
     * Gets the parental controls password.
     *
     * @return The password string
     */
    public static String getPassword() {
        return PASSWORD;
    }

    /**
     * Gets the settings filename.
     *
     * @return The settings filename
     */
    public static String getSettingsFile() {
        return SETTINGS_FILE;
    }

    /**
     * Checks if play would be allowed at a specific time.
     *
     * @param testTime The time to check
     * @return true if play would be allowed at testTime, false otherwise
     */
    public boolean isPlayAllowed(LocalTime testTime) {
        if (!timeRestrictionEnabled) return true;
        return !testTime.isBefore(allowedStartTime) && !testTime.isAfter(allowedEndTime);
    }

    /**
     * Sets whether time restrictions are enabled.
     *
     * @param val true to enable time restrictions, false to disable
     */
    public void setIsTimeRestrictionEnabled(boolean val) {
        this.timeRestrictionEnabled = val;
    }
}