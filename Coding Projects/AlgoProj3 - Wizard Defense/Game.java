import java.awt.*;
import java.util.*;
public class Game
{
    //access to the DataFiles clas
    private DataFiles file = new DataFiles();
    
    private static long seed = 12345L;
    public static Random rand = new Random(seed);
    
    //Wizard and Goblin Variables
    private Wizard wizard;
    private ArrayList<Goblin> goblins = new ArrayList<>();
    
    
    private static int level = 0;
    //drawing background variables.  Change this to just be a png of the background.
    private Image backGroundImage;
    public String phase = "title";
    
    public Game()
    {
        //This constructor is done early in AlgorDefense.
        //Then startup will be called to actually updated and set the variables
        
        backGroundImage = DataFiles.getImage("background");  
        
    }
    public void startup()
    {
        phase = "levelTitle";
        level = 0;
        
        WizardUpdate.resetGame();
        WizardUpdate.startLevel();
        wizard = new Wizard(400,400, goblins);
        
        makeTheGoblins(level);
        
        rand.setSeed(seed);
        
    }
    
    public static int getLevel()                   {return level;}
    public ArrayList<Goblin> getGoblins()   {return goblins;}
    public Wizard getWizard()               {return wizard;}
    public String getPhase()                {return phase;}
    
    public void setPhase(String p)          {phase = p;}
    
    public void makeTheGoblins(int currentLevel)
    {
        //this resets the starting angle for creating goblins.  
        //This is a static public double in Goblin so every level is exactly the same each time.
        Goblin.goblinCreationAngleValue = 0; 
        String[] types = file.getGoblinTypes();
        for(int typeIndex = 0; typeIndex < types.length; typeIndex++)
        {
            String type = types[typeIndex];
            int countOfThisType = file.getGoblinsPerLevel(currentLevel)[typeIndex];
            int minDistance = file.getGoblinStats(type).minDistance;
            int maxDistance = file.getGoblinStats(type).maxDistance;
            int currentDistance = minDistance;
            int distBetween = (int)((1.0 * maxDistance - minDistance) / countOfThisType);
            for(int i = 0; i < countOfThisType; i++)
            {
                if(type.equals("common"))
                {
                    goblins.add(new Common(file.getGoblinStats(type), wizard, currentDistance));
                }
                else if(type.equals("big"))
                {
                    goblins.add(new Big(file.getGoblinStats(type), wizard, currentDistance));
                }
                else if(type.equals("fast"))
                {
                    goblins.add(new Fast(file.getGoblinStats(type), wizard, currentDistance));
                }
                else if(type.equals("archer"))
                {
                    goblins.add(new Archer(file.getGoblinStats(type), wizard, currentDistance));
                }
                else if(type.equals("splitter"))
                {
                    goblins.add(new Splitter(file.getGoblinStats(type), wizard, currentDistance));
                }
                else if(type.equals("boss"))
                {
                    goblins.add(new Boss(file.getGoblinStats(type), wizard, currentDistance));
                }
                else if(type.equals("spawner"))
                {
                    goblins.add(new Spawner(file.getGoblinStats(type), wizard, currentDistance));
                }
                else
                {
                    System.err.println("** IN GAME-makeTheGoblins() - Goblin Type '"+type+"' not understood - ERROR.");
                }
                currentDistance += distBetween;
            }
        }
    }
    
    public void reset()
    {
        goblins.clear();
        //drawing random splitters when they split needs to not be random.  Fixed with a static double angle.
        Splitter.angle = 0;
        //drawing magic missiles so they aren't on top of each other needs random but
        //              can't be random.  Fixed with a static double angle.
        Missile.creationAngle = 0;
        rand.setSeed(seed);
    }
    
    
    public void update()
    {
        wizard.update();

        for(int i = goblins.size()-1 ; i >=0; i--)
        {
            goblins.get(i).update(goblins);
        }
    
        
        wizard.checkMissileOrbGoblinCollision();
        if(CheckForLevelChange())
            wizard.upgrade();
        CheckForLoseOrWin();
        
    }
    
    private void CheckForLoseOrWin()
    {
        if(wizard.getHealth() <= 0)
        {
            phase = "lose";
        }
        if(level >= file.getNumberOfLevels())
            phase = "win";
    }
    
    private boolean CheckForLevelChange()
    {
        if(goblins.size() <= 0)
        {
            if(level < file.getNumberOfLevels()-1)
            {
                level++;
                WizardUpdate.startLevel();
                makeTheGoblins(level);
                phase = "levelTitle";
            }
            else
            {
                phase = "win";
            }
            return true;
        }
        return false;
    }
    
    public boolean checkForLose()
    {
        return wizard.getHealth()<=0;
    }
    
    
    
    public void draw(Graphics2D g2d)
    {
        //draw the background
        g2d.drawImage(backGroundImage, 0,0, 800,800, null);
        
        wizard.draw(g2d);
        for(Goblin goblin:goblins)
        {
            goblin.draw(g2d);
        }
        for(Missile r:wizard.getMissiles())
        {
            r.draw(g2d);
        }
        for(Orb orb:wizard.getOrbs())
        {
            orb.draw(g2d);
        }
    }
    
}