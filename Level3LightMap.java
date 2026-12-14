/*
 * Level3LightMap.java
 *
 * Light map data for Level 3 of Evernight.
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

public class Level3LightMap {

    public static final int COLS = 24;
    public static final int ROWS = 18;

    // Light map — each row is exactly 24 characters (digits 0-5).
    // Default: all 5s (fully bright, matching current Level 3 appearance).
    private static final String[] LIGHT_MAP = {
        "222221001233321000000000", // row 0
        "233321011234321001111111", // row 1
        "234321012233321001222221", // row 2
        "233321012333221001233321", // row 3
        "222221012343211001234321", // row 4
        "111111012333211111233321", // row 5
        "000000012222212222222221", // row 6
        "000000011111112333211111", // row 7
        "011111110000012343210000", // row 8
        "012222210000012333210000", // row 9
        "012333210001112222210000", // row 10
        "012343210001222221110000", // row 11
        "012333210001233321111110", // row 12
        "112222210001234322222210", // row 13
        "222211110001233322333210", // row 14
        "333210000001222222343210", // row 15
        "343210000001111112333210", // row 16
        "333210000000000012222210"  // row 17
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
