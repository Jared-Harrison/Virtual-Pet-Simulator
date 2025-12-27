package petgame;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import petgame.PetSprite.PetState;

/**
 * The Commands class is responsible for managing all available actions the player
 * can perform on their pet, including feeding, playing, sleeping, gifting, visiting the vet,
 * and exercising. It handles both the logic of the actions and the UI buttons via JavaFX.
 * 
 * This class follows the Singleton pattern to ensure one central command system.
 * @author Tennyson
 * @version 1.0
 */
public class Commands {
    /** 
     * Singleton instance of the Commands class.
     * Used to ensure a single point of access to the command system.
     */
    private static Commands commandInstance = new Commands();

    /**
     * Indicates whether the command menu is currently open in the UI.
     */
    private boolean isOpen;

    /**
     * Indicates whether a command is currently being executed.
     * Prevents overlapping or concurrent actions.
     */
    private boolean isRunning;

    /**
     * Indicates whether a command is on cooldown and temporarily disabled.
     */
    private boolean onCooldown = false; 

    /**
     * Reference to the game's PetSprite instance.
     * Used to check or update the pet's state when executing commands.
     */
    PetSprite sprite = PetSprite.getInstance();
    
    /** Private constructor to enforce Singleton pattern */
    private Commands(){
        isOpen = false;
        isRunning = false;
    }

    /**
     * Returns the singleton instance of the Commands class.
     * @return the command system instance
     */
    public static Commands getCommandInstance(){
        return commandInstance;
    }

    /** @return whether an action is currently running */
    public  boolean getisRunning(){
        return isRunning;
    }

    /** Sets whether an action is currently running */
    public void setisRunning(boolean v){
        isRunning = v;
    }

    /** @return whether a command is on cooldown */
    public  boolean getOnCooldown(){
        return onCooldown;
    }

    /** Sets the cooldown state of a command */
    public void setOnCooldown(boolean v){
        onCooldown = v;
    }

    /** @return whether the command menu is open */
    public boolean getisOpen(){
        return isOpen;
    }

    /** Sets the open/closed state of the command menu */
    public void setisOpen(boolean v){
        isOpen = v;
    }

    /**
     * Draws the collapsed command menu button (hamburger-style).
     * @param root the root JavaFX group to attach the button to
     * @return a HBox representing the menu button
     */
    public HBox drawClosedCommandMenu(Group root){
        HBox commandMenu = drawCommandMenuButton(root);
        commandMenu.getStyleClass().add("CommandMenuButtonClosed");
        return commandMenu;
    }

