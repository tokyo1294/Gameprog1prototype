import greenfoot.*;  // (World, Actor, GreenfootImage, and Greenfoot)

/**
 * An enemy robot. It turns towards the rocket, chases it and shoots at it.
 */
public class Enemy extends Mover
{
    private static final double SPEED = 1.5;
    private static final int FIRE_DELAY = 70;     // acts between two shots (lower = faster)
    private static final int KEEP_DISTANCE = 180; // stops approaching when this close
    private static final int SHOOT_RANGE = 400;

    private int health = 96;    // 6 hits from a level 1 ship, 3 from a level 2 ship
    private int reloadCount = 0;

    public Enemy()
    {
        GreenfootImage image = new GreenfootImage("robot.png");
        image.mirrorHorizontally();   // so the head leads when it flies at you
        image.scale(50, 50 * image.getHeight() / image.getWidth());
        setImage(image);
    }

    public void act()
    {
        reloadCount++;
        if (getWorld().getObjects(Rocket.class).isEmpty()) {
            move();             // no target: just drift
            reloadCount = 0;    // gives a respawned rocket a moment
            return;
        }
        Rocket target = getWorld().getObjects(Rocket.class).get(0);
        double distance = Math.hypot(target.getX() - getX(), target.getY() - getY());
        int turnNeeded = turnTowardsTarget(target);

        getMovement().scale(0);
        if (distance > KEEP_DISTANCE) {
            increaseSpeed(new Vector(getRotation(), SPEED));
        }
        move();

        if (reloadCount >= FIRE_DELAY && distance < SHOOT_RANGE && Math.abs(turnNeeded) < 10) {
            getWorld().addObject(new EnemyBullet(getRotation()), getX(), getY());
            reloadCount = 0;
        }
    }

    /**
     * Turn a little towards the target. Return the angle that was left to turn.
     */
    private int turnTowardsTarget(Actor target)
    {
        double angle = Math.toDegrees(Math.atan2(target.getY() - getY(), target.getX() - getX()));
        int difference = ((int) angle - getRotation() + 540) % 360 - 180;   // -180 to 179
        turn(Math.max(-2, Math.min(2, difference)));
        return difference;
    }

    /**
     * How close the rocket must get to this enemy's centre to crash into it.
     */
    public int getHitRadius()
    {
        return 18;
    }

    /**
     * Take damage from the rocket's bullets.
     */
    public void hit(int damage)
    {
        health = health - damage;
        if (health <= 0) {
            Greenfoot.playSound("Explosion.wav");
            getWorld().addObject(new Explosion(), getX(), getY());
            getWorld().addObject(new RevivePoint(), getX(), getY());   // enemies always drop one
            getWorld().removeObject(this);
        }
    }
}
