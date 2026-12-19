import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Level 3: "The Asteroid Belt". A purple nebula with a ring of big asteroids
 * around the middle. Wave 1 is the belt and one robot; wave 2 is a pair of robots
 * with a swarm of small, fast asteroids. Clear both waves to open the portal.
 */
public class Level3 extends World
{
    private static final int START_X = 70;
    private static final int START_Y = 530;

    private int wave = 1;
    private boolean portalSpawned = false;
    private int messageTimer = 0;

    public Level3()
    {
        super(800, 600, 1);
        drawNebula();
        Explosion.initialiseImages();

        addObject(new Rocket(), START_X, START_Y);

        // wave 1: a ring of big asteroids around the centre, plus one robot
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(i * 60 + 30);
            int x = 400 + (int) (Math.cos(angle) * 220);
            int y = 300 + (int) (Math.sin(angle) * 170);
            addObject(new Asteroid(100), x, y);
        }
        addObject(new Enemy(), 700, 80);

        showText("Level 3 - Wave 1/2", 400, 580);
    }

    public void act()
    {
        Rocket.checkRespawn(this, START_X, START_Y);

        if (messageTimer > 0) {
            messageTimer--;
            if (messageTimer == 0) {
                showText("", 400, 300);
            }
        }

        boolean cleared = getObjects(Asteroid.class).isEmpty() && getObjects(Enemy.class).isEmpty();
        if (cleared && !getObjects(Rocket.class).isEmpty() && !portalSpawned) {
            if (wave == 1) {
                startWave2();
            }
            else {
                addObject(new Portal(), getWidth() / 2, getHeight() / 2);
                portalSpawned = true;
                showText("Level 3 clear! Enter the portal", 400, 300);
                messageTimer = 150;
            }
        }
    }

    private void startWave2()
    {
        wave = 2;
        addObject(new Enemy(), 100, 70);
        addObject(new Enemy(), 700, 540);
        for (int i = 0; i < 4; i++) {
            addObject(new Asteroid(48), 250 + i * 100, 300 + (i % 2) * 40);
        }
        showText("Level 3 - Wave 2/2", 400, 580);
        showText("Wave 2!", 400, 300);
        messageTimer = 90;
    }

    /**
     * Dark purple background with a few soft nebula clouds and stars.
     */
    private void drawNebula()
    {
        GreenfootImage background = getBackground();
        background.setColor(new Color(14, 6, 28));
        background.fill();
        for (int i = 0; i < 14; i++) {
            int size = 120 + Greenfoot.getRandomNumber(160);
            background.setColor(new Color(60 + Greenfoot.getRandomNumber(50), 10, 80 + Greenfoot.getRandomNumber(60), 22));
            background.fillOval(Greenfoot.getRandomNumber(800) - size / 2,
                                Greenfoot.getRandomNumber(600) - size / 2, size, size);
        }
        for (int i = 0; i < 250; i++) {
            int c = 130 - Greenfoot.getRandomNumber(100);
            background.setColorAt(Greenfoot.getRandomNumber(800), Greenfoot.getRandomNumber(600),
                                  new Color(c, c, Math.min(255, c + 60)));
        }
    }
}
