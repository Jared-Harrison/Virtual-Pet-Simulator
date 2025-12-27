package petgame;

import java.io.IOException;

import javafx.scene.effect.ColorInput;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
/**
 * The class is responsible for tracking and displaying the player's score in the pet game.
 * It follows the Singleton pattern to ensure a single shared score instance throughout the game.
 * It also provides methods to visually update the score on the UI using a JavaFX Pane.
 *  @author Tennyson
 * @version 1.0
 */
public class Score {

    /** The current score value */
    private int scoreval;

     /** The JavaFX pane that visually displays the score */
    private Pane pane;

    /** Singleton instance of Score */
    private static Score scoreInstance = new Score();

    /**
     * Private constructor for Singleton pattern.
     * Initializes the score to zero.
     */
    private Score(){
        scoreval = 0;
    }

    /**
     * Returns the single instance of the Score class.
     *
     * @return the singleton Score instance
     */
    public static Score getScoreInstance(){
        return scoreInstance;
    }

    /**
     * Returns the current score value.
     *
     * @return the score value
     */
    public int getScore() {
        return scoreval;
    }

    /**
     * Increases the score by the specified number of points.
     *
     * @param points the number of points to add
     */
    public void increaseScore(int points){
        this.scoreval+=points;
    }

    /**
     * Decreases the score by the specified number of points.
     *
     * @param points the number of points to subtract
     */
    public void decreaseScore(int points){
        this.scoreval -=points;
    }

    /**
     * Resets the score value to zero.
     */
    public void resetScore(){
        this.scoreval = 0;
    }

    /**
     * Sets the score to a specific value.
     *
     * @param val the new score value
     */
    public void setScoreValue(int val){
        scoreval = val;
    }

    /**
     * Creates and returns a JavaFX Pane containing the visual score bar and score label.
     * This pane is to be added to the game UI.
     *
     * @return a Pane containing the score display
     */
    public Pane drawScore(){
      pane = new Pane();
      int score = this.scoreval;
      double boxX=300.0;
      double boxY=450.0;
      double boxHeight=30.0;
      double boxWidth=400.0;
      Rectangle box = new Rectangle();  
      
      box.setX(boxX); 
      box.setY(boxY); 
      box.setWidth(boxWidth); 
      box.setHeight(boxHeight);
      box.setFill(Color.WHITE);
      box.setStroke(Color.BLACK);
      box.setStrokeWidth(2.0);
      box.setStrokeType(StrokeType.OUTSIDE);

      Text scoretxt = new Text();
      String str = "Score: "+score;
      scoretxt.setText(str);
      scoretxt.setFont(Font.font("verdana", FontWeight.BOLD, 20));
      scoretxt.setTextAlignment(TextAlignment.CENTER);
      scoretxt.setX(boxX+boxWidth/2-60);
      scoretxt.setY(boxY+boxHeight*4/5);

      Rectangle boxFill = new Rectangle();
      ColorInput colorInput = new ColorInput();
      colorInput.setX(boxX);
      colorInput.setY(boxY);
      colorInput.setHeight(boxHeight);
      if(score/boxWidth*10>boxWidth){
         colorInput.setWidth(boxWidth);
      }
      else{
         colorInput.setWidth(score/boxWidth*10);
      }
      colorInput.setPaint(Color.AQUAMARINE);
      boxFill.setEffect(colorInput);

      pane.getChildren().addAll(box,boxFill,scoretxt);
      return this.pane;
    }

    /**
     * Updates the score by a given amount. Positive values increase the score, negative values decrease it.
     * This method also refreshes the UI by redrawing the score pane.
     *
     * @param num the amount to change the score by
     */
    public void updateScore(int num){
        if(num<0)
            decreaseScore(Math.abs(num));
        else
            increaseScore(num);
        if (pane != null) {
            try {
                pane.getChildren().clear();
                pane.getChildren().add(drawScore());
            } catch (Exception e) {
                e.printStackTrace();
            }
            }
    }

    
}
