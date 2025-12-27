package petgame;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * A confirmation popup window that displays a message and provides "Yes" and "No" options.
 * The user's choice is stored as a boolean status.
 * 
 * @author Jared
 * @version 1.0
 */
public class ConfirmationPopup {
    private boolean status;

    /**
     * Creates and displays a confirmation popup with the specified heading and message.
     *
     * @param txt1 The heading text of the popup.
     * @param txt2 The message text of the popup.
     */

    protected Button yesButton;
    protected Button noButton;
    public ConfirmationPopup(String txt1, String txt2) {

        this.yesButton = new Button("Yes");
        this.noButton = new Button("No");
    
        Stage popupStage = new Stage();
        makeStage(popupStage);

        popupStage.initModality(Modality.APPLICATION_MODAL); // Blocks interaction with main window
        popupStage.setTitle("Confirmation");

        // Creates the confirmation messages
        Text heading = new Text(txt1);
        Text message = new Text(txt2);
        heading.setFont(Font.font("Impact", 24));
        heading.setFill(Color.BLACK);
        message.setFont(Font.font("Arial", 18));
        message.setFill(Color.BLACK);

        // Create the yes and no buttons
        yesButton = new Button("Yes");
        noButton = new Button("No");

        yesButton.setOnAction(e -> {
            popupStage.close();
            status = true;
        });

        noButton.setOnAction(e -> {
            popupStage.close();
            status = false;
        });

        // Set Layout for buttons
        HBox buttonBox = new HBox(15, yesButton, noButton);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);

        // Set the main layout
        VBox words = new VBox(15, heading, message);
        words.setAlignment(javafx.geometry.Pos.CENTER);
        VBox layout = new VBox(100, words, buttonBox);
        layout.setAlignment(javafx.geometry.Pos.CENTER);
        layout.setPadding(new javafx.geometry.Insets(15));

        // Set scene
        Scene popupScene = new Scene(layout, 300, 150);
        popupStage.setScene(popupScene);
        popupStage.showAndWait();
    }

    /**
     * Returns the user's selection status from the popup.
     *
     * @return true if the user clicked "Yes", false if the user clicked "No".
     */
    public boolean getStatus() {
        return status;
    }

    /**
     * Returns the user's selection status from the popup.
     *
     * @param status the status to a given value, for testing purposes.
     */
    public void setStatus(boolean status) {
        this.status = status;
    }

    /**
     * Configures the stage settings such as size, title, and resizability.
     *
     * @param stage The Stage object to be configured.
     */
    public void makeStage(Stage stage) {
        try {
            stage.setWidth(500);
            stage.setHeight(300);
            stage.setTitle("Pet Game");
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
