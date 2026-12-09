import java.awt.*;
import java.util.*;
public class Square
{
    private int x, y, row, column, size; 
    private String type;
    private boolean walkable = false;    
    private boolean visible = true;
    Image image;
    Door door = null;
    Key key = null;
    public Square(int row_, int column_,int size_ ,
                  String type_, boolean walkable_, Door door_, Key key_)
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
        type = type_;
        
        walkable = walkable_;
        door = door_;
        key = key_;
        
        if(type.equals("floor"))
        {
            image = DataFiles.getImage("floor_brick");
        }
        else if(type.contains("goal"))
        {
           image = DataFiles.getImage("goal");
        }
        else if(type.contains("lava"))    //LAVA
        {
            image = DataFiles.getImage("floor_lava");
        }
        else 
        {
            System.out.println("Error In Square: " + type);
            image = DataFiles.getImage("error");
        }
        
    }
    
    
    
    public int getRow()                             {   return row; }
    public int getColumn()                          {   return column; }
    public int getX()                               {   return x; }
    public int getY()                               {   return y; }
    public int getSize()                            {   return size; }
    public boolean getWalkable()                    {   return visible && walkable; }
    public Key getKey()                             
    {   
        if(key == null) return null;
        return key;
    }
    public Door getDoor()                           
    {   
        if(door == null) return null;
        return door;
    }
    public String getType()                         
    {  
        if(visible)
            return type; 
        else
            return "X";
        
        }
    public void unlockDoor()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        walkable = true;
        door.unlock();
        
    }
    public void makeVisible()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        visible = true;
    }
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
    
    public void draw(Graphics2D g2d)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if(image != null)
            g2d.drawImage(image, x,y, size,size, null);
        
        
        if(door != null)
        {
            door.draw(g2d, x, y);
        }
        if(key != null)
        {
            key.draw(g2d, x, y);
        }
        //For debugging. 
        // if(! type.equals("lava"))
        // {
            // g2d.setColor(Color.white);
            // g2d.setFont(new Font("Helvetica",Font.ITALIC,8));
            // g2d.drawString(row + "," + column, x+2,y+size-1);
        // }
    }
    
    public String toString()
    {
        if(key != null)
            return "("+row + ","+column +":"+ "key: "+key.getName()+  ")";
        else if(door != null)
            return "("+row + ","+column +":"+ "door: "+door.getName()+  ")";
        else
            return "("+row + ","+column +":  )";
    }
}
