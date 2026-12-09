import java.util.ArrayList;
public class Splitter extends Goblin
{
    public static double angle = 0;
    // instance variables - replace the example below with your own
    int level;
    int endingCoinsPer;
    //This constructor is for children of the initial splitter goblin
    public Splitter(GoblinStats stats, Wizard wizard, Splitter parent)
    {
        super(stats,wizard, 0);
        
        
        //recalculate position based on the parent location
        x = parent.getX()+20 * Math.cos(angle);
        y = parent.getY()+20 * Math.sin(angle);
        angle += 1;
        
        radius = parent.getRadius() /2;   
        radius = parent.getRadius() / 2;
        
        level = parent.getLevel() - 1;
        if(level == 1)
            coinsPer = endingCoinsPer;
        
    }
    
    //this constructor is for the initial splitter goblin
    public Splitter(GoblinStats stats, Wizard wizard, int dist)
    {
        
        super(stats,wizard, dist);
        endingCoinsPer = coinsPer;
        coinsPer = 0;
        level = 3;
        
        
    }
    
    public int getLevel() {return level;}
    
    
    
    
    
}
