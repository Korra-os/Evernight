/*
 * Level1LightMap.java
 *
 * Light map data for Level 1 of Evernight.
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

public class Level1LightMap {

    public static final int COLS = 24;
    public static final int ROWS = 18;

    // Light map — each row is exactly 24 characters (digits 0-5).
    // Default: all 5s (fully bright, matching current Level 1 appearance).
    private static final String[] LIGHT_MAP = {
        "444544433222112111111111", // row 0
        "445554433222222222211111", // row 1
        "455555443333222222222111", // row 2
        "445554433343223223332111", // row 3
        "444544433333333333432211", // row 4
        "344444333233334333332221", // row 5
        "333433332333444443332221", // row 6
        "333333322334445444332221", // row 7
        "222322222334455544332221", // row 8
        "222222223344555554433222", // row 9
        "222222222334455544332221", // row 10
        "111223432334445444332221", // row 11
        "222223332333444443332221", // row 12
        "233322222333444443332222", // row 13
        "234321222334445444332333", // row 14
        "233321222334455544332343", // row 15
        "222222223344555554433333", // row 16
        "111111222334455544332222"  // row 17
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
