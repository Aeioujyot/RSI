import java.awt.*;
import java.util.*;
public class Orb
{
    private double x, y, angle; 
    private int radius, distance;
    private double rotationSpeed, damage;
    private Wizard wizard;
    private boolean alive = true;
    private ArrayList<Goblin> previous = new ArrayList<>();
    
    public Orb(Wizard w)
    {
        radius = 5;
        distance = 100;
        wizard = w;
        x = w.getX() + distance;
        y = w.getY();
        
        damage = 1;
        rotationSpeed = 0.05;
    }

    public double getX()           {return x;}
    public double getY()           {return y;}
    public double getDamage()           {return damage;}
    public double getRadius()           {return radius;}
    public boolean getAliveStatue()     {return alive;}
    
    public void reposition(double angle_)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        angle = angle_;
    }
    
    public void update()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        angle += rotationSpeed;

        x = wizard.getX() + distance * Math.cos(angle);
        y = wizard.getY() + distance * Math.sin(angle);;

        //
        
    }

    public ArrayList<Goblin> hittingGoblins(ArrayList<Goblin> goblins)
    {
        //remove any goblins that have died
        previous.removeIf(g -> !goblins.contains(g));
        
        //determine goblins being hit that aren't in previous
        ArrayList<Goblin> newlyHit = new ArrayList<>();
        for(Goblin goblin:goblins)
        {
            if(dist(goblin) < radius + goblin.getRadius() &&  !(previous.contains(goblin)))
            {
                newlyHit.add(goblin);
            }
            
        }
        //remove goblins not being hit from previous
        for(int i = previous.size()-1; i >= 0; i--)
        {
            Goblin goblin = previous.get(i);
            if(dist(goblin) >= radius + goblin.getRadius())
            {
                previous.remove(goblin);
            }
        }
        //add the newly hit to previous
        previous.addAll(newlyHit);
        //return the newly hit goblins for damage calculated in Wizard
        return newlyHit;
    }
    
    public double dist(Goblin goblin)
    {
        return Math.sqrt(Math.pow(goblin.getX()-x,2) + Math.pow(goblin.getY()-y,2));
        
    }
    
    public void draw(Graphics2D g2d)
    {
        
        g2d.setColor(Color.white);
        g2d.fillOval((int)(x-radius), (int)(y-radius),(int)(2*radius),(int)(2*radius));
    }

}
