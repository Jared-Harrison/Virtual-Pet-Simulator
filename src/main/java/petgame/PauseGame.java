package petgame;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * This class is the pause menu accessed in the main gameplay screen
 * 
 * Represents the pause menu for the pet game,
 * allowing users to resume, access settings, save the game, or return to the main menu.
 * 
 * @author Jared, Alex
 * @version 1.0
 */

public class PauseGame extends Application {
    private Button BackToGame;
    private Button Settings;
    private Button SaveGame;
    private Button MainMenu;
    
    private Main mainApp; 

    /**
     * Constructs a PauseGame instance with the given main application.
     * 
     * @param main The main application instance
     */
    public PauseGame(Main main){
        this.mainApp = main;
        BackToGame = new Button("Resume");
        Settings = new Button("Settings");
        SaveGame = new Button("Save Game");
        MainMenu = new Button("Quit To Main Menu");
    }

    /**
     * Starts the pause menu window.
     * 
     * @param stage The primary stage for this application
     */
    public void start(Stage stage){
        Stage popupStage = new Stage();
        makeStage(popupStage);

        popupStage.initModality(Modality.APPLICATION_MODAL); // Blocks interaction with main window
        popupStage.setTitle("Confirmation");

        // Confirmation message
        Text heading = new Text("Game Paused");
        heading.setFont(Font.font("Lucida Console", FontWeight.BOLD, 40));
        heading.setFill(Color.BLACK);
        

        // Button styling
        BackToGame.getStyleClass().add("MainMenuButton");
        Settings.getStyleClass().add("MainMenuButton");
        SaveGame.getStyleClass().add("MainMenuButton");
        MainMenu.getStyleClass().add("MainMenuButton");

        // Button sizes
        BackToGame.setMinWidth(200);
        BackToGame.setMinHeight(40);
        Settings.setMinWidth(200);
        Settings.setMinHeight(40);
        SaveGame.setMinWidth(200);
        SaveGame.setMinHeight(40);
        MainMenu.setMinWidth(200);
        MainMenu.setMinHeight(40);

        // Button actions
        BackToGame.setOnAction(e -> {
            mainApp.playGame();
            popupStage.close();
        });
        Settings.setOnAction(e -> {
            try {
                popupStage.close();
                mainApp.stopGame();
                MusicManager.fromGame = true;
                new MusicManager().start(stage);
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        }); 
        SaveGame.setOnAction(e -> {
            popupStage.close();
            mainApp.stopGame();
            new saveGame(mainApp).start(stage);
        });
        MainMenu.setOnAction(e -> {
            popupStage.close();
            mainApp.stopGame();
            new VirtualPetMainMenu().start(stage);
        });

        // Layout for buttons
        VBox buttonBox = new VBox(15, BackToGame, Settings, SaveGame, MainMenu);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);

        // Main layout
        VBox layout = new VBox(60, heading, buttonBox);
        layout.setAlignment(javafx.geometry.Pos.CENTER);
        layout.setPadding(new javafx.geometry.Insets(15));
        layout.setStyle("-fx-background-color: lightgray;");

        // Set scene
        Scene popupScene = new Scene(layout, 300, 150);
        popupScene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        popupStage.setScene(popupScene);
        popupStage.showAndWait(); // Wait until user closes the pop-up
    }

    /**
     * Configures the stage with predefined settings such as width, height, and title.
     * 
     * @param stage The stage to be configured
     */
    public void makeStage(Stage stage) {
        try {
            stage.setWidth(600);
            stage.setHeight(410);
            stage.setTitle("Pet Game");
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * The main entry point for the application.
     * 
     * @param args Command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    /**
     * Gets the back button.
     *
     * @return The back button.
     */
    public Button getBackToGame(){
        return BackToGame;
    }

    /**
     * Gets the settings button.
     *
     * @return The settings button.
     */
    public Button getSettings(){
        return Settings;
    }
    /**
     * Gets the main menu button.
     *
     * @return The main menu button.
     */
    public Button getMainMenu(){
        return MainMenu;
    }
    /**
     * Gets the save game button.
     *
     * @return The save game button.
     */
    public Button getSaveGame(){
        return SaveGame;
    }
}
