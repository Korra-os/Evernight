/*
 * Level2.java
 *
 * Hardcoded layout data for Level 2 of Evernight.
 * This level cannot be changed at runtime.
 *
 * Legend:
 *   # = Wall
 *   P = Player start
 *   A = Wanderer start
 *   E = Next level gateway
 *   X = Return gateway (sends player back to previous level)
 *   K = Key
 *   N = Note
 *   O = Wolf start
 *   F = Fire (animated, blocks player movement)
 *   L = Lantern (visual only, passable)
 *   _ = Blank (walkable)
 *
 * @author qwen3
 * @version 12/12/2026
 */

public class Level2 {

    public static final int COLS = 24;
    public static final int ROWS = 18;

    // Hardcoded layout — each row is exactly 24 characters.
    private static final String[] LAYOUT = {
        "####################XXX#", // row 0
        "#_###______L_________P_#", // row 1
        "#________#####__####F__#", // row 2
        "#__#__########__#####__#", // row 3
        "#__#_____A___#__#####__#", // row 4
        "#__########_##__#####__#", // row 5
        "#_____L___#_##___####__#", // row 6
        "#_________#_##_L_______#", // row 7
        "#_##___##_#_####_####__#", // row 8
        "###_____###______#_____#", // row 9
        "##_______#####_###__A__#", // row 10
        "#_________#____#__A__###", // row 11
        "#____O____#_####__######", // row 12
        "#___________####__######", // row 13
        "#_________#___O#___##__E", // row 14
        "#__F_K____#L__N#______LE", // row 15
        "##_______#######F__###_E", // row 16
        "########################"  // row 17
    };

    // Parsed wall grid (true = wall, false = walkable)
    public static final boolean[][] WALL;

    // Entity start positions
    public static final int PLAYER_COL;
    public static final int PLAYER_ROW;

    public static final int WANDERER_COUNT;
    public static final int[] WANDERER_COLS;
    public static final int[] WANDERER_ROWS;

    public static final int KEY_COL;
    public static final int KEY_ROW;

    public static final int NOTE_COL;
    public static final int NOTE_ROW;

    public static final int GATEWAY_COUNT;
    public static final int[] GATEWAY_COLS;
    public static final int[] GATEWAY_ROWS;

    public static final int FIRE_COUNT;
    public static final int[] FIRE_COLS;
    public static final int[] FIRE_ROWS;

    // Lantern tiles ('L'): visual only, passable by player and enemies.
    public static final int LANTERN_COUNT;
    public static final int[] LANTERN_COLS;
    public static final int[] LANTERN_ROWS;

    // Return gateways ('X' tiles): stepping on one sends the player back
    // to the previous level, positioned above the matching next-level
    // gateway ('E') of that level.
    public static final int RETURN_COUNT;
    public static final int[] RETURN_COLS;
    public static final int[] RETURN_ROWS;

    public static final int WOLF_COUNT;
    public static final int[] WOLF_COLS;
    public static final int[] WOLF_ROWS;

    /** Level 2 has wolves. */
    public static final boolean HAS_WOLF = true;

    static {
        WALL = new boolean[ROWS][COLS];
        int pCol = -1, pRow = -1;
        int kCol = -1, kRow = -1;
        int nCol = -1, nRow = -1;
        int[] eCols = new int[COLS]; // max possible gateway tiles
        int[] eRows = new int[COLS];
        int eCount = 0;
        int[] xCols = new int[COLS]; // max possible return gateway tiles
        int[] xRows = new int[COLS];
        int xCount = 0;
        int[] wCols = new int[ROWS]; // max possible wanderers
        int[] wRows = new int[ROWS];
        int wCount = 0;
        int[] oCols = new int[ROWS]; // max possible wolves
        int[] oRows = new int[ROWS];
        int oCount = 0;
        int[] fCols = new int[COLS * ROWS]; // max possible fire tiles
        int[] fRows = new int[COLS * ROWS];
        int fCount = 0;
        int[] lCols = new int[COLS * ROWS]; // max possible lantern tiles
        int[] lRows = new int[COLS * ROWS];
        int lCount = 0;

        for (int r = 0; r < ROWS; r++) {
            String row = LAYOUT[r];
            for (int c = 0; c < COLS; c++) {
                char ch = row.charAt(c);
                switch (ch) {
                    case '#':
                        WALL[r][c] = true;
                        break;
                    case 'P':
                        pCol = c;
                        pRow = r;
                        break;
                    case 'A':
                        wCols[wCount] = c;
                        wRows[wCount] = r;
                        wCount++;
                        break;
                    case 'K':
                        kCol = c;
                        kRow = r;
                        break;
                    case 'N':
                        nCol = c;
                        nRow = r;
                        break;
                    case 'E':
                        eCols[eCount] = c;
                        eRows[eCount] = r;
                        eCount++;
                        break;
                    case 'X':
                        xCols[xCount] = c;
                        xRows[xCount] = r;
                        xCount++;
                        break;
                    case 'O':
                        oCols[oCount] = c;
                        oRows[oCount] = r;
                        oCount++;
                        break;
                    case 'F':
                        fCols[fCount] = c;
                        fRows[fCount] = r;
                        fCount++;
                        break;
                    case 'L':
                        lCols[lCount] = c;
                        lRows[lCount] = r;
                        lCount++;
                        break;
                    default: // '_' or any other walkable char
                        WALL[r][c] = false;
                        break;
                }
            }
        }

        PLAYER_COL = pCol;
        PLAYER_ROW = pRow;
        WANDERER_COUNT = wCount;
        WANDERER_COLS = new int[wCount];
        WANDERER_ROWS = new int[wCount];
        System.arraycopy(wCols, 0, WANDERER_COLS, 0, wCount);
        System.arraycopy(wRows, 0, WANDERER_ROWS, 0, wCount);
        KEY_COL = kCol;
        KEY_ROW = kRow;
        NOTE_COL = nCol;
        NOTE_ROW = nRow;
        GATEWAY_COUNT = eCount;
        GATEWAY_COLS = new int[eCount];
        GATEWAY_ROWS = new int[eCount];
        System.arraycopy(eCols, 0, GATEWAY_COLS, 0, eCount);
        System.arraycopy(eRows, 0, GATEWAY_ROWS, 0, eCount);
        FIRE_COUNT = fCount;
        FIRE_COLS = new int[fCount];
        FIRE_ROWS = new int[fCount];
        System.arraycopy(fCols, 0, FIRE_COLS, 0, fCount);
        System.arraycopy(fRows, 0, FIRE_ROWS, 0, fCount);
        LANTERN_COUNT = lCount;
        LANTERN_COLS = new int[lCount];
        LANTERN_ROWS = new int[lCount];
        System.arraycopy(lCols, 0, LANTERN_COLS, 0, lCount);
        System.arraycopy(lRows, 0, LANTERN_ROWS, 0, lCount);
        RETURN_COUNT = xCount;
        RETURN_COLS = new int[xCount];
        RETURN_ROWS = new int[xCount];
        System.arraycopy(xCols, 0, RETURN_COLS, 0, xCount);
        System.arraycopy(xRows, 0, RETURN_ROWS, 0, xCount);
        WOLF_COUNT = oCount;
        WOLF_COLS = new int[oCount];
        WOLF_ROWS = new int[oCount];
        System.arraycopy(oCols, 0, WOLF_COLS, 0, oCount);
        System.arraycopy(oRows, 0, WOLF_ROWS, 0, oCount);
    }
}
