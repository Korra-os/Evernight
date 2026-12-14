/*
 * Level1.java
 *
 * Hardcoded layout data for Level 1 of Evernight.
 * This level cannot be changed at runtime.
 *
 * Legend:
 *   # = Wall
 *   P = Player start
 *   A = Wanderer start
 *   E = Next level gateway
 *   K = Key
 *   N = Note
 *   F = Fire (animated, blocks player movement)
 *   L = Lantern (visual only, passable)
 *   V = Secret passage (only once unlocked, passable)
 *   _ = Blank (walkable)
 *
 * @author qwen3
 * @version 12/12/2026
 */

public class Level1 {

    public static final int COLS = 24;
    public static final int ROWS = 18;

    // Hardcoded layout — each row is exactly 24 characters.
    private static final String[] LAYOUT = {
        "########################", // row 0
        "#____#_#____#_#________#", // row 1
        "V_PF_#________#_######_#", // row 2
        "#____#_#__L_#_#_######_#", // row 3
        "###_##_######____#L____#", // row 4
        "#______#______##_#_#####", // row 5
        "#_######_A_#####_#_____#", // row 6
        "#___#____#__####_#__A__#", // row 7
        "###_#_####__##___#####_#", // row 8
        "###______##_##F__#####_#", // row 9
        "########_#__##_______#_#", // row 10
        "#K____L#_#_#######_###_#", // row 11
        "######_#_#__N##_____#__#", // row 12
        "#___##_#_######_#####_##", // row 13
        "#_L____#____A____#_##__#", // row 14
        "#_######_###_____#_#__L#", // row 15
        "#__________#__F____#___#", // row 16
        "####################EEE#"  // row 17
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

    // Secret passage ('V'): uses gate3 sprite, blocks movement while locked.
    public static final int GATE3_COL;
    public static final int GATE3_ROW;

    // Lantern tiles ('L'): visual only, passable by player and enemies.
    public static final int LANTERN_COUNT;
    public static final int[] LANTERN_COLS;
    public static final int[] LANTERN_ROWS;

    /** Level 1 has no wolf. */
    public static final boolean HAS_WOLF = false;

    static {
        WALL = new boolean[ROWS][COLS];
        int pCol = -1, pRow = -1;
        int kCol = -1, kRow = -1;
        int nCol = -1, nRow = -1;
        int[] eCols = new int[COLS];
        int[] eRows = new int[COLS];
        int eCount = 0;
        int[] wCols = new int[ROWS]; // max possible wanderers
        int[] wRows = new int[ROWS];
        int wCount = 0;
        int[] fCols = new int[COLS * ROWS]; // max possible fire tiles
        int[] fRows = new int[COLS * ROWS];
        int fCount = 0;
        int[] lCols = new int[COLS * ROWS]; // max possible lantern tiles
        int[] lRows = new int[COLS * ROWS];
        int lCount = 0;
        int vCol = -1, vRow = -1;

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
                    case 'V':
                        vCol = c;
                        vRow = r;
                        // V tile is walkable in the wall grid; blocking is
                        // handled by Display while the gate is locked.
                        WALL[r][c] = false;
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
        GATE3_COL = vCol;
        GATE3_ROW = vRow;
    }
}
