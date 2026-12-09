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
                                "door_open", "door_locked", 
                                "key",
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
                        {{
                           "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "ws...w.w.........w......w",
                           "w......w.........w......w",
                           "w......w.....wwwww......w",
                           "w......w.........w......w",
                           "w....w.w.....wwwww......w", //10
                           "w....w.w.....w..........w",
                           "w.wwwwww.....wwww.......w",
                           "w.w.....................w",
                           "w....w...wwwww..........w",
                           "w....w...wg..w..........w",
                           "w....w.......w..........w",
                           "w....wwwwwwwwwwwww......w",
                           "w....wwwwwwwwwwwww......w",
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "wwwwwwwwwwwwwwwwwwwwwwwww", //20
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "wwwwwwwwwwwwwwwwwwwwwwwww",
                           "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                       },{
                           
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "ws...w.w.........w......w",
                            "w......w.........w......w",
                            "w......w.....wwwww......w",
                            "w......w.........w......w", //10
                            "w....w.w.....wwwww......w",
                            "w....w.w..g..w..........w",
                            "w.wwwwww.....wwww.......w",
                            "w.w.....................w",
                            "w....w...wwwww..........w",
                            "w....w...w...w..........w",
                            "w....w.......w..........w",
                            "w....wwwwwwwwwwwww......w",
                            "w....wwwwwwwwwwwww......w",
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //20
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        }
                        ,
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww",//1
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwww.......wwwwwwww",
                            "w...wwwwwwwww.wwww......w",
                            "w.s.....................w",
                            "w...www.wwwwwwwwww.w.w..w",
                            "wwwwww...wwwwwwwww...w.ww",//10
                            "wwwwww...wwwwwwwww.w....w",
                            "wwwwwwwwwwwwwwwwww....w.w",
                            "w................w..w...w",
                            "w................ww.....w",
                            "w................w..w.w.w",
                            "w.......g........w....w.w",
                            "w................w.ww...w",
                            "w................wwwww..w",
                            "w......................ww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //20
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww",//1
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwww......wwwwwwww",
                            "w.ww...wwww.w..w.....w..w",
                            "w....w......w.....w.....w",
                            "wwwwwwww..wwwwwwwwwwwww.w",
                            "w....w..........ww......w", //10
                            "ww.www....w.....w.g...w.w",
                            "w....w..w.....w.w....w..w",
                            "w....w.....w....wwwwwwwww",
                            "w..wwwwwww...w..........w",
                            "w..w.....www....w.......w",
                            "w..w...s.w......wwwww...w",
                            "w..w.....w...wwww...wwwww",
                            "w..ww.wwww......w.......w",
                            "w...........w.w....w....w",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",  //20
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },{
                            "wwwwwwwwwwwwwwwwwwwwwwwww",//1
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "ww........1..wwwwwwwwwwww",
                            "ww.s.........wwwwwwwwwwww",
                            "ww...........wwwwwwwwwwww",
                            "wwwwwwwwwAwwwwwwwwwwwwwww", //10
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww.......g....wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",  //20
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {  
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "ww...2.......wwwwwwwwwwww",
                            "ww.s......1..wwwwwwwwwwww",
                            "ww...........wwwwwwwwwwww",
                            "wwwwwwwwwAwwwwwwwwwwwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww.......g....wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww",//1
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwww2wwwwwwwwwwww",
                            "wwwwwwwwwwww.wwwwwwwwwwww",
                            "wwwwwwwwwwww.wwwwwwwwwwww",
                            "ww..........1wwwwwwwwwwww",
                            "ww.1...s..1..wwwwwwwwwwww",
                            "ww........2..wwwwwwwwwwww",
                            "www.wwwwwwwwwwwwwwwwwwwww", //10
                            "www.www............wwwwww",
                            "www.www..g.........wwwwww",
                            "www.www............wwwwww",
                            "www.www............B..www",
                            "www.www............ww.www",
                            "www.www............ww.www",
                            "www.wwwwwwwwAwwwAwwww.www",
                            "www.wwwwwwww.www.wwww.www",
                            "www.wwwwwwww..........www",
                            "www..........wwwwwwwwwwww",  //20
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwww.....ww...w",
                            "wwwwwwwwwwwwww.www.ww.w.w",
                            "wwwwwwwwwwwwww.www.ww.w.w",
                            "wwwwwwwwwwwwww.www.ww.w.w",
                            "wwwwwwwwwwwwww.www.ww.w.w",
                            "ww...........w.www.ww.w.w",
                            "ww.s...1.....w.www.ww.w.w",
                            "ww...........w.www..w.w.w",
                            "www.wwwwwAwwww.wwww.w.w.w",
                            "www.www...........w.w.w.w",
                            "www.www...........w.w.w.w",
                            "www.www.....2.....w.w.w.w",
                            "www.www...........w.w.w.w",
                            "www.www...........w.w.w.w",
                            "www.www...........w.w.w.w",
                            "www.wwwwwwwwwwBwwww.w.w.w",
                            "www.wwwwwwwwww.wwww.w.w.w",
                            "www.ww...w...w.....gw.w.w",
                            "www.ww.w.w.w.w.wwwwww.w.w",
                            "www.ww.w.w.w.w........w.w",
                            "www.ww.w.w.w.wwwwwwwwww.w",
                            "www.ww.w.w.w.wwwwwwwwww.w",
                            "www....w...w............w",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "ww........1..wwwwwwwwwwww",
                            "ww.s.........wwwww1wwwwww",
                            "ww...........wwwww.wwwwww",
                            "wwwwwwwwwAwwwwwwww.wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwwwwwwwwwwAwwwwwwwwww",
                            "wwwwwwwwwwwwww.wwwwwwwwww",
                            "wwwwwwwwwwwwww.....gwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "ww...1....2..wwwwwwwwwwww",
                            "ww.s...................ww",
                            "ww........1..wwwwwwwww.ww",
                            "wwww.wwwwwwwwwwwwwwwww.ww",
                            "wwww..B............www.ww",
                            "wwwwwww............www.ww",
                            "wwwwwww.......1....www.ww",
                            "wwwwwww..1.........A...ww",
                            "www................wwwwww",
                            "www.www............wwwwww",
                            "www.wwwwwwwwwwAwwwwwwwwww",
                            "www.wwwwwwwwwwAwwwwwwwwww",
                            "www......A.........gwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "ww........1..w.........ww",
                            "ww.s.........A..2......ww",
                            "ww...........wwwwwwwwwwww",
                            "wwwwwwwwwwBwwwwwwwwwwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww.....g......wwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "ww........1..w.........ww",
                            "ww...........A..2......ww",
                            "ww...2.......wwwwwwwwwwww",
                            "www.wwwwwwBwwwwwwwwwwwwww",
                            "www.www............wwwwww",
                            "www.www............wwwwww",
                            "www.wwwwwwwAwwwwwwwwwwwww",
                            "www.www............wwwwww",
                            "www.www.....g......wwwwww",
                            "www.www............wwwwww",
                            "www.wwwwwwwwAwwwwwwwwwwww",
                            "www.wwwwwwww.wwwwwwwwwwww",
                            "www.wwwwwwww.wwwwwwwwwwww",
                            "www.wwwwwwww.wwwwwwwwwwww",
                            "www.wwwwwwww.wwwwwwwwwwww",
                            "www.................wwwww",
                            "www...s.........1...wwwww",
                            "www..........2......wwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "ww........1..wwwwwwwwwwww",
                            "ww.s.........A..2......ww",
                            "ww...........wwwwwwwww.ww",
                            "wwwwwwwwwwBwwwwwwwwwww.ww",
                            "wwwwwww............www.ww",
                            "wwwwwww...g........www.ww",
                            "wwwwwww............www.ww",
                            "www...A............www.ww",
                            "www.www............www.ww",
                            "www.www............www.ww",
                            "www.wwwwwwwwwwwwwwwwww.ww",
                            "www.wwwwwwwwwwwwwwwwww.ww",
                            "www....................ww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww", //row1  Col25
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwww.......wwwwwwwwwwwww",
                            "wwwwwwgwwwwBwwwwwwwwwwwww",
                            "wwwwwwwwwww...wwwwwwwwwww",
                            "wwwwwwwwwww...wwwwwwwwwww",
                            "wwwwwwwwwwwwwAwwwwwwwwwww",
                            "wwwwwwwwwww...wwwwwwwwwww",
                            "wwwwwwwwwww...wwwwwwwwwww",
                            "wwwwwwwwwwwBwwwwwwwwwwwww",
                            "wwwwwwwwwww...wwwwwwwwwww",
                            "wwwwwwwwwww...wwwwwwwwwww",
                            "wwwwwwwwwwwwwBwwwwwwwwwww",
                            "wwwwwww............wwwwww",
                            "wwwwwww..1...2...1.wwwwww",
                            "wwwwwww......s.....wwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"  //25
                        },
                        {
                            "wwwwwwwwwwwwwwwwwwwwwwwww",
                            "w..........3wwwwwwwwwwwww",
                            "w.wwwwwwwwwBwwwwwwwwwwwww",
                            "w.........w...wwwwwwwwwww",
                            "wwwwwwwww.w...wwwwwwwwwww",
                            "w.........wwwAwwwwwwwwwww",
                            "w.wwwwwwwww...wwwwwwwwwww",
                            "w.........w...wwwwwwwwwww",
                            "wwwwwwwww.wAwwwwwwwwwwwww",
                            "w.........w...wwwwwwwwwww",
                            "w.wwwwwwwww...wwwwwwwwwww",
                            "w.....wwwwwwwBwwwwwwwwwww",
                            "wwwww.w............wwwwww",
                            "w.....w..1...1...2.C..A.w",
                            "w.wwwww......s.....wwww.w",
                            "w.....w.wwwwwwwwwwwwwwwgw",
                            "wwwww.w.wwwwwwwwwwwwwwwww",
                            "w.....w.................w",
                            "w.wwwwwwwwwwwwwwwwwwwww.w",
                            "w.......................w",
                            "wwwwwwwwwwwwwwwwwwwwwwwww"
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
