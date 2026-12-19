import greenfoot.*;  // (World, Actor, GreenfootImage, and Greenfoot)

/**
 * A bar that shows how much health the boss has left. It shrinks as the
 * fraction goes down and changes colour from green to yellow to red.
 */
public class HealthBar extends Actor
{
    private int barWidth;
    private int barHeight;

    public HealthBar(int width, int height)
    {
        barWidth = width;
        barHeight = height;
        setFraction(1.0);
    }

    /**
     * Redraw the bar. 1.0 is full, 0.0 is empty.
     */
    public void setFraction(double fraction)
    {
        if (fraction < 0) {
            fraction = 0;
        }
        if (fraction > 1) {
            fraction = 1;
        }
        GreenfootImage image = new GreenfootImage(barWidth, barHeight);
        image.setColor(new Color(40, 0, 0));
        image.fillRect(0, 0, barWidth, barHeight);

        Color fill;
        if (fraction > 0.5) {
            fill = new Color(60, 200, 60);
        }
        else if (fraction > 0.25) {
            fill = new Color(230, 200, 40);
        }
        else {
            fill = new Color(220, 40, 40);
        }
        image.setColor(fill);
        image.fillRect(2, 2, (int) ((barWidth - 4) * fraction), barHeight - 4);

        image.setColor(Color.WHITE);
        image.drawRect(0, 0, barWidth - 1, barHeight - 1);
        setImage(image);
    }
}
