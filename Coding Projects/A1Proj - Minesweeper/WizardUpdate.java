/*# THIS SECTION MUST BE COMPLETED IN ORDER TO RECEIVE CREDIT
 * Name:
 * Per:
 * Level completed:   
 * If All levels, step count: 
 * 
 * Full description of your strategy/algorithm:
 * (An average coder should be able to reproduce your code from your description here)        |
 * (bullet points or a numbered list is better than paragraphs)                               |
 *                    (Each line of your commented description should not be longer than this-|
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 */
//#-------------------------------------------------------------------------------------------|

import java.util.*;

public class WizardUpdate
{
    static String[] commands = {"move up", "move down", "move left", "move right", "goal"};
    // add static variables here is you need any.
    
    static boolean[][] explored;
    static String prev = "";
    
    public static void resetAndStartLevel()
    {
        //Write code here that resets any static variable you make 
        // that needs to be reset between levels.
        System.out.println("WizardUpdate - resetAndStartLevel() was called");
        prev = "";
        
    }
    
    public static String update(
                                    Square[][] map,
                                    Wizard algor,
                                    Square goal
                                )
    {
        
        
        int row = algor.getRow(); int col = algor.getColumn();
        int grow = goal.getRow(); int gcol = goal.getColumn();
        
        int dx = row - grow;
        int dy = col - gcol;
        
        boolean canMoveDown = row+1 < map.length && map[row+1][col].getWalkable();
        boolean canMoveUp = row-1 >= 0 && map[row-1][col].getWalkable();
        boolean canMoveLeft = col-1 >= 0 && map[row][col-1].getWalkable();
        boolean canMoveRight = col+1 < map[row].length && map[row][col+1].getWalkable();
        
        //Using map, algor, and goal, return one of the commands in the array commands above
        if(map[algor.getRow()][algor.getColumn()].getType().equals("goal"))
            return "goal";
        
        if(Math.abs(dx + 1) > Math.abs(dx - 1) && canMoveUp && !prev.equals(commands[0])) {
            prev = commands[1];
            return commands[0];
        }
        else if (Math.abs(dx + 1) < Math.abs(dx - 1) && canMoveDown && !prev.equals(commands[1])) {
            prev = commands[0];
            return commands[1];
        }
        else if(canMoveUp && !prev.equals(commands[0])) {
            prev = commands[1];
            return commands[0];
        }
        else if(canMoveDown && !prev.equals(commands[1])) {
            prev = commands[0];
            return commands[1];
        }
        
        if(Math.abs(dy + 1) > Math.abs(dy - 1) && canMoveLeft && !prev.equals(commands[2])) {
            prev = commands[3];
            return commands[2];
        }
        else if (Math.abs(dy + 1) < Math.abs(dy - 1) && canMoveRight && !prev.equals(commands[3])) {
            prev = commands[2];
            return commands[3];
        }
        else if(canMoveLeft && !prev.equals(commands[2])) {
            prev = commands[3];
            return commands[2];
        }
        else if(canMoveRight && !prev.equals(commands[3])) {
            prev = commands[2];
            return commands[3];
        }
        
            
            
            
            
            
        //Leave this code as a way to see if your code is not working. If your code gets to
        //this code, something is probably wrong.
        System.out.println("---------------------------END OF UPDATE()--------------------------");
        return "move right";
    }
    
    public static void initializeMap(Square[][] map, boolean[][] k) {
        for(int i = 0; i < map.length; i++) {
            for(int j = 0; j < map[i].length; j++) {
                k[i][j] = false;
            }
        }
    }
    
    
}