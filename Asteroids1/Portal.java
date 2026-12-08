import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Write a description of class Portal here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class Portal extends Actor
{
    /**
     * Act - do whatever the Portal wants to do. This method is called whenever
     * the 'Act' or 'Run' button gets pressed in the environment.
     */
    public void act()
    {

        Rocket rocket = (Rocket) getOneIntersectingObject(Rocket.class);
        if (rocket != null) {
            if (getWorld() instanceof Level2) {
                Greenfoot.setWorld(new Level3());   // portal in level 2
            }
            else {
                Greenfoot.setWorld(new Level2());   // portal in the first world
            }
        }
        // Add your action code here.
    }
}
