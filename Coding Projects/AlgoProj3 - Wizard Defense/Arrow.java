import java.awt.*;
public class Arrow
{
    private double x, y, dx, dy, angle; 
    private int width, height, collisionRadius;
    private double speed, damage;
    private Wizard target;
    private boolean alive = true;
        
    public Arrow(Goblin g, Wizard w)
    {
        x = g.getX();
        y = g.getY();
        width = 2;
        height = 8;
        collisionRadius = 6;
        target = w;
        speed = 6;
        damage = 0.1;
    }

    public double getX()           {return x;}
    public double getY()           {return y;}

    public double getDamage()           {return damage;}
    public double getRadius()           {return collisionRadius;}
    public Wizard getTarget()           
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
        g2d.setColor(new Color(150, 114, 3));
        g2d.fillRect((int)(x-width/2),
            (int)(y-height/2),
            (int)height, 
            (int)width);
        g2d.rotate(-angle,x,y);
    }

}
