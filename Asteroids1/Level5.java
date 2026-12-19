import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Level 5: the final level. One big boss with a health bar at the top of the
 * screen. When the bar is empty the boss explodes and the win screen appears.
 */
public class Level5 extends World
{
    private static final int START_X = 100;
    private static final int START_Y = 500;

    private int winTimer = 0;

    public Level5()
    {
        super(800, 600, 1);
        drawBackground();
        Explosion.initialiseImages();
        addObject(new Rocket(), START_X, START_Y);
        addObject(new Boss(), 640, 220);
        showText("Level 5 - Boss fight!", 400, 580);
    }

    public void act()
    {
        Rocket.checkRespawn(this, START_X, START_Y);

        if (getObjects(Boss.class).isEmpty()) {
            winTimer++;
            if (winTimer == 1) {
                showText("BOSS DEFEATED!", 400, 300);
            }
            if (winTimer > 150) {
                Greenfoot.setWorld(new WinScreen());
            }
        }
    }

    /**
     * Dark red background, like the inside of an alarm.
     */
    private void drawBackground()
    {
        GreenfootImage background = getBackground();
        background.setColor(new Color(22, 4, 8));
        background.fill();
        background.setColor(new Color(60, 8, 14, 60));
        background.fillOval(150, 50, 500, 500);
        for (int i = 0; i < 250; i++) {
            int c = 150 - Greenfoot.getRandomNumber(110);
            background.setColorAt(Greenfoot.getRandomNumber(800), Greenfoot.getRandomNumber(600), new Color(c, c / 2, c / 2));
        }
    }
}
