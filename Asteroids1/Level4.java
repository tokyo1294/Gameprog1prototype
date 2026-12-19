import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Level 4: "Robot Assault". No asteroids at all, only robot enemies, coming in
 * three waves of 2, 3 and 4 robots. Clear them all to open the portal.
 */
public class Level4 extends World
{
    private static final int START_X = 400;
    private static final int START_Y = 520;
    private static final int LAST_WAVE = 3;

    private int wave = 0;
    private boolean portalSpawned = false;
    private int messageTimer = 0;

    public Level4()
    {
        super(800, 600, 1);
        drawBackground();
        Explosion.initialiseImages();
        addObject(new Rocket(), START_X, START_Y);
        startNextWave();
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

        if (getObjects(Enemy.class).isEmpty() && !getObjects(Rocket.class).isEmpty() && !portalSpawned) {
            if (wave < LAST_WAVE) {
                startNextWave();
            }
            else {
                addObject(new Portal(), getWidth() / 2, getHeight() / 2);
                portalSpawned = true;
                showText("Level 4 clear! Enter the portal", 400, 300);
                messageTimer = 150;
            }
        }
    }

    /**
     * Spawn robots along the top of the screen: wave 1 has 2, wave 2 has 3, wave 3 has 4.
     */
    private void startNextWave()
    {
        wave++;
        int count = wave + 1;
        for (int i = 0; i < count; i++) {
            int x = (i + 1) * 800 / (count + 1);
            addObject(new Enemy(), x, 60 + (i % 2) * 40);
        }
        showText("Level 4 - Wave " + wave + "/" + LAST_WAVE, 400, 580);
        showText("Wave " + wave + "!", 400, 300);
        messageTimer = 90;
    }

    /**
     * Dark steel-blue background with a faint grid, like a robot factory.
     */
    private void drawBackground()
    {
        GreenfootImage background = getBackground();
        background.setColor(new Color(10, 14, 22));
        background.fill();
        background.setColor(new Color(24, 34, 50));
        for (int x = 0; x < 800; x += 50) {
            background.drawLine(x, 0, x, 600);
        }
        for (int y = 0; y < 600; y += 50) {
            background.drawLine(0, y, 800, y);
        }
        for (int i = 0; i < 120; i++) {
            int c = 150 - Greenfoot.getRandomNumber(100);
            background.setColorAt(Greenfoot.getRandomNumber(800), Greenfoot.getRandomNumber(600), new Color(c, c, c));
        }
    }
}
