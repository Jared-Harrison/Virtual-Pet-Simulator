/**
 * The Tutorial class provides a step-by-step tutorial for the pet game.
 * It displays instructional slides with images and text, allowing users to navigate
 * through the tutorial steps and return to the main menu.
 */
package petgame;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.geometry.Insets;

public class Tutorial {
    /** The current step index in the tutorial */
    private int currentStep = 0;

    /** Array of circle indicators showing current tutorial step */
    private Circle[] stepIndicators;

    /** ImageView for displaying tutorial slides */
    private ImageView slideImageView;

    /** Button to navigate to previous tutorial step */
    private Button prevButton;

    /** Button to navigate to next tutorial step */
    private Button nextButton;

    /** Button to return to main menu */
    private Button backButton;

    /** Constant for fixed image width */
    private static final int IMAGE_WIDTH = 400;

    /** Constant for fixed image height */
    private static final int IMAGE_HEIGHT = 300;

    /** Array of tutorial step descriptions */
    private final String[] steps = {
            "This is your pet, you must take good care of it, making sure its vitals are healthy",
            "Vitals: Keep an eye on your pet's health, sleep, fullness, and happiness",
            "Commands: Use the following actions to keep your pet's vitals up.\nFeed increases fullness\nPlay increases happiness\nSleep increases sleep\nGift increases happiness\nTake to vet increases health\nExercise increases health, but decreases sleep and fullness",
            "Hotbar: You can feed your pet food from your hotbar by clicking the food after clicking feed\nYou can also give a gift by clicking the gift you would like to give after selecting the Gift option",
            "Inventory: Here is your full inventory with all your food and gifts.",
            "Scoring: Here is the pause menu, in case you need a break"
    };

    /** Array of image paths for tutorial slides */
    private final String[] imagePaths = {
            "/images/slide1.png",
            "/images/slide2.png",
            "/images/slide3.png",
            "/images/slide4.png",
            "/images/slide5.png",
            "/images/slide6.png"
    };

    /**
     * Starts and displays the tutorial on the given stage.
     *
     * @param stage The primary stage to display the tutorial on
     */
    public void start(Stage stage) {
        makeStage(stage);

        // Load background
        Image backgroundImage = loadImage("/images/background.jpg");
        BackgroundImage bgImage = new BackgroundImage(
                backgroundImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, true, true)
        );

        // Create UI components
        Label titleLabel = createTitleLabel();
        Label tutorialText = createTutorialLabel();
        slideImageView = createImageView();
        prevButton = createButton("< Previous");
        nextButton = createButton("Next >");
        backButton = createBackButton();

        // Create step indicators
        HBox stepIndicatorBox = createStepIndicators();

        // Create a centered container for the image
        StackPane imageContainer = new StackPane(slideImageView);
        imageContainer.setAlignment(Pos.CENTER);
        imageContainer.setPrefSize(IMAGE_WIDTH, IMAGE_HEIGHT);

        // Layout for buttons
        HBox buttonBox = new HBox(20, prevButton, nextButton);
        buttonBox.setAlignment(Pos.CENTER);

        // Main content container - everything centered
        VBox contentBox = new VBox(20);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.getChildren().addAll(
                titleLabel,
                tutorialText,
                imageContainer,
                buttonBox,
                stepIndicatorBox
        );

        // Root layout
        StackPane rootPane = new StackPane(contentBox);
        rootPane.setBackground(new Background(bgImage));
        rootPane.setPrefSize(1000, 700);

