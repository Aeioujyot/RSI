import java.awt.*;
import java.util.HashMap;
public class Key
{
    // instance variables - replace the example below with your own
    private String name;
    Image image;
    
    private int size;
    public Key(String name_,int size_)
    {
        name = name_;
        size = size_;
        image = image = DataFiles.getImage("key");
    }

    public String getName()     {return name;}
    
    public void draw(Graphics2D g2d, int x, int y)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if(image != null)
            g2d.drawImage(image, x+2,y+2, size-12,size-12, null);
        
        
        
        //key name
        g2d.setColor(new Color(250,   240,       80));
        g2d.setFont(new Font("Helvetica",Font.ITALIC,20));
        g2d.drawString(name, x+15,y+28);
    }
    public String toString()    
    {
        return "(Key " + name + ")";
    }
    
}                                                                                                                                                                                                                                                                                                                                                    

