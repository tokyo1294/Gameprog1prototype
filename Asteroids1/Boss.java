import greenfoot.*;  // (World, Actor, GreenfootImage, and Greenfoot)
import java.util.List;

/**
 * The big boss of level 5: a giant robot with a health bar at the top of the
 * screen. It slowly follows the rocket and fires spreads of bullets. When it is
 * below half health it gets angry: it shoots faster and also fires rings of bullets.
 */
public class Boss extends Enemy
{
    private static final int MAX_HEALTH = 1200;
    private static final double SPEED = 0.6;
    private static final int KEEP_DISTANCE = 230;

    private int health = MAX_HEALTH;
    private int reloadCount = 0;
    private int ringCount = 0;
    private boolean enraged = false;
    private HealthBar bar;

    public Boss()
    {
        GreenfootImage image = new GreenfootImage("robot.png");
        image.mirrorHorizontally();   // so the head leads when it flies at you
        image.scale(180, 180 * image.getHeight() / image.getWidth());
        setImage(image);
    }

    /**
     * Add the health bar at the top of the screen when the boss enters the world.
     */
    protected void addedToWorld(World world)
    {
        bar = new HealthBar(400, 22);
        world.addObject(bar, world.getWidth() / 2, 34);
        bar.setFraction(1.0);
    }

    public void act()
    {
        reloadCount++;
        ringCount++;
        getMovement().scale(0);

        List<Rocket> rockets = getWorld().getObjects(Rocket.class);
        if (rockets.isEmpty()) {
            reloadCount = 0;     // gives a respawned rocket a moment
            return;
        }
        Rocket target = rockets.get(0);
        double dx = target.getX() - getX();
        double dy = target.getY() - getY();
        double distance = Math.hypot(dx, dy);
        int angle = (int) Math.toDegrees(Math.atan2(dy, dx));

        int difference = (angle - getRotation() + 540) % 360 - 180;   // -180 to 179
        turn(Math.max(-1, Math.min(1, difference)));

        if (distance > KEEP_DISTANCE) {
            increaseSpeed(new Vector(getRotation(), SPEED));
        }
        move();

        int delay = enraged ? 45 : 80;
        if (reloadCount >= delay && distance < 650) {
            fireSpread(angle, enraged ? 2 : 1);
            reloadCount = 0;
        }
        if (enraged && ringCount >= 240) {
            fireRing();
            ringCount = 0;
        }
    }

    /**
     * Fire 3 bullets (or 5 when angry) in a fan towards the rocket.
     */
    private void fireSpread(int angle, int sideShots)
    {
        for (int i = -sideShots; i <= sideShots; i++) {
            shootBullet(angle + i * 12);
        }
    }

    /**
     * Fire 14 bullets in every direction.
     */
    private void fireRing()
    {
        int offset = Greenfoot.getRandomNumber(360);
        for (int i = 0; i < 14; i++) {
            shootBullet(offset + i * 360 / 14);
        }
    }

    private void shootBullet(int direction)
    {
        double rad = Math.toRadians(direction);
        int x = getX() + (int) (Math.cos(rad) * 70);   // start at the edge of the boss
        int y = getY() + (int) (Math.sin(rad) * 70);
        getWorld().addObject(new EnemyBullet(direction), x, y);
    }

    /**
     * The boss is big, so the rocket crashes into it from further away.
     */
    public int getHitRadius()
    {
        return 75;
    }

    /**
     * Take damage from the rocket's bullets. The health bar goes down.
     */
    public void hit(int damage)
    {
        health = health - damage;
        if (health < 0) {
            health = 0;
        }
        bar.setFraction((double) health / MAX_HEALTH);

        if (!enraged && health <= MAX_HEALTH / 2) {
            enraged = true;
            Greenfoot.playSound("MetalExplosion.wav");
        }
        if (health <= 0) {
            World world = getWorld();
            Greenfoot.playSound("MetalExplosion.wav");
            for (int i = 0; i < 8; i++) {
                world.addObject(new Explosion(),
                                getX() - 60 + Greenfoot.getRandomNumber(121),
                                getY() - 60 + Greenfoot.getRandomNumber(121));
            }
            world.removeObject(bar);
            world.removeObject(this);
        }
    }
}
