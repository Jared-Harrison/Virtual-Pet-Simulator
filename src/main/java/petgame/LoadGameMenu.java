package petgame;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

/**
 * Loads a saved game from 1 of 5 slots from petSaves.json
 * 
 * LoadGameMenu provides a graphical user interface
 * for selecting and loading saved game files. The menu allows users to
 * select from multiple save slots and confirm their selection.
 * 
 * @author Jared
 * @version 1.0
 */
public class LoadGameMenu extends Application {
    private BorderPane root;
    private Button selectedButton;
    private Button confirmButton;
    private PetSprite sprite;
    private Stage primaryStage;
    private boolean status;

    /**
     * LoadGame is a nested class that handles game loading operations.
     */
    public class LoadGame {
        private Main mainInstance;
    
        /**
         * Constructs a LoadGame instance.
         * 
         * @param mainInstance The main game instance.
         */
        public LoadGame(Main mainInstance) {
            this.mainInstance = mainInstance;
        }
    }    

    /**
     * Starts the Load Game menu as a JavaFX application.
     * 
     * @param primaryStage The primary stage for the JavaFX application.
     */
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Initialize root layout
        root = new BorderPane();

        // Create Title
        Text subtitle = new Text("Load Game");
        subtitle.setFont(Font.font("lucida console", FontWeight.BOLD, 36));
        subtitle.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");
        subtitle.setFill(Color.WHITE);
        VBox titleBox = new VBox(5, subtitle);
        titleBox.setPadding(new Insets(100, 0, 0, 0));
        titleBox.setAlignment(Pos.CENTER);

        // Generate buttons for save slots
        Button save1 = new Button("SAVE 1");
        Button save2 = new Button("SAVE 2");
        Button save3 = new Button("SAVE 3");
        Button save4 = new Button("SAVE 4");
        Button save5 = new Button("SAVE 5");
        Button goBackButton = new Button("Back");
        Button[] slots = {save1, save2, save3, save4, save5};

        // Create confirmation button
        confirmButton = new Button("Confirm Selection");
        confirmButton.getStyleClass().add("MainMenuButton");
        confirmButton.setStyle("-fx-pref-width: 300px;");
        confirmButton.setDisable(true); // Start disabled until a save slot is selected

        // Load the game on confirmation button
        confirmButton.setOnAction(e -> {
            if (selectedButton != null) {
                boolean loadStatus = new ConfirmationPopup("Confirm Save File", "Are you sure you want to load the game from this save file?").getStatus();
                if (loadStatus) {
                    readFile(selectedButton);
                    if (status) {
                        Main main = new Main();
                        try {
                            main.start(primaryStage);
                        } catch (Exception e1) {
                            e1.printStackTrace();
                        }   
                    }          
                }
            }
        });

        // Styling for buttons
        save1.getStyleClass().add("SaveLoadButton");
        save2.getStyleClass().add("SaveLoadButton");
        save3.getStyleClass().add("SaveLoadButton");
        save4.getStyleClass().add("SaveLoadButton");
        save5.getStyleClass().add("SaveLoadButton");
        goBackButton.getStyleClass().add("BackButton");

        // Handle save slot selection
        for (Button slot : slots) {
            slot.setOnAction(e -> {
                for (Button b : slots) {
                    b.setStyle(""); // Reset all button styles
                }
                slot.setStyle("-fx-border-color: #FFD700;"); // Highlight selected button
                selectedButton = slot;
                confirmButton.setDisable(false); // Enable confirmation button
            });
        }

        // Go back button action
        goBackButton.setOnAction(e -> {
            VirtualPetMainMenu mainMenu = new VirtualPetMainMenu();
            mainMenu.start(primaryStage);
        });        

        // Make the layout
        VBox topLeftBox = new VBox(goBackButton);
        topLeftBox.setAlignment(Pos.TOP_LEFT);
        topLeftBox.setPadding(new Insets(10));
        root.setTop(new VBox(topLeftBox, titleBox)); 
        BorderPane.setAlignment(titleBox, Pos.CENTER);

        // Load the floppy disk image for save buttons
        Image floppyDiskImage = new Image(getClass().getResource("/images/floppy_disk.png").toExternalForm());
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null) { 
                ImageView imageView = new ImageView(floppyDiskImage);
                imageView.setFitWidth(75);
                imageView.setFitHeight(75);
                slots[i].setGraphic(imageView);
                slots[i].setContentDisplay(ContentDisplay.TOP);
                slots[i].setAlignment(Pos.CENTER);
                slots[i].setGraphicTextGap(20);
            }
        }

        // Create layout for save buttons
        HBox imageLayout = new HBox(10, save1, save2, save3, save4, save5);
        imageLayout.setAlignment(Pos.CENTER);

        // Organize buttons in a VBox
        VBox buttonBox = new VBox(15, imageLayout, confirmButton);
        buttonBox.setAlignment(Pos.CENTER);
        VBox.setMargin(confirmButton, new Insets(10, 0, 0, 0));

        // Set background
        setBackground(root);

        // Store layout in a StackPane
        StackPane centerContainer = new StackPane(buttonBox);
        centerContainer.setAlignment(Pos.CENTER);
        StackPane.setMargin(buttonBox, new Insets(-150, 0, 0, 0));
        root.setCenter(centerContainer);

        // Set the scene
        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("Load Game - Cobra Chicken Simulator");
        primaryStage.show();
    }




