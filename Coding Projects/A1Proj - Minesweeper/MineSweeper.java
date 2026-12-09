import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

public class MineSweeper extends Drawing {

    public static void main(String[] args) {
        Runner.project = new MineSweeper();
        Runner.project.drawGrid = drawGrid;
        Runner.project.directions = directions;
        Runner.main(); 
    }
    static boolean drawGrid = false;
    //Change the strings in the the array to display your directions for your project
    //directions can be any length up to about 10.
    static String[] directions = {"a","b","c","d","e"};
    static String windowTitle = "testing ray projections";

    
    GameCode gameCode = new GameCode();

    
    
    @Override
    public void drawPerFrame(Graphics2D g2d)  
    {
        gameCode.update(g2d);        
    }

}
