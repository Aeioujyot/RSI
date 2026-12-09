/*#THIS SECTION MUST BE COMPLETED IN ORDER TO EARN FULL CREDIT
 *  Full Name: Abhijyot Chadha
 *  Period: 7
 *  Teacher's Name: Robert Pinta
 *  Date of this Submission:
 *  ---------------------------------------------------------------------------------  
 *  Results of your Program:
 *     Last level reached:
 *     Total steps taken if all levels cleared:
 *  --------------------------------------------------------------------------------- 
 *  Daily Log: Each day you work on your program, add an entry to this table with 
 *  the date and a short description on what work you did. You should update this
 *  table EVERY DAY before you submit your work to the Daily Storage area in CodeHS.
 *  One example entry is provided
 *  
 *  Date:   Work Done
 *  12/02   I am almost done with phase 1, small bugs
 *  12/03   I spent all my time writing writing up the bfs for phase 1 and finished
 *          at the end of the period
 *  12/04   I got started on phase 2, not much progress. my goal is to take into
 *          the key collection by using bfs on each of the keys and trying every
 *          brute force combination.
 *  12/07   I took out a piece of paper and planned out my algorithm concept. the
 *          idea is to simulate all possible combinations (that are beneficial, so
 *          if theres multiple A keys ill just use the closest one). then, run
 *          the most efficient algorithm. ill try to code it today after school if I
 *          have some time. (at home) heres what i did. I first tried brute force,
 *          but unfortunately it was too much code and was really a boring approach,
 *          so I sort of gave up half way and decided to think about it a bit. my new
 *          approach takes advantage of states to determine what the best path is. by
 *          storing each state and then keeping track of the previous state, I can
 *          efficiently map out what the best path is.
 *          
 *      
 *  ---------------------------------------------------------------------------------  
 
 *  Brief Explanation of your strategy. You do NOT need to describe how the
 *  BFS algorithm works, but you DO need to describe how it fits into your 
 *  overall strategy. Be sure to explain WHY you made the choices you did. 
 *  Please do not let a single line of the comment be longer than this line----------|.
 *  
 *  
 *  ---------------------------------------------------------------------------------
 *  Pseudocode for your implementation. This must be detailed enough that an 
 *   average student in this class could take your pseudocode and recreate 
 *   your full implementation in a short period of time. This should resemble 
 *   your code in structure and format.
 *  Please do not let a single line of the comment be longer than this line----------|.
 *  
 *  
 */

import java.util.*;

public class WizardUpdate
{
    //quick note, i swapped east and west to make coding easier in my phase 2
    //directions
    static String[] possibleReturns = { "move north", "move south", "move east", "move west",
                                        "pickUpKey", "dropKey",
                                        "openDoor",
                                        "goal"};
    // add static variables here is you need any.
    
    private static ArrayList<String> bestpath = null;
    
    static int[] dr = {-1, 1, 0, 0};
    static int[] dc = {0, 0, 1, -1};
    static String[] directions = {"north", "south", "east", "west"};
    
    static ArrayList<String> states;          // list of every state so far
    static ArrayList<Integer> prevStates;  // stores the number of the state that led to state i
    static ArrayList<String> actions; // actions taken to go from the prev state to state i
    
    static Queue<Integer> q; //bfs q
    
    public static void resetAndStartLevel()
    {
        //Write code here that resets any static variable you make 
        // that needs to be reset between levels.
        
        bestpath = null;
        
    }
    
    /* update()
     * @param: Square[][] - the full 2D array of Squares
     * @param: Wizard - the wizard that is moving around the map
     * @param: Square - the goal square
     * @param: ArrayList<Square> - the updated list of Squares with keys on them.  This is updated before each call
     * @param: ArrayList<Square> - the updated list of Squares with doors on them. This is updated before each call
     */
    