/**
     * The main entry point of the application.
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Sets the background image for the given pane.
     * @param root The pane to set the background for.
     */
    public void setBackground(Pane root) {
        try {
            Image backgroundImage = new Image(getClass().getResource("/images/background.jpg").toExternalForm());
            BackgroundImage bgImage = new BackgroundImage(
                backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, 
                BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, true, true)
            );
            root.setBackground(new Background(bgImage));
        } catch (Exception e) {
            System.err.println("Error loading background image");
        }
    }

    /**
     * Reads the selected save file based on the button pressed.
     * @param confButton The button corresponding to the save slot.
     */
    public void readFile(Button confButton) {
        int saveNum;
            
        switch (confButton.getText()) {
            case "SAVE 1":
                saveNum = 1;
                break;
            case "SAVE 2":
                saveNum = 2;
                break;
            case "SAVE 3":
                saveNum = 3;
                break;
            case "SAVE 4":
                saveNum = 4;
                break;
            case "SAVE 5":
                saveNum = 5;
                break;
            default:
                saveNum = -1; 
                System.err.println("Invalid save slot selection.");
                return;
        }

        // Load the save file
        readPetSelection("petSaves.json", saveNum);
    }     

    /**
     * Reads the pet selection from the specified save file.
     * @param fname The name of the file to read from.
     * @param saveNum The save slot number.
     */
    public void readPetSelection(String fname, int saveNum) {
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader(fname)) {
            // Parse the JSON file
            Object obj = parser.parse(reader);
            JSONObject petSaves = (JSONObject) obj; 
    
            // Convert saveNum to a string key (since JSON keys are strings)
            String saveKey = String.valueOf(saveNum);
            System.out.println(saveKey);
    
            // Check if the key exists
            if (!petSaves.containsKey(saveKey)) {
                System.out.println("Save number " + saveNum + " not found.");
                saveFailPopup(saveNum);
                status = false;
                return;
            }

            // Retrieve the pet data
            JSONObject petData = (JSONObject) petSaves.get(saveKey);
    
            // Extract values
            long health = (long) petData.get("health");
            long sleep = (long) petData.get("sleep");
            long fullness = (long) petData.get("fullness");
            long happiness = (long) petData.get("happiness");
            String petName = (String) petData.get("petName");
            long type = (long) petData.get("petType");
            long score = (long) petData.get("score");
    
            // Create vitals and update sprite
            vitals vitals = new vitals((int) health, (int) sleep, (int) fullness, (int) happiness);
            sprite = PetSprite.getInstance(vitals, 0);
            sprite.setPetName(petName);
            Score.getScoreInstance().setScoreValue((int) score);

            // Write current save
            writeToCurrent(petName, type, vitals);
    
        } catch (IOException | ParseException e) {
            e.printStackTrace();
            System.out.println("Error reading pet selection file.");
            saveFailPopup(saveNum);
            status = false;
            return;
        }
        System.out.println("Loading Save Slot: " + saveNum);
        status = true;
    }
 
    /**
     * Writes the current pet selection to a save file that the main file will read.
     * @param petName The name of the pet.
     * @param petType The type of the pet.
     * @param vitals The vitals of the pet.
     */
    public void writeToCurrent(String petName, long petType, vitals vitals) {
        JSONObject petData = new JSONObject();
        petData.put("petType", petType);
        petData.put("petName", petName);
        petData.put("health", vitals.getHealth());
        petData.put("sleep", vitals.getSleep());
        petData.put("fullness", vitals.getFullness());
        petData.put("happiness", vitals.getHappiness());
        petData.put("score", Score.getScoreInstance().getScore());

        try (FileWriter file = new FileWriter("petSelection.json")) {
            file.write(petData.toJSONString());
            System.out.println("Saved: " + petType + " named " + petName);
        } catch (IOException e) {
            System.err.println("Error saving pet selection:");
            e.printStackTrace();
        }
    }

    /**
     * Displays a popup message when loading a save slot fails.
     * @param saveNum The save slot number that failed to load.
     */
    public void saveFailPopup(int saveNum) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Failed to Load slot" + saveNum);
        alert.setHeaderText(null);
        alert.setContentText("The file you are trying to load is empty");
        alert.showAndWait();
    }

    /**
     * Sets boolean status for testing purposes
     * @return true of false depending on status
     */
    public boolean getStatus(){
        return status;
    }

     /**
     * Sets boolean status for testing purposes
     * @param status The value of new status.
     */
    public void setStatus(boolean status){
        this.status = status;
    }
}
