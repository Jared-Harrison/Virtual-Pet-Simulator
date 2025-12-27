package petgame;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorInput;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.util.Duration;
import petgame.PetSprite.PetState;

/**
 * The Main class is the entry point for the Virtual Pet Game.
 * It extends javafx.application.Application to launch a JavaFX GUI.
 *
 * This class is responsible for initializing the game environment.
 *
 * The game allows interaction through commands (Feed, Play, Sleep, Gift, etc.), and reflects
 * changes in real-time as the pet's state evolves.
 *
 * @author Jenusan, Alex, Tennyson, Jared, Fayzan
 * @version 1.0
 */
public class Main extends Application {

    /**
     * Launches the JavaFX application.
     * @param args command-line arguments
     */
    public static void main(String args[]) {
        launch(args);
    }

    public ParentalControls parentalControls;
    private long sessionStartTime;
    public PetSprite sprite;
    private VBox vitalsBox;
    private VBox pauseMenu;
    private Label petNameLabel;
    private Stage stage;
    private ImageView spriteView;
    private ArrayList<String> activeWarnings = new ArrayList();
    private Alert currentAlert = null;
    private static boolean alertCooldown = false;
    public Timeline timeline;


    /**
     * Initializes and starts the game UI, sets up the pet sprite, inventory,
     * score system, parental control checks, vitals display, and the main game loop.
     *
     * @param stage the primary stage for this JavaFX application
     * @throws Exception if there is a failure loading resources or scenes
     */
    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        this.parentalControls = new ParentalControls();

        // Check parental controls before starting
        if (!parentalControls.isPlayAllowed()) {
            showTimeRestrictionAlert();
            return;
        }

        // Start tracking play session
        parentalControls.startPlaySession();
        this.sessionStartTime = System.currentTimeMillis();
        readPetSelection();
        makeStage(stage);
        Group root = createInventoryScoreActionGroup();

        pauseMenu = pauseButton();
        root.getChildren().add(pauseMenu);

        vitalsBox = createVitalsBox();
        root.getChildren().add(vitalsBox);

        stage.setOnCloseRequest(event -> {
            timeline.stop(); 
        });


        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setTitle("Pet Game");
        stage.setScene(scene);
        stage.show();

