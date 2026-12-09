import java.util.ArrayList;
import java.awt.*;

public class Spawner extends Goblin
{
    // instance variables - replace the example below with your own
    private double spawnRange = 375;
    private int spawnDelay = 50;
    private int delayCounter = spawnDelay;
    private GoblinStats stats;
    public Spawner(GoblinStats stats, Wizard wizard, int dist)
    {
        super(stats, wizard, dist);
        this.stats = stats;
    }
    
    public double getSpawnRange()   { return spawnRange;    }
    public int getSpawnDelay()      { return spawnDelay;    }
    
    public void update(ArrayList<Goblin> goblins)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        distanceToWizard = getDist(wizard) ;
        angle = Math.atan2(wizard.getY()-this.y,wizard.getX()-this.x);
        if(distanceToWizard >= spawnRange)
        {
            dx = speed*(Math.cos(angle));
            dy = speed*(Math.sin(angle));

            x += dx;
            y += dy;
        }
        else
        {
            delayCounter--;
            if(delayCounter <= 0)
            {
                delayCounter = spawnDelay;
                goblins.add(new Spawn(file.getGoblinStats("spawn"), wizard, this));
            }
            
            
        }
        
        //checkArrowWizardCollision(wizard);
    }
    
    // private void checkArrowWizardCollision(Wizard wizard)
    // {
        // StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        // for (StackTraceElement element : stackTrace) {
            // if (element.getClassName().contains("Wizard1Update")) {
                // throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            // }
        // }
        // for(int j = arrows.size()-1; j >= 0; j--)
            // {
            // Arrow arrow = arrows.get(j);
            // double dist = Math.sqrt(Math.pow(wizard.getX() - arrow.getX(),2) + 
                                    // Math.pow(wizard.getY() - arrow.getY(),2));
            // if(dist < (wizard.getRadius()+arrow.getRadius()))
            // {
                // wizard.reduceHealth(arrow.getDamage());
                
                // arrows.remove(j);
                
            // }
        // }
    // }
    // @Override
    // public void draw(Graphics2D g2d)
    // {
        // super.draw(g2d);
        // for(int i = 0; i < arrows.size(); i++)
        // {
            // arrows.get(i).update();
            // arrows.get(i).draw(g2d);
        // }
        // //draw life bar red background
        // g2d.setColor(Color.red);
        // g2d.fillRect((int)(x-radius), (int)(y-radius-5), (int)(radius*2), 3);
        // //calculate and draw the remaining life bar.
        // g2d.setColor(Color.blue);
        // g2d.fillRect((int)(x-radius), (int)(y-radius-5), (int)(radius*2*health/maxHealth), 3);
    // }
    
    
    
}
