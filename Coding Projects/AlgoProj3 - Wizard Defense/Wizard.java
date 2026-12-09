import java.util.ArrayList;
import java.awt.*;
import java.util.HashMap;

public class Wizard
{
    private double x, y, radius; 
    //private double speed, velX, velY;
    private double health, maxHealth;
    private double missileCooldown = 30;
    private double freezeTime = 5;
    private double missileTimer = missileCooldown;
    private int numOfMissiles;
    private double missileDamage;
    private ArrayList<Goblin> goblins;
    private ArrayList<Missile> missiles = new ArrayList<>();
    private ArrayList<Orb> orbs = new ArrayList<>();
    private Image image;
    private DataFiles file = new DataFiles();
    
    private int coins = 80;
    private String[] upgrades = {"more missiles",
                                 "reduce time between missiles",
                                 "upgrade missile damage",
                                 "increase freeze time",
                                 "heal 2 points",
                                 "increase max health and heal 0.5",
                                 "purchase an orb",
                                 "wait"};
    private int[] costPerUpgrade =   {25,25,25,25,25,25,25, 0};
    private double[] upgradeValues = {0 , 0, 0, 0, 0, 0, 0, 0};
    
    
    
    public Wizard(int x_, int y_, ArrayList<Goblin> goblins_)
    {
        x = x_;
        y = y_;
        goblins = goblins_;
        radius = 30;
        maxHealth = 4;
        health = maxHealth;
        numOfMissiles = 3;
        missileDamage = 0.5;
        image = DataFiles.getImage("algor_standing");   
        upgrade();
    }
    
