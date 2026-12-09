import java.util.*;
import java.awt.*;

public class Wizard
{
    
    //positional variables
    private int x, y, row, column, size; 
    
    private boolean stillAlive = true;
    private String prevInstruction = "right"; //used for animation
    private Image image;
    
    Key key = null;
    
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
    public Key getKey()                                     
    {   
        if(key == null) return null;
        return key;
    }
    public boolean isAlive()                                {   return stillAlive;}
    public void addKey(Key key_)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        key = key_;
    }
    public Key removeKey()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        Key temp = key;
        key = null;
        return temp;
    }
    public Key swapKey(Key newKey)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        Key temp = key;
        key = newKey;
        return temp;
    }
    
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
        key = null;
    }
    
    
    public void move(String dir, Square[][] map)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if( (dir.equals("east") && column >= map[0].length ) ||
            (dir.equals("west") && column <= 0              ) ||
            (dir.equals("south") && row >= map.length        ) ||
            (dir.equals("north")   && row <= 0)                )
        {
            System.err.println("You tried to go off the map");
            unalive();
        }   
        else if(dir.equals("east"))
        {
            x += size;
            column++;
        }
        else if(dir.equals("west"))
        {
            x -= size;
            column--;
        }
        else if(dir.equals("north"))
        {
            y -= size;
            row--;
        }
        else if(dir.equals("south"))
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
        
        g2d.drawImage(image, x,y, size,size+2, null);
        if(!stillAlive)
        {
            g2d.setColor(Color.red);
            g2d.fillOval(x, y, size, size);
        }
    }
    public String toString()
    {
        return "Algor - r:"+row +",c:" + column;
    }
}
