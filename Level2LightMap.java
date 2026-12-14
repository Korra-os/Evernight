/*
 * Level2LightMap.java
 *
 * Light map data for Level 2 of Evernight.
 * Each tile has a light level from 0 to 5:
 *   0 = darkest
 *   1 = dark
 *   2 = slightly dark
 *   3 = neutral
 *   4 = slightly light
 *   5 = light (default — fully bright)
 *
 * @author qwen3
 * @version 12/12/2026
 */

public class Level2LightMap {

    public static final int COLS = 24;
    public static final int ROWS = 18;

    // Light map — each row is exactly 24 characters (digits 0-5).
    // Default: all 5s (fully bright, matching current Level 2 appearance).
    private static final String[] LIGHT_MAP = {
        "000000001233321001222222", // row 0
        "000000001234321001233322", // row 1
        "000000001233321001234322", // row 2
        "000111111222221001233322", // row 3
        "000122222111111111222221", // row 4
        "000123332100122222111111", // row 5
        "000123432100123332100000", // row 6
        "000123332100123432100000", // row 7
        "000122222100123332100000", // row 8
        "000111111100122222100000", // row 9
        "000000000000111111100000", // row 10
        "000000000000000000000000", // row 11
        "111111101111111000011111", // row 12
        "122222101222221111112222", // row 13
        "123332101233322222212333", // row 14
        "123432101234322333212343", // row 15
        "123332101233322343212333", // row 16
        "122222101222222333212222"  // row 17
    };

    // Parsed light grid — LIGHT[ROWS][COLS], values 0-5.
    public static final int[][] LIGHT;

    static {
        LIGHT = new int[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            String row = LIGHT_MAP[r];
            for (int c = 0; c < COLS; c++) {
                LIGHT[r][c] = row.charAt(c) - '0';
            }
        }
    }

    /**
     * Returns the light level (0-5) for the given tile coordinates.
     *
     * @param col column index (0 to COLS-1)
     * @param row row index (0 to ROWS-1)
     * @return light level: 0=dark, 1=dim, 2=slightly dark, 3=neutral, 4=slightly light, 5=light
     */
    public static int getLight(int col, int row) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) {
            return 5; // default to fully bright out of bounds
        }
        return LIGHT[row][col];
    }

    /**
     * Converts a light level to a brightness factor (0.0 to 1.0).
     * Used for rendering overlay darkness.
     *
     * @param level light level 0-5
     * @return brightness factor where 0.0 = fully dark, 1.0 = fully bright
     */
    public static float toBrightness(int level) {
        if (level < 0) level = 0;
        if (level > 5) level = 5;
        return (float) level / 5.0f;
    }
}
