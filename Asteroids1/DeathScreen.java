import greenfoot.*;

/**
 * Shown when the rocket has lost all its lives.
 */
public class DeathScreen extends World
{
    private int delay = 40;   // ignore keys for a moment so a key held down doesn't skip the screen

    public DeathScreen()
    {
        super(800, 600, 1);
        drawScreen();
    }

    public void act()
    {
        if (delay > 0) {
            delay--;
            Greenfoot.getKey();      // throw away keys pressed meanwhile
            return;
        }
        String key = Greenfoot.getKey();
        if ("enter".equals(key) || clicked(260, 330)) {
            Greenfoot.setWorld(new Space());          // new game
        }
        else if ("escape".equals(key) || clicked(260, 410)) {
            Greenfoot.setWorld(new WelcomeScreen());
        }
    }

    private void drawScreen()
    {
        GreenfootImage background = getBackground();
        background.setColor(new Color(25, 0, 0));
        background.fill();
        background.setColor(new Color(120, 20, 20));
        for (int i = 0; i < 200; i++) {
            background.fillOval(Greenfoot.getRandomNumber(800), Greenfoot.getRandomNumber(600), 2, 2);
        }

        drawText("YOU DIED", 400, 130, 72, new Color(230, 50, 50));
        drawText("You ran out of lives.", 400, 210, 28, Color.WHITE);
        drawText("Ship level reached: " + Rocket.spaceshipLevel, 400, 250, 22, new Color(200, 200, 200));

        drawButton("TRY AGAIN  (Enter)", 260, 330);
        drawButton("MAIN MENU  (Esc)", 260, 410);
    }

    private void drawButton(String text, int x, int y)
    {
        GreenfootImage background = getBackground();
        background.setColor(new Color(70, 20, 20));
        background.fillRect(x, y, 280, 55);
        background.setColor(new Color(230, 90, 90));
        background.drawRect(x, y, 280, 55);
        drawText(text, x + 140, y + 27, 26, Color.WHITE);
    }

    private void drawText(String text, int x, int y, int size, Color color)
    {
        GreenfootImage image = new GreenfootImage(text, size, color, new Color(0, 0, 0, 0));
        getBackground().drawImage(image, x - image.getWidth() / 2, y - image.getHeight() / 2);
    }

    private boolean clicked(int x, int y)
    {
        if (Greenfoot.mouseClicked(null)) {
            MouseInfo mouse = Greenfoot.getMouseInfo();
            if (mouse != null) {
                return mouse.getX() >= x && mouse.getX() <= x + 280
                    && mouse.getY() >= y && mouse.getY() <= y + 55;
            }
        }
        return false;
    }
}
