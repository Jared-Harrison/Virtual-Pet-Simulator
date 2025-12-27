package petgame;

import java.util.*;

import javafx.scene.shape.Line;
import javafx.scene.text.*;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

/**
 * The Inventory class manages all items in the game including the player's
 * inventory and quick-access hotbar. It provides methods for item interactions,
 * drag-and-drop mechanics, inventory display, and game logic integration.
 * 
 * Implements the Singleton pattern to ensure only one inventory instance exists.
 * 
 * <p>Note: All item icons are sourced from Kindpng.com</p>
 * @author Tennyson
 * @version 1.0
 */
public class Inventory {
    /** Singleton inventory instance */
    private static Inventory inv = new Inventory();

    /** The complete list of items in the player's inventory */
    private ArrayList<Item> itemList;

    /** Quick-access hotbar containing selected items */
    private ArrayList<Item> hotBar;

    /** Whether the inventory screen is currently open */
    private boolean openInventory;

    /** Private constructor for Singleton pattern */
    private Inventory(){
        itemList = new ArrayList<Item>();
        hotBar = new ArrayList<Item>();
        openInventory = false;
    }

    /**
     * Returns the single shared instance of the inventory.
     * 
     * @return the singleton {@code Inventory} instance
     */
    public static Inventory getInstance(){
        return inv;
    }

    /** Sets whether the inventory is currently open */
    public void setOpenInventory(boolean v){
        openInventory = v;
    }

    /** @return whether the inventory is currently open */
    public boolean getOpenInventory(){
        return openInventory;
    }

    /** @return the current inventory item list */
    public ArrayList<Item> getInventory(){
        return itemList;
    }

    /**
     * Adds an item to the inventory.
     * 
     * @param item the {@code Item} to add
     */
    public void addItem(Item item){
        itemList.add(item);
    }

    /**
     * Removes an item from the inventory if it exists.
     * 
     * @param item the Item to remove
     * @return true if the item was removed, false otherwise
     */
    public boolean removeItem(Item item){
        if(itemList.contains(item)){
            itemList.remove(item);
            return true;
        }
        return false;
    }

    /**
     * Fills the inventory with default items and populates the hotbar with the first 5.
     */
    public void fillInventory(){

        Item diamond = new Item("Diamond","gift",50,"diamondIcon.png");
        addItem(diamond);
        Item football = new Item("Football","gift",10,"footballIcon.png");
        addItem(football);
        Item apple = new Item("Apple","food",70,"appleIcon.png");
        addItem(apple);
        Item carrot = new Item("Carrot","food",50,"carrotIcon.png");
        addItem(carrot);
        Item milk = new Item("Milk","food",50,"milkIcon.png");
        addItem(milk);

        Item grape = new Item("Grape","food",30,"grapeIcon.png");
        addItem(grape);
        Item salad = new Item("Salad","food",50,"saladIcon.png");
        addItem(salad);
        Item burger = new Item("Burger","food",20,"burgerIcon.png");
        addItem(burger);
        Item hotdog = new Item("Hotdog","food",6,"hotdogIcon.png");
        addItem(hotdog);
        Item pizza = new Item("Pizza","food",4,"pizzaIcon.png");
        addItem(pizza);

        Item donut = new Item("Donut","food",2,"donutIcon.png");
        addItem(donut);
        Item chocolate = new Item("Chocolate","food",2,"chocolateIcon.png");
        addItem(chocolate);
        Item baseball = new Item("Baseball","gift",20,"baseballIcon.png");
        addItem(baseball);
        Item soccerBall = new Item("SoccerBall","gift",30,"soccerballIcon.png");
        addItem(soccerBall);
        Item basketBall = new Item("BasketBall","gift",60,"basketballIcon.png");
        addItem(basketBall);
        
        
        
        for(int i =0;i<5;i++){
            hotBar.add(itemList.get(i));
        }
    }

    /**
     * Returns the item object that matches a specific name.
     * 
     * @param itemName the name to look up
     * @return the matching item or null if not found
     */
    public Item getItem(String itemName){
        for(Item item : itemList){
            if(item.getItemName().equals(itemName))
                return item;
        }
        return null;
    }

    /**
     * Resets the amount of all items in the inventory to 10.
     */
    public void refillItems(){
        for(Item item :itemList){
            item.setAmount(10);
        }
    }
    
    /**
     * Draws and returns the hotbar as a styled JavaFX HBox.
     *
     * @return the hotbar as an HBox
     */
    public HBox drawInventoryBar(){
        HBox inventoryBar = new HBox(10); // Horizontal layout with spacing
        
        inventoryBar.setStyle("-fx-padding: 10; -fx-background-color: #777; -fx-border-color: black; -fx-border-width: 2;");
        inventoryBar.setLayoutX(255);
        inventoryBar.setLayoutY(520);
        inventoryBar.setUserData("inventory-hotbar");
        
        for (int i = 0; i < 5; i++) {
            StackPane itemSlot = hotBar.get(i).drawItemBox();
            inventoryBar.getChildren().add(itemSlot);
        }

        return inventoryBar;
    }