        // Add the back button to the root layout
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));
        rootPane.getChildren().add(backButton);

        // Initialize first slide
        updateSlide(tutorialText);

        // Button actions
        prevButton.setOnAction(e -> {
            currentStep--;
            updateSlide(tutorialText);
        });

        nextButton.setOnAction(e -> {
            currentStep++;
            updateSlide(tutorialText);
        });

        backButton.setOnAction(e -> {
            VirtualPetMainMenu mainMenu = new VirtualPetMainMenu();
            mainMenu.start(stage);
        });

        Scene scene = new Scene(rootPane);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    /**
     * Configures the stage properties.
     *
     * @param stage The stage to configure
     */
    private void makeStage(Stage stage) {
        try {
            stage.setWidth(1000);
            stage.setHeight(700);
            stage.setTitle("Cobra Chicken Simulator - Tutorial");
            stage.setResizable(false);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads an image from the specified path.
     *
     * @param path The path to the image resource
     * @return The loaded Image object, or null if loading fails
     */
    public Image loadImage(String path) {
        try {
            return new Image(getClass().getResourceAsStream(path));
        } catch (Exception e) {
            System.err.println("Error loading image: " + path);
            return null;
        }
    }

    /**
     * Creates and styles the tutorial title label.
     *
     * @return The configured title Label
     */
    private Label createTitleLabel() {
        Label label = new Label("Tutorial");
        label.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        label.setTextFill(Color.WHITE);
        label.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");
        label.setAlignment(Pos.CENTER);
        return label;
    }

    /**
     * Creates and styles the tutorial text label.
     *
     * @return The configured tutorial text Label
     */
    private Label createTutorialLabel() {
        Label label = new Label();
        label.setStyle("-fx-font-size: 18px; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-color: #777; -fx-padding: 15px; -fx-border-color: #000000; -fx-border-width: 2px;");
        label.setWrapText(true);
        label.setMaxWidth(800);
        label.setAlignment(Pos.CENTER);
        return label;
    }

    /**
     * Creates and configures the ImageView for tutorial slides.
     *
     * @return The configured ImageView
     */
    private ImageView createImageView() {
        ImageView imageView = new ImageView();
        imageView.setFitHeight(IMAGE_HEIGHT);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        return imageView;
    }

    /**
     * Creates a styled navigation button.
     *
     * @param text The button text
     * @return The configured Button
     */
    private Button createButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("NextPrevButton");
        return button;
    }

    /**
     * Creates the back button to return to main menu.
     *
     * @return The configured back Button
     */
    private Button createBackButton() {
        Button button = new Button("Back");
        button.getStyleClass().add("BackButton");
        return button;
    }

    /**
     * Creates the step indicator circles showing current tutorial position.
     *
     * @return HBox containing the step indicators
     */
    private HBox createStepIndicators() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER);
        stepIndicators = new Circle[steps.length];

        for (int i = 0; i < steps.length; i++) {
            Circle circle = new Circle(8);
            circle.setFill(Color.gray(0.5));
            circle.setStroke(Color.WHITE);
            stepIndicators[i] = circle;
            box.getChildren().add(circle);
        }
        return box;
    }

    /**
     * Updates the tutorial display to show the current step.
     *
     * @param tutorialText The label to update with step text
     */
    private void updateSlide(Label tutorialText) {
        // Update text
        tutorialText.setText(steps[currentStep]);

        // Update image
        Image image = loadImage(imagePaths[currentStep]);
        if (image != null) {
            slideImageView.setImage(image);
        }

        // Update buttons
        prevButton.setDisable(currentStep == 0);
        nextButton.setDisable(currentStep == steps.length - 1);

        // Update indicators
        for (int i = 0; i < stepIndicators.length; i++) {
            stepIndicators[i].setFill(i == currentStep ? Color.WHITE : Color.gray(0.5));
        }
    }

    /**
     * Gets the current tutorial step index.
     *
     * @return The current step index
     */
    public int getCurrentStep() {
        return currentStep;
    }

    /**
     * Sets the current tutorial step.
     *
     * @param step The step index to set (will be clamped to valid range)
     */
    public void setCurrentStep(int step) {
        this.currentStep = Math.max(0, Math.min(step, steps.length - 1));
    }

    /**
     * Gets the text content of the current tutorial step.
     *
     * @return The current step's text
     */
    public String getCurrentStepContent() {
        return steps[currentStep];
    }

    /**
     * Advances to the next tutorial step.
     */
    public void nextStep() {
        setCurrentStep(currentStep + 1);
    }

    /**
     * Returns to the previous tutorial step.
     */
    public void prevStep() {
        setCurrentStep(currentStep - 1);
    }

    /**
     * Gets the array of step indicator circles.
     *
     * @return Array of Circle objects representing steps
     */
    public Circle[] getStepIndicators() {
        return stepIndicators;
    }

    /**
     * Gets the ImageView displaying tutorial slides.
     *
     * @return The slide ImageView
     */
    public ImageView getSlideImageView() {
        return slideImageView;
    }

    /**
     * Gets the previous step button.
     *
     * @return The previous Button
     */
    public Button getPrevButton() {
        return prevButton;
    }

    /**
     * Gets the next step button.
     *
     * @return The next Button
     */
    public Button getNextButton() {
        return nextButton;
    }

    /**
     * Gets the back to menu button.
     *
     * @return The back Button
     */
    public Button getBackButton() {
        return backButton;
    }

    /**
     * Gets a copy of the tutorial step texts.
     *
     * @return Array of tutorial step texts
     */
    public String[] getSteps() {
        return steps.clone();
    }

    /**
     * Gets a copy of the tutorial image paths.
     *
     * @return Array of image paths
     */
    public String[] getImagePaths() {
        return imagePaths.clone();
    }
}