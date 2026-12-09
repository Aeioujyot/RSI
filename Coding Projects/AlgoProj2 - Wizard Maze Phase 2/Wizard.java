import java.util.*;
import java.awt.*;

public class Wizard
{
    
    //positional variables
    private int x, y, row, column, size; 
    
    private boolean stillAlive = true;
    private String prevInstruction = "right"; //used for animation
    private Image image;
    
    public Wizard(int row_, int column_, int size_)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        row = row_;
        column = column_;
        size = size_;        
        x = column * size;
        y = row * size;
        image = DataFiles.getImage("algor_standing");        
        
        
        
    }
    
    public int getRow()                                     {   return row; }
    public int getColumn()                                  {   return column; }
    public int getSize()                                    {   return size; }
    public boolean isAlive()                                {   return stillAlive;}
    
    public void unalive()            
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        stillAlive = false;
    }
    
    public void resetForNewLevel(int[] pos, int size_)  
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        row = pos[0];
        column = pos[1];
        size =  size_;
        x = column * size;
        y = row * size;
    }
    
    
    public void move(String dir, Square[][] map)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if( (dir.equals("right") && column >= map[0].length ) ||
            (dir.equals("left") && column <= 0              ) ||
            (dir.equals("down") && row >= map.length        ) ||
            (dir.equals("up")   && row <= 0)                )
        {
            System.err.println("You tried to go off the map");
            unalive();
        }   
        else if(dir.equals("right"))
        {
            x += size;
            column++;
        }
        else if(dir.equals("left"))
        {
            x -= size;
            column--;
        }
        else if(dir.equals("up"))
        {
            y -= size;
            row--;
        }
        else if(dir.equals("down"))
        {
            y += size;
            row++;
        }
        else
        {
            System.err.println("**ISSUE in Wizard-move():  Cannot more in that direction: "+dir);
        }
        
        prevInstruction = dir;
    }
 
    
    public void draw(Graphics2D g2d)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if(!stillAlive)
        {
            g2d.setColor(Color.red);
            g2d.fillOval(x, y, size, size);
        }
        
        g2d.drawImage(image, x,y, size,size+2, null);
    }
    public String toString()
    {
        return "Algor - r:"+row +",c:" + column;
    }
}