    /**
     * Creates a styled button that opens the inventory when clicked.
     *
     * @param root the game root node to attach the full inventory to
     * @return the inventory button
     */
    public Button drawInventoryButton(Group root){
        Button invButton = new Button("Inventory");
        invButton.setPrefWidth(90);
        invButton.setPrefHeight(20);
        invButton.setLayoutX(455);
        invButton.setLayoutY(490);
        invButton.getStyleClass().add("InventoryButton");
        EventHandler<ActionEvent> openInventoryEventHandler = new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            if(Commands.getCommandInstance().getisRunning()){
                alert("Action is underway","You cannot open the inventory while in an action");
            }
            else{
                setOpenInventory(true);
                drawFullInventory(root);
            }
            
        }
        };
        invButton.setOnAction(openInventoryEventHandler);

        return invButton;
    }

    /**
     * Draws the full inventory view and adds it to the game root node.
     * 
     * @param root the root node to add the inventory view to
     */
    public void drawFullInventory(Group root){
        
        VBox inventoryBox = new VBox();
        inventoryBox.setPrefSize(500, 500);
        inventoryBox.setAlignment(Pos.BASELINE_CENTER);
        inventoryBox.setLayoutX(250);
        inventoryBox.setLayoutY(100);
        inventoryBox.setUserData("inventoryBox");
        inventoryBox.setStyle("-fx-background-color: white; -fx-border-color: black; -fx-border-width: 2;");

        
        Button closeInventoryBox = new Button("X");
        closeInventoryBox.setPrefSize(30, 30);
        closeInventoryBox.getStyleClass().add("ExitInventorybutton");
        closeInventoryBox.setOnAction(event -> {
            root.getChildren().remove(inventoryBox);
            removeHotBar(root);
            root.getChildren().add(drawInventoryBar());
            setOpenInventory(false);
        });

        Label inventoryLabel = new Label("Inventory");
        inventoryLabel.setMinSize(400, 40);
        inventoryLabel.setAlignment(Pos.CENTER);
        inventoryLabel.setFont(Font.font("Lucida Console", 20));

        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        rightSpacer.setPrefWidth(25);
 
        HBox topLayer = new HBox(0);
        topLayer.setAlignment(Pos.CENTER);
        topLayer.setLayoutX(0);
        topLayer.setLayoutY(0);
        topLayer.setPadding(new Insets(3));
        topLayer.setPrefSize(500, 40);
        topLayer.getChildren().addAll(closeInventoryBox,leftSpacer,inventoryLabel,rightSpacer);



        HBox breakLine = new HBox();
        breakLine.setPrefSize(500, 10);
        breakLine.setAlignment(Pos.TOP_CENTER);
        breakLine.setPadding(new Insets(20));
        Line line = new Line();
        line.setStartX(0);
        line.setEndX(500);
        line.setStrokeWidth(2);
        line.setStroke(javafx.scene.paint.Color.BLACK);
        breakLine.getChildren().add(line);

        HBox firstRow = drawInventoryRow(0);
        HBox secondRow = drawInventoryRow(5);
        HBox thirdrow = drawInventoryRow(10);

        HBox hotBarRow = drawInventoryHotBar();

        inventoryBox.getChildren().addAll(topLayer,firstRow,secondRow,thirdrow,breakLine,hotBarRow);
        root.getChildren().add(inventoryBox);
    }

    /**
     * Creates and returns the hotbar UI row consisting of 5 draggable slots.
     * 
     * @return an HBox representing the hotbar with drop targets
     */
    private HBox drawInventoryHotBar(){
        HBox row = new HBox(10);
        row.setAlignment(Pos.BASELINE_CENTER);
        for(int i =0;i<5;i++){
            StackPane slot = drawInventoryHorBarSlot(i);
            row.getChildren().add(slot);
        }
        row.setPadding(new Insets(5));
        return row;
    }

    /**
     * Creates a single draggable and droppable hotbar slot at the specified index.
     * 
     * This slot accepts items from the inventory via drag-and-drop. It also
     * prevents duplicate items in the hotbar and replaces the item in that slot if
     * a new item is dropped.
     *
     * @param index the index in the hotbar to place the slot
     * @return a StackPane representing the item slot
     */
    private StackPane drawInventoryHorBarSlot(int index){
        StackPane slot = hotBar.get(index).drawItemBox();
        
        slot.setOnDragOver(event->{
            if(event.getGestureSource()!=slot && event.getDragboard().hasString()){
                event.acceptTransferModes(TransferMode.COPY);
            }
            event.consume();
         });

         slot.setOnDragEntered(event -> {
            slot.setStyle("-fx-border-color: blue;");
        });
   
        slot.setOnDragExited(event -> {
            slot.setStyle("");
        });
         
        slot.setOnDragDropped(event ->{
            Dragboard db = event.getDragboard();
            boolean success = false;
            try{
            if(db.hasString()){
                Item newItem = null;
                String data = db.getString(); 

                for (Item item : hotBar) {
                    if (item != null && item.getItemName().equals(data)) {
                        
                        alert("Duplicate Item", data+" is already in the hotbar!");
                        
                        event.setDropCompleted(false);
                        event.consume();
                        return;
                    }
                }

                for(Item item : itemList){
                    if(item.getItemName().equals(data)){
                        newItem = item;
                    }
                }
                
                hotBar.remove(index);
                hotBar.add(index, newItem);
                slot.getChildren().clear();
                slot.getChildren().add(newItem.drawItemBox());
               

               }

               success = true;
            }catch(Exception e){
                e.printStackTrace();
            }
            event.setDropCompleted(success);
            event.consume();
         });

        return slot;
    }

    /**
     * Creates a single row in the full inventory view, starting from a given index.
     * Each row contains 5 items that are draggable.
     *
     * @param index the starting index in the inventory list
     * @return an {@code HBox} containing inventory item slots
     */
    private HBox drawInventoryRow(int index){
        HBox row = new HBox(10);
        row.setAlignment(Pos.BASELINE_CENTER);
        for(int i = index;i<index+5;i++){
            StackPane slot = drawInventorySlot(i);
            row.getChildren().add(slot);
        }
        row.setPadding(new Insets(5));
        return row;
    }

    /**
     * Creates a single draggable slot from the inventory list at the given index.
     *
     * <p>Each slot supports drag-and-drop to allow moving items into the hotbar.</p>
     *
     * @param index the index of the item in the inventory list
     * @return a StackPane representing the inventory item slot
     */
    private StackPane drawInventorySlot(int index){
        StackPane slot = itemList.get(index).drawItemBox();
        slot.setOnDragDetected(event -> {
            Dragboard db = slot.startDragAndDrop(TransferMode.COPY);
            Image dragImage = new Image(getClass().getResource("images/"+itemList.get(index).getItemIcon()).toExternalForm(),100,100,true,true);
            db.setDragView(dragImage);
            ClipboardContent content = new ClipboardContent();
            content.putString(itemList.get(index).getItemName());
            db.setContent(content);
            event.consume();
         });
        return slot;
    }

    /**
     * Highlights eligible items in the hotbar based on item type.
     * Allows interaction with items if conditions are met.
     *
     * @param type the type of item to highlight (e.g. "food" or "gift")
     * @param root the root node to update
     * @return the updated hotbar HBox
     */
    public HBox highlightItemsInHotBar(String type,Group root){
        HBox inventoryBar = new HBox(10); // Horizontal layout with spacing
        inventoryBar.setUserData("inventory-hotbar");
        inventoryBar.setStyle("-fx-padding: 10; -fx-background-color: #777; -fx-border-color: black; -fx-border-width: 2;");
        inventoryBar.setLayoutX(255);
        inventoryBar.setLayoutY(520);
        boolean validTarget = false;
        for (int i = 0; i < 5; i++) {
            if(hotBar.get(i).getItemType().equals(type)&&hotBar.get(i).getItemAmount()!=0){
                validTarget = true;
                StackPane itemSlot = hotBar.get(i).highlightedItemPane();
                itemSlot.setOnMouseClicked(event ->{
                    Item item = Inventory.getInstance().getItem((String)itemSlot.getUserData());
                    if(item.getItemAmount()<=0){
                        event.consume();
                        return;
                    }
                    Score.getScoreInstance().updateScore(item.getItemStat());
                    item.decreaseAmount(1);
                    PetSprite.getInstance().getVitals().increaseFullness(-30);
                    if(type.equals("food")){
                        PetSprite.getInstance().getVitals().increaseFullness(item.getItemStat());
                        PetSprite.getInstance().updateState();
                    }
                    else if (type.equals("gift")){
                        PetSprite.getInstance().getVitals().increaseHappiness(item.getItemStat());
                        PetSprite.getInstance().updateState();
                    }
                    removeHotBar(root);
                    root.getChildren().add(Inventory.getInstance().drawInventoryBar());
                    Commands.getCommandInstance().setisRunning(false);
                    event.consume();
                });
                inventoryBar.getChildren().add(itemSlot);
            }
            else{
                StackPane itemSlot = hotBar.get(i).drawItemBox();
                inventoryBar.getChildren().add(itemSlot);
            }
        }
        if(!validTarget){
            alert("Action Alert", "No valid "+type+" targets!");
        }
        return inventoryBar;
    }

     /**
     * Removes the current hotbar from the root node if it exists.
     * 
     * @param root the JavaFX group node from which to remove the hotbar
     */
    public void removeHotBar(Group root){
        for (Node node : root.getChildren()) {
            if ("inventory-hotbar".equals(node.getUserData())) {
                root.getChildren().remove(node);
                break;
            }
        }
    }

    /**
     * Static method to create and attach the inventory system to the game UI.
     *
     * @param root the root JavaFX group of the scene
     */
    public static void createInventory(Group root){
        Inventory inv = Inventory.getInstance();
        inv.fillInventory();
        HBox hotBar = inv.drawInventoryBar();
        Button inventoryButton = inv.drawInventoryButton(root);
        root.getChildren().add(hotBar);
        root.getChildren().add(inventoryButton);
    }

    /**
     * Displays an informational alert dialog with the given title and message.
     *
     * @param title the title of the alert
     * @param message the content message of the alert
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