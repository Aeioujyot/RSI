import java.awt.*;
import java.util.*;
public class Goblin
{
    static protected double goblinCreationAngleIncrement = 2.8;
    static public double goblinCreationAngleValue = 0;
    
    protected DataFiles file = new DataFiles();
    protected double x, y, radius, angle, dx, dy; 
    
    protected double speed, distanceToWizard, health, maxHealth, damage;
    protected String type;
    protected boolean frozen = false;
    protected double freezeTimer = 0;
    protected double freezeReduction;
    protected double knockbackResistance;
    protected Wizard wizard;
    protected int coinsPer;
    
    protected int numOfShields = 0;
                                                       
    private Image image;
    private Image imageShield;
    
    public Goblin(GoblinStats stats, Wizard wizard_, int currentDistance_)
    {
        wizard = wizard_;
        type = stats.type;
        double[] initialPosition = getInitialXY(wizard, stats,currentDistance_ );
        x = initialPosition[0];
        y = initialPosition[1];
        
        speed = stats.speed;
        maxHealth = stats.health;
        health = stats.health;
        damage = stats.damage;
        
        radius = stats.radius;
        coinsPer = stats.coinsPer;
        freezeReduction = stats.freezeResistance;
        knockbackResistance = stats.knockbackResistance;
        distanceToWizard = 100000;
        
        int chanceOfShield = Game.rand.nextInt(100); //rand is made and reset in Game.reset().
        if(chanceOfShield > 90)
            numOfShields = 2;
        else if(chanceOfShield > 65)
            numOfShields = 1;
        System.out.println(numOfShields);
        
        image = DataFiles.getImage("goblin_" + type); 
        imageShield = DataFiles.getImage("shield"); 
    }
    
    public double getX()            {return x;}
    public double getY()            {return y;}
    public double getHealth()       {return health;}
    public double getSpeed()        {return speed;}
    public double getRadius()       {return radius;}
    public String getType()         {return type;}
    public double getDistance()     {return distanceToWizard;}
    public double getDamage()       {return damage;}
    public int getCoinValue()       {return coinsPer;}
    public int getShieldCount()     {return numOfShields;}
    
    
    public void reduceHealth(double damage)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        if(numOfShields > 0)
        {
            numOfShields--;
        }
        else
        {
            health -= damage;
        }
        
    }
    
    public void update(ArrayList<Goblin> goblins)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        distanceToWizard = getDist(wizard) ;
        angle = Math.atan2(wizard.getY()-this.y,wizard.getX()-this.x);
        
        dx = speed*(Math.cos(angle));
        dy = speed*(Math.sin(angle));
        
        if(!frozen)
        {
            x += dx;
            y += dy;
        }
        else // goblin is frozen
        {
            freezeTimer -= freezeReduction;
            if(freezeTimer<=0)
            {
                freezeTimer = 0;
                frozen = false;
            }
        }
    }
    
    
    public void draw(Graphics2D g2d)
    {
        g2d.drawImage(image, (int)(x-radius),(int)(y-radius), (int)(radius*2),(int)(radius*2), null);
        //draw life bar red background
        g2d.setColor(Color.red);
        g2d.fillRect((int)(x-radius), (int)(y-radius-5), (int)(radius*2), 3);
        //calculate and draw the remaining life bar.
        g2d.setColor(Color.blue);
        g2d.fillRect((int)(x-radius), (int)(y-radius-5), (int)(radius*2*health/maxHealth), 3);
        
        float alpha = 0.6f; //transparency 0 is clear, 1 is opaque
        for(int i = 1; i <= numOfShields; i++)
        {
            Composite originalComposite = g2d.getComposite();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        
            // 3. Draw the image with the applied transparency
            g2d.drawImage(imageShield,  (int)(x-radius-10*i), 
                                        (int)(y-radius-10*i), 
                                        (int)(2*radius + 20*i), 
                                        (int)(2*radius+ 20*i), 
                                        null);
        
            // 4. Restore original composite so subsequent drawing operations aren't affected
            g2d.setComposite(originalComposite);
            //g2d.fillOval((int)(x-radius-10*i), (int)(y-radius-10*i), (int)(2*radius + 20*i), (int)(2*radius+ 20*i));
            
        }
    }
    
    public double getDist(Wizard w)
    {
        return Math.sqrt(Math.pow(x - w.getX(),2) + Math.pow(y - w.getY(),2));
    }
    
    public double[] getInitialXY(Wizard wizard, GoblinStats stats, int dist)
    {
        
        double angle = goblinCreationAngleValue;
        goblinCreationAngleValue += goblinCreationAngleIncrement;
        
        double x = dist*Math.cos(angle) + wizard.getX();
        double y = dist*Math.sin(angle) + wizard.getY();
        return new double[]{x,y};
    }
    public void applyFreezeTime(Wizard wizard, Missile missile)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        // double minMass = 100000;
        // Map<String, GoblinStats> statsMap = file.getGoblinStatsMap();
        // for(String type:statsMap.keySet())
        // {
            // if(statsMap.get(type).radius * statsMap.get(type).radius < minMass)
            // {
                // minMass = statsMap.get(type).radius * statsMap.get(type).radius;
            // }
        // }
        //divide the pixelNumber by the minPixelNumber.  common is 1, boss is large
        
        double[] direction = {this.x - wizard.getX(), this.y - wizard.getY()};
        double magnitude = Math.sqrt(direction[0]*direction[0]+direction[1]*direction[1]);
        double[] unitVector = {direction[0]/magnitude, direction[1]/magnitude};
        double knockback = 20/knockbackResistance;
        double[] knockBackVector = {unitVector[0]*knockback,
                                    unitVector[1]*knockback};
        x += knockBackVector[0];
        y += knockBackVector[1];
        freezeTimer = missile.getFreezeTime();
        frozen = true;
    }
    public String toString()
    {
        return type;
    }
    
}