    public static String update2(Square[][] map, 
                                Wizard wizard, 
                                Square goal, 
                                ArrayList<Square> keySquares, 
                                ArrayList<Square> doorSquares) 
    {
        if(bestpath == null)
        {
            Square start = map[wizard.getRow()][wizard.getColumn()];
            bestpath = getPath(map, start, goal);
        }
        if(bestpath.size() == 0) {
            return "goal";
        }
        return bestpath.remove(0);
    }
    
    
    
    
    public static String update(Square[][] map, 
                                Wizard wizard, 
                                Square goal, 
                                ArrayList<Square> keySquares, 
                                ArrayList<Square> doorSquares) 
    {
        if(bestpath == null) {
            bestpath = getPathNew(map, wizard, goal, keySquares, doorSquares);
            if(bestpath == null) {
                bestpath = new ArrayList<String>();
            }
        }
        if(bestpath.size() == 0) {
            return "goal";
        }
        return bestpath.remove(0);
    }
    
    
    //this is the method for phase 2
    public static ArrayList<String> getPathNew(Square[][] map, 
                                Wizard wizard, 
                                Square goal, 
                                ArrayList<Square> keySquares, 
                                ArrayList<Square> doorSquares)
    {
        String doors = "";
        for(Square s : doorSquares) {
            doors += "0";
        }
        String keys = "";
        for(Square s : keySquares) {
            keys += s.getKey().getName();
        }
        
        //ok so basically this step encrypts the whole state into a simple string
        //so that its easy to use and manipulate for the rest of my algorithm
        //it took me a good while to figure out how I want to encryot it, which is
        //what i figured out durign class on 12/07.
        
        String start = wizard.getRow() + "," + wizard.getColumn() + ",-," + doors + "," + keys;
        
        states = new ArrayList<String>();
        prevStates = new ArrayList<Integer>();
        actions = new ArrayList<String>();
        q = new LinkedList<Integer>();
        
        addState(start, -1, "");
        
        
        //bfs loop
        while(q.size() > 0) {
            int curr = q.poll(); //bfs step 1, q is fun
            
            //this just decrypts the state
            String[] parts = states.get(curr).split(",", -1);
            int r = Integer.parseInt(parts[0]);
            int c = Integer.parseInt(parts[1]);
            String currKey = parts[2];
            doors = parts[3]; keys = parts[4];
            
            if(map[r][c].equals(goal)) {
                ArrayList<String> path = new ArrayList<String>();
                path.add("goal");
                
                
                //this while looks weird but all it does is loops from the goal state
                //until the start state
                int s = curr;
                while (s != 0)
                {
                    path.add(0, actions.get(s));
                    s = prevStates.get(s);
                }
                return path;
                
            }
            
            
            //bfs step 2, try all directions for each move
            for(int i = 0; i < 4; i++) {
                int nr = r + dr[i];
                int nc = c + dc[i];
                Square next = map[nr][nc];
                int doorNum = doorSquares.indexOf(next);
                
                boolean blocked = next.getType().equals("lava") ||
                                  (doorNum >= 0 && doors.charAt(doorNum) == '0');
                                  
                if(!blocked) {
                    addState(nr + "," + nc + "," + currKey + "," + doors + "," + keys,
                             curr, possibleReturns[i]);
                    
                }
            }
            
            //bfs step 3, just try to pick up the key (unless theres no key)
            int keyNum = keySquares.indexOf(map[r][c]);
            
            if(keyNum >= 0) {
                String keyCurr = "" + keys.charAt(keyNum);
                
                if(!keyCurr.equals("-") && !keyCurr.equals(currKey)) {
                    //i know this looks ugly, its just adding the key, then 
                    //adding the state like before
                    String newKeys = keys.substring(0, keyNum) + currKey + keys.substring(keyNum + 1);
                    addState(r + "," + c + "," + keyCurr + "," + doors + "," + newKeys,
                             curr, possibleReturns[4]);
                
                }
            }
            
            
            //bfs step 4, time to check for some doors
            
            int doorNum = -1;
            int i = 0;
            while(doorNum < 0 && i < 4) {
                Square next = map[r + dr[i]][c + dc[i]];
                doorNum = doorSquares.indexOf(next);
                i++;
            }
            
            if(doorNum >= 0) {
                String name = doorSquares.get(doorNum).getDoor().getName();
                if(doors.charAt(doorNum) == '0' && name.equals(currKey)) {
                    //again, it just reencrypting the state
                    String newDoors = doors.substring(0, doorNum) + "1" + doors.substring(doorNum + 1);
                    addState(r + "," + c + "," + currKey + "," + newDoors + "," + keys,
                             curr, possibleReturns[6]);
                }
            }
        }
        
        
        
        
        
        return null;
    }
    
    //this is a simple helper method that just updates all the lists everytime
    //we add a new state. all it does is checks for a new state, then adds it to
    //all the lists at once. i was just trying to be a lazy coder lol
    static void addState(String state, int from, String action)
    {
        for(int i = 0; i < states.size(); i++) {
            if(states.get(i).equals(state)) {
                return;
            }
        }
        states.add(state);
        prevStates.add(from);
        actions.add(action);
        q.offer(states.size() - 1);
    }
    
    
    //this is the method for phase 1
    public static ArrayList<String> getPath(Square[][] map,
                                Square start,
                                Square end) {
        String[][] cameFrom = new String[map.length][map[0].length];
        Queue<Square> q = new LinkedList<Square>();
        
        q.offer(start);
        cameFrom[start.getRow()][start.getColumn()] = "start";
        while(q.size() > 0) {
            Square curr = q.poll();
            int r = curr.getRow();
            int c = curr.getColumn();
            if(!curr.equals(end)) {
                if(r-1 >= 0) {
                    Square next = map[r-1][c];
                    if(cameFrom[r-1][c] == null && (next.equals(end) || next.getWalkable())) {
                        cameFrom[r-1][c] = "south";
                        q.offer(next);
                    }
                }
                
                if(r+1 < map.length) {
                    Square next = map[r+1][c];
                    if(cameFrom[r+1][c] == null && (next.equals(end) || next.getWalkable())) {
                        cameFrom[r+1][c] = "north";
                        q.offer(next);
                    }
                }
                
                if(c-1 >= 0) {
                    Square next = map[r][c-1];
                    if(cameFrom[r][c-1] == null && (next.equals(end) || next.getWalkable())) {
                        cameFrom[r][c-1] = "east";
                        q.offer(next);
                    }
                }
                
                if(c+1 < map[0].length) {
                    Square next = map[r][c+1];
                    if(cameFrom[r][c+1] == null && (next.equals(end) || next.getWalkable())) {
                        cameFrom[r][c+1] = "west";
                        q.offer(next);
                    }
                }
            }
            else {
                q.clear();
            }
        }
        
        if(cameFrom[end.getRow()][end.getColumn()] == null) {
            return null;
        }
        ArrayList<String> path = new ArrayList<>();
        Square curr = end;
        while(!curr.equals(start)) {
            int r = curr.getRow();
            int c = curr.getColumn();
            
            if(cameFrom[r][c].equals("north")) {
                path.add(0, "move south");
                curr = map[r-1][c];
            }
            else if(cameFrom[r][c].equals("south")) {
                path.add(0, "move north");
                curr = map[r+1][c];
            }
            else if(cameFrom[r][c].equals("east")) {
                path.add(0, "move west");
                curr = map[r][c+1];
            }
            else if(cameFrom[r][c].equals("west")) {
                path.add(0, "move east");
                curr = map[r][c-1];
            }
        }
        return path;
    }

}