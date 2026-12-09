public class GoblinStats {
    public final String type;
    public final double health;
    public final double speed;
    public final int radius;
    public final int damage;
    public final int freezeResistance;
    public final int knockbackResistance;
    public final int coinsPer;
    public final int minDistance;
    public final int maxDistance;
    
    public GoblinStats(String type_,double health_, double speed_, 
                        int radius_, int damage_, 
                        int freezeResistance_,
                        int knockbackResistance_,
                        int coinsPer_,
                        int minDistance_, int maxDistance_) 
    {
        type = type_;
        health = health_;
        speed = speed_;
        radius = radius_;
        damage = damage_;
        freezeResistance = freezeResistance_;
        knockbackResistance = knockbackResistance_;
        coinsPer = coinsPer_;
        minDistance = minDistance_;
        maxDistance = maxDistance_;
    }
}