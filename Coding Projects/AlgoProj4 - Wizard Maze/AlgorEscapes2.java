import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.util.*;
public class AlgorEscapes2 extends Drawing {

    public static void main(String[] args) {
        Runner.project = new AlgorEscapes2();
        Runner.project.drawGrid = drawGrid;
        Runner.project.directions = directions;
        Runner.main();
    }
    //Change this to false to turn off the grid
    private static boolean drawGrid = false;
    //Change the strings in the the array to display your directions for your project
    //directions can be any length up to about 10.
    private static String[] directions = {"Press space to start moving",
                                  "Once you get to the goal, Press n to go to the next level",
                                  
                                  "Hold SPACE to Make Algor MOVE."
                                  };
    
    
                                  
    //Game control variables                                  
    static String phase = "title"; //#keep this public
    private Game game;
    
    private int startingLevel = -1;   
    private int choice = 0;
    public static boolean playAll = false;
    
    private int delayResetOriginal = 3;
    private int delayReset = delayResetOriginal;
    private int delayCounter = delayReset;
    
    
    @Override
    public void drawPerFrame(Graphics2D g2d)  
    {  
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if(phase.equals("title"))
        {
            drawTitleAndGetLevel(g2d);
            if(startingLevel >= 0 && startingLevel < DataFiles.getGrid().length)
            {
                phase = "startup"; 
                delayReset = delayResetOriginal;
            }
            if(playAll)
            {
                startingLevel = 0;
                choice = 0;
                phase = "startup";
                delayReset = 0;
            }
        }
        else if(phase.equals("startup"))
        {
            game = new Game(g2d, startingLevel);
            phase = "main";
        }
        else if(phase.equals("main"))
        {
            
            delayCounter--;
            if(delayCounter <=0)
            {
                if(! game.getFoundGoal())
                {
                    if((Keys.space && !playAll) || (playAll && !Keys.space))
                        game.update();
                    delayCounter = delayReset;
                }
                else if(Keys.n || playAll)
                {
                    game.incrementLevel();
                    WizardUpdate.resetAndStartLevel();
                    System.out.println("Resetting to the next level: " + game.getLevel());
                    if( game.getLevel() >= DataFiles.getGrid().length)
                        phase = "end";
                    else
                    {
                        int[] startingPosition = game.startLevel();
                        game.getWizard().resetForNewLevel(startingPosition, game.getSquareSize());
                        delayCounter = delayReset;
                    }
                }
                
            }
            game.draw(g2d);
                    
            if(! game.getWizard().isAlive())
                phase = "end";
            
        }
        else if(phase.equals("end"))
        {
            game.draw(g2d); 
            drawSummary(g2d);
            
        }
        if(Keys.r)
        {
            phase = "title";
            startingLevel = -1;   
            choice = 0;
            game.resetFoundGoal();
            playAll = false;
            WizardUpdate.resetAndStartLevel();
        }
        
    }
    
    
    
    public void drawSummary(Graphics2D g2d)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        g2d.setFont(new Font("Helvetica", Font.BOLD, 30));
        g2d.setColor(Color.white);
        if(choice == 0 && game.getWizard().isAlive())
        {
            g2d.drawString("*****************************", 120,120);
            g2d.drawString("YOU STARTED AT THE BEGINNING.", 120,160);
            g2d.drawString("AND MADE IT TO THE END!!!", 120,200);
            g2d.drawString("GREAT JOB!!!", 120,240);
            g2d.drawString("*****************************", 120,280);
        }
        else if(game.getWizard().isAlive())
        {
            g2d.drawString("You started on level " + (choice+1), 120,160);
            g2d.drawString("and made it to the end.", 120,200);
            g2d.drawString("How do you do if you start at the beginning?", 120,240);
            
        }
        else
        {
            g2d.drawString("You started at level "+ (choice+1)+".", 120, 200);
            g2d.drawString("You died.  Try again", 120,240);
        }
        g2d.setColor(new Color(0,0,0,150));
        g2d.fillRect(150,250,450,80);
        g2d.setColor(Color.white);
        g2d.drawString("Total number of move: "+game.getTotalTickCount(), 180, 300);
        g2d.setFont(new Font("Courier",Font.BOLD, 25));
        g2d.setColor(Color.red);
        g2d.drawString("Press r to restart.", 850, 400);
    }
    
    
    public void drawTitleAndGetLevel(Graphics g2d)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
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
        Button playAllButton = new Button(120, 300, 100,20, "PLAYALL");
        for(int i = 0; i < DataFiles.getGrid().length; i++)
        {
            if(i != 0 && i % 5 == 0)
                row++;
            buttons.add(new Button(20+ left + (i % 5)* dx, 20+ top + (row)* dy, 
                                    80,20,
                                    "level" + (i+1)));
        }
        playAllButton.draw(g2d);
        for(int i = 0; i < buttons.size(); i++)
        {
            if(buttons.get(i).mouseHoving() && Mouse.button)
            {
                startingLevel = i;
                choice = i;
            }
            buttons.get(i).draw(g2d);
        }
        if(playAllButton.mouseHoving() && Mouse.button)
        {
            playAll = true;
        }
        
        
    }
}
