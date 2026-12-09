import java.awt.*;
import java.util.HashMap;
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
            
                                "floor_brick", "floor_lava", 
                                
                                "goal",
                                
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
    
    
    
    private static String[][] grid = 
    {   
       
      { 
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwwwswwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwwwgwwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
      },
      { 
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwwwgwwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwwwswwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
      },
      { 
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwws.............wwwww",
            "wwwwwwwwwwwwwwwwwww.wwwww",
            "wwwwwwwwwwwwwwwwwww.wwwww",
            "wwwwwwwwwwwwwwwwwww.wwwww",
            "wwwwwwwwwwwwwwwwwww.wwwww",
            "wwwwwwwwwwwwwwwwwww.wwwww",
            "wwwwwwwwwwwwwwwwwww.wwwww",
            "wwwwwwwwwwwwwwwwwww.wwwww",
            "wwwwwwwwwwwwwwwwwww.wwwww",
            "wwwwwwwwwwwwwwwwwwwgwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
      },
      { 
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwww.............gwwwww",
            "wwwwww.wwwwwwwwwwwwwwwwww",
            "wwwwww.wwws.........wwwww",
            "wwwwww.wwwwwwwwwwww.wwwww",
            "wwwwww.wwwwwwwwwwww.wwwww",
            "wwwwww.wwwwwwwwwwww.wwwww",
            "wwwwww.wwwwwwwwwwww.wwwww",
            "wwwwww.wwwwwwwwwwww.wwwww",
            "wwwwww.wwwwwwwwwwww.wwwww",
            "wwwwww..............wwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
      },
      { 
            "wwwwwwwww....wwwwwwwwwwww",
            "wwwwwwwww.ww.wwwwwwwwwwww",
            "wwwwwwwww.ww.wwwwwwwwwwww",
            "wwwwwwwww.ww.wwwwwwwwwwww",
            "wwwwww....ww.......gwwwww",
            "wwwwww.wwwwwwwwwwwwwwwwww",
            "wwwwww.wwws..............",
            ".......wwwwwwwwwwwwwwwww.",
            ".wwwwwwwwwwwwwwwwwwwwwww.",
            ".......wwwwwwwwwwwwwwwww.",
            "wwwwww.wwwwwwwwwwwwwwwww.",
            "wwwwww.wwwwwwwwwwwwwwwww.",
            "wwwwww.wwwwwwwwwwwwwwwww.",
            "wwwwww.........www.......",
            "wwwwwwwwwwwwww.www.wwwwww",
            "wwwwwwwwwwwwww.www.wwwwww",
            "wwwwwwwwwwwwww.www.wwwwww",
            "wwwwwwwwwwwwww.www.wwwwww",
            "wwwwwwwwwwwwww.www.wwwwww",
            "wwwwwwwwwwwwww.www.wwwwww",
            "wwwwwwwwwwwwww.www.wwwwww",
            "wwwwwwwwwwwwww.www.wwwwww",
            "wwwwwwwwwwwwww.....wwwwww",
      },
      { 
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwww.........wwwwwwwwww",
            "wwwwww.........wwwwwwwwww",
            "wwwwww..s....g.wwwwwwwwww",
            "wwwwww.........wwwwwwwwww",
            "wwwwww.........wwwwwwwwww",
            "wwwwww.........wwwwwwwwww",
            "wwwwww.........wwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
        
      },
      { 
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "ww.......wwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "www.wwww..........swwwwww",
            "www.wwww...........wwwwww",
            "www.wwww...........wwwwww",
            "www.wwww...........wwwwww",
            "www.wwww...........wwwwww",
            "www.wwww...........wwwwww",
            "www.wwww...........wwwwww",
            "www................wwwwww",
            "wwwwwwwwg.............www",
            "wwwwwwwwwwwwwwwwwwwww.www",
            "wwwwwwwwwwwwwwwwwwwww.www",
            "wwwwwwwwww............www",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
      },
      { 
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "ww.......wwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "wwwwwwww.wwwwwwwwwwwwwwww",
            "www.wwww..........swwwwww",
            "www.wwww...........wwwwww",
            "www.wwww...........wwwwww",
            "www.wwww...........wwwwww",
            "www.wwww.....g.....wwwwww",
            "www.wwww...........wwwwww",
            "www.wwww...........wwwwww",
            "www................wwwwww",
            "wwwwwwww..............www",
            "wwwwwwwwwwwwwwwwwwwww.www",
            "wwwwwwwwwwwwwwwwwwwww.www",
            "wwwwwwwwww............www",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
      },
      {
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "ws...w.w.........w......w",
            "w......w.........w......w",
            "w......w.....wwwww......w",
            "w......w.........w......w",
            "w....w.w.....wwwww......w",
            "w....w.w.....w..........w",
            "w.wwwwww.....wwww.......w",
            "w.w.....................w",
            "w....w...wwwww..........w",
            "w....w...w...w..........w",
            "w....w.......w..........w",
            "wg...wwwwwwwwwwwww......w",
            "w....wwwwwwwwwwwww......w",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww"
        },
        {
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "ws...w.w.........w......w",
            "w......w.........w......w",
            "w......w.....wwwww......w",
            "w......w.........w......w",
            "w....w.w.....wwwww......w",
            "w....w.w.....w..........w",
            "w.wwwwww.....wwww.......w",
            "w.w.....................w",
            "w....w...wwwww..........w",
            "w....w...wg..w..........w",
            "w....w.......w..........w",
            "w....wwwwwwwwwwwww......w",
            "w....wwwwwwwwwwwww......w",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww"
       },
        {
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "ws...w.w.........w......w",
            "w......w.........w......w",
            "w......w.....wwwww......w",
            "w......w..g......w......w",
            "w....w.w.....wwwww......w",
            "w....w.w.....w..........w",
            "w.wwwwww.....wwww.......w",
            "w.w.....................w",
            "w....w...wwwww..........w",
            "w....w...w...w..........w",
            "w....w.......w..........w",
            "w....wwwwwwwwwwwww......w",
            "w....wwwwwwwwwwwww......w",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww",
            "wwwwwwwwwwwwwwwwwwwwwwwww"
       },{
            "..............w.....w....",
            "..ww...wwww.w...w.w......",
            "..ww...wwww.w...w.w......",
            "..ww...wwww.w...w.w......",
            ".....w......wwww.ww..w..w",
            ".....w......wwww.ww..w..w",
            ".wwwwwww..www.ww..www.w..",
            ".wwwwwww..www.ww..www.w..",
            ".....w..........ww.......",
            ".....w..........ww.......",
            "ww.www....wwww..w..g..w..",
            ".....wwwwww.....w....w...",
            "w..........w....wwwwwwwww",
            "w..........w....wwwwwwwww",
            ".wwwwwwwww...w...........",
            ".........www....w.wwwwww.",
            ".........www....w.wwwwww.",
            ".www...s.w......ww.......",
            "...w.....wwwwwwww...wwww.",
            "...w.....wwwwwwww...wwww.",
            "ww.wwwwwww......w.......w",
            "ww.wwwwwww......w.......w",
            ".w.w...w......w....w.....",
            ".w.w...w......w....w.....",
            ".w...w...w.......w......."
        }
    }; 
    
    public DataFiles()
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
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
    
    
    public static String[][] getGrid()                    
    {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stackTrace) {
            if (element.getClassName().contains("WizardUpdate")) {
                throw new IllegalStateException("WizardUpdate is not allowed to call this method!");
            }
        }
        return grid;            
    }
}
