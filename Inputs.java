import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/*
 * Inputs.java
 *
 * Tracks keyboard state for Evernight player movement (WASD + arrow keys).
 *
 * @author Troy Cole
 * @version 12/11/2026
 */

public class Inputs implements KeyListener {

    private final Game game;

    // Current movement key state (true while a key is held down)
    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;

    // Action key state for the N+L (skip level), N+Comma (previous level),
    // N+M (all notes), N+K (all notes + stars), and N+J (wipe all progress)
    // combinations.
    private boolean nDown;
    private boolean lDown;
    private boolean cDown;
    private boolean mDown;
    private boolean kDown;
    private boolean jDown;

    public Inputs(Game game) {
        this.game = game;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        setKeyState(e.getKeyCode(), true);
        handleActionKeys(e.getKeyCode(), true);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        setKeyState(e.getKeyCode(), false);
        handleActionKeys(e.getKeyCode(), false);
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used for movement input.
    }

    // Update the appropriate movement flag for a given key code.
    private void setKeyState(int key, boolean pressed) {
        switch (key) {
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                up = pressed;
                break;
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                down = pressed;
                break;
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                left = pressed;
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                right = pressed;
                break;
            default:
                break;
        }
    }

    /**
     * Handles action keys:
     *  - Escape returns to the main menu while the game is playing.
     *  - R resets the current level in place.
     *  - N and L held simultaneously skip the current level (level 3 wins).
     * The skip fires once when the second key goes down while the other is
     * already held, then latches off until both keys are released.
     */
    private void handleActionKeys(int key, boolean pressed) {
        if (key == KeyEvent.VK_ESCAPE && pressed
                && game.getScreen() == Game.PLAYING) {
            game.backToMenu();
            return;
        }
        if (game.getScreen() != Game.PLAYING) {
            return;
        }
        if (key == KeyEvent.VK_N) {
            nDown = pressed;
        } else if (key == KeyEvent.VK_L) {
            lDown = pressed;
        } else if (key == KeyEvent.VK_COMMA) {
            cDown = pressed;
        } else if (key == KeyEvent.VK_M) {
            mDown = pressed;
        } else if (key == KeyEvent.VK_K) {
            kDown = pressed;
        } else if (key == KeyEvent.VK_J) {
            jDown = pressed;
        } else if (key == KeyEvent.VK_R && pressed) {
            game.resetLevel();
            return;
        } else if (key == KeyEvent.VK_T && pressed) {
            game.getDisplay().teleportToMouse();
            return;
        } else if (key == KeyEvent.VK_E && pressed) {
            game.getDisplay().interactSign();
            return;
        }

        if (nDown && lDown) {
            game.skipLevel();
            nDown = false;
            lDown = false;
        }

        if (nDown && cDown) {
            game.goToPreviousLevel();
            nDown = false;
            cDown = false;
        }

        if (nDown && mDown) {
            game.collectAllNotes();
            nDown = false;
            mDown = false;
        }

        if (nDown && kDown) {
            game.collectAllNotesAndStars();
            nDown = false;
            kDown = false;
        }

        if (nDown && jDown) {
            game.resetAllProgress();
            nDown = false;
            jDown = false;
        }
    }

    // Reset all movement state (e.g. when leaving the play screen).
    public void reset() {
        up = down = left = right = false;
        nDown = lDown = cDown = mDown = kDown = jDown = false;
    }

    // --- Accessors -------------------------------------------------------

    public boolean isUp() {
        return up;
    }

    public boolean isDown() {
        return down;
    }

    public boolean isLeft() {
        return left;
    }

    public boolean isRight() {
        return right;
    }

    // Net horizontal movement direction: -1 left, 0 neutral, +1 right.
    public int getMoveX() {
        return (right ? 1 : 0) - (left ? 1 : 0);
    }

    // Net vertical movement direction: -1 up, 0 neutral, +1 down.
    public int getMoveY() {
        return (down ? 1 : 0) - (up ? 1 : 0);
    }
}
