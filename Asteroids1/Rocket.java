import greenfoot.*;  // (World, Actor, GreenfootImage, and Greenfoot)

/**
 * A rocket that can be controlled by the arrow keys: up, down, left, right.
 * The gun is fired by hitting the 'space' key.
 * 
 * @author Poul Henriksen
 * @author Michael Kölling
 * 
 * @version 2.0
 */
public class Rocket extends Mover
{
    private int gunReloadTime;              // The minimum delay between firing the gun.
    private int reloadDelayCount;           // How long ago we fired the gun the last time.
    private Vector acceleration;            // A vector used to accelerate when using booster.
    private int shotsFired;                 // Number of shots fired.
    private Shield shield;                  // Blue bubble shown after a respawn.
    private long shieldEndTime;             // When the shield runs out (milliseconds).
    public static int spaceshipLevel = 1;
    public static int itemsCollected = 0;          // Items picked up (kept when changing level).
    private static final int ITEMS_FOR_UPGRADE = 5; // Items needed to upgrade the ship to level 2.
    private GreenfootImage rocket = new GreenfootImage("rocket.png");
    private GreenfootImage rocketWithThrust = new GreenfootImage("rocketWithThrust.png");

    /**
     * Initialise this rocket.
     */
    public Rocket()
    {
        gunReloadTime = 5;
        reloadDelayCount = 0;
        acceleration = new Vector(0, 0.3);    // used to accelerate when thrust is on
        increaseSpeed(new Vector(13, 0.3));   // initially slowly drifting
        shotsFired = 0;
    }

    /**
     * Do what a rocket's gotta do. (Which is: mostly flying about, and turning,
     * accelerating and shooting when the right keys are pressed.)
     */
    public void act()
    {
        move();
        checkKeys();
        checkCollision();
        reloadDelayCount++;
        if (spaceshipLevel == 1 )
        {
            rocket = new GreenfootImage("spaceShip1_notrust.png");
            rocket.scale(50,50);
            rocketWithThrust = new GreenfootImage("spaceShip1.png");
            rocketWithThrust.scale(50,50);
        }
         if (spaceshipLevel == 2 )
        {
            rocket = new GreenfootImage("spaceShip2.png");
            rocket.scale(100,100);
            rocketWithThrust = new GreenfootImage("spaceShip2_withTrust.png");
            rocketWithThrust.scale(100,100);
        }
    }
    
    /**
     * Called by Greenfoot when the rocket is added to a world: show the item counter.
     */
    protected void addedToWorld(World world)
    {
        updateItemDisplay();
    }

    /**
     * Collect one item. When enough items are collected, upgrade the ship to level 2.
     */
    public void collectItem()
    {
        itemsCollected++;
        if (spaceshipLevel < 2 && itemsCollected >= ITEMS_FOR_UPGRADE) {
            spaceshipLevel = 2;
            Greenfoot.playSound("hooray.wav");
        }
        updateItemDisplay();
    }

    /**
     * Show the number of collected items (or the ship level) at the top of the screen.
     */
    private void updateItemDisplay()
    {
        if (spaceshipLevel >= 2) {
            getWorld().showText("Ship level 2!", 100, 20);
        }
        else {
            getWorld().showText("Items: " + itemsCollected + " / " + ITEMS_FOR_UPGRADE, 100, 20);
        }
    }

    /**
     * Return the number of shots fired from this rocket.
     */
    public int getShotsFired()
    {
        return shotsFired;
    }
    
    /**
     * Set the time needed for re-loading the rocket's gun. The shorter this time is,
     * the faster the rocket can fire. The (initial) standard time is 20.
     */
    public void setGunReloadTime(int reloadTime)
    {
        gunReloadTime = reloadTime;
    }
    
    /**
     * If there is no rocket in the world, let the player press R to respawn at (x, y).
     */
    public static void checkRespawn(World world, int x, int y)
    {
        if (!world.getObjects(Rocket.class).isEmpty()) {
            return;
        }
        int textX = world.getWidth()/2;
        int textY = world.getHeight()/2 + 60;
        world.showText("Press R to respawn", textX, textY);
        if (Greenfoot.isKeyDown("r")) {
            world.showText("", textX, textY);
            Rocket rocket = new Rocket();
            world.addObject(rocket, x, y);
            rocket.shield = new Shield(spaceshipLevel >= 2 ? 130 : 70);
            rocket.shieldEndTime = System.currentTimeMillis() + 2000;   // 2 seconds
            world.addObject(rocket.shield, x, y);
        }
    }

    /**
     * Check whether we are colliding with an asteroid.
     */
    private void checkCollision() 
    {
        if (shield != null) {
            if (System.currentTimeMillis() < shieldEndTime) {
                shield.setLocation(getX(), getY());   // keep the shield around the ship
                return;                               // protected from asteroids
            }
            getWorld().removeObject(shield);
            shield = null;
        }
        Asteroid a = (Asteroid) getOneIntersectingObject(Asteroid.class);
        if (a != null) {
            getWorld().addObject(new Explosion(), getX(), getY());
            getWorld().removeObject(this);
        }
    }
    
    /**
     * Check whether there are any key pressed and react to them.
     */
    private void checkKeys() 
    {
        ignite(Greenfoot.isKeyDown("up"));
        
        if(Greenfoot.isKeyDown("left")) {
            turn(-5);
        }        
        if(Greenfoot.isKeyDown("right")) {
            turn(5);
        }
        if(Greenfoot.isKeyDown("space")) {
            fire();
        }
        if(Greenfoot.isKeyDown("down")) {
            getMovement().scale(0.95);   // slow down gradually
        }
    }
    
    /**
     * Should the rocket be ignited?
     */
    private void ignite(boolean boosterOn) 
    {
        if (boosterOn) {
            setImage(rocketWithThrust);
            acceleration.setDirection(getRotation());
            increaseSpeed(acceleration);
        }
        else {
            setImage(rocket);        
        }
    }
    
    /**
     * Fire a bullet if the gun is ready.
     */
    private void fire() 
    {
        if (reloadDelayCount >= gunReloadTime) {
            Bullet b = new Bullet(getMovement().copy(), getRotation());
            getWorld().addObject(b, getX(), getY());
            b.move();
            shotsFired++;
            reloadDelayCount = 0;   // time since last shot fired
        }
    }
}