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
                Key key = null;
                Door door = null;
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
                else if(here.equals("1"))
                {
                    type = "floor";
                    key = new Key("A",squareSize);
                    walkable = true;
                }
                else if(here.equals("2"))
                {
                    type = "floor";
                    key = new Key("B",squareSize);
                    walkable = true;
                }
                else if(here.equals("3"))
                {
                    type = "floor";
                    key = new Key("C",squareSize);
                    walkable = true;
                }
                else if(here.equals("A"))
                {
                    type = "floor";
                    walkable = false;
                    door = new Door("A",squareSize);
                }
                else if(here.equals("B"))
                {
                    type = "floor";
                    walkable = false;
                    door = new Door("B",squareSize);
                }
                else if(here.equals("C"))
                {
                    type = "floor";
                    walkable = false;
                    door = new Door("C",squareSize);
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
                                       walkable,
                                       door, key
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
    public int getTotalTickCount()      {   return totalTickCount;}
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
    
    public void incrementLevel()        
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        level++;  
    }
    
    public void update()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        
        //create the arraylist of squares with keys or doors.
        ArrayList<Square> squaresWithKeys = new ArrayList<>();
        ArrayList<Square> squaresWithDoors = new ArrayList<>();
        for(Square[] row:map)
        {
            for(Square square:row)
            {
                if(square.getKey() != null)
                    squaresWithKeys.add(square);
                if(square.getDoor() != null)
                    squaresWithDoors.add(square);    

            }
        }
        
        tickCount++;
        totalTickCount++;
        
        String current = WizardUpdate.update(map, wizard, goal, squaresWithKeys, squaresWithDoors );
        //System.out.println("WizardUpdate - update() returned: "+current);
        String[] instruction = current.split(" ");
        int row = wizard.getRow();
        int column = wizard.getColumn();
        //-----------------------------------------------------------------------MOVING
        if(instruction[0].equals("move"))
        {
            //System.out.println("In Game - Update() - Trying to move " + instruction[1]);
            wizard.move(instruction[1], map);
        }
        else if(instruction[0].equals("pickUpKey")) 
        {
            Square square = map[row][column];
            Key keyInSquare = square.removeKey();
            if(keyInSquare == null)
            {
                System.err.println("**ERROR531 in Game - update() - No key in current square");
                wizard.unalive();
            }
            else
            {
                if(wizard.getKey() == null)
                {
                    System.out.println("Key Picked up.");
                    wizard.addKey(keyInSquare);
                }
                else 
                {
                    System.out.println("Swapped Key.");
                    square.addKey(wizard.removeKey());
                    wizard.addKey(keyInSquare);
                }
            }
        }
        else if(instruction[0].equals("dropKey")) 
        {
            Square square = map[row][column];
            Key keyInSquare = square.getKey();
            if(keyInSquare != null)
            {
                System.err.println("**ERROR655 in Game - update() - can't drop key.  key already there.  must 'swapKey'");
                wizard.unalive();
            }
            else
            {
                if(wizard.getKey() == null)
                {
                    System.err.println("**ERROR656 in Game - update() - can't drop key you don't have");
                    wizard.unalive();
                }
                else
                {
                    System.out.println("Dropped a key");
                    square.addKey(wizard.removeKey());
                }
            }
        }
        // else if(instruction[0].equals("swapKey")) 
        // {
            // Square square = map[row][column];
            // Key keyInSquare = square.removeKey();
            // if(keyInSquare == null)
            // {
                // System.err.println("**ERROR705 in Game - update() - No key in current square");
                // wizard.unalive();
            // }
            // else
            // {
                // if(wizard.getKey() == null)
                // {
                    // System.err.println("**ERROR706 in Game - update() - can't swap key you don't have");
                    // wizard.unalive();
                // }
                // else 
                // {
                    // square.addKey(wizard.removeKey());
                    // wizard.addKey(keyInSquare);
                // }
            // }
        // }
        else if(instruction[0].equals("openDoor"))
        {
            Square square = getSquareWithDoor(map, row, column);
            if(square == null)
            {
                System.err.println("**ERROR532 in Game - update() - No locked door in target square");
                wizard.unalive();
            }
            else
            {
                if(wizard.getKey().getName().equals(square.getDoor().getName()))
                {
                    System.out.println("Found a door Algor could open: " + square);
                    square.unlockDoor();
                }
                else
                {
                    System.err.println("**ERROR533 in Game - update() - door type != key type");
                    wizard.unalive();
                }
            }
        }
        else if (instruction[0].equals("goal") &&  map[wizard.getRow()][wizard.getColumn()].getType().equals("goal"))
        {
            System.out.println("******FOUND GOAL********");
            foundGoal = true;
        }
        else
        {
            wizard.unalive();
            System.out.println("In Game-update() - Bad return from update: "+Arrays.toString(instruction));
        }
        
        if(! map[wizard.getRow()][wizard.getColumn()].getWalkable())
        {
            wizard.unalive();
        }
        
    }
    
    public Square getSquareWithDoor(Square[][] map, int row, int column)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if(row > 0 && map[row-1][column].getDoor() != null)
        {
            return map[row-1][column];
        }
        else if(row < map.length && map[row+1][column].getDoor() != null)
        {
            return map[row+1][column];
        }
        else if(column < map[row].length && map[row][column+1].getDoor() != null)
        {
            return map[row][column+1];
        }
        else if(column >0  && map[row][column-1].getDoor() != null)
        {
            return map[row][column-1];
        }
        
        return null;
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
        y += dy;
        Key key = wizard.getKey();
        String algorKey = "Algor's Key: ";
        if(key == null)
            algorKey += "--";
        else
            algorKey += key.getName();
        g2d.drawString(algorKey ,x,y);
        y = 500;
        
        if(! AlgorEscapes2.playAll)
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
            else if(foundGoal && (level < grid.length))
            {
                g2d.setColor(Color.green);
                g2d.drawString("Press n for next level.", x, y);
            }  
        }
    }
    //This makes a copy of map to send to the students
    // so they can't mess with the map
    public Square[][] clone(Square[][] map)
    {
        Square[][] copy = new Square[map.length][map[0].length];
        for(int i = 0; i < map.length; i++)
        {
            for(int j = 0; j < map[0].length; j++){
                copy[i][j] = new Square(
                                        map[i][j].getRow(),
                                        map[i][j].getColumn(),
                                        map[i][j].getSize(),
                                        map[i][j].getType(),
                                        map[i][j].getWalkable(),
                                        map[i][j].getDoor(),
                                        map[i][j].getKey()
                                        );
                
            }
                                           
        }
        return copy;
    }
}
