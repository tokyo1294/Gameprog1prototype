import greenfoot.*;  // (World, Actor, GreenfootImage, and Greenfoot)

/**
 * Space. Something for rockets to fly in...
 * 
 * @author Michael Kölling
 * @version 2.0
 */
public class Space extends World
{
    private boolean portalSpawned = false;
    /**
     * Create the space world with black background and stars.
     */
    public Space() 
    {
        super(800, 600, 1);
        Rocket.spaceshipLevel = 1;   // new game: the ship starts at level 1
        Rocket.itemsCollected = 0;   // new game: no items collected yet
        GreenfootImage background = getBackground();
        background.setColor(Color.BLACK);
        background.fill();
        createStars(300);
        Explosion.initialiseImages();
        addObject(new Rocket(), 165, 150);
        addObject(new Asteroid(), 600, 120);
        addObject(new Asteroid(), 650, 450);
        addObject(new Asteroid(), 250, 480);
    }

    public void act()
    {
        Rocket.checkRespawn(this, 165, 150);
        if (!portalSpawned && getObjects(Asteroid.class).isEmpty())
        {
            addObject(new Portal(), getWidth()/2, getHeight()/2);
            portalSpawned = true;
        }
        
    }

    /**
     * Create some random stars in the world
     */
    private void createStars(int number) 
    {
        GreenfootImage background = getBackground();             
        for (int i=0; i < number; i++) {            
            int x = Greenfoot.getRandomNumber( getWidth() );
            int y = Greenfoot.getRandomNumber( getHeight() );
            int color = 150 - Greenfoot.getRandomNumber(120);
            background.setColorAt(x, y, new Color(color,color,color));
        }
    }

}