    public double getX()                {return x;}
    public double getY()                {return y;}
    public double getHealth()           {return health;}
    public double getMaxHealth()        {return maxHealth;}
    public double getRadius()           {return radius;}
    public double getMissileDamage()    {return missileDamage;}
    public ArrayList<Orb> getOrbs()     {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        return orbs;
    }
    public ArrayList<Missile> getMissiles() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        return missiles;
    }
    public double getFreezeTime()       {return freezeTime;}
    public double getCooldown()         {return missileCooldown;}
    public int    getCoins()            {return coins;}
    public int[]  getCosts()            {return costPerUpgrade.clone();}
    public String[] getUpgradeNames()   {return upgrades.clone();}
    public double[] getUpgradeValues()  
    {
        upgradeValues[0] = numOfMissiles;   
        upgradeValues[1] = missileCooldown;
        upgradeValues[2] = missileDamage;
        upgradeValues[3] = freezeTime;
        upgradeValues[4] = health;
        upgradeValues[5] = maxHealth;
        upgradeValues[6] = orbs.size();
        
        return upgradeValues.clone();
    }
    
    
    public void reduceHealth(double damage)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if(damage > 0)
        {
            health -= damage;
            health = Math.round(10.0*health)/10.0;
        }
    }
    public void addCoins(int value)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        coins += value;
        
    }
    
    
    public void checkMissileOrbGoblinCollision()
    {
        //If any missile hits any goblins, 
        //  reduce health of goblins and remove missile
        //  If the goblin's health is at or below 0, remove it.

        for(int j = missiles.size()-1; j >= 0; j--)
        {
            Missile missile = missiles.get(j);
            Goblin goblin = missile.getTarget();;
            
            double dist = Math.sqrt(Math.pow(goblin.getX() - missile.getX(),2) + 
                                    Math.pow(goblin.getY() - missile.getY(),2));
            if(dist < (goblin.getRadius()+missile.getRadius()))
            {
                goblin.reduceHealth(missile.getDamage());

                goblin.applyFreezeTime(this, missile);
                if(goblin.getHealth() <=0)
                {
                    if(goblin.getType().equals("splitter"))
                    {
                        Splitter splitter = (Splitter)goblin;
                        if(splitter.getLevel() >1)
                        {
                            goblins.add(new Splitter(file.getGoblinStats("splitter"), this, splitter));
                            goblins.add(new Splitter(file.getGoblinStats("splitter"), this, splitter));
                        }
                    }
                    int coinsToAdd = goblin.getCoinValue();
                    addCoins(coinsToAdd);
                    goblins.remove(goblin);
                }
                missiles.remove(j);
                
            }
            
            
            
        }
        
        
        //If there is a missile that no longer has a valid target because
        // another missile knocked it out, remove that missile. 
        for(int j = missiles.size()-1; j >= 0; j--)
        {
            if(! goblins.contains(missiles.get(j).getTarget()))
            {
                missiles.remove(j);
            }
        }
        
        //--------orb----------
        for(Orb orb: orbs)
        {
            ArrayList<Goblin> newlyHitGoblins = orb.hittingGoblins(goblins);
            for(Goblin goblin: newlyHitGoblins)
            {
                goblin.reduceHealth(orb.getDamage());

                if(goblin.getHealth() <=0)
                {
                    if(goblin.getType().equals("splitter"))
                    {
                        Splitter splitter = (Splitter)goblin;
                        if(splitter.getLevel() >1)
                        {
                            goblins.add(new Splitter(file.getGoblinStats("splitter"), this, splitter));
                            goblins.add(new Splitter(file.getGoblinStats("splitter"), this, splitter));
                        }
                    }
                    int coinsToAdd = goblin.getCoinValue();
                    addCoins(coinsToAdd);
                    goblins.remove(goblin);
                }
            }
        }
    }
    
    public void update()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        
        //update Orbs(position only).  
        for(Orb orb: orbs)
        {
            orb.update();//position only
        }
        
        missileTimer--;
        if(missileTimer<=0)
        {
            missileTimer = missileCooldown;
            Goblin[] targets = WizardUpdate.findTargets((ArrayList<Goblin>)goblins.clone(), this, numOfMissiles);
            for(int i = 0; i < numOfMissiles && i < targets.length; i++)
            {
                if(targets[i] != null)
                    missiles.add(new Missile(targets[i], this, missileDamage, freezeTime));
            }
        }
        //hurt Algor if goblin gets to him and remove goblin.
        for(int i = goblins.size()-1; i >=0; i--)
        {
            Goblin goblin = goblins.get(i);
            if(goblin.getDistance() < goblin.getRadius()+radius)
            {
                health -= goblin.getDamage();
                goblins.remove(i);
            }
        }
        
        for(Missile r:missiles)
        {
            r.update();
        }
        
        
        
    }
    
    

    public void upgrade()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("Wizard1Update")) {
                throw new IllegalStateException("Wizard1Update is not allowed to call this method!");
            }
        }
        // upgradeValues = new double[] {numOfMissiles,
                                      // missileCooldown,
                                      // missileDamage,
                                      // freezeTime,
                                      // health, 
                                      // maxHealth,
                                      // 0};
        
        System.out.println("\n\n--------Upgrades For new level ---------");
        // System.out.println("Before upgrade - Coins: "+ coins);
        ArrayList<String> newUpgrades = WizardUpdate.upgradeChoice(this);
        for(int i = 0; i < newUpgrades.size(); i++)
        {
            String currentUpgrade = newUpgrades.get(i);
            int indexOfUpgrade = findIndex(upgrades, currentUpgrade);
            if(indexOfUpgrade == -1)
            {
                System.out.println("Unrecognized upgrade name: "+currentUpgrade);
                System.out.println("20% surcharge applied");
                coins = (int)(coins * 0.8);
            }
            else if(currentUpgrade.equals("wait"))
            {
                System.out.println("You chose to wait.");
            }
            else if(costPerUpgrade[indexOfUpgrade] > coins)
            {
                System.out.println("Not enough coins to purchase that upgrade.");
                System.out.println("Upgrade: "+currentUpgrade);
                System.out.println("Cost: " + costPerUpgrade[indexOfUpgrade] );
                
            }
            else
            {
                if(currentUpgrade.equals("more missiles"))
                {
                    numOfMissiles++;
                    System.out.println("More Missiles. Missile Count = "+numOfMissiles);
                    coins -= costPerUpgrade[indexOfUpgrade];
                    costPerUpgrade[indexOfUpgrade] *=4;
                }
                else if(currentUpgrade.equals("reduce time between missiles"))
                {
                    missileCooldown = 0.8 * missileCooldown ;
                    System.out.println("Cooldown Reduced. Cooldown = "+missileCooldown);
                    coins -= costPerUpgrade[indexOfUpgrade];
                    costPerUpgrade[indexOfUpgrade] *=2;
                }
                else if(currentUpgrade.equals("upgrade missile damage"))
                {
                    missileDamage *= 1.6;
                    System.out.println("Missile Damage increased. damage = "+missileDamage);
                    coins -= costPerUpgrade[indexOfUpgrade];
                    costPerUpgrade[indexOfUpgrade] *=2;
                }
                else if(currentUpgrade.equals("increase freeze time"))
                {
                    freezeTime += 10;
                    System.out.println("Increase freeze time.  freezeTime = "+freezeTime);
                    coins -= costPerUpgrade[indexOfUpgrade];
                    costPerUpgrade[indexOfUpgrade] *=2;
                }
                else if(currentUpgrade.equals("heal 2 points"))
                {
                    health = Math.min(health+2, maxHealth);
                    System.out.printf("Healed.  health = %.1f/%.1f\n",health,maxHealth);
                    coins -= costPerUpgrade[indexOfUpgrade];
                }
                else if(currentUpgrade.equals("increase max health and heal 0.5"))
                {
                    maxHealth += 2;
                    health += 0.5;
                    System.out.printf("Increased max and healed 1.  health = %.1f/%.1f\n",health,maxHealth);
                    coins -= costPerUpgrade[indexOfUpgrade];
                    costPerUpgrade[indexOfUpgrade] += 10;
                }
                else if(currentUpgrade.equals("purchase an orb"))
                {
                    purchaseOrb();
                    System.out.printf("Purchase an orb.  Orb Count = %d\n",orbs.size());
                    coins -= costPerUpgrade[indexOfUpgrade];
                    costPerUpgrade[indexOfUpgrade] *= 2;
                }
                
            }
        }
        //System.out.println("After upgrade - Coins: "+ coins);
        //System.out.println("------------------------------------");
        
    }
    
    public void draw(Graphics2D g2d)
    {
        g2d.drawImage(image, (int)(x-radius),(int)(y-radius), (int)radius*2,(int)radius*2+2, null);
        //draw life bar red background
        g2d.setColor(Color.red);
        g2d.fillRect((int)(x-radius), (int)(y-radius-5), (int)(radius*2), 3);
        //calculate and draw the remaining life bar.
        g2d.setColor(Color.blue);
        g2d.fillRect((int)(x-radius), (int)(y-radius-5), (int)(radius*2*health/maxHealth), 3);
        // - coins
        g2d.setFont(new Font("Helvetica", Font.PLAIN, 20));
        g2d.setColor(Color.WHITE);
        g2d.drawString("Coins: " + coins, 700, 30);
    }
    
    private void purchaseOrb()
    {
        orbs.add(new Orb(this));
        double angleBetween = 2*Math.PI/orbs.size();
        for(int i = 0; i < orbs.size(); i++)
        {
            orbs.get(i).reposition(angleBetween * i);
        }
    }
    
    private int findIndex(String[] array, String target) {
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(target)) {
                return i;
            }
        }
        return -1;  // Return -1 if the string is not found
    }
    
}
