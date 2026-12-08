import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * The third and last level: asteroids and an enemy ship.
 */
public class Level3 extends World
{
    private boolean won = false;

    public Level3()
    {
        super(800, 600, 1);
        getBackground().setColor(Color.BLACK);
        getBackground().fill();
        Explosion.initialiseImages();

        addObject(new Rocket(), 108, 256);
        addObject(new Asteroid(), 300, 60);
        addObject(new Asteroid(), 500, 80);
        addObject(new Asteroid(), 420, 200);
        addObject(new Asteroid(), 530, 330);
        addObject(new Asteroid(), 300, 540);
        addObject(new Enemy(), 700, 500);
    }

    public void act()
    {
        if (!won) {
            Rocket.checkRespawn(this, 108, 256);
        }
        if (!won && getObjects(Asteroid.class).isEmpty() && getObjects(Enemy.class).isEmpty()
                && !getObjects(Rocket.class).isEmpty()) {
            showText("You win!", getWidth()/2, getHeight()/2);
            won = true;
        }
    }
}
