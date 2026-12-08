import greenfoot.*;  // (World, Actor, GreenfootImage, and Greenfoot)

/**
 * A shot fired by an enemy. It destroys the rocket unless the shield is on.
 */
public class EnemyBullet extends Mover
{
    private int life = 80;   // disappears after 80 acts

    public EnemyBullet(int rotation)
    {
        super(new Vector(rotation, 6));   // slow enough to dodge
        GreenfootImage image = new GreenfootImage(10, 10);
        image.setColor(Color.RED);
        image.fillOval(0, 0, 9, 9);
        setImage(image);
    }

    public void act()
    {
        move();
        life--;
        for (Rocket rocket : getWorld().getObjects(Rocket.class)) {
            if (rocket.isTouching(getX(), getY(), 4)) {
                rocket.takeHit();
                life = 0;
            }
        }
        if (life <= 0) {
            getWorld().removeObject(this);
        }
    }
}
