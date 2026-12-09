import java.awt.*;
import java.util.*;
import javax.swing.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
public class DataFiles
{
    private static HashMap<String, Image> imageMap = new HashMap<>();

    // Static block to load images once when the class is first accessed
    static {
        loadImages();
    }

    private static void loadImages() {
        String[] imageNames = { "algor_standing",
                                
                                "goblin_common","goblin_big","goblin_fast",
                                "goblin_archer","goblin_splitter","goblin_spawner","goblin_spawn",
                                "goblin_boss",
                                
                                "background", "shield",
                                
                                "error"
                              };
        
        for (String name : imageNames) {
            try {
                File imageFile = new File("images/" + name + ".png");
                if (imageFile.exists()) 
                {   
                    
                    imageMap.put(name, ImageIO.read(imageFile));
                } else {
                    System.err.println("Image not found: " + imageFile.getAbsolutePath());
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            //System.out.println("Making an image -  key: " + name + ",\t\t" + imageMap.get(name));
        }
    }
    
    public static Image getImage(String key)
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        if(!imageMap.containsKey(key))
            System.out.println("in DataFile: " + key + " not in keys");
        return imageMap.get(key);
    }
    
    public static final Map<String, GoblinStats> goblinStats = Map.of(
                        //type                    type,     health,     speed,  radius, damage, freezeRis,knockbRis,  coinsPer,   minDist,    maxDist
                        "common", new GoblinStats("common",     1,      1.2,    20,     1,      1,        1,           2,          300,        500 ),
                        "big",    new GoblinStats("big"   ,     10   ,  0.8,    40,     2,      4,        8,           4,          300,        400),
                        "fast",   new GoblinStats("fast"   ,    0.5,    2.5,    10,     1,      1,        1,           1,          400,        600),
                        "archer", new GoblinStats("archer"   ,  1 ,     1.6,    20,     1,      2,        2,           2,          400,        500),
                    "splitter",   new GoblinStats("splitter"  , 3 ,     0.5,    40,     1,      1,        3,           1,          300,        400),
                     "spawner",   new GoblinStats("spawner"  ,  3 ,       2,    40,     0,      1,      100,           2,          400,        500),
                     "spawn",     new GoblinStats("spawn"  ,    0.5 ,     2,    12,     1,      1,        1,           0,            0,          1),
                        "boss",   new GoblinStats("boss"   ,    50  ,   0.4,    60,     4,    100,      100,           8,          400,        600)
                        
                        );
    private String[] goblinTypes =     {"common",   "big", "fast",  
                                                                    "archer",   
                                                                            "splitter",   
                                                                                    "spawner","spawn", 
                                                                                                    "boss"};
    
    private int[][] goblinsPerLevel = {{3 ,         0,      0,      0,          0,    0,    0,          0},
                                       {0 ,         2,      0,      0,          0,    0,    0,          0},
                                       {0 ,         0,      10,     0,          0,    0,    0,          0},
                                       {0 ,         0,      0,      7,          0,    0,    0,          0},
                                       {0 ,         0,      0,      0,          2,    0,    0,          0},
                                       
                                       {0 ,         0,      3,      0,          0,    2,    0,          0},
                                       {2 ,         2,      2,      4,          0,    0,    0,          0},
                                       {0 ,         2,      0,      3,          0,    0,    0,          0},
                                       {0,          0,      0,      3,          3,    1,    0,          0},
                                       {8,          1,      0,      2,          0,    1,    0,          0},
                                       
                                       {0,          0,      10,     4,          0,    2,    0,          0},
                                       {0,          0,      6,      8,          0,    0,    0,          0},
                                       {10,         1,      0,      8,          0,    2,    0,          0},
                                       {4,          0,      0,      0,          5,    0,    0,          0},
                                       {5,          2,      5,      2,          2,    0,    0,          1},
                                       
                                       {20,         2,      0,      2,          0,    0,    0,          0},
                                       {10,         4,      3,      0,          0,    0,    0,          0},
                                       {10,         0,      0,      5,          2,    0,    0,          0},
                                       {5,          3,      10,     0,          0,    0,    0,          0},
                                       {5,          0,      20,     10,         1,    2,    0,          1},
                                       
                                       {5,          2,      10,     8,          2,    0,    0,          2},
                                       {15,         2,      10,     8,          2,    2,    0,          2},
                                       {5,          8,      10,     8,          2,    3,    0,          2},
                                       {5,          2,      25,     8,          2,    0,    0,          2},
                                       {5,          2,      10,     18,         2,    2,    0,          2},
                                       
                                       {5,          2,      10,     8,          12,   0,    0,          2},
                                       {5,          2,      10,     8,          2,    2,    0,          10},
                                       {25,        10,      20,     20,         8,    4,    0,          10}
                                    };
                        
    
    
    public DataFiles()
    {
        
        
    }
    public int[] getGoblinsPerLevel(int level)
    {
        return goblinsPerLevel[level];
    }
    
    public String[] getGoblinTypes()
    {
        return goblinTypes;
    }
    
    public int getNumberOfLevels()
    {
        return goblinsPerLevel.length;
    }
    public GoblinStats getGoblinStats(String type)
    {
        return goblinStats.get(type);
    }
    public Map<String, GoblinStats> getGoblinStatsMap()
    {
        return goblinStats;
    }
}
