package petgame;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * The Item class represents an interactable object that can be stored in the
 * inventory and hotbar. Each item has a name, type (e.g., food, gift), stat value,
 * quantity, and an icon image.
 *
 * Items can be drawn as UI elements using JavaFX and support drag-and-drop
 * functionality when displayed in the inventory or hotbar.
 * @author Tennyson
 * @version 1.0
 */
public class Item {
    /** Name of the item */
    private String name;

    /**The items type */
    private String type;

    /**The items stat */
    private int stat;
    /**The amount of the specific item */
    private int amount;

    /**The filename of the item */
    private String iconName;

    /**
     * Constructs a new Item with a name, type, stat value, and icon.
     * The item is initialized with a default quantity of 10.
     *
     * @param name the display name of the item
     * @param type the type of item (e.g., "food", "gift")
     * @param stat the item's value (e.g., how much it heals or improves mood)
     * @param itemIcon the filename of the item's icon image
     */
    public Item(String name,String type, int stat, String itemIcon){
        this.name = name;
        this.stat = stat;
        this.type = type;
        this.amount = 10;
        this.iconName = itemIcon;
    }

    /**
     * @return the type of the item (e.g., "food", "gift")
     */
    public String getItemType(){
        return this.type;
    }

    /**
     * @return the name of the item
     */
    public String getItemName(){
        return this.name;
    }

    /**
     * @return the stat value of the item
     */
    public int getItemStat(){
        return this.stat;
    }

    /**
     * @return the current quantity of the item
     */
    public int getItemAmount(){
        return this.amount;
    }

    /**
     * @return the filename of the item's icon image
     */
    public String getItemIcon(){
        return this.iconName;
    }

    /**
     * Decreases the item's quantity by the specified amount.
     *
     * @param val the amount to decrease
     */
    public void decreaseAmount(int val){
        this.amount -= val;
    } 

    /**
     * Sets the item's quantity to a specific value.
     *
     * @param val the new amount
     */
    public void setAmount(int val){
        this.amount = val;
    }

    /**
     * Draws the item as a styled JavaFX StackPane containing:
     * an item box (rectangle)
     * the item's icon
     * the amount label (bottom-right corner)
     *
     * @return a StackPane UI representation of the item
     */
    public StackPane drawItemBox(){

        StackPane root = new StackPane();

        Rectangle slotBox = new Rectangle(80, 80);
        slotBox.setFill(Color.WHITE);
        slotBox.setStroke(Color.BLACK);
        slotBox.setStrokeWidth(2);

        ImageView iconImage = loadItemImage(getItemIcon());

        Label amountLabel = new Label(String.valueOf(getItemAmount()));
        amountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        amountLabel.setTextFill(Color.BLACK);
        StackPane.setAlignment(amountLabel, javafx.geometry.Pos.BOTTOM_RIGHT);
        Insets inset = new Insets(3);
        StackPane.setMargin(amountLabel, inset);
        
        
        
        root.getChildren().addAll(slotBox,amountLabel,iconImage);
        root.getStyleClass().clear();
        root.getStyleClass().add("nonhighlightedItem");
        root.setUserData(getItemName());
        return root;
    }

    /**
     * Draws the item box with a special highlight style,
     * used when the item is actively selected or eligible for interaction.
     *
     * @return a StackPane representing the highlighted item
     */
    public StackPane highlightedItemPane(){
        StackPane itemPane = drawItemBox();
        itemPane.getStyleClass().clear();
        itemPane.getStyleClass().add("highlightedItem");
        return itemPane;
    }

    /**
     * Loads an image from the game's resources for a given item icon filename.
     *
     * @param filename the image filename inside the resources/images directory
     * @return the loaded Image object
     */
    public Image makeItemImage(String filename){
        return new Image(getClass().getResource("images/" + filename).toExternalForm());
    }

    /**
     * Loads an image and wraps it inside a JavaFX ImageView for UI usage.
     *
     * @param filename the icon image file
     * @return an ImageView of the given icon with fixed dimensions
     */
    public ImageView loadItemImage(String filename){
        ImageView imageView = new ImageView(makeItemImage(filename));
        imageView.setFitWidth(40);
        imageView.setFitHeight(40);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        return imageView;
    }
}
