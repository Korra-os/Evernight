/*
 * Health.java
 *
 * Encapsulates the player's life system for Evernight: a pool of lives
 * plus a short invincibility window that activates after each hit.
 *
 * @author Troy Cole
 * @version 12/13/2026
 */

public class Health {

    /** Maximum number of lives the player can hold. */
    public static final int MAX_LIVES = 3;

    /** Duration of the invincibility window after a hit, in milliseconds. */
    public static final long INVINCIBILITY_MS = 2000;

    private int lives = MAX_LIVES;
    private long invincibleUntil = 0;

    /** Resets the lives to the maximum and clears the invincibility window. */
    public void reset() {
        lives = MAX_LIVES;
        invincibleUntil = 0;
    }

    /** Returns the current number of lives (0–3). */
    public int getLives() {
        return lives;
    }

    /** Returns true while the player is inside the post-hit invincibility window. */
    public boolean isInvincible() {
        return System.currentTimeMillis() < invincibleUntil;
    }

    /**
     * Applies one hit to the player, unless invincibility is currently active.
     * When applied, lives are decremented (clamped to [0, MAX_LIVES]) and a
     * fresh invincibility window starts.
     *
     * @return true if the hit was applied, false if it was blocked by invincibility
     */
    public boolean takeDamage() {
        if (isInvincible()) {
            return false;
        }
        lives--;
        if (lives < 0) lives = 0;
        if (lives > MAX_LIVES) lives = MAX_LIVES;
        invincibleUntil = System.currentTimeMillis() + INVINCIBILITY_MS;
        return true;
    }
}