    /**
     * Draws and displays the full command menu with all interactive buttons.
     * @param root the root JavaFX node to add the command menu to
     */
    public void drawOpenCommandMenu(Group root){
        VBox commandsVBox = new VBox();
        commandsVBox.setPrefSize(200, 344);
        commandsVBox.setAlignment(Pos.TOP_LEFT);
        commandsVBox.setLayoutX(780);
        commandsVBox.setLayoutY(10);
        commandsVBox.setStyle("-fx-background-color: white; -fx-border-color: black; -fx-border-width: 2;");

        HBox commandMenuButton = drawCommandMenuButton(root,commandsVBox);
        commandMenuButton.getStyleClass().add("CommandMenuButtonOpened");
        
        HBox feedCommand = drawCommandActionButton("Feed", loadImage("appleIcon.png"));
        feedCommand.setOnMouseClicked(event -> {
            if(sprite.getCurrentState() != PetState.ANGRY){
                if(!canRunCommand()){
                    event.consume();
                    return;
                }
                setisRunning(true);
                System.out.println("feedCommand clicked!");
                HBox highlightedhotbar = Inventory.getInstance().highlightItemsInHotBar("food",root);
                Inventory.getInstance().removeHotBar(root);
                root.getChildren().add(highlightedhotbar);
                event.consume();
            }
        });
        HBox playCommmand = drawCommandActionButton("Play", loadImage("tennisBallIcon.png"));
        playCommmand.setOnMouseClicked(event -> {
            if(!canRunCommand()){
                event.consume();
                return;
            }
            setisRunning(true);
            System.out.println("playCommand clicked!");
            PetSprite.getInstance().getVitals().increaseHappiness(50);
            if(!getOnCooldown()){
                startCooldown(playCommmand, 10);
            }
            else{
                alert("Action Alert", "Action is on cooldown!");
            }
            Score.getScoreInstance().updateScore(50);
            setisRunning(false);
            event.consume();
        });
        HBox putToSleepCommand = drawCommandActionButton("Sleep", loadImage("bedIcon.png"));
        putToSleepCommand.setOnMouseClicked(event -> {
            if(sprite.getCurrentState() != PetState.ANGRY){
                if(!canRunCommand()){
                    event.consume();
                    return;
                }
                setisRunning(true);
                System.out.println("putToSleepCommand clicked!");
                System.out.println(sprite.getSpritePic());
                sprite.setSpritePic("sleeping_" + sprite.getType() + ".png");
                if(PetSprite.getInstance().getCurrentState()==PetState.SLEEPING){
                    alert("Action Alert", "Pet is already sleeping");
                }
                else{
                    Score.getScoreInstance().updateScore(50);
                    PetSprite.getInstance().setStateSleep();
                    setSleepCooldown(putToSleepCommand,10);
                }
                sprite.setStateSleep();
    
                setisRunning(false);
                event.consume();
            }
        });
        HBox giftCommand = drawCommandActionButton("Gift", loadImage("giftIcon.png"));
        giftCommand.setOnMouseClicked(event -> {
            if(!canRunCommand()){
                event.consume();
                return;
            }
            setisRunning(true);
            System.out.println("giftCommand clicked!");
            HBox highlightedhotbar = Inventory.getInstance().highlightItemsInHotBar("gift",root);
            Inventory.getInstance().removeHotBar(root);
            root.getChildren().add(highlightedhotbar);
            event.consume();
        });
        HBox takeToVetCommand = drawCommandActionButton("Take To Vet", loadImage("vetIcon.png"));
        takeToVetCommand.setOnMouseClicked(event -> {
            if(sprite.getCurrentState() != PetState.ANGRY){
                if(!canRunCommand()){
                    event.consume();
                    return;
                }
                setisRunning(true);
                System.out.println("takeToVetCommand clicked!");
                if(PetSprite.getInstance().getCurrentState()==PetState.HUNGRY||PetSprite.getInstance().getCurrentState()==PetState.ANGRY){
                    alert("Action Alert", "Pet can't be taken to the vet, they are too hungry or angry");
                }
                else{
                    Score.getScoreInstance().updateScore(50);
                    PetSprite.getInstance().getVitals().increaseHealth(100);
                    setisRunning(false);
                }
                event.consume();
            }
        });
        HBox exerciseCommand = drawCommandActionButton("Exercise", loadImage("dumbellIcon.png"));
        exerciseCommand.setOnMouseClicked(event -> {
            if(sprite.getCurrentState() != PetState.ANGRY){
                if(!canRunCommand()){
                    event.consume();
                    return;
                }
                setisRunning(true);
                System.out.println("exerciseCommand clicked!");
                if(PetSprite.getInstance().getCurrentState()==PetState.HUNGRY||PetSprite.getInstance().getCurrentState()==PetState.SLEEPING){
                    alert("Action Alert", "Pet can't exercise, they are too hungry or tired");
                }
                else{
                    Score.getScoreInstance().updateScore(50);
                    PetSprite.getInstance().getVitals().decreaseSleep(20);
                    PetSprite.getInstance().getVitals().decreaseFullness(40);
                    PetSprite.getInstance().getVitals().increaseHealth(10);
                    PetSprite.getInstance().updateState();
                }
                setisRunning(false);
                event.consume();
            }
        });

        commandsVBox.getChildren().addAll(commandMenuButton,feedCommand,playCommmand,putToSleepCommand,giftCommand,takeToVetCommand,exerciseCommand);
        root.getChildren().add(commandsVBox);
    }

    /**
     * Draws a button for a specific command with an icon and label.
     *
     * @param name the name of the command
     * @param iconimage the icon representing the command
     * @return an HBox containing the styled button
     */
    public HBox drawCommandActionButton(String name,ImageView iconimage){

        iconimage.setFitHeight(40);
        iconimage.setFitWidth(40);
        iconimage.setPreserveRatio(true);

        Label commandName = new Label(name);
        commandName.getStyleClass().add("Commandtext");

        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        HBox commandBox = new HBox();
        commandBox.getStyleClass().add("CommandActionButton");
        commandBox.setAlignment(Pos.CENTER);
        commandBox.setPrefSize(20, 50);

        commandBox.getChildren().addAll(iconimage,leftSpacer,commandName,rightSpacer);
        return commandBox;
    }

    /**
     * Draws the hamburger-style command menu button that opens the full menu.
     *
     * @param root the root node to attach the button to
     * @return the command menu button as an HBox
     */
    public HBox drawCommandMenuButton(Group root){
        VBox hamburgerBarBox = new VBox(5); // spacing between bars
        for (int i = 0; i < 3; i++) {
            Rectangle bar = new Rectangle(20, 3); // width, height
            bar.setFill(Color.WHITE);
            hamburgerBarBox.getChildren().add(bar);
        }
        hamburgerBarBox.setPadding(new Insets(10));
        hamburgerBarBox.setAlignment(Pos.CENTER);
        

        
        Label menuLabel = new Label("Actions");
        menuLabel.getStyleClass().add("Commandtext");
        menuLabel.setAlignment(Pos.CENTER);

        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        rightSpacer.setPrefWidth(15);

        HBox commandMenu = new HBox();
        commandMenu.setAlignment(Pos.CENTER_LEFT);
        commandMenu.setLayoutX(780);
        commandMenu.setLayoutY(10);
        commandMenu.setPrefSize(200, 40);
        commandMenu.getChildren().addAll(hamburgerBarBox,leftSpacer,menuLabel,rightSpacer);
        commandMenu.setOnMouseClicked(event -> {
            System.out.println("CommandMenu clicked!");
            if(!getisOpen()){
                root.getChildren().remove(commandMenu);
                setisOpen(true);
                drawOpenCommandMenu(root);
            }
            event.consume();
        });
        return commandMenu;
    }

