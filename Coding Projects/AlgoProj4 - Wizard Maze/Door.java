import java.awt.*;
import java.util.HashMap;
public class Door
{
    // instance variables - replace the example below with your own
    private String name;
    Image image;    
    private int size;
    boolean locked;
    
    public Door(String name_,int size_)
    {
        name = name_;
        locked = true;
        image = DataFiles.getImage("door_locked");
        size = size_;
    }

    public String getName()     {return name;}
    public boolean getLocked()  {return locked;}
    public void unlock()        
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        locked = false;
        image = DataFiles.getImage("door_open");
        System.out.println("IN Door, unlocked door");
    }
    
    
    public void draw(Graphics2D g2d, int x, int y)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if(image != null)
            g2d.drawImage(image, x,y, size,size, null);
        
        
        //door name
        g2d.setColor(new Color(250,   240,       80));
        g2d.setFont(new Font("Helvetica",Font.ITALIC,20));
        g2d.drawString(name, x+15,y+22);
        
        
        
    }
    public String toString()    
    {
        return "(Door " + name + ")";
    }
    
}
