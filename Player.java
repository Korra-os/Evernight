/*
 * Player.java
 *
 * Encapsulates the player's state and statistics for Evernight.
 *
 * @author Troy Cole
 * @version 12/12/2026
 */

public class Player {

    /** Number of frames to wait between player tile-moves (controls speed). */
    public static final int MOVE_COOLDOWN = 8;

    /** Maximum sanity value. */
    public static final int MAX_SANITY = 100;

    private int col;
    private int row;
    private int moveCooldown = 0;
    private int sanity = MAX_SANITY;
    private int facing = 1; // 1 = right, -1 = left

    public Player(int col, int row) {
        this.col = col;
        this.row = row;
    }

    // --- Accessors ---------------------------------------------------------

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void move(int dCol, int dRow) {
        col += dCol;
        row += dRow;
        if (dCol < 0) facing = -1;
        else if (dCol > 0) facing = 1;
    }

    public int getFacing() {
        return facing;
    }

    public void setFacing(int facing) {
        this.facing = facing;
    }

    // --- Sanity ------------------------------------------------------------

    /** Returns the player's current sanity (0–100). */
    public int getSanity() {
        return sanity;
    }

    /**
     * Adjusts the player's sanity by the given delta, clamped to [0, 100].
     *
     * @param delta the amount to add (positive) or subtract (negative)
     * @return true if sanity just reached 0 as a result of this call
     */
    public boolean adjustSanity(int delta) {
        sanity += delta;
        if (sanity > MAX_SANITY) sanity = MAX_SANITY;
        if (sanity < 0) sanity = 0;
        return sanity == 0;
    }

    /** Resets sanity back to 100 (used when starting a new game). */
    public void resetSanity() {
        sanity = MAX_SANITY;
    }

    // --- Cooldown ----------------------------------------------------------

    public int getMoveCooldown() {
        return moveCooldown;
    }

    public void setMoveCooldown(int moveCooldown) {
        this.moveCooldown = moveCooldown;
    }

    public void tickCooldown() {
        if (moveCooldown > 0) {
            moveCooldown--;
        }
    }

    public boolean canMove() {
        return moveCooldown <= 0;
    }

    /** Resets the cooldown timer to the default move cooldown. */
    public void startCooldown() {
        moveCooldown = MOVE_COOLDOWN;
    }

    // --- Reset -------------------------------------------------------------

    /** Resets the player to the top-left corner of the maze. */
    public void resetToTopLeft() {
        col = 1;
        row = 1;
    }
}
