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
    public static final int START_LIVES = 3;
    public static int lives = START_LIVES;          // Lives left (kept when changing level).
    public static final int REVIVE_COST = 3;        // Revive points needed for one automatic revive.
    public static int revivePoints = 0;             // Revive points collected (kept when changing level).
    private static int deathTimer = 0;              // Counts acts after the last life is lost.
    private static final int ITEMS_FOR_UPGRADE = 5; // Items needed to upgrade the ship to level 2.
    private GreenfootImage rocket = new GreenfootImage("rocket.png");
    private GreenfootImage rocketWithThrust = new GreenfootImage("rocketWithThrust.png");

    // Level 2 hitbox: circles {x, y, radius}, measured from the ship centre, ship facing right.
    private static final int[][] LEVEL2_HITBOX = {
        {-25,   0, 18}, {  0,   0, 18}, { 25,  0, 10}, { 40, 0, 5},   // body and nose
        {-22, -27, 10}, {-22,  27, 10},                               // engines
        {-27, -37,  6}, {-27,  37,  6}                                // wing tips
    };

    private static final int LEVEL2_RELOAD_TIME = 2;   // level 1 uses 5 (lower = faster)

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
        checkCollision();   // last, because it can remove the rocket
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
            activateShield(3000);   // 3 seconds of protection on upgrade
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
        getWorld().showText("Lives: " + lives, 700, 20);
        getWorld().showText("Revive: " + revivePoints + " / " + REVIVE_COST, 700, 45);
    }

    /**
     * Collect one revive point. Collecting REVIVE_COST of them saves you
     * from losing your last life (see takeHit).
     */
    public void collectRevivePoint()
    {
        revivePoints++;
        Greenfoot.playSound("hooray.wav");
        updateItemDisplay();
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
        if (lives <= 0) {
            deathTimer++;
            if (deathTimer > 70) {          // let the explosion play first
                deathTimer = 0;
                Greenfoot.setWorld(new DeathScreen());
            }
            return;
        }
        int textX = world.getWidth()/2;
        int textY = world.getHeight()/2 + 60;
        world.showText("Press R to respawn", textX, textY);
        if (Greenfoot.isKeyDown("r")) {
            world.showText("", textX, textY);
            world.showText("", world.getWidth()/2, world.getHeight()/2 - 40);
            Rocket rocket = new Rocket();
            world.addObject(rocket, x, y);
            rocket.activateShield(2000);   // 2 seconds
        }
    }

    /**
     * Put a shield around the ship for the given time.
     */
    private void activateShield(int milliseconds)
    {
        if (shield != null) {
            getWorld().removeObject(shield);
        }
        shield = new Shield(spaceshipLevel >= 2 ? 130 : 70);
        shieldEndTime = System.currentTimeMillis() + milliseconds;
        getWorld().addObject(shield, getX(), getY());
    }

    /**
     * Is a circle at (px, py) touching the ship's hitbox?
     */
    public boolean isTouching(int px, int py, double radius)
    {
        if (spaceshipLevel < 2) {
            return Math.hypot(px - getX(), py - getY()) < radius + 18;
        }
        double angle = Math.toRadians(getRotation());
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        for (int[] c : LEVEL2_HITBOX) {
            double x = getX() + c[0] * cos - c[1] * sin;
            double y = getY() + c[0] * sin + c[1] * cos;
            if (Math.hypot(px - x, py - y) < radius + c[2]) {
                return true;
            }
        }
        return false;
    }

    /**
     * The ship was hit: it explodes, unless the shield is still on.
     */
    public void takeHit()
    {
        if (shield != null && System.currentTimeMillis() < shieldEndTime) {
            return;
        }
        World world = getWorld();
        if (world == null) {
            return;     // already destroyed this act
        }
        if (shield != null) {
            world.removeObject(shield);
        }
        world.addObject(new Explosion(), getX(), getY());
        world.removeObject(this);
        lives--;
        deathTimer = 0;
        if (lives <= 0 && revivePoints >= REVIVE_COST) {
            revivePoints -= REVIVE_COST;     // spend the points: revived with one life
            lives = 1;
            world.showText("REVIVED! Press R to respawn", world.getWidth()/2, world.getHeight()/2 - 40);
        }
        world.showText("Lives: " + lives, 700, 20);
        world.showText("Revive: " + revivePoints + " / " + REVIVE_COST, 700, 45);
    }

    /**
     * Start a new game: three lives, level 1 ship, no items.
     */
    public static void resetGame()
    {
        lives = START_LIVES;
        revivePoints = 0;
        deathTimer = 0;
        spaceshipLevel = 1;
        itemsCollected = 0;
    }

    private boolean isRammingEnemy()
    {
        for (Enemy e : getWorld().getObjects(Enemy.class)) {
            if (isTouching(e.getX(), e.getY(), e.getHitRadius())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Return an asteroid that is touching the ship, or null.
     */
    private Asteroid findAsteroidHit()
    {
        if (spaceshipLevel < 2) {
            return (Asteroid) getOneIntersectingObject(Asteroid.class);
        }
        for (Asteroid a : getWorld().getObjects(Asteroid.class)) {
            if (isTouching(a.getX(), a.getY(), a.getImage().getWidth() * 0.45)) {
                return a;
            }
        }
        return null;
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
        if (findAsteroidHit() != null || isRammingEnemy()) {
            takeHit();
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
        int reloadTime = spaceshipLevel >= 2 ? LEVEL2_RELOAD_TIME : gunReloadTime;
        if (reloadDelayCount >= reloadTime) {
            shoot(getRotation());
            if (spaceshipLevel >= 2) {   // triple shot
                shoot(getRotation() - 12);
                shoot(getRotation() + 12);
            }
            reloadDelayCount = 0;   // time since last shot fired
        }
    }

    private void shoot(int direction)
    {
        Bullet b = new Bullet(getMovement().copy(), direction);
        if (spaceshipLevel >= 2) {
            b.doubleDamage();
        }
        getWorld().addObject(b, getX(), getY());
        b.move();
        shotsFired++;
    }
}