import javax.swing.JFrame;
import javax.swing.Timer;

/*
 * Game.java
 *
 * Manages the core game state and screen flow for Evernight.
 *
 * @author Troy Cole
 * @version 12/11/2026
 */

public class Game {

    // Screen states
    public static final int MENU      = 0;
    public static final int PLAYING   = 1;
    public static final int GAME_OVER = 2;
    public static final int WIN       = 3;
    public static final int NOTES     = 4;
    public static final int WIN2      = 5;
    public static final int CONTROLS  = 6;

    // Window
    private static final String TITLE = "Evernight";
    private static final int WIDTH  = 1000;
    private static final int HEIGHT = 700;
    private static final int FRAME_RATE_MS = 16; // ~60 FPS

    private final JFrame window;
    private final Display display;
    private final Inputs inputs;

    private int screen = MENU;
    private long startTime;
    private String gameOverReason = "";
    private long lastSanityTick = 0;
    private final Health health = new Health();

    // --- Permanent star unlocks (once earned, never lost) ------------------
    private boolean starBeaten = false;    // top-left: beat the game (WIN)
    private boolean starAllNotes = false;  // top-middle: collected every note
    private boolean starSecondEnding = false; // top-right: second ending (WIN2)

    public Game() {
        window = new JFrame(TITLE);
        display = new Display(this);
        inputs = new Inputs(this);

        display.addKeyListener(inputs);
        display.setFocusable(true);

        window.add(display);
        window.setSize(WIDTH, HEIGHT);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setVisible(true);

        Timer timer = new Timer(FRAME_RATE_MS, e -> update());
        timer.start();
    }

    // --- Main loop -------------------------------------------------------

    private void update() {
        if (screen != PLAYING) {
            return;
        }

        // Tick the sign text display timer (if active).
        display.tickSignTimer();

        // Tick sanity every 500 ms based on the player's current light level.
        long now = System.currentTimeMillis();
        if (now - lastSanityTick >= 500) {
            lastSanityTick = now;
            display.tickSanity();
            if (screen != PLAYING) return; // game over may have been triggered
        }

        Player player = display.getPlayer();
        Wanderer[] wanderers = display.getWanderers();
        Wolf[] wolves = display.getWolves();

        // Move the player once per cooldown interval so speed stays tile-based.
        player.tickCooldown();
        if (player.canMove() && (inputs.getMoveX() != 0 || inputs.getMoveY() != 0)) {
            display.movePlayer(inputs.getMoveX(), inputs.getMoveY());
            player.startCooldown();
        }

        // Advance all wanderers once per cooldown interval.
        for (Wanderer w : wanderers) {
            w.tickCooldown();
        }
        display.tickWanderer();

        // Advance each wolf once per cooldown interval (if present).
        if (wolves != null) {
            for (int i = 0; i < wolves.length; i++) {
                wolves[i].tickCooldown();
                if (wolves[i].canMove()) {
                    display.tickWolf(i);
                    wolves[i].startCooldown();
                }
            }
        }

        display.repaint();
    }

    // --- State transitions ----------------------------------------------

    public void backToMenu() {
        setScreen(MENU);
    }

    public void startGame() {
        startTime = System.currentTimeMillis();
        lastSanityTick = startTime;
        inputs.reset();
        health.reset();
        display.resetSession();
        display.loadLevel(1);
        display.resetPlayer();
        display.resetWanderer();
        display.resetWolves();
        gameOverReason = "";
        setScreen(PLAYING);
        display.requestFocusInWindow();
    }

    /**
     * Called by Display whenever the player is killed by something
     * (enemy contact, sanity hitting zero, ...).
     *
     * The player has a pool of lives (see {@link Health}): each call costs
     * one life unless the player is still inside the post-hit invincibility
     * window. Only when the lives reach 0 does the game actually end, with
     * the death message being the last thing that killed the player.
     */
    public void gameOver(String reason) {
        gameOverReason = reason;
        if (health.takeDamage() && health.getLives() <= 0) {
            setScreen(GAME_OVER);
        }
    }

    /** No-arg convenience: game over with no specific reason. */
    public void gameOver() {
        gameOver("");
    }

    public String getGameOverReason() {
        return gameOverReason;
    }

    public void win() {
        starBeaten = true;
        setScreen(WIN);
    }

    /** Triggers the second ending screen ("You escaped Evernight."). */
    public void win2() {
        starSecondEnding = true;
        setScreen(WIN2);
    }

    public void exitGame() {
        System.exit(0);
    }

    public void showNotes() {
        setScreen(NOTES);
    }

    public void showControls() {
        setScreen(CONTROLS);
    }

    /** Resets the current level in place (player, enemies, and key). */
    public void resetLevel() {
        if (screen != PLAYING) {
            return;
        }
        display.resetLevel();
    }

    /** Collects all notes immediately (cheat/debug key combo: N+M). */
    public void collectAllNotes() {
        if (screen != PLAYING) {
            return;
        }
        display.collectAllNotes();
    }

    /**
     * Cheat: N+K held simultaneously. Collects all notes (including the
     * secret 4th note) and awards all three stars permanently.
     */
    public void collectAllNotesAndStars() {
        if (screen != PLAYING) {
            return;
        }
        display.collectAllNotes();
        display.setWinSeen(true);
        starBeaten = true;
        starAllNotes = true;
        starSecondEnding = true;
    }

    /**
     * Cheat: N+J held simultaneously. Wipes all progress: resets all
     * stars, all note collections (including the secret 4th note's
     * winSeen flag), and all level state, then returns to level 1.
     */
    public void resetAllProgress() {
        if (screen != PLAYING) {
            return;
        }
        starBeaten = false;
        starAllNotes = false;
        starSecondEnding = false;
        display.resetAllProgress();
    }

    // --- Star accessors ----------------------------------------------------

    public boolean isStarBeaten() {
        return starBeaten;
    }

    public boolean isStarAllNotes() {
        return starAllNotes;
    }

    public boolean isStarSecondEnding() {
        return starSecondEnding;
    }

    /** Awards the "all notes" star (top-middle). */
    public void awardAllNotesStar() {
        starAllNotes = true;
    }

    /** Skips the current level, or wins the game if already on level 3. */
    public void skipLevel() {
        if (screen != PLAYING) {
            return;
        }
        display.skipLevel();
    }

    /**
     * Goes to the previous level (cheat/debug key combo: N+Comma).
     * Level 1 → main menu, Level 2 → level 1, Level 3 → level 2.
     * Does nothing when not on the PLAYING screen.
     */
    public void goToPreviousLevel() {
        if (screen != PLAYING) {
            return;
        }
        display.previousLevel();
    }

    // --- Accessors -------------------------------------------------------

    public int getScreen() {
        return screen;
    }

    public void setScreen(int newScreen) {
        screen = newScreen;
        display.updateScreen();
    }

    public Display getDisplay() {
        return display;
    }

    /** Returns the player's life system (lives + invincibility). */
    public Health getHealth() {
        return health;
    }

    public long getElapsedTime() {
        return System.currentTimeMillis() - startTime;
    }
}
