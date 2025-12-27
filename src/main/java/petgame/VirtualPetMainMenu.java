package petgame;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.scene.image.ImageView;

/**
 * The main menu screen of the virtual pet game.
 * 
 * This class sets up and displays the main menu where users can choose to start a new game, load an existing game,
 * view a tutorial, configure parental controls, adjust settings, or exit the game.
 * 
 * @author Jared, Alex, Jenusan, Fayzan, Tennyson
 * @version 1.0
 */

public class VirtualPetMainMenu extends Application {

      /**
     * The entry point for the application. Initializes the main menu.
     * 
     * @param primaryStage The primary stage for the JavaFX application.
     */

     Scene scene;
    @Override
    public void start(Stage primaryStage) {

        if (MusicManager.isPlaying == false && MusicManager.userInput == false) {
            new MusicManager().autoPlayMusic();
        }

        makeStage(primaryStage);

        Image titleImage = new Image(getClass().getResource("/images/title_image.png").toExternalForm());
        ImageView titleImageView = new ImageView(titleImage);
        titleImageView.setPreserveRatio(true);
        titleImageView.setFitWidth(400); // or any size that fits your layout

        Image animals = new Image(getClass().getResource("/images/animals.png").toExternalForm());
        ImageView animalsView = new ImageView(animals);
        animalsView.setPreserveRatio(true);
        animalsView.setFitWidth(300); // or any size that fits your layout

        Text subtitle = new Text("By: Alex, Fayzan, Jared, Jenusan, and Tennyson");
        subtitle.setFont(Font.font("lucida console", 18));
        subtitle.setFill(Color.BLACK);
        

        // Create buttons for the main menu
        Button newGameButton = new Button("New Game");
        Button loadGameButton = new Button("Load Game");
        Button tutorialButton = new Button("Tutorial");
        Button parentalControlsButton = new Button("Parental Controls");
        Button settingsButton = new Button("Settings");
        Button exitButton = new Button("Exit");

        // Styling
        newGameButton.getStyleClass().add("MainMenuButton");
        loadGameButton.getStyleClass().add("MainMenuButton");
        tutorialButton.getStyleClass().add("MainMenuButton");
        tutorialButton.setStyle("-fx-pref-width: 220px;");
        parentalControlsButton.getStyleClass().add("MainMenuButton");
        parentalControlsButton.setStyle("-fx-pref-width: 220px;");
        settingsButton.getStyleClass().add("MainMenuButton");
        exitButton.getStyleClass().add("MainMenuButton");


        // Determine where each button goes when selected
        newGameButton.setOnAction(e -> {
            PetSelection petSelection = new PetSelection();
            petSelection.start(primaryStage);
        });
        loadGameButton.setOnAction(e -> new LoadGameMenu().start(primaryStage));
        tutorialButton.setOnAction(e -> {
            Tutorial tutorial = new Tutorial();
            tutorial.start(primaryStage);
        });
        exitButton.setOnAction(e -> primaryStage.close());
        parentalControlsButton.setOnAction(e -> {
            new ParentalControls().showPasswordDialog(primaryStage, () -> {
            });
        });
        settingsButton.setOnAction(e -> {
            try {
                MusicManager.fromGame = false;
                new MusicManager().start(primaryStage);
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        });

        // Create the layout
        HBox tutorialRow = new HBox(10);
        tutorialRow.getChildren().add(tutorialButton);
        tutorialRow.getChildren().add(parentalControlsButton);
        tutorialRow.setAlignment(Pos.CENTER);

        VBox buttonBox = new VBox(10, newGameButton, loadGameButton, tutorialRow, settingsButton, exitButton);
        buttonBox.setPadding(new Insets(40, 0 ,0 ,0));
        buttonBox.setAlignment(Pos.CENTER);

        VBox layout = new VBox(10, titleImageView, animalsView, buttonBox, subtitle);
        layout.setAlignment(javafx.geometry.Pos.CENTER);
        VBox.setMargin(animalsView, new Insets(-250,0,0,0));
        VBox.setMargin(titleImageView, new Insets(-150,0,0,0));
        VBox.setMargin(buttonBox, new Insets(-100,0,0,0));


        // Add Background
        setBackground(layout);

        // Scene and Stage
        scene = new Scene(layout, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Cobra Chicken Simulator - Main Menu");
        primaryStage.show();
    }

    /**
     * Sets the background image of the given root pane.
     * Attempts to load an image from the specified path and apply it as the background.
     * 
     * @param root The root pane where the background will be set.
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
     * The main method to launch the JavaFX application.
     * 
     * @param args The command-line arguments passed to the application.
     */
    public static void main(String[] args) {
        launch(args);
    }
    /**
     * Initializes the properties of the main stage, such as the size and title.
     * 
     * @param stage The primary stage of the application.
     */
    public void makeStage(Stage stage) {
        try {
            stage.setWidth(1000);
            stage.setHeight(700);
            stage.setTitle("Pet Game");
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Gets the current scene.
     *
     * @return The current scene.
     */
    public Scene getScene(){
        return scene;
    }
}
