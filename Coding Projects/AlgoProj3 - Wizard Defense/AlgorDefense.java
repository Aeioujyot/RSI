import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;

public class AlgorDefense extends Drawing {

    public static void main(String[] args) {
        Runner.project = new AlgorDefense();
        Runner.project.drawGrid = drawGrid;
        Runner.main();
    }
    //Change this to false to turn off the grid
    static boolean drawGrid = false;
    
    
    //how long between frames
    static int fastSleepDelay = 0;
    static int slowSleepDelay = 8;
    static int sleepDelay = slowSleepDelay;
    
    
    //Global Variables go here
    DataFiles file = new DataFiles();
    
    
    
    private Game game = new Game();
    private int chosenLevel = -1; 
    
    
    
    
    
    //-------------initial buttons
    
    
    @Override
    public void drawPerFrame(Graphics2D g2d)  
    { 
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        
        if(game.getPhase().equals("title"))
        {
            drawTitleAndGetLevel(g2d);
            if( chosenLevel >=0 )
            {
                game.startup();
            }
        }
        
        else if(game.getPhase().equals("levelTitle"))
        {
            drawlevelTitle(g2d);
            if(game.getLevel() <= file.getNumberOfLevels() && (Keys.space))
            {
                game.setPhase("mainGame");
                sleepDelay = slowSleepDelay;
            }
            if(game.getLevel() < chosenLevel)
            {
                game.setPhase("mainGame");
                sleepDelay = fastSleepDelay;
            }
            drawHUD(g2d);
        }
        
        else if(game.getPhase().equals("mainGame"))
        {
            if(!Keys.space)
                update();
            
            game.draw(g2d);
            drawHUD(g2d);
            
        }
        else if(game.getPhase().equals("lose") )
        {
            drawLose(g2d);
            drawHUD(g2d);
        }
        else if(game.getPhase().equals("win"))
        {
            drawWin(g2d);
            drawHUD(g2d);
        }
        
        if(Keys.r)
        {
            
            reset();
            
        }
        
    }
    
    private void reset()
    {
        chosenLevel = -1;
        game.reset();
        game.setPhase("title") ;
        sleepDelay = slowSleepDelay;
        
     
    }
    
    private void update()
    {
        game.update();
    }
    
     
    
    
    //------------------------------------------------------DRAWING METHODS
    private void drawHUD(Graphics2D g2d)
    {
        g2d.setColor(Color.black);
        Wizard algor = game.getWizard();
        g2d.fillRect(800,0,400,800);
        g2d.setColor(Color.white);
        g2d.setFont(new Font("ComicSans", Font.PLAIN, 20));
        int x = 820;
        int y = 60;
        int dy = 50;
        
        g2d.drawString("LEVEL: " + (game.getLevel()+1), x,y);
        y += dy;
        g2d.drawString("Number of Goblins: " + game.getGoblins().size(), x,y);
        y += dy;
        double health = Math.round(algor.getHealth()*100)/100.0;
        g2d.drawString("Wizard Health: " + health + "/" + algor.getMaxHealth(),  x,y);
        y += dy;
        g2d.drawString("Wizard Coins: " + algor.getCoins(),  x,y);
        
        //wizard upgrades
        
        String[] upgrades = algor.getUpgradeNames();
        int[] costs = algor.getCosts();
        double[] values = algor.getUpgradeValues();
        
        
        g2d.setFont(new Font("ComicSans", Font.PLAIN, 12));
        int dx = 100;
        dy = 30;
        int smalldy= 20;
        y += 3*dy;
        g2d.drawString("ALGOR's UPGRADES",x,y);
        y += dy;
        g2d.drawString("Name",x,y);
        g2d.drawString("Cost",x+2*dx,y);
        g2d.drawString("Value",x+3*dx,y);
        
        //System.out.println(upgrades.length+","+costs.length+","+values.length);
        for(int i = 0; i < upgrades.length; i++)
        {
            y += dy;
            g2d.drawString(""+upgrades[i],x,y);
            g2d.drawString(""+costs[i],x+2*dx,y);
            g2d.drawString(""+values[i],x+3*dx,y);
        }
        
    
    }
    
