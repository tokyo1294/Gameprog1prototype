import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * A revive point: a green orb with a plus sign that rocks and enemies drop.
 * Collect 3 of them and you are revived automatically instead of losing your
 * last life. It disappears if it is not collected in time.
 */
public class RevivePoint extends Actor
{
    private static final int LIFETIME = 900;   // acts (about 15 seconds)
    private int life = LIFETIME;

    public RevivePoint()
    {
        drawImage(true);
    }

    public void act()
    {
        Rocket rocket = (Rocket) getOneIntersectingObject(Rocket.class);
        if (rocket != null) {
            rocket.collectRevivePoint();
            getWorld().removeObject(this);
            return;
        }
        life--;
        if (life <= 0) {
            getWorld().removeObject(this);
        }
        else if (life < 180) {
            drawImage((life / 10) % 2 == 0);   // blink when about to disappear
        }
    }

    private void drawImage(boolean visible)
    {
        GreenfootImage image = new GreenfootImage(24, 24);
        if (visible) {
            image.setColor(new Color(40, 200, 90));
            image.fillOval(0, 0, 23, 23);
            image.setColor(Color.WHITE);
            image.drawOval(0, 0, 22, 22);
            image.fillRect(10, 5, 4, 14);     // plus sign
            image.fillRect(5, 10, 14, 4);
        }
        setImage(image);
    }
}
