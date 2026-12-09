import java.awt.*;
public class Missile
{
    public static double creationAngle = 0;
    private double x, y, dx, dy, angle; 
    private int width, height, collisionRadius;
    private double speed, damage, freezeTime;
    private Goblin target;
    private boolean alive = true;
    
    public Missile(Goblin r, Wizard w, double damage_, double freezeTime_)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        x = w.getX() + 3 * Math.cos(creationAngle);
        y = w.getY() + 3 * Math.sin(creationAngle);
        creationAngle+=1;
        width = 3;
        height = 12;
        collisionRadius = 6;
        target = r;
        speed = 6;
        damage = damage_;
        freezeTime = freezeTime_;
    }

    public double getX()                {return x;}
    public double getY()                {return y;}
    public double getDamage()           {return damage;}
    public double getSpeed()            {return speed;}
    public double getFreezeTime()       {return freezeTime;}
    public double getRadius()           {return collisionRadius;}
    public Goblin getTarget()           
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        return target;
    }
    public boolean getAliveStatue()     {return alive;}
    
    
    public void update()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        angle = Math.atan2(target.getY()-this.y,target.getX()-this.x);

        dx = speed*(Math.cos(angle));
        dy = speed*(Math.sin(angle));

        x += dx;
        y += dy;

    }

    public void draw(Graphics2D g2d)
    {

        g2d.rotate(angle,x,y);
        g2d.setColor(Color.red);
        g2d.fillRect((int)(x-width/2),
            (int)(y-height/2),
            (int)height, 
            (int)width);
        g2d.rotate(-angle,x,y);
    }

}