    private void drawTitle(Graphics g2d)
    {
        g2d.setColor(Color.cyan);
        g2d.setFont(new Font("Helvetica", Font.PLAIN, 30));
        
        g2d.drawString("Destroy the goblins before they get to your wizard", 100,250);
        g2d.drawString("Each type of goblin has different characteristics.", 100,325);
        g2d.drawString("Each type of goblin has different characteristics.", 100,400);
        g2d.drawString("Press <n> to begin", 200,475);
        
        
    }
    private void drawTitleAndGetLevel(Graphics g2d)
    {
        
        int top = 100;
        int dy = 50;
        int left = 100;
        int dx = 100;
        int row = 0;
        
        g2d.setColor(Color.white);
        g2d.setFont(new Font("Helvetica", Font.PLAIN,30));
        g2d.drawString("Pick the level you want to start at.", 100,80);
        g2d.fillRect(left,top,600,400);
        
        ArrayList<Button> buttons = new ArrayList<Button>();
        for(int i = 0; i < file.getNumberOfLevels(); i++)
        {
            if(i != 0 && i % 5 == 0)
                row++;
            buttons.add(new Button(20+ left + (i % 5)* dx, 20+ top + (row)* dy, 
                                    80,20,
                                    "level" + (i+1)));
            
        }
        for(int i = 0; i < buttons.size(); i++)
        {
            if(buttons.get(i).mouseHoving() && Mouse.button)
            {
                chosenLevel = i;
                
            }
            buttons.get(i).draw(g2d);
            
        }
        
    }

    
    private void drawlevelTitle(Graphics g2d)
    {
        
        g2d.setColor(Color.magenta);
        g2d.setFont(new Font("Helvetica", Font.PLAIN, 40));
        g2d.drawString("If you do get through this level,",100,50);
        g2d.drawString("note which goblin type seemed to",100,100);
        g2d.drawString("cause you the most trouble.",100,150);
        g2d.drawString("Level "+ (game.getLevel()+1) + " has these goblins.",100,250);
        
        String[] goblinTypes = file.getGoblinTypes();
        int[] goblinsTypeCount = file.getGoblinsPerLevel(game.getLevel());
        
        
        for(int i = 0; i < goblinTypes.length; i++)
        {
            g2d.drawString(goblinTypes[i] + ":", 100,300 + i * 50);
            g2d.drawString(""+goblinsTypeCount[i], 300,300 + i * 50);
        }
        g2d.drawString("Press <SPACE> to continue.",100,350 + 50 * goblinTypes.length);
        
    }
    private void drawLose(Graphics2D g2d)
    {
        g2d.setColor(Color.cyan);
        g2d.setFont(new Font("Helvetica", Font.PLAIN, 30));
        
        g2d.drawString("You lost on level: " + (game.getLevel()+1), 100,150);
        g2d.drawString("You did not get through this level.",100,250);
        g2d.drawString("Note which goblin type seemed to",100,300);
        g2d.drawString("cause you the most trouble.",100,350);
        g2d.drawString("Press <R> to restart.", 100,425);
    }
    private void drawWin(Graphics2D g2d)
    {
        g2d.setColor(Color.cyan);
        g2d.setFont(new Font("Helvetica", Font.PLAIN, 30));
        
        g2d.drawString("You Win!!!", 100,200);
        g2d.drawString("You had " + game.getWizard().getCoins() + " Remaining!",100,250);
        
        g2d.setFont(new Font("Helvetica", Font.PLAIN, 35));
        g2d.setColor(Color.magenta);
        g2d.drawString("YOU MADE IT THE WHOLE WAY!!!",100,375);
        
        g2d.setFont(new Font("Helvetica", Font.PLAIN, 30));
        g2d.setColor(Color.cyan);
        g2d.drawString("Press <R> to restart.", 100,450);
    }
    
}
