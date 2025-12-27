/**
 * The PetSelection class provides a user interface for selecting and configuring a pet
 * in the pet game. It displays different pet types with their characteristics, allows
 * naming the pet, and saves the selection to a JSON file.
 */
package petgame;

import java.io.FileWriter;
import java.io.IOException;

import org.json.simple.JSONObject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class PetSelection {
    /** Array of available pet types */
    private static final String[] PET_NAMES = {"DOG", "CHICKEN", "MONKEY"};

    /** Array of descriptions for each pet type */
    private static final String[] DESCRIPTIONS = {
            "High happiness, medium health, low hunger.",
            "High health, low hunger, medium happiness.",
            "Balanced stats with steady vitals."
    };

    /** Array of image paths for each pet type */
    private static final String[] PET_IMAGES = {
            "images/normal_0.png",
            "images/normal_1.png",
            "images/normal_2.png"
    };

    /** Array of pet selection card containers */
    private VBox[] cards = new VBox[3];

    /** Button to confirm pet selection */
    private Button confirmButton;

    /** Button to return to main menu */
    private Button backButton;

    /** Text field for entering pet name */
    private TextField petNameField;

    /** Index of currently selected pet (-1 means none selected) */
    private int selectedPetIndex = -1;

    /**
     * Configures the stage properties for the pet selection screen.
     *
     * @param stage The stage to configure
     */
    private void makeStage(Stage stage) {
        try {
            stage.setWidth(1000);
            stage.setHeight(700);
            stage.setTitle("Pet Game - Select Your Pet");
            stage.setResizable(false);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Creates and displays the pet selection screen.
     *
     * @param stage The primary stage to display the pet selection on
     */
    public void start(Stage stage) {
        makeStage(stage);

        // Create main container with background
        VBox mainContainer = createMainContainer();
        StackPane root = new StackPane();
        Scene scene = new Scene(root);

        // Build UI components
        Label titleLabel = createTitleLabel();
        HBox petContainer = createPetSelectionCards();
        HBox nameInputContainer = createNameInputSection();

        // Assemble the view
        VBox contentBox = new VBox(30, titleLabel, petContainer);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setMaxWidth(900);

        backButton = new Button("Back");
        backButton.getStyleClass().add("BackButton");

        mainContainer.getChildren().addAll(backButton, contentBox, nameInputContainer, confirmButton);
        mainContainer.setMargin(nameInputContainer, new Insets(0, 300, 0, 300));

        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

        root.getChildren().addAll(mainContainer, backButton);

        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(10, 0, 0, 10));

        backButton.setOnAction(e -> {
            VirtualPetMainMenu mainMenu = new VirtualPetMainMenu();
            mainMenu.start(stage);
        });

        confirmButton.setOnAction(e -> {
            Main main = new Main();
            handleConfirmation();
            try {
                main.start(stage);
            } catch (Exception e1) {
                e1.printStackTrace();
            }
        });
    }

    /**
     * Creates the main container for the pet selection screen.
     *
     * @return The configured VBox container
     */
    private VBox createMainContainer() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.CENTER);
        container.setBackground(createBackground());
        container.setPrefSize(1000, 700);
        return container;
    }

    /**
     * Creates the background for the pet selection screen.
     *
     * @return The configured Background
     */
    private Background createBackground() {
        try {
            Image backgroundImage = new Image(getClass().getResourceAsStream("/images/background.jpg"));
            BackgroundImage bgImage = new BackgroundImage(
                    backgroundImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, true, true)
            );
            return new Background(bgImage);
        } catch (Exception e) {
            System.err.println("Error loading background image");
            return new Background(new BackgroundFill(Color.DARKSLATEGRAY, null, null));
        }
    }

    /**
     * Creates the title label for the pet selection screen.
     *
     * @return The configured title Label
     */
    private Label createTitleLabel() {
        Label label = new Label("Choose Your Pet");
        label.setStyle(
                "-fx-font-size: 36px; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);"
        );
        return label;
    }

    /**
     * Creates the container with pet selection cards.
     *
     * @return HBox containing the pet selection cards
     */
    private HBox createPetSelectionCards() {
        HBox container = new HBox(30);
        container.setAlignment(Pos.CENTER);

        for (int i = 0; i < 3; i++) {
            container.getChildren().add(createPetCard(i));
        }
        return container;
    }

    /**
     * Creates the name input section with label and text field.
     *
     * @return HBox containing the name input components
     */
    private HBox createNameInputSection() {
        // Create components
        Label nameLabel = new Label("Pet Name:");
        nameLabel.setStyle(
                "-fx-text-fill: #FFFFFF; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px; "
        );

        petNameField = new TextField();
        petNameField.setPromptText("Enter your pet's name");
        petNameField.setMaxWidth(200);
        petNameField.setStyle("-fx-font-size: 14px;");
        petNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            // Listener logic can be added here if needed
        });

        confirmButton = new Button("Confirm Selection");
        confirmButton.getStyleClass().add("MainMenuButton");
        confirmButton.setStyle("-fx-pref-width: 300px;");
        confirmButton.setDisable(true);

        // Layout
        HBox container = new HBox(20, nameLabel, petNameField);
        container.setStyle("-fx-background-color: #777; -fx-border-width: 2px; -fx-border-color: #000000");
        container.setPrefHeight(40);
        container.setAlignment(Pos.CENTER);
        return container;
    }

    /**
     * Creates a pet selection card for the specified pet index.
     *
     * @param index The index of the pet (0-2)
     * @return VBox containing the pet card
     */
    private VBox createPetCard(int index) {
        // Create card container
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: #777; -fx-padding: 20px; -fx-border-color: #000000; -fx-border-width: 3px");
        card.setPrefSize(250, 350);

        // Create card content
        ImageView petImage = createPetImage(index);
        Label nameLabel = createPetNameLabel(index);
        Label descLabel = createDescriptionLabel(index);

        cards[index] = card;

        // Assemble card
        StackPane cardContainer = new StackPane();

        cardContainer.setOnMouseEntered(e -> {
            if (selectedPetIndex != index) {
                card.setStyle("-fx-background-color: #AAAAAA; -fx-padding: 20px; -fx-border-color: #000000; -fx-border-width: 3px;");
            }
        });

        cardContainer.setOnMouseExited(e -> {
            if (selectedPetIndex != index) {
                card.setStyle("-fx-background-color: #777; -fx-padding: 20px; -fx-border-color: #000000; -fx-border-width: 3px;");
            }
        });

        cardContainer.getChildren().addAll(card);
        card.getChildren().addAll(petImage, nameLabel, descLabel);
        cardContainer.setOnMouseClicked(e -> {
            selectPet(index);
            confirmButton.setDisable(false);
        });

        return new VBox(cardContainer);
    }

    /**
     * Creates an image view for the specified pet index.
     *
     * @param index The index of the pet (0-2)
     * @return ImageView displaying the pet image
     */
    private ImageView createPetImage(int index) {
        try {
            Image image = new Image(getClass().getResourceAsStream(PET_IMAGES[index]));
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(180);
            imageView.setFitHeight(180);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            System.err.println("Error loading pet image: " + PET_IMAGES[index]);
            ImageView placeholder = new ImageView();
            placeholder.setFitWidth(180);
            placeholder.setFitHeight(180);
            placeholder.setStyle("-fx-background-color: rgba(86, 101, 115, 0.5);");
            return placeholder;
        }
    }

    /**
     * Creates a label displaying the pet name for the specified index.
     *
     * @param index The index of the pet (0-2)
     * @return Label displaying the pet name
     */
    private Label createPetNameLabel(int index) {
        Label label = new Label(PET_NAMES[index]);
        label.setStyle(
                "-fx-font-size: 24px; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;"
        );
        return label;
    }

    /**
     * Creates a label displaying the pet description for the specified index.
     *
     * @param index The index of the pet (0-2)
     * @return Label displaying the pet description
     */
    private Label createDescriptionLabel(int index) {
        Label label = new Label(DESCRIPTIONS[index]);
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 14px; -fx-text-fill: lightgray;");
        label.setMaxWidth(200);
        return label;
    }

    /**
     * Selects the pet at the specified index and updates the UI accordingly.
     *
     * @param index The index of the pet to select (0-2)
     */
    private void selectPet(int index) {
        // Clear previous selection
        if (selectedPetIndex != -1) {
            cards[selectedPetIndex].setStyle("-fx-background-color: #777; -fx-padding: 20px; -fx-border-color: #000000; -fx-border-width: 3px;");
        }

        // Set new selection
        selectedPetIndex = index;
        cards[selectedPetIndex].setStyle("-fx-background-color: #777; -fx-padding: 20px; -fx-border-color: #FFD700; -fx-border-width: 3px;");
    }

    /**
     * Handles the confirmation of pet selection, saving the data if valid.
     */
    private void handleConfirmation() {
        if (selectedPetIndex != -1 && !petNameField.getText().trim().isEmpty()) {
            saveSelection(PET_NAMES[selectedPetIndex], petNameField.getText().trim());
            System.out.println("Selected Pet: " + PET_NAMES[selectedPetIndex]);
            ((Stage) confirmButton.getScene().getWindow()).close();
        }
    }

    /**
     * Saves the pet selection and name to a JSON file with appropriate vitals.
     *
     * @param petType The type of pet selected
     * @param petName The name entered for the pet
     */
    public void saveSelection(String petType, String petName) {
        int type;

        switch (petType) {
            case "DOG":
                type = 0;
                break;
            case "CHICKEN":
                type = 1;
                break;
            case "MONKEY":
                type = 2;
                break;
            default:
                type = 0;
                break;
        }

        JSONObject petData = new JSONObject();
        petData.put("petType", type);
        petData.put("petName", petName);

        // Set default vitals based on pet type
        switch (type) {
            case 0:  // DOG
                petData.put("health", 100);
                petData.put("sleep", 100);
                petData.put("fullness", 150);
                petData.put("happiness", 200);
                break;
            case 1:  // CHICKEN
                petData.put("health", 200);
                petData.put("sleep", 150);
                petData.put("fullness", 100);
                petData.put("happiness", 150);
                break;
            case 2:  // MONKEY
                petData.put("health", 160);
                petData.put("sleep", 150);
                petData.put("fullness", 150);
                petData.put("happiness", 200);
                break;
        }

        petData.put("score",0);
        Score.getScoreInstance().setScoreValue(0);

        try (FileWriter file = new FileWriter("petSelection.json")) {
            file.write(petData.toJSONString());
            System.out.println("Saved: " + type + " named " + petName);
        } catch (IOException e) {
            System.err.println("Error saving pet selection:");
            e.printStackTrace();
        }
    }

    // Getters for UI components and state

    /**
     * Gets the array of pet card containers.
     *
     * @return Array of VBox pet cards
     */
    public VBox[] getCards() {
        return cards;
    }

    /**
     * Gets the confirmation button.
     *
     * @return The confirm Button
     */
    public Button getConfirmButton() {
        return confirmButton;
    }

    /**
     * Gets the back button.
     *
     * @return The back Button
     */
    public Button getBackButton() {
        return backButton;
    }

    /**
     * Gets the pet name text field.
     *
     * @return The pet name TextField
     */
    public TextField getPetNameField() {
        return petNameField;
    }

    /**
     * Gets the index of the currently selected pet.
     *
     * @return The selected pet index (-1 if none selected)
     */
    public int getSelectedPetIndex() {
        return selectedPetIndex;
    }

    /**
     * Gets a copy of the available pet names.
     *
     * @return Array of pet names
     */
    public static String[] getPetNames() {
        return PET_NAMES.clone();
    }

    /**
     * Gets a copy of the pet descriptions.
     *
     * @return Array of pet descriptions
     */
    public static String[] getDescriptions() {
        return DESCRIPTIONS.clone();
    }

    /**
     * Gets a copy of the pet image paths.
     *
     * @return Array of pet image paths
     */
    public static String[] getPetImages() {
        return PET_IMAGES.clone();
    }
}