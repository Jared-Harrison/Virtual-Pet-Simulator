package petgame;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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

/**
 * Manages the save feature of our virtual pet game
 * 
 * This class handles the save game screen of the Cobra Chicken Simulator game. 
 * It allows the user to select a save slot from 5 options, diplays a confimation popup, then return to the main screen.
 * 
 * The application extends JavaFX's {@link Application} class.
 * 
 * @author Jared
 * @version 1.0
 */

public class saveGame extends Application{
    private BorderPane root;
    private Button selectedButton;
    private Button confirmButton;
    private int saveNum;
    private Main main;

    /**
     * Constructor for the saveGame screen.
     * 
     * @param main The main application instance to return to after saving.
     */

    public saveGame(Main main){
        this.main = main;
    }

     /**
     * Initializes the save game screen, including UI components such as buttons, title, and image.
     * 
     * @param primaryStage The primary stage for this application.
     */
    public void start(Stage primaryStage) {
        root = new BorderPane();

        // Title
        Text subtitle = new Text("Save Game");
        subtitle.setFont(Font.font("lucida console", FontWeight.BOLD, 36));
        subtitle.setStyle( "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");
        subtitle.setFill(Color.WHITE);
        VBox titleBox = new VBox(5, subtitle);
        titleBox.setPadding(new Insets(100, 0, 0, 0));
        titleBox.setAlignment(javafx.geometry.Pos.CENTER);

        // Buttons
        Button save1 = new Button("SAVE 1");
        Button save2 = new Button("SAVE 2");
        Button save3 = new Button("SAVE 3");
        Button save4 = new Button("SAVE 4");
        Button save5 = new Button("SAVE 5");
        Button goBackButton = new Button("Back");
        Button[] slots = {save1,save2,save3,save4,save5};

        // create confirmation button
        confirmButton = new Button("Confirm Selection");
        confirmButton.getStyleClass().add("MainMenuButton");
        confirmButton.setStyle("-fx-pref-width: 300px;");
        confirmButton.setDisable(true); // start with it disabled

        confirmButton.setOnAction(e -> {
            if (selectedButton != null) {
               boolean loadStatus = new ConfirmationPopup("Confirm Save File", "Are you sure you want to save the game to this save file?").getStatus();
               if (loadStatus == true){
                   readFile(selectedButton);
                   try {
                       main.start(primaryStage);
                   } catch (Exception e1) {
                       // TODO Auto-generated catch block
                       e1.printStackTrace();
                   } 
               }    
           }
       });


        // Styling
        save1.getStyleClass().add("SaveLoadButton");
        save2.getStyleClass().add("SaveLoadButton");
        save3.getStyleClass().add("SaveLoadButton");
        save4.getStyleClass().add("SaveLoadButton");
        save5.getStyleClass().add("SaveLoadButton");
        goBackButton.getStyleClass().add("BackButton");

        for (Button slot : slots) {
            slot.setOnAction(e -> {

                for (Button b : slots) {
                    b.setStyle(""); // or reset to default style
                }

                slot.setStyle("-fx-border-color: #FFD700;");
                selectedButton = slot; // Store selected button
                confirmButton.setDisable(false); // Enable confirmation
            });
        }

        // Actions
        goBackButton.setOnAction(e -> {
            try {
                new Main().start(primaryStage);
            } catch (Exception e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }            
        });
        

        // Generate background layout
        VBox topLeftBox = new VBox(goBackButton);
        topLeftBox.setAlignment(javafx.geometry.Pos.TOP_LEFT);
        topLeftBox.setPadding(new javafx.geometry.Insets(10));

        // Add elements to BorderPane
        root.setTop(new VBox(topLeftBox, titleBox)); 
        BorderPane.setAlignment(titleBox, javafx.geometry.Pos.CENTER);

        // Load the image and add them to the Stage
        Image floppyDiskImage = new Image(getClass().getResource("/images/floppy_disk.png").toExternalForm());

        // Create an array to store button containers
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null) { 

                ImageView imageView = new ImageView(floppyDiskImage);
                imageView.setFitWidth(75); // Adjust size
                imageView.setFitHeight(75);

                slots[i].setGraphic(imageView);
                slots[i].setContentDisplay(ContentDisplay.TOP);

                slots[i].setAlignment(Pos.CENTER);
                slots[i].setGraphicTextGap(20);
            }
        }

        // create the image box
        HBox ImageLayout = new HBox(10, save1, save2, save3, save4, save5);
        ImageLayout.setAlignment(javafx.geometry.Pos.CENTER);

        // create vbox of both sets of buttons
        VBox buttonBox = new VBox(15, ImageLayout, confirmButton);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);
        VBox.setMargin(confirmButton, new Insets(10,0,0,0));


        // Set the background
        setBackground(root);


        // store border and buttons in the center
        StackPane centerContainer = new StackPane(buttonBox);
        centerContainer.setAlignment(javafx.geometry.Pos.CENTER);
        StackPane.setMargin(buttonBox, new Insets(-150, 0, 0, 0));
        root.setCenter(centerContainer);

        // Set the scene
        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setTitle("Save Game - Cobra Chicken Simulator");
        primaryStage.show();
    }

    /**
     * Main method to launch the JavaFX application.
     * 
     * @param args The command-line arguments passed to the application.
     */
    public static void main(String[] args) {
        launch(args);
    }

    
    /**
     * Sets the background image for the given root pane.
     * This method attempts to load an image from the specified path and set it as the background.
     * If the image cannot be loaded, an error message is printed to the console.
     * 
     * @param root The root pane of the scene to set the background for.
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
     * Reads the selected save file based on the button clicked.
     * The method sets the save number and writes the pet data to the corresponding save file.
     * 
     * @param confButton The button that triggered this action, representing a save slot.
     */
    public void readFile(Button confButton){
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

            // get pet information
            writeToSave(saveNum);

    }

    /**
     * Writes the pet data to the selected save file.
     * If the save file does not exist, it creates a new one. The pet data includes 
     * the pet's type, name, health, sleep, fullness, happiness, and score.
     * 
     * @param saveNum The save slot number to write the data to.
     */
    public void writeToSave(int saveNum) {

        // Load save data if any
        JSONObject saveData;
        try (FileReader reader = new FileReader("petSaves.json")) {
            saveData = (JSONObject) new JSONParser().parse(reader);
        } catch (IOException | ParseException e) {
            saveData = new JSONObject(); 
        }

        // The sprite to get the data from
        PetSprite sprite = main.sprite;

        JSONObject petData = new JSONObject();
        petData.put("petType", sprite.getType());
        petData.put("petName", sprite.getPetName());
        petData.put("health", sprite.getVitals().getHealth());
        petData.put("sleep", sprite.getVitals().getSleep());
        petData.put("fullness", sprite.getVitals().getFullness());
        petData.put("happiness", sprite.getVitals().getHappiness());
        petData.put("score", Score.getScoreInstance().getScore());

        String saveKey = String.valueOf(saveNum);  // The key is the save number as a string
        saveData.put(saveKey, petData);

        try (FileWriter file = new FileWriter("petSaves.json")) {
            file.write(saveData.toJSONString());
            System.out.println("Saved pet to slot " + saveKey);

            writeToCurrent(sprite.getPetName(), sprite.getType(), sprite.getVitals());
        } catch (IOException e) {
            System.err.println("Error saving pet selection:");
            e.printStackTrace();
        }
    }


    /**
     * Writes the pet data to the current save file (petSelection.json).
     * The pet data includes the pet's name, type, health, sleep, fullness, happiness, and score.
     * 
     * @param petName The pet's name.
     * @param petType The pet's type (represented by a long value).
     * @param vitals The pet's vitals containing health, sleep, fullness, and happiness.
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
            showSaveSuccessfulPopup();
        } catch (IOException e) {
            System.err.println("Error saving pet selection:");
            e.printStackTrace();
        }
    }

    /**
     * Displays a popup message indicating the game has been successfully saved.
     */
    public void showSaveSuccessfulPopup() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Save Successful");
        alert.setHeaderText(null);
        alert.setContentText("Your game has been successfully saved!");
        alert.showAndWait();
    }

    /**
     * Gets the current sleep level.
     *
     * @return The current sleep value.
     */
    public BorderPane getRoot(){
        return root;
    }
    /**
     * Gets the current confirm button.
     *
     * @return The current confirmed button value.
     */
    public Button getConfirmButton(){
        return confirmButton;
    }
    /**
     * Gets the current selected button.
     *
     * @return The selected button.
     */
    public Button getSelectedButton(){
        return selectedButton;
    }
    /**
     * Set the confirm button
     *
     * @param The new confirm button.
     */
    public void setSelectedButton(Button button){
        this.selectedButton = button;
    }
    /**
     * Gets the current save number slot.
     *
     * @return The current save number.
     */
    public int getSaveNum(){
        return saveNum;
    }
    /**
     * Sets the current save slot number.
     *
     * @param The new save number value.
     */
    public void setSaveNum(int saveNum){
        this.saveNum = saveNum;
    }
    /**
     * Gets the current main.
     *
     * @return The main.
     */
    public Main getMain(){
        return main;
    }
    
}

