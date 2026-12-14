/*
 * Wanderer.java
 *
 * Encapsulates the wanderer's state and statistics for Evernight.
 *
 * @author Troy Cole
 * @version 12/12/2026
 */

public class Wanderer {

    /** Number of frames to wait between wanderer tile-moves. */
    public static final int MOVE_COOLDOWN = 25;

    private int col;
    private int row;
    private int dirX = 1;
    private int dirY = 0;
    private int moveCooldown = 0;
    /** Facing direction for the sprite: -1 = left (wanderL), 1 = right (wanderR). */
    private int facing = 1;

    public Wanderer(int col, int row) {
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
        // Only a documented horizontal move changes the facing sprite;
        // vertical moves leave the last left/right sprite in place.
        if (dCol < 0) {
            facing = -1;
        } else if (dCol > 0) {
            facing = 1;
        }
    }

    /** Returns the wanderer's facing direction: -1 = left, 1 = right. */
    public int getFacing() {
        return facing;
    }

    public int getDirX() {
        return dirX;
    }

    public int getDirY() {
        return dirY;
    }

    public void setDir(int dirX, int dirY) {
        this.dirX = dirX;
        this.dirY = dirY;
    }

    public void reverseDirection() {
        dirX = -dirX;
        dirY = -dirY;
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

    /** Resets the wanderer to a corner of the maze, facing right. */
    public void resetToCorner(int rows) {
        col = 1;
        row = rows / 2;
        dirX = 1;
        dirY = 0;
        facing = 1;
    }
}
