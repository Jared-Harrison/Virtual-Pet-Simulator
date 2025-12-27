package petgame;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * This class handles music control and settings interface for the Pet Game.
 * It allows the user to toggle background music and adjust volume settings.
 *
 * @author Alexander Mallalieu
 * @version 1.0
 */
public class MusicManager extends Application {

    /** MediaPlayer instance used for playing background music. */
    public static MediaPlayer mediaPlayer;

    /** Indicates whether the settings screen was accessed from within the game. */
    public static boolean fromGame;

    /** Indicates whether the user has manually changed the music settings. */
    public static boolean userInput;

    /** Tracks whether the music is currently playing. */
    public static boolean isPlaying;

    /** Current volume level for the media player (0 to 100). */
    public static double volume;

    /**
     * Initializes the primary stage with predefined width, height, title,
     * and disables resizing.
     *
     * @param stage The stage to be configured.
     */
    public void makeStage(Stage stage) {
        try {
            stage.setWidth(1000);
            stage.setHeight(700);
            stage.setTitle("Cobra Chicken Simulator - Music Manager");
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * The main entry point of the JavaFX application.
     *
     * @param args Command-line arguments.
     * @throws Exception if an error occurs during application startup.
     */
    public static void main(String[] args) throws Exception{
        launch(args);
    }

    /**
     * Starts the application UI, sets up the music settings screen
     * with toggle and volume controls.
     *
     * @param stage The primary stage for this application.
     * @throws Exception if an error occurs during scene setup.
     */
    public void start(Stage stage) throws Exception {
        makeStage(stage);
        StackPane pane = new StackPane();
        Scene scene = new Scene(pane);

        VBox vbox = new VBox();
        StackPane.setAlignment(vbox, Pos.TOP_CENTER);
        StackPane.setMargin(vbox, new Insets(250, 150, 275, 150));
        vbox.setAlignment(Pos.TOP_CENTER);
        vbox.setPadding(new Insets(10));

        vbox.setBackground(new Background(new BackgroundFill(
            Color.web("#777"), 
            CornerRadii.EMPTY,   
            Insets.EMPTY         
        )));

        vbox.setBorder(new Border(new BorderStroke(
            Color.BLACK, 
            BorderStrokeStyle.SOLID, 
            new CornerRadii(0), 
            new BorderWidths(2) 
        )));

        Image bgImage = new Image(getClass().getResource("/images/background.jpg").toExternalForm());

        Button backBtn = new Button("Back");
        backBtn.setAlignment(Pos.CENTER);
        backBtn.getStyleClass().add("BackButton");
        StackPane.setAlignment(backBtn, Pos.TOP_LEFT);
        StackPane.setMargin(backBtn, new Insets(10, 0, 0, 10)); 
        backBtn.setOnAction(event -> {
            if (fromGame) {
                try {
                    new Main().start(stage);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                new VirtualPetMainMenu().start(stage);
            }
        });


        BackgroundImage backgroundImage = new BackgroundImage(
            bgImage,
            BackgroundRepeat.NO_REPEAT,
            BackgroundRepeat.NO_REPEAT,
            BackgroundPosition.DEFAULT,
            new BackgroundSize(
            100, 100,
            true, true, 
            true, true 
            )
        );

        pane.setBackground(new Background(backgroundImage));

        Label head = new Label();
        head.setText("Settings");
        head.setTextFill(Color.WHITE);
        head.setAlignment(Pos.TOP_CENTER);
        head.setFont(Font.font("Lucida Console", FontWeight.BOLD,36));
        head.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");
        pane.setMargin(head, new Insets(-300,0,0,0));

        Label toggle = new Label();
        toggle.setText("Toggle Music:");
        toggle.setTextFill(Color.WHITE);
        toggle.setAlignment(Pos.TOP_LEFT);
        toggle.setFont(Font.font("lucida console", 15));

        Image play = new Image(getClass().getResource("/images/play.png").toExternalForm());
        ImageView playView = new ImageView(play);
        playView.setFitWidth(30);  
        playView.setFitHeight(30); 

        Image pause = new Image(getClass().getResource("/images/pause.png").toExternalForm());
        ImageView pauseView = new ImageView(pause);
        pauseView.setFitWidth(30);  
        pauseView.setFitHeight(30); 
        Button toggleBtn = new Button();
        toggleBtn.setPrefHeight(20);

        if (isPlaying) {
            toggleBtn.setGraphic(pauseView);
        } else {
            toggleBtn.setGraphic(playView);
        }

        toggleBtn.setAlignment(Pos.CENTER);
        toggleBtn.setStyle("-fx-background-color: #FFFFFF; -fx-cursor: hand;");
        toggleBtn.setOnAction(event -> {
            if (isPlaying) {
                toggleBtn.setGraphic(playView);
                toggleMusic();
            } else {
                toggleBtn.setGraphic(pauseView);
                toggleMusic(); 
            }
        });

        HBox toggleRow = new HBox(10);
        toggleRow.setAlignment(Pos.CENTER); 
        toggleRow.getChildren().addAll(toggle, toggleBtn);
        toggleRow.setPadding(new Insets(20,0,0,0));

        Label control = new Label();
        control.setText("Volume Control:");
        control.setTextFill(Color.WHITE);
        control.setAlignment(Pos.TOP_LEFT);
        control.setFont(Font.font("lucida console",15));
        
        if (volume == 0 && !userInput) {
            volume = 50;
        }

        Slider volumeSlider = new Slider(0, 100, volume);
        volumeSlider.setPrefWidth(200); 

        mediaPlayer.setVolume(volume / 100);

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            volume = newVal.doubleValue();
            mediaPlayer.setVolume(newVal.doubleValue() / 100.0);
        });

        HBox sliderRow = new HBox(10);
        sliderRow.setAlignment(Pos.CENTER);
        sliderRow.getChildren().addAll(control, volumeSlider);
        sliderRow.setPadding(new Insets(20,0,0,0));

        vbox.getChildren().add(toggleRow);
        vbox.getChildren().add(sliderRow);
        pane.getChildren().add(head);
        pane.getChildren().add(vbox);
        pane.getChildren().add(backBtn);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Loads and plays the background music automatically with indefinite looping.
     */
    public void autoPlayMusic() {
        try {
            String path = getClass().getResource("/music/background_music.wav").toExternalForm();
            Media media = new Media(path);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayer.play();
            isPlaying = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Toggles music playback state between play and pause.
     * Also sets userInput to true.
     */
    public void toggleMusic() {
        userInput = true;
        if (mediaPlayer != null && isPlaying == true) {
            mediaPlayer.pause();
            isPlaying = false;
        } else if (mediaPlayer != null && isPlaying == false) {
            mediaPlayer.play();
            isPlaying = true;
        }
    }
}
