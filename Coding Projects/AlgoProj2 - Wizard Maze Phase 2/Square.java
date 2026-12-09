import java.awt.*;
import java.util.*;
public class Square
{
    private int x, y, row, column, size; 
    private String type;
    private boolean walkable = false;    
    private boolean visible = false;
    Image image;
    private int visitCount = 0;
    
    
    public Square(int row_, int column_,int size_ ,
                  String type_, boolean walkable_)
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
    public int getVisitCount()                      {   return visitCount;}
    public boolean getWalkable()                    {   return visible && walkable; }
    public String getType()                         
    {  
        if(visible)
            return type; 
        else
            return "X";
        
        }
    public void incrementVisited()
    {
        visitCount++;
        if(!visible)
            visitCount = 0; 
        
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
        if(!visible)
        {
            g2d.setColor(new Color(0,0,0,150));
            g2d.fillRect( x,y, size,size);
        }
        
        
    }
    
    public String toString()
    {
        return "("+row + ","+column +":"+type +":vc:"+visitCount + ")";
    }
}