    /**
     * Draws the hamburger-style command menu button that toggles the menu state.
     *
     * @param root the scene root
     * @param commandsVBox the VBox containing the full menu to be hidden on click
     * @return the button as an HBox
     */
    public HBox drawCommandMenuButton(Group root,VBox commandsVBox){
        VBox hamburgerBarBox = new VBox(5); // spacing between bars
        for (int i = 0; i < 3; i++) {
            Rectangle bar = new Rectangle(20, 3); // width, height
            bar.setFill(Color.WHITE);
            hamburgerBarBox.getChildren().add(bar);
        }
        hamburgerBarBox.setPadding(new Insets(10));
        hamburgerBarBox.setAlignment(Pos.CENTER);
        

        
        Label menuLabel = new Label("Actions");
        menuLabel.getStyleClass().add("Commandtext");
        menuLabel.setAlignment(Pos.CENTER);

        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        rightSpacer.setPrefWidth(15);

        HBox commandMenu = new HBox();
        commandMenu.setAlignment(Pos.CENTER_LEFT);
        commandMenu.setLayoutX(780);
        commandMenu.setLayoutY(10);
        commandMenu.setPrefSize(200, 40);
        commandMenu.getChildren().addAll(hamburgerBarBox,leftSpacer,menuLabel,rightSpacer);
        commandMenu.setOnMouseClicked(event -> {
            System.out.println("commandMenu clicked!");
            if(getisOpen()){
                root.getChildren().remove(commandsVBox);
                setisOpen(false);
                root.getChildren().add(drawClosedCommandMenu(root));
            }
            event.consume();
        });
        return commandMenu;
    }
    
    /**
     * Loads an image from the resources directory.
     *
     * @param filename the name of the file (inside images/)
     * @return the loaded Image
     */
    public Image makeImage(String filename){
        return new Image(getClass().getResource("images/" + filename).toExternalForm());
    }

    /**
     * Loads an image and wraps it in an ImageView.
     *
     * @param filename the name of the image file
     * @return an ImageView for display
     */
    public ImageView loadImage(String filename){
        ImageView imageView = new ImageView(makeImage(filename));
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        return imageView;
    }

    /**
     * Checks whether a command can be run, based on pet state and UI state.
     *
     * @return true if the command is allowed, false otherwise
     */
    private boolean canRunCommand(){
        if(PetSprite.getInstance().isSleeping()){
            alert("Action Alert", "Your pet is sleeping, they cannot preform any action!");
            return false;
        }
        if(PetSprite.getInstance().getCurrentState()==PetState.DEAD){
            alert("Action Alert","YOUR PET IS DEAD, THEY CANNOT PREFORM ANY ACTION!!!");
            return false;
        }
        if(Inventory.getInstance().getOpenInventory()){
            alert("Action Alert"," You can do an action when the inventory is open!");
            return false;
        }
        if(getisRunning()){
            alert("Action Alert","Action in progess, you may only select one action at a time!");
            return false;
        }
        return true;
    }

    /**
     * Creates and displays the initial command menu in closed state.
     *
     * @param root the root of the scene
     */
    public static void createCommandMenu(Group root){
        Commands com = Commands.getCommandInstance();
        HBox commandMenu = com.drawClosedCommandMenu(root);
        root.getChildren().add(commandMenu);
     }

     /**
     * Starts a temporary cooldown on a command button.
     *
     * @param node the button node
     * @param cooldownSeconds duration of cooldown in seconds
     */
     private void startCooldown(Node node, int cooldownSeconds) {
        setOnCooldown(true);
        node.setDisable(true);
        node.getStyleClass().clear();
        node.getStyleClass().add("CooldownCommandActionButton");
        PauseTransition cooldown = new PauseTransition(Duration.seconds(cooldownSeconds));
        cooldown.setOnFinished(event -> {
            setOnCooldown(false);
            node.setDisable(false);
            node.getStyleClass().clear();
            node.getStyleClass().add("CommandActionButton");
        });

        cooldown.play();
    }

    /**
     * Starts a sleep cooldown, then updates pet state back to normal.
     *
     * @param node the button node
     * @param cooldownSeconds duration of sleep cooldown
     */
    private void setSleepCooldown(Node node, int cooldownSeconds){
        node.setDisable(true);
        node.getStyleClass().clear();
        node.getStyleClass().add("CooldownCommandActionButton");
        PauseTransition cooldown = new PauseTransition(Duration.seconds(cooldownSeconds));
        cooldown.setOnFinished(event -> {
            PetSprite.getInstance().getVitals().increaseSleep();
            PetSprite.getInstance().setStateNormal();
            
            node.setDisable(false);
            node.getStyleClass().clear();
            node.getStyleClass().add("CommandActionButton");
        });

        cooldown.play();
    }

    /**
     * Displays a custom alert message to the user.
     *
     * @param title the alert dialog title
     * @param message the alert dialog content
     */
    private void alert(String title, String message){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            DialogPane dialogPane = alert.getDialogPane();
            dialogPane.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
            alert.showAndWait();
    }
}
