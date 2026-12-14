/*
 * Wolf.java
 *
 * Encapsulates the wolf's state and statistics for Evernight.
 *
 * @author Troy Cole
 * @version 12/12/2026
 */

public class Wolf {

    /** Number of frames to wait between wolf tile-moves (chasing). */
    public static final int MOVE_COOLDOWN = 15;

    /** Number of frames to wait between wolf wander moves (slower than chasing). */
    public static final int WANDER_COOLDOWN = 45;

    /** Default wolf detection radius (in tiles). */
    public static final int DETECT_RADIUS = 6;

    /** Chance (per non-chasing tick) that the wolf takes a random wander step. */
    public static final double WANDER_CHANCE = 0.2;

    /** Manhattan distance (tiles) from spawn before the wolf may wander freely. */
    public static final int WANDER_RADIUS = 3;

    private int col;
    private int row;
    private int spawnCol;
    private int spawnRow;
    private int moveCooldown = 0;
    private int detectRadius = DETECT_RADIUS;
    private boolean allowsDiagonals = true;
    /** Facing direction: -1 = left, 1 = right. */
    private int facing = 1;
    /** True if the wolf moved on its last AI tick (drives the walking sprite). */
    private boolean walking = false;
    /** True if the wolf's last move was a wander step (uses the slower cooldown). */
    private boolean lastMoveWander = false;

    public Wolf(int col, int row) {
        this.col = col;
        this.row = row;
        this.spawnCol = col;
        this.spawnRow = row;
    }

    /** Sets the detection radius (in tiles) for this wolf. */
    public void setDetectRadius(int detectRadius) {
        this.detectRadius = detectRadius;
    }

    /** Returns the detection radius (in tiles) for this wolf. */
    public int getDetectRadius() {
        return detectRadius;
    }

    /** Sets whether this wolf may move diagonally. */
    public void setAllowsDiagonals(boolean allowsDiagonals) {
        this.allowsDiagonals = allowsDiagonals;
    }

    /** True if this wolf may move diagonally. */
    public boolean allowsDiagonals() {
        return allowsDiagonals;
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
        if (dCol < 0) {
            facing = -1;
        } else if (dCol > 0) {
            facing = 1;
        }
    }

    /** Returns the wolf's facing direction: -1 = left, 1 = right. */
    public int getFacing() {
        return facing;
    }

    /** Returns the column this wolf spawned at on the current level. */
    public int getSpawnCol() {
        return spawnCol;
    }

    /** Returns the row this wolf spawned at on the current level. */
    public int getSpawnRow() {
        return spawnRow;
    }

    /** Marks whether the wolf moved on its last AI tick (for the walking sprite). */
    public void setWalking(boolean walking) {
        this.walking = walking;
    }

    /** True if the wolf moved on its last AI tick. */
    public boolean isWalking() {
        return walking;
    }

    /** Marks whether the wolf's last move was a wander step. */
    public void setLastMoveWander(boolean lastMoveWander) {
        this.lastMoveWander = lastMoveWander;
    }

    /** True if the wolf's last move was a wander step. */
    public boolean wasLastMoveWander() {
        return lastMoveWander;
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

    /** Resets the cooldown timer. Wander steps use a slower cooldown. */
    public void startCooldown() {
        moveCooldown = wasLastMoveWander() ? WANDER_COOLDOWN : MOVE_COOLDOWN;
    }

    // --- Reset -------------------------------------------------------------

    /** Resets the wolf to the bottom-right corner of the maze. */
    public void resetToBottomRight(int cols, int rows) {
        col = cols - 2;
        row = rows - 2;
    }
}
