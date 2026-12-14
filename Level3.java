/*
 * Level3.java
 *
 * Hardcoded layout data for Level 3 of Evernight.
 * This level cannot be changed at runtime.
 *
 * Legend:
 *   # = Wall
 *   P = Player start
 *   A = Wanderer start
 *   O = Wolf start
 *   K = Key
 *   h = Home Key
 *   G = Vanishing Gate (requires level key to pass)
 *   H = Home Gate array tile (blocks movement; middle-bottom tile wins)
 *   S = Sign1
 *   T = Sign2
 *   X = Return gateway (sends player back to level 2)
 *   F = Fire (animated, blocks player movement)
 *   L = Lantern (visual only, passable)
 *   _ = Blank (walkable)
 *
 * @author Troy Cole, qwen3
 * @version 12/12/2026
 */

public class Level3 {

    public static final int COLS = 24;
    public static final int ROWS = 18;

    // Hardcoded layout — each row is exactly 24 characters.
    private static final String[] LAYOUT = {
        "########################", // row 0
        "##________#L__#####___N#", // row 1
        "#_LO__###_____#####_HHH#", // row 2
        "#h__##_T####_____##____#", // row 3
        "##########L###______F__#", // row 4
        "###__####_O_###___#____#", // row 5
        "#_#_____A____######___##", // row 6
        "#_____#_####___#####__##", // row 7
        "##_##___##___A__L_##G###", // row 8
        "##_####__#_####___#__###", // row 9
        "##__#S##_#____###_____##", // row 10
        "#___L_#__#_##_O_#__##__#", // row 11
        "#_##____##_###__##_#__##", // row 12
        "#_#__#####_#__L_#____###", // row 13
        "X____###__A__####____###", // row 14
        "XP__###___########_F__##", // row 15
        "XF#_#####____K####__#__#", // row 16
        "########################"  // row 17
    };

    // Parsed wall grid (true = wall, false = walkable).
    // H tiles are treated as walls (blocking).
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

    public static final int HOME_KEY_COL;
    public static final int HOME_KEY_ROW;

    public static final int VANISHING_GATE_COL;
    public static final int VANISHING_GATE_ROW;

    public static final int SIGN1_COL;
    public static final int SIGN1_ROW;

    public static final int SIGN2_COL;
    public static final int SIGN2_ROW;

    // Home gate array: all H tile positions (for rendering).
    public static final int HOME_GATE_COUNT;
    public static final int[] HOME_GATE_COLS;
    public static final int[] HOME_GATE_ROWS;

    // The win tile: middle-bottom of the H array.
    // Player wins by stepping onto this tile from the south (row+1).
    public static final int HOME_GATE_WIN_COL;
    public static final int HOME_GATE_WIN_ROW;

    // Return gateways ('X' tiles)
    public static final int RETURN_COUNT;
    public static final int[] RETURN_COLS;
    public static final int[] RETURN_ROWS;

    public static final int FIRE_COUNT;
    public static final int[] FIRE_COLS;
    public static final int[] FIRE_ROWS;

    // Lantern tiles ('L'): visual only, passable by player and enemies.
    public static final int LANTERN_COUNT;
    public static final int[] LANTERN_COLS;
    public static final int[] LANTERN_ROWS;

    public static final int WOLF_COUNT;
    public static final int[] WOLF_COLS;
    public static final int[] WOLF_ROWS;

    /** Level 3 has wolves. */
    public static final boolean HAS_WOLF = true;

    /** Level 3 wolves detect the player 2 tiles farther than the default. */
    public static final int WOLF_DETECT_RADIUS = Wolf.DETECT_RADIUS + 2;

    /** Level 3 wolves move only in the four cardinal directions. */
    public static final boolean WOLF_DIAGONAL = false;

    // --- Sign file paths ---
    public static final String SIGN1_FILE = "Escape.txt";
    public static final String SIGN2_FILE = "Clip.txt";

    // --- Sign display duration (in ms) ---
    public static final int SIGN_DISPLAY_MS = 2700;

    static {
        WALL = new boolean[ROWS][COLS];
        int pCol = -1, pRow = -1;
        int kCol = -1, kRow = -1;
        int hkCol = -1, hkRow = -1;
        int nCol = -1, nRow = -1;
        int vgCol = -1, vgRow = -1;
        int s1Col = -1, s1Row = -1;
        int s2Col = -1, s2Row = -1;
        int[] hCols = new int[COLS];
        int[] hRows = new int[COLS];
        int hCount = 0;
        int[] xCols = new int[ROWS];
        int[] xRows = new int[ROWS];
        int xCount = 0;
        int[] wCols = new int[ROWS];
        int[] wRows = new int[ROWS];
        int wCount = 0;
        int[] oCols = new int[ROWS];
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
                    case 'H':
                        // H tiles block movement (treated as walls)
                        WALL[r][c] = true;
                        hCols[hCount] = c;
                        hRows[hCount] = r;
                        hCount++;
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
                    case 'h':
                        hkCol = c;
                        hkRow = r;
                        break;
                    case 'N':
                        nCol = c;
                        nRow = r;
                        break;
                    case 'G':
                        vgCol = c;
                        vgRow = r;
                        break;
                    case 'S':
                        s1Col = c;
                        s1Row = r;
                        break;
                    case 'T':
                        s2Col = c;
                        s2Row = r;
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
        HOME_KEY_COL = hkCol;
        HOME_KEY_ROW = hkRow;
        NOTE_COL = nCol;
        NOTE_ROW = nRow;
        VANISHING_GATE_COL = vgCol;
        VANISHING_GATE_ROW = vgRow;
        SIGN1_COL = s1Col;
        SIGN1_ROW = s1Row;
        SIGN2_COL = s2Col;
        SIGN2_ROW = s2Row;

        // Home gate array
        HOME_GATE_COUNT = hCount;
        HOME_GATE_COLS = new int[hCount];
        HOME_GATE_ROWS = new int[hCount];
        System.arraycopy(hCols, 0, HOME_GATE_COLS, 0, hCount);
        System.arraycopy(hRows, 0, HOME_GATE_ROWS, 0, hCount);

        // Win tile: middle column of the 3-wide array, bottom row.
        // The H array is at cols 20,21,22 and rows 1,2.
        // Middle-bottom = col 21, row 2.
        HOME_GATE_WIN_COL = 21;
        HOME_GATE_WIN_ROW = 2;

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
    }
}
