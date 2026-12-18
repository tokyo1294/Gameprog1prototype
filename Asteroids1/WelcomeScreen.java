
import greenfoot.*;

public class WelcomeScreen extends World
{
    private boolean controlsOpen = false;

    public WelcomeScreen()
    {
        super(800, 600, 1);
        drawMenu();
    }

    public void act()
    {
        String key = Greenfoot.getKey();

        if (controlsOpen)
        {
            if ("escape".equals(key) || clicked(260, 470))
            {
                controlsOpen = false;
                drawMenu();
            }
        }
        else
        {
            if ("enter".equals(key) || clicked(260, 245))
            {
                Greenfoot.setWorld(new Space());
            }
            else if (clicked(260, 325))
            {
                controlsOpen = true;
                drawControls();
            }
            else if (clicked(260, 405))
            {
                Greenfoot.stop();
            }
        }
    }

    private void createBackground()
    {
        GreenfootImage background = getBackground();

        background.setColor(new Color(8, 12, 25));
        background.fill();

        background.setColor(Color.WHITE);

        for (int i = 0; i < 300; i++)
        {
            int x = Greenfoot.getRandomNumber(800);
            int y = Greenfoot.getRandomNumber(600);

            background.fillOval(x, y, 2, 2);
        }
    }

    private void drawMenu()
    {
        createBackground();

        drawText("ASTEROIDS", 400, 110, 64,
                 new Color(110, 220, 255));

        drawText("Survive. Upgrade. Explore.",
                 400, 170, 24, Color.WHITE);

        drawButton("PLAY", 260, 245);
        drawButton("CONTROLS", 260, 325);
        drawButton("EXIT", 260, 405);

        drawText("Press ENTER to play",
                 400, 550, 18, Color.WHITE);
    }

    private void drawControls()
    {
        createBackground();

        drawText("CONTROLS", 400, 80, 48,
                 new Color(110, 220, 255));

        drawText("UP - Accelerate",
                 400, 160, 24, Color.WHITE);

        drawText("DOWN - Slow down",
                 400, 200, 24, Color.WHITE);

        drawText("LEFT / RIGHT - Rotate",
                 400, 240, 24, Color.WHITE);

        drawText("SPACE - Shoot",
                 400, 280, 24, Color.WHITE);

        drawText("R - Respawn",
                 400, 320, 24, Color.WHITE);

        drawText("Collect 5 items to upgrade your ship",
                 400, 390, 24, Color.WHITE);

        drawButton("BACK", 260, 470);
    }

    private void drawButton(String text, int x, int y)
    {
        GreenfootImage background = getBackground();

        background.setColor(new Color(25, 45, 70));
        background.fillRect(x, y, 280, 55);

        background.setColor(new Color(110, 220, 255));
        background.drawRect(x, y, 280, 55);

        drawText(text, x + 140, y + 27,
                 28, Color.WHITE);
    }

    private void drawText(String text, int x, int y,
                          int size, Color color)
    {
        GreenfootImage image = new GreenfootImage(
            text, size, color, new Color(0, 0, 0, 0));

        getBackground().drawImage(
            image,
            x - image.getWidth() / 2,
            y - image.getHeight() / 2);
    }

    private boolean clicked(int x, int y)
    {
        if (Greenfoot.mouseClicked(null))
        {
            MouseInfo mouse = Greenfoot.getMouseInfo();

            if (mouse != null)
            {
                return mouse.getX() >= x
                    && mouse.getX() <= x + 280
                    && mouse.getY() >= y
                    && mouse.getY() <= y + 55;
            }
        }

        return false;
    }
}

