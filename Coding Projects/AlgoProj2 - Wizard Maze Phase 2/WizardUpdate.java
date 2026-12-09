/*# THIS SECTION MUST BE COMPLETED IN ORDER TO RECEIVE CREDIT
 * Name: Abhijyotsingh Chadha
 * Per: 7
 * Level completed: 12  
 * If All levels, step count: 616
 * 
 * Full description of your strategy/algorithm:
 * (An average coder should be able to reproduce your code from your description here)        |
 * (bullet points or a numbered list is better than paragraphs)                               |
 *                    (Each line of your commented description should not be longer than this-|
 * 
 * 
 * My algorithm is fully self contained with no static variables and takes advantage of the 
 * visit counter from the map class. Here is how it works:
 * 
 *      1. First, we set variables for algors row/column and the goals row/column, then
 *      we compute a variable dx to be algor_row - goal_row and dy to be algor_col - goal_col
 *      
 *      2. Next, for each of the 4 lattice directions (up, down, left, right), we check if
 *      algor can move in that direction (where a square is considered valid if it is walkable
 *      and on the map)
 *      
 *      3. Then, define best to start as "", visits to be the visit count of the best square
 *      so far, and dist to be the manhattan distance from the best square so far to the goal.
 *      Note that the best square so far is defined as the square with the least number of
 *      visits so far, where if two squares have the same number of visits, the tie is broken
 *      by distance to the goal. If distance to the goal is the same too, then the direction
 *      is prioritized in the order up, down, left, right, with up gaining most priority. This
 *      part of the algorithm happens almost naturally without any extra code, since the
 *      conditional statement will take this into account
 *      
 *      4. If algor is standing on the goal, return "goal"
 *      
 *      5. If algor can move up, then perform the following
 *          
 *          a. Set a new integer v to be the number of times algor has visited the square 
 *          directly above him
 *          
 *          b. Set a new integer d to be the manhattan distance between the square above and 
 *          the goal, which is |dx - 1| + |dy|
 * 
 *          c. If best is still empty, or v < visits, or v == visits && d < dist, set best to 
 *          "move up", visits to v, and dist to d
 *
 *      6. Repeat step 5 for down, left, and right, in that order, using the following set of
 *      distance formulas for d
 *          a. down (square below):            d = |dx + 1| + |dy|
 *          b. left (square to the left):      d = |dx| + |dy - 1|
 *          c. right (square to the right):    d = |dx| + |dy + 1|
 *          
 *      7. Finally, return best
 * 
 * This algorithm performs pretty well at 616 moves across all 12 levels. Here is a brief write
 * up of everything I tried over the past few weeks for this project:
 * 
 * Approach 1: Initially, I didn't use the visit counter and just  alwaysmoved in the valid
 * direction that brings algor closer ot the goal, with the slight exception that algor doesn't
 * move back unless he hits a dead end. This strategy worked on open maps or when theres a
 * single path, but failed on levels like 10,11, and 12 where the direct path to the goal is
 * heavily obstructed, and thus, I switched to approach 2.
 * 
 * 
 * Approach 2: This one was pretty unfair, and so I scratched it all together for good reason.
 * It used my previous knowledge of the grid, then based on the number of valid directions from
 * algors starting position, the algorithm runs a hardcoded set of moves that trace the path of
 * all possible goal locations and solved the maze in under 410 moves. After finding out that
 * using my own knowledge of the grids beforehand isn't allowed, I scratched that, and took my
 * first approach with a few modifications such as visit count to create my final submission.
 * 
 */
//#-------------------------------------------------------------------------------------------|

import java.util.*;

public class WizardUpdate
{
    static String[] commands = {"move up", "move down", "move left", "move right", "goal"};
    // add static variables here is you need any.
    
    public static void resetAndStartLevel()
    {
        //Write code here that resets any static variable you make 
        // that needs to be reset between levels.
        System.out.println("WizardUpdate - resetAndStartLevel() was called");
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
        
        String best = "";
        
        int visits = 0; // used to determine the best direction to go to in rerms of visit count
        int dist = 0; // best direction to go in terms if distance from goal
        
        //Using map, algor, and goal, return one of the commands in the array commands above
        if(map[algor.getRow()][algor.getColumn()].getType().equals("goal"))
            return "goal";
        
        if(canMoveUp) {
            int v = map[row-1][col].getVisitCount();
            int d = Math.abs(dx - 1) + Math.abs(dy);
            
            if(best.equals("") || v < visits || (v == visits && d < dist)) {
                best = commands[0]; visits = v; dist = d;
            }
        }
        
        if(canMoveDown) {
            int v = map[row+1][col].getVisitCount();
            int d = Math.abs(dx + 1) + Math.abs(dy);
            
            if(best.equals("") || v < visits || (v == visits && d < dist)) {
                best = commands[1]; visits = v; dist = d;
            }
        }
        
        if(canMoveLeft) {
            int v = map[row][col-1].getVisitCount();
            int d = Math.abs(dx) + Math.abs(dy - 1);
            
            if(best.equals("") || v < visits || (v == visits && d < dist)) {
                best = commands[2]; visits = v; dist = d;
            }
        }
        
        if(canMoveRight) {
            int v = map[row][col + 1].getVisitCount();
            int d = Math.abs(dx) + Math.abs(dy + 1);
            
            if(best.equals("") || v < visits || (v == visits && d < dist)) {
                best = commands[3]; visits = v; dist = d;
            }
        }
        
        return best;
    }
}