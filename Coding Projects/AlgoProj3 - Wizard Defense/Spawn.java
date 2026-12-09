
public class Spawn extends Goblin
{
    // instance variables - replace the example below with your own
    
    public Spawn(GoblinStats stats, Wizard wizard, Spawner spawner)
    {
        super(stats, wizard, 0);
        x = spawner.getX();
        y = spawner.getY();
        
    }
    
    
    
    
}
