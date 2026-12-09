import java.awt.*;
import java.util.*;
public class Game
{
    // instance variables - replace the example below with your own
    
    //Drawing variables
    private DataFiles file = new DataFiles();

    //Map Variables
    private int squareSize;
    private Square[][] map;
    private Square goal;
    private String[][] grid = file.getGrid();

    //Wizard Variables
    private Wizard wizard;
    
    private int tickCount = 0; //this replaced "moves"
    private int totalTickCount = 0;
    private ArrayList<Integer> tickCountHistory = new ArrayList<Integer>();
    private boolean foundGoal = false;
    
    //control variables
    private int level;
    //Graphics2D g2d;
    
    public Game(Graphics2D g2d_, int startLevel)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        level = startLevel;
        squareSize = 800 / grid[level].length;
        int[] wizardStart = startLevel();
        wizard = new Wizard(wizardStart[0], 
                             wizardStart[1],
                             squareSize
                             );
        updateMapVisibility();
        
        WizardUpdate.resetAndStartLevel();
    }
    
    public int[] startLevel()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        foundGoal = false;
        tickCount = 0;
        if(level >= grid.length)
            return new int[2];
        
        map = new Square[grid[level].length][grid[level][0].length()];
        
        
        int[] wizardStart = {0,0};
        for(int i = 0; i < grid[level].length; i++)
        {
            for(int j = 0; j < grid[level][i].length(); j++)
            {
                String here = grid[level][i].substring(j,j+1);
                String type = "";
                boolean walkable = false;
                
                if(here.equals("w"))
                {
                    type = "lava";
                }
                else if(here.equals("."))
                {
                    type = "floor";
                    walkable = true;
                }
                else if(here.equals("s"))
                {
                    wizardStart[0] = i;
                    wizardStart[1] = j;
                    type = "floor";
                    walkable = true;
                }
                else if(here.equals("g"))
                {
                    type = "goal";
                    walkable = true;
                }
                
                else
                {
                    System.out.println("Error in Game class with grid["+i+"]["+j+"] = " + here);
                    type = "error";
                    walkable = false;
                    
                }
                
                // new Squere(i, j, x, y, width, height, type)
                squareSize = 800 / grid[level].length;
                map[i][j] = new Square(i, j, 
                                       squareSize,
                                       type,
                                       walkable
                                       );
                if(type.equals("goal"))
                {
                    goal = map[i][j];
                    goal.makeVisible();
                }
            }
        }
        
        return wizardStart;
        
    }
    
    public Wizard getWizard()          {  
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
    
        return wizard;
    }
    public int getLevel()               {   return level;}
    public int getTickCount()           {   return tickCount;}
    public int getTotalTickCount()           {   return totalTickCount;}
    public String[][] getGrid()         {   
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        return grid;
    }
    public int getSquareSize()          {   return squareSize;}
    public boolean getFoundGoal()       {   return foundGoal;   }
    public void resetFoundGoal()        {   
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        foundGoal = false;   
    }
    
    public void incrementLevel()        {   level++;  }
    
    public void update()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        
        //update map with new position of wizard
        
        tickCount++;
        totalTickCount++;
        
        String current = WizardUpdate.update(map, wizard, goal );
          
        String[] instruction = current.split(" ");
        
        //-----------------------------------------------------------------------MOVING
        if(instruction[0].equals("move"))
        {
            wizard.move(instruction[1], map);
            updateMapVisibility();
            map[wizard.getRow()][wizard.getColumn()].incrementVisited();
        }
        
        else if (instruction[0].equals("goal") &&  map[wizard.getRow()][wizard.getColumn()].getType().equals("goal"))
        {
            System.out.println("******FOUND GOAL********");
            foundGoal = true;
        }
        else
        {
            wizard.unalive();
            System.out.println("Bad return from update: "+Arrays.toString(instruction));
        }
        
        if(! map[wizard.getRow()][wizard.getColumn()].getWalkable())
        {
            wizard.unalive();
        }
        
    }
    
    
    public void updateMapVisibility()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        
        int row = wizard.getRow();
        int col = wizard.getColumn();
        
        for(int i = Math.max(0,row-1); i <= Math.min(row+1,map.length-1); i++)
        {
            for(int j = Math.max(0,col-1); j <= Math.min(col+1,map[0].length-1); j++)
            {
                map[i][j].makeVisible();
            }
        }
        
        
    }
    
    
    
    
    //-----------------------------------DRAWING STUFF--------------------------------
    public void draw(Graphics2D g2d)
    {
        drawMap(g2d);
        drawInfo(g2d);
        wizard.draw(g2d);
        
          
    }
    
    public void drawMap(Graphics2D g2d)
    {
        for(int i = 0; i < map.length; i++)
        {
            for(int j = 0; j < map[i].length; j++)
            {
                map[i][j].draw(g2d);
            }
        }
    }
    public void drawInfo(Graphics2D g2d)
    {
        int x = 850;
        int y = 50;
        int dy = 30;
        g2d.setFont(new Font("Courier",Font.BOLD, 25));
        g2d.setColor(Color.white);
        g2d.drawString("LEVEL = " + (level+1),x,y);
        y += dy;
        g2d.drawString("Current Move Count = " + tickCount ,x,y);
        y += dy;
        g2d.drawString("Total Move Count = " + totalTickCount ,x,y);
        
        y = 400;
        
        if(! AlgorEscapes.playAll)
        {
            if(!wizard.isAlive())
            {
                g2d.setColor(Color.red);
                g2d.drawString("Press r to restart.", x, y);
            }  
            else if(!Keys.space && !foundGoal)
            {
                g2d.setColor(Color.yellow);
                g2d.drawString("Hold SPACE to move.", x, y);
            }       
            else if(foundGoal)
            {
                g2d.setColor(Color.green);
                g2d.drawString("Press n for next level.", x, y);
            }  
        }
    }
    
}
