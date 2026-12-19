import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * A portal that appears when a level is cleared. Flying into it takes the
 * rocket to the next level: Space -> 2 -> 3 -> 4 -> 5.
 */
public class Portal extends Actor
{
    public void act()
    {
        Rocket rocket = (Rocket) getOneIntersectingObject(Rocket.class);
        if (rocket != null) {
            World world = getWorld();
            if (world instanceof Level2) {
                Greenfoot.setWorld(new Level3());
            }
            else if (world instanceof Level3) {
                Greenfoot.setWorld(new Level4());
            }
            else if (world instanceof Level4) {
                Greenfoot.setWorld(new Level5());
            }
            else {
                Greenfoot.setWorld(new Level2());   // portal in the first world
            }
        }
    }
}
