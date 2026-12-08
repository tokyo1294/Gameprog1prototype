import greenfoot.*;  // (World, Actor, GreenfootImage, and Greenfoot)

/**
 * A blue bubble that surrounds the rocket for a moment after it respawns.
 * The rocket moves it and removes it.
 */
public class Shield extends Actor
{
    public Shield(int size)
    {
        GreenfootImage image = new GreenfootImage(size, size);
        image.setColor(new Color(0, 140, 255, 70));     // see-through blue
        image.fillOval(0, 0, size - 1, size - 1);
        image.setColor(new Color(0, 180, 255));         // bright blue edge
        image.drawOval(0, 0, size - 1, size - 1);
        setImage(image);
    }
}