        startHelloPrinting(root);
    }

    /**
     * Reads the pet's saved stats and preferences from a JSON file (petSelection.json).
     * Initializes the PetSprite instance accordingly.
     */
    public void readPetSelection() {
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader("petSelection.json")) {
            JSONObject petData = (JSONObject) parser.parse(reader);
            long health = (long) petData.get("health");
            long sleep = (long) petData.get("sleep");
            long fullness = (long) petData.get("fullness");
            long happiness = (long) petData.get("happiness");
            long type = (long) petData.get("petType");
            String petName = (String) petData.get("petName");

            vitals vitals = new vitals((int) health, (int) sleep, (int) fullness, (int) happiness);
            sprite = PetSprite.getInstance(vitals, (int)type);
            sprite.setPetName(petName);

            switch ((int) type) {
                case 0:  
                    sprite.getInstance().getVitals().setMaxHealth(100);
                    sprite.getInstance().getVitals().setMaxHappiness(200);
                    sprite.getInstance().getVitals().setMaxFullness(150);
                    sprite.getInstance().getVitals().setMaxSleep(100);                    
                    break;
                case 1:  
                    sprite.getInstance().getVitals().setMaxHealth(200);
                    sprite.getInstance().getVitals().setMaxHappiness(150);
                    sprite.getInstance().getVitals().setMaxFullness(100);
                    sprite.getInstance().getVitals().setMaxSleep(150);     
                    break;
                case 2:  
                    sprite.getInstance().getVitals().setMaxHealth(160);
                    sprite.getInstance().getVitals().setMaxHappiness(200);
                    sprite.getInstance().getVitals().setMaxFullness(150);
                    sprite.getInstance().getVitals().setMaxSleep(150);     
                    break;
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
            System.out.println("Error reading pet selection file.");
        }
    }

    /**
     * Creates and assembles the UI group containing the inventory bar,
     * action/command menu, pet sprite, and score display.
     *
     * @return the fully constructed root 
     */
    public Group createInventoryScoreActionGroup() {
        Group root = new Group();
        Pane scorePane = Score.getScoreInstance().drawScore();
        Inventory.createInventory(root);
        Commands.createCommandMenu(root);
        addSpriteToCenter(root);
        root.getChildren().add(scorePane);
        setBackground(root);
        return root;
    }

    /**
     * Creates the pause button that opens the pause menu and pauses the game loop.
     *
     * @return a VBox containing the pause button UI
     */
    public VBox pauseButton(){
        Image pauseImage = new Image(getClass().getResource("/images/pause-button.png").toExternalForm());

        ImageView pauseImageView = new ImageView(pauseImage);
        pauseImageView.setFitWidth(25);  
        pauseImageView.setFitHeight(25); 

        Button pauseButton = new Button();
        pauseButton.setGraphic(pauseImageView); 

        pauseButton.setOnAction(e -> {
            writeToCurrent(sprite.getPetName(), sprite.getType(), sprite.getVitals());
            timeline.pause();
            PauseGame pause = new PauseGame(this); 
            pause.start(stage);
        });

        VBox topCenterBox = new VBox(pauseButton);
        topCenterBox.setAlignment(Pos.TOP_CENTER);  
        topCenterBox.setSpacing(10);            
        topCenterBox.setLayoutX(502);            
        topCenterBox.setLayoutY(20);            
        return topCenterBox;
    }

    /**
     * Stops the game timeline, pausing all game updates.
     */
    public void stopGame() {
        Commands.getCommandInstance().setisRunning(false);
        Commands.getCommandInstance().setisOpen(false);
        Inventory.getInstance().refillItems();
        timeline.stop();
    }

    /**
     * Resumes the game timeline, restarting game updates.
     */
    public void playGame() {
        timeline.play();
    }

    /**
     * Adds the pet's sprite and name label to the center of the screen.
     *
     * @param root the root node to which the sprite is added
     */
    public void addSpriteToCenter(Group root) {
        try {
            Image spriteImage = new Image(getClass().getResource("images/" + PetSprite.getInstance().getSpritePic()).toExternalForm());
            spriteView = new ImageView(spriteImage);
            spriteView.setFitWidth(spriteImage.getWidth() * 0.4);
            spriteView.setFitHeight(spriteImage.getHeight() * 0.4);
            spriteView.setX(500 - spriteView.getFitWidth() / 2);
            spriteView.setY(350 - spriteView.getFitHeight() / 1.6);
            root.getChildren().add(spriteView);

            petNameLabel = new Label(PetSprite.getInstance().getPetName());
            petNameLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white; -fx-background-color: black; -fx-padding: 5px;");
            petNameLabel.setLayoutX(spriteView.getX() + spriteView.getFitWidth() / 2 - petNameLabel.getWidth() / 2);
            petNameLabel.setLayoutY(spriteView.getY() - 30);
            root.getChildren().add(petNameLabel);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading sprite image.");
        }
    }

    /**
     * Sets the background image for the game window.
     *
     * @param root the root node to apply the background to
     */
    public void setBackground(Group root) {
        try {
            Image backgroundImage = new Image(getClass().getResource("/images/background.jpg").toExternalForm());
            BackgroundImage bgImage = new BackgroundImage(
                backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, 
                BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, true, true));
            Pane backgroundPane = new Pane();
            backgroundPane.setPrefSize(1000, 700);
            backgroundPane.setBackground(new Background(bgImage));
            root.getChildren().add(0, backgroundPane);
        } catch (Exception e) {
            System.err.println("Error loading background image");
        }
    }

    /**
     * Sets the size, title, and resizability of the main game window.
     *
     * @param stage the main JavaFX stage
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

    int count;
    /**
     * Starts the main game loop that runs every second.
     * Updates pet vitals, animation, warnings, and sprite state.
     *
     * @param root the root group for rendering UI updates
     */
    public void startHelloPrinting(Group root) {
        timeline = new Timeline(
            new KeyFrame(Duration.seconds(1), e -> {
                if (!parentalControls.isPlayAllowed()) {
                    Platform.runLater(() -> {
                        showTimeRestrictionAlert();
                        parentalControls.endPlaySession();
                        Commands.getCommandInstance().setisOpen(false);
                        stage.close();
                    });
                    return;
                }
                count+=1;
                if(count%3 == 0){
                    if(sprite.getCurrentState() == PetState.HUNGRY){
                        PetSprite.getInstance().getVitals().decreaseHealth(5);
                        PetSprite.getInstance().getVitals().decreaseHappiness(5);
                    }else{
                        PetSprite.getInstance().getVitals().decreaseHealth(2);
                        PetSprite.getInstance().getVitals().decreaseHappiness(2);
                    }
                    PetSprite.getInstance().getVitals().decreaseFullness(2);
                    PetSprite.getInstance().getVitals().decreaseSleep(2);
                    PetSprite.getInstance().getVitals().decreaseHappiness(2);

                    checkForWarnings();
                    sprite.updateState();
                    System.out.println(sprite.getCurrentState());
                
                    
                    Platform.runLater(() -> {
                        updateVitalBox(root);
                    });
                }
                if (count % 1 == 0 && sprite.getCurrentState() == PetState.NORMAL){
                    Platform.runLater(() -> {
                        if (sprite.getSpritePic().equals("normal_" + sprite.getType() + ".png")) {
                            sprite.setSpritePic("normal2_" + sprite.getType() + ".png");
                        } else {
                            sprite.setSpritePic("normal_" + sprite.getType() + ".png");
                        }
                    });
                }


                if (count %10 == 0){
                    Inventory.getInstance().refillItems();
                if(Commands.getCommandInstance().getisRunning())
                  return;
                if(!Inventory.getInstance().getOpenInventory()){
                  Inventory.getInstance().removeHotBar(root);
                  root.getChildren().add(Inventory.getInstance().drawInventoryBar());
               }
               else{
                  Iterator <Node> iterator = root.getChildren().iterator();
                  while (iterator.hasNext()){
                     Node node = iterator.next();
                     if(node.getUserData()!=null&&node.getUserData().equals("inventoryBox")){
                        root.getChildren().remove(node);
                        Inventory.getInstance().drawFullInventory(root);
                        break;
                     }
                  }
               }
                }

                Image newSpriteImage = new Image(getClass().getResource("images/" + sprite.getSpritePic()).toExternalForm());
                spriteView.setImage(newSpriteImage);
            })
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /**
     * Checks the pet's vitals and determines if any warning messages need to be shown.
     * Warnings include low health, hunger, sleep, or happiness.
     */
    public void checkForWarnings() {
        activeWarnings.clear(); 

        if (PetSprite.getInstance().getVitals().getHealth() < (PetSprite.getInstance().getVitals().getMaxHealth() * 0.25)) {
            activeWarnings.add("Your pet's health is low!\n");
        }
        if (PetSprite.getInstance().getVitals().getSleep() < (PetSprite.getInstance().getVitals().getMaxSleep() * 0.25)) {
            activeWarnings.add("Your pet is very sleepy!\n");
        }
        if (PetSprite.getInstance().getVitals().getFullness() < (PetSprite.getInstance().getVitals().getMaxFullness() * 0.25)) {
            activeWarnings.add("Your pet is very hungry!\n");
        }
        if (PetSprite.getInstance().getVitals().getHappiness() < (PetSprite.getInstance().getVitals().getMaxHappiness() * 0.25)) {
            activeWarnings.add("Your pet is very unhappy!\n");
        }
        if (PetSprite.getInstance().getVitals().getHealth() <= 0) {
            activeWarnings.remove("Your pet's health is low!\n");
        }
        if (PetSprite.getInstance().getVitals().getSleep() <= 0) {
            activeWarnings.remove("Your pet is very sleepy!\n");
        }
        if (PetSprite.getInstance().getVitals().getFullness() <= 0) {
            activeWarnings.remove("Your pet is very hungry!\n");
        }
        if (PetSprite.getInstance().getVitals().getHappiness() <= 0) {
            activeWarnings.remove("Your pet is very unhappy!\n");
        }

        if (!activeWarnings.isEmpty()) {
            displayWarnings();
        }    
    }

    /**
     * Displays active warning messages in a pop-up alert.
     * Prevents multiple alerts from showing during cooldown.
     */
    public void displayWarnings() {

        if (alertCooldown) {
            return;
        }

        if (currentAlert != null && currentAlert.isShowing()) {
            currentAlert.close();
        }

        currentAlert = new Alert(AlertType.INFORMATION);
        currentAlert.setTitle("Warning");
        currentAlert.setHeaderText("Something's Wrong!");
        String message = "";

        for (String warning : activeWarnings) {
            message = message + warning;
        }

        currentAlert.setContentText(message);

        DialogPane dialogPane = currentAlert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        currentAlert.show();

        alertCooldown = true;
        PauseTransition cooldown = new PauseTransition(Duration.seconds(10));
        cooldown.setOnFinished(e -> alertCooldown = false);
        cooldown.play();
    }

    /**
     * Updates the UI box displaying the pet's vitals by removing the old one
     * and redrawing it with current values.
     *
     * @param root the root UI group containing the old vitals box
     */
     public void updateVitalBox(Group root){
        Iterator <Node> iterator = root.getChildren().iterator();
        while (iterator.hasNext()){
           Node node = iterator.next();
           if(node.getUserData()!=null&&node.getUserData().equals("VitalsBox")){
              root.getChildren().remove(node);
              root.getChildren().add(createVitalsBox());
              break;
           }
        }
    }

     /**
     * Constructs the VBox containing the four vitals: health, happiness,
     * hunger, and sleep, each represented with an icon and colored bar.
     *
     * @return a VBox displaying the pet's current vitals
     */
    public VBox createVitalsBox(){
        VBox container = new VBox(10);
        container.setUserData("VitalsBox");
        HBox healthbar = drawVitalsBox(PetSprite.getInstance().getVitals().getHealth(), PetSprite.getInstance().getVitals().getMaxHealth(), "Health","heartIcon.png");
        HBox happinessbar = drawVitalsBox(PetSprite.getInstance().getVitals().getHappiness(), PetSprite.getInstance().getVitals().getMaxHappiness(), "Happiness","happyIcon.png");
        HBox hungerbar = drawVitalsBox(PetSprite.getInstance().getVitals().getFullness(), PetSprite.getInstance().getVitals().getMaxFullness(), "Hunger","hungerIcon.png");
        HBox sleepbar = drawVitalsBox(PetSprite.getInstance().getVitals().getSleep(), PetSprite.getInstance().getVitals().getMaxSleep(), "Sleep","sleepIcon.png");
        container.getChildren().addAll(healthbar,happinessbar,hungerbar,sleepbar);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setLayoutY(200);
        container.setLayoutX(15);
        return container;
    }

    /**
     * Creates an individual HBox that includes an icon and a vital progress bar.
     *
     * @param vitalValue current value of the vital
     * @param maxVitalValue maximum possible value for the vital
     * @param vitaltype type name (e.g., "Health")
     * @param imagename filename of the icon representing the vital
     * @return an HBox containing the vital icon and bar
     */
    public HBox drawVitalsBox(int vitalValue,int maxVitalValue,String vitaltype,String imagename){
        HBox box = new HBox(7);
        StackPane bar = drawVitalBar(vitalValue, maxVitalValue, vitaltype);
        ImageView icon = loadImage(imagename);
        box.getChildren().addAll(icon,bar);
        return box;
    }

    /**
     * Draws a horizontal progress bar indicating the status of a vital,
     * with color based on the percentage value.
     *
     * @param vitalValue current value of the vital
     * @param maxVitalValue maximum possible value
     * @param vitaltype label for the vital
     * @return a StackPane representing the vital bar
     */
    public StackPane drawVitalBar(double vitalValue,double maxVitalValue,String vitaltype){
        
        StackPane root = new StackPane();
        int boxHeight = 17;
        int boxWidth = 200;
        Rectangle outerBox = new Rectangle(boxWidth, boxHeight);
        outerBox.setFill(Color.WHITE);
        outerBox.setStroke(Color.BLACK);
        outerBox.setStrokeWidth(2.0);
        outerBox.setStrokeType(StrokeType.OUTSIDE);
        
        Text vitalText = new Text();
        vitalText.setText(vitaltype);
        vitalText.getStyleClass().add("VitalsText");
        vitalText.setTextAlignment(TextAlignment.CENTER);

        Rectangle boxfill = new Rectangle(boxWidth,boxHeight);
        ColorInput colourInput = new ColorInput();
        colourInput.setHeight(boxHeight);
        colourInput.setWidth(vitalValue/maxVitalValue*200);
        if(150<vitalValue/maxVitalValue*200){
            colourInput.setPaint(Color.GREEN);
        }
        else if(100<vitalValue/maxVitalValue*200&&vitalValue/maxVitalValue*200<=150){
            colourInput.setPaint(Color.YELLOW);
        }
        else if(50<vitalValue/maxVitalValue*200&&vitalValue/maxVitalValue*200<=100){
            colourInput.setPaint(Color.ORANGE);
        }
        else {
            colourInput.setPaint(Color.RED);
        }
        
        boxfill.setEffect(colourInput);
        root.getChildren().addAll(outerBox,boxfill,vitalText);
        root.setAlignment(Pos.CENTER);
        return root;
    }

     /**
     * Loads an image from the resources directory.
     *
     * @param filename name of the image file inside images/
     * @return a JavaFX Image object
     */
    public Image makeImage(String filename){
        return new Image(getClass().getResource("images/" + filename).toExternalForm());
    }

    /**
     * Loads an image from the resources and wraps it in an ImageView
     * for display in the UI.
     *
     * @param filename the file name of the image
     * @return a styled ImageView with scaling and smoothing
     */
    public ImageView loadImage(String filename){
        ImageView imageView = new ImageView(makeImage(filename));
        imageView.setFitWidth(20);
        imageView.setFitHeight(20);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        return imageView;
    }

    /**
     * Shows an alert when parental controls restrict game time.
     * Called at game start or during gameplay when time runs out.
     */
    private void showTimeRestrictionAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Time Restriction");
        alert.setHeaderText("Play Time Restricted");
        alert.setContentText(parentalControls.getRestrictionMessage());
        alert.showAndWait();
        Platform.exit();
    }
    /**
     * Writes the pet data to the current save file (petSelection.json).
     * The pet data includes the pet's name, type, health, sleep, fullness, happiness, and score.
     * 
     * @param petName The pet's name.
     * @param petType The pet's type (represented by a long value).
     * @param vitals The pet's vitals containing health, sleep, fullness, and happiness.
     */
    private void writeToCurrent(String petName, long petType, vitals vitals) {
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
        } catch (IOException e) {
            System.err.println("Error saving pet selection:");
            e.printStackTrace();
        }
    }
}
