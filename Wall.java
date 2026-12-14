import java.awt.Graphics;
import java.awt.image.BufferedImage;

/*
 * Wall.java
 *
 * Backward-compatible wrapper around Sprites for the tree/wall tile.
 * New code should use Sprites directly.
 *
 * @author Troy Cole
 * @version 12/12/2026
 * @deprecated Use {@link Sprites} instead.
 */

@Deprecated
public class Wall {

    /**
     * Returns the cached tree sprite image (wall tile).
     *
     * @return the tree sprite image, or null if loading failed
     * @deprecated Use {@link Sprites#getTree()} instead.
     */
    @Deprecated
    public static BufferedImage getSprite() {
        return Sprites.getTree();
    }

    /**
     * Draws the tree (wall) sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     * @deprecated Use {@link Sprites#drawTree(Graphics, int, int, int)} instead.
     */
    @Deprecated
    public static void draw(Graphics g, int x, int y, int size) {
        Sprites.drawTree(g, x, y, size);
    }
}
