import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import javax.swing.JButton;

/*
 * Display.java
 *
 * Renders all screens for Evernight.
 *
 * @author Troy Cole
 * @version 12/12/2026
 */

public class Display extends JPanel {

    // --- Canvas dimensions -----------------------------------------------

    private static final int W = 1000;
    private static final int H = 700;

    // --- Playing screen layout -------------------------------------------

    private static final int MAZE_SIZE    = 32;   // tile size in px
    private static final int MAZE_COLS    = 24;
    private static final int MAZE_ROWS    = 18;
    private static final int MAZE_PX_W    = MAZE_SIZE * MAZE_COLS;
    private static final int MAZE_PX_H    = MAZE_SIZE * MAZE_ROWS;
    private static final int MAZE_OFFSET_X = (W - MAZE_PX_W) / 2;
    private static final int MAZE_OFFSET_Y = 60;

    // --- Wall colour ------------------------------------------------------

    private static final Color WALL = new Color(100, 80, 60);

    // --- Shared colours ---------------------------------------------------

    private static final Color BG_DARK   = new Color(10, 10, 20);
    private static final Color MAZE_BG   = new Color(15, 30, 18);
    private static final Color PLAYER    = new Color(80, 200, 255);
    private static final Color WANDERER  = new Color(255, 100, 60);
    private static final Color WOLF      = new Color(160, 160, 180);
    private static final Color RETURN_GATEWAY = new Color(15, 30, 18);
    private static final Color KEY     = new Color(255, 170, 0);
    private static final Color NOTE      = new Color(235, 225, 190);
    private static final Color NOTE_LINE = new Color(120, 100, 70);
    private static final Color HUD_TEXT  = new Color(200, 200, 220);
    private static final Color HOME_KEY   = new Color(80, 255, 120);
    private static final Color SIGN_TEXT_BG = new Color(20, 20, 40, 200);
    private static final Color SIGN_TEXT  = new Color(220, 210, 180);

    private final Game game;

    // --- Buttons ----------------------------------------------------------

    private final JButton startButton;
    private final JButton notesButton;
    private final JButton exitButton;
    private final JButton retryButton;
    private final JButton menuButton;
    private final JButton notesBackButton;
    private final JButton controlsButton;
    private final JButton controlsBackButton;

    // --- Fonts ------------------------------------------------------------

    private final Font titleFont = new Font("SansSerif", Font.BOLD, 64);
    private final Font hudFont   = new Font("SansSerif", Font.PLAIN, 18);
    private final Font signFont  = new Font("SansSerif", Font.PLAIN, 22);

    // --- Characters -------------------------------------------------------

    private final Player player;
    private Wanderer[] wanderers;
    private Wolf[] wolves;
    private int[] wandererStartCols;
    private int[] wandererStartRows;
    private int[] wolfStartCols;
    private int[] wolfStartRows;

    // --- Level and gateway ----------------------------------------------

    private int currentLevel = 1;
    private int[] gatewayCols;
    private int[] gatewayRows;
    private int gatewayCount;
    private int playerStartCol;
    private int playerStartRow;

    // Return gateway ('X' tiles) for going back to the previous level.
    private int[] returnCols;
    private int[] returnRows;
    private int returnCount;

    // Fire tiles ('F'): animated and block player movement. No other function.
    private int[] fireCols;
    private int[] fireRows;
    private int fireCount;

    // Lantern tiles ('L'): visual only, passable by player and enemies.
    private int[] lanternCols;
    private int[] lanternRows;
    private int lanternCount;

    // Per-level key collected state (persists across X-gateway transitions).
    private boolean[] levelKeyCollected = new boolean[4]; // indices 1..3

    // Tracks the furthest level reached this session (used by reset).
    private int maxLevelReached = 1;

    // --- Key position and collection state ------------------------------

    private int keyCol;
    private int keyRow;
    private boolean keyCollected = false;

    // --- Note position and per-level collection state ---------------------
    // noteCollected[level] persists across restarts so a picked-up note
    // never respawns during the session.

    private int noteCol;
    private int noteRow;
    private boolean[] noteCollected = new boolean[4]; // indices 1..3
    private boolean winSeen = false;

    // --- Level 3: Vanishing Gate ------------------------------------------
    // Uses the same key as regular gateways. When the key is collected,
    // the gate vanishes completely and the tile becomes passable.
    // It does NOT advance the level or trigger a win.

    private int vanishGateCol;
    private int vanishGateRow;
    private boolean vanishGateActive = false;

    // --- Level 3: Home Gate Array -------------------------------------------
    // A 3x2 array of gate tiles (H) at the top of the map.
    // All H tiles block movement. The player wins ONLY by stepping onto
    // the middle-bottom tile from the south (row+1). Requires the Home key.

    private int[] homeGateCols;
    private int[] homeGateRows;
    private int homeGateCount;
    private boolean homeGateActive = false;

    // The win tile: middle-bottom of the H array.
    private int homeGateWinCol;
    private int homeGateWinRow;

    // --- Level 3: Home Key ---------------------------------------------------
    // A separate key required to open the Home gateway.

    private int homeKeyCol;
    private int homeKeyRow;
    private boolean homeKeyCollected = false;
    private boolean[] levelHomeKeyCollected = new boolean[4];

    // --- Level 3: Signs -------------------------------------------------------
    // Tiles the player cannot walk on. Press E while directly adjacent
    // (up, down, left, right) to read the sign text.

    private int sign1Col;
    private int sign1Row;
    private int sign2Col;
    private int sign2Row;
    private boolean signsActive = false;

    // --- Sign text display state ----------------------------------------------
    private boolean signTextActive = false;
    private String signText = "";
    private long signTextExpiry = 0;

    // --- Level 1: Secret V Gate (gate3.png) ------------------------------------
    // Blocks movement while locked. Unlocked permanently once the player
    // reads Sign1 in Level 3 (the unlock persists for the session).
    // Stepping on the tile while unlocked triggers the second ending.

    private int gate3Col;
    private int gate3Row;
    private boolean gate3Unlocked = false;

    // Tracks which sign was last read (0 = none, 1 = sign1, 2 = sign2).
    // Used to set gate3Unlocked when sign1's text display expires.
    private int lastReadSign = 0;

    // --- Wall grid (true = wall tile, false = walkable) ------------------

    private boolean[][] wall;

    public Display(Game game) {
        this.game = game;

        // Characters start at the default spawn positions.
        player = new Player(MAZE_COLS / 2, MAZE_ROWS / 2);

        loadLevel(1);

        setBackground(BG_DARK);
        setLayout(null);
        setPreferredSize(new java.awt.Dimension(W, H));

        startButton = new JButton("Start Game");
        notesButton = new JButton("Notes");
        exitButton  = new JButton("Exit");
        controlsButton    = new JButton("Controls");
        controlsBackButton = new JButton("Back to Menu");
        retryButton = new JButton("Retry");
        menuButton  = new JButton("Back to Menu");
        notesBackButton = new JButton("Back to Menu");

        startButton.setBounds(425, 330, 150, 45);
        notesButton.setBounds(425, 390, 150, 45);
        controlsButton.setBounds(425, 450, 150, 45);
        exitButton.setBounds(425, 510, 150, 45);
        controlsBackButton.setBounds(425, 560, 150, 45);
        retryButton.setBounds(425, 400, 150, 45);
        menuButton.setBounds(425, 460, 150, 45);
        notesBackButton.setBounds(425, 560, 150, 45);

        startButton.addActionListener(e -> game.startGame());
        notesButton.addActionListener(e -> game.showNotes());
        controlsButton.addActionListener(e -> game.showControls());
        exitButton.addActionListener(e -> game.exitGame());
        controlsBackButton.addActionListener(e -> game.backToMenu());
        retryButton.addActionListener(e -> game.startGame());
        menuButton.addActionListener(e -> game.backToMenu());
        notesBackButton.addActionListener(e -> game.backToMenu());

        add(startButton);
        add(notesButton);
        add(controlsButton);
        add(exitButton);
        add(retryButton);
        add(menuButton);
        add(notesBackButton);
        add(controlsBackButton);

        updateScreen();
    }

    // -----------------------------------------------------------------------
    // Character accessors
    // -----------------------------------------------------------------------

    public Player getPlayer() {
        return player;
    }

    public Wanderer[] getWanderers() {
        return wanderers;
    }

    public Wolf[] getWolves() {
        return wolves;
    }

    // -----------------------------------------------------------------------
    // Button visibility per screen
    // -----------------------------------------------------------------------
    public void updateScreen() {
        int s = game.getScreen();

        startButton.setVisible(s == Game.MENU);
        notesButton.setVisible(s == Game.MENU);
        controlsButton.setVisible(s == Game.MENU);
        exitButton.setVisible(s  == Game.MENU);
        retryButton.setVisible(s == Game.GAME_OVER);
        menuButton.setVisible(s == Game.WIN || s == Game.WIN2 || s == Game.GAME_OVER);
        notesBackButton.setVisible(s == Game.NOTES);
        controlsBackButton.setVisible(s == Game.CONTROLS);

        repaint();
    }

    // -----------------------------------------------------------------------
    // Paint dispatcher
    // -----------------------------------------------------------------------
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        switch (game.getScreen()) {
            case Game.MENU:      drawMenu(g);      break;
            case Game.PLAYING:   drawPlaying(g);   break;
            case Game.GAME_OVER: drawGameOver(g);  break;
            case Game.WIN:       drawWin(g);       break;
            case Game.WIN2:      drawWin2(g);      break;
            case Game.NOTES:     drawNotes(g);     break;
            case Game.CONTROLS:  drawControls(g);  break;
        }
    }

    // -----------------------------------------------------------------------
    // Menu
    // -----------------------------------------------------------------------
    private void drawMenu(Graphics g) {
        drawCentredTitle(g, "EVERNIGHT", 260, titleFont, Color.WHITE);
        drawCentredSubtitle(g, "A maze of darkness awaits", 300, hudFont, HUD_TEXT);

        // Draw permanent stars above the title
        java.awt.FontMetrics fm = g.getFontMetrics(titleFont);
        int titleW = fm.stringWidth("EVERNIGHT");
        int titleX = (W - titleW) / 2;
        int titleY = 260; // baseline of the title
        int starSize = 192; // doubled from 96
        int starSpread = 40; // outer stars extend this far beyond the title edges
        int gap = 0; // stars sit directly on top of the title
        int titleTop = titleY - fm.getAscent(); // top of the title text
        int starY = titleTop - gap - starSize; // top edge of the stars

        // Left star: sits further left of the title's left edge
        if (game.isStarBeaten()) {
            Sprites.drawStar(g, titleX - starSpread, starY, starSize);
        }

        // Right star: sits further right of the title's right edge
        if (game.isStarSecondEnding()) {
            Sprites.drawStar(g, titleX + titleW + starSpread - starSize, starY, starSize);
        }

        // Middle star: centred between the two outer stars.
        // Drawn last so it appears in front of the other two stars.
        if (game.isStarAllNotes()) {
            Sprites.drawStar(g, titleX + titleW / 2 - starSize / 2, starY, starSize);
        }
    }

    // -----------------------------------------------------------------------
    // Controls
    // -----------------------------------------------------------------------
    private void drawControls(Graphics g) {
        drawCentredTitle(g, "CONTROLS", 100, titleFont, Color.WHITE);

        g.setFont(new Font("SansSerif", Font.PLAIN, 20));
        int y = 180;
        g.setColor(HUD_TEXT);

        String content = readNoteFile("Controls.txt");
        for (String line : content.split("\n", -1)) {
            g.drawString(line, 100, y);
            y += 28;
        }
    }

    // -----------------------------------------------------------------------
    // Playing
    // -----------------------------------------------------------------------
    private void drawPlaying(Graphics g) {
        // HUD bar
        g.setColor(new Color(15, 15, 30));
        g.fillRect(0, 0, W, 50);

        g.setFont(hudFont);
        g.setColor(HUD_TEXT);
        g.drawString("Level " + getCurrentLevel(), 12, 32);

        // Sanity bar — centred at the top middle of the screen
        int sanity = player.getSanity();
        int barW = 150;
        int barH = 18;
        int barX = (W - barW) / 2;
        int barY = 8;

        // Background
        g.setColor(new Color(40, 40, 50));
        g.fillRect(barX, barY, barW, barH);

        // Fill (green → yellow → red as sanity drops)
        Color sanityColor;
        if (sanity > 60) {
            sanityColor = new Color(80, 220, 120);
        } else if (sanity > 30) {
            sanityColor = new Color(220, 200, 60);
        } else {
            sanityColor = new Color(220, 60, 60);
        }
        int fillW = (barW * sanity) / 100;
        g.setColor(sanityColor);
        g.fillRect(barX, barY, fillW, barH);

        // Border
        g.setColor(new Color(100, 100, 120));
        g.drawRect(barX, barY, barW, barH);

        // Label — centred beneath the sanity bar
        g.setColor(HUD_TEXT);
        String sanityLabel = "Sanity: " + sanity;
        int labelX = barX + (barW - g.getFontMetrics().stringWidth(sanityLabel)) / 2;
        g.drawString(sanityLabel, labelX, barY + barH + 14);

        // Health (lives) — top right of the HUD bar
        String healthText = "Health: " + game.getHealth().getLives();
        g.setColor(HUD_TEXT);
        int healthX = W - 45 - g.getFontMetrics().stringWidth(healthText);
        g.drawString(healthText, healthX, 32);

        // Maze background
        g.setColor(MAZE_BG);
        g.fillRect(MAZE_OFFSET_X, MAZE_OFFSET_Y, MAZE_PX_W, MAZE_PX_H);

        // Wall tiles (drawn with tree sprite)
        for (int r = 0; r < MAZE_ROWS; r++) {
            for (int c = 0; c < MAZE_COLS; c++) {
                if (wall[r][c]) {
                    // Skip tree sprites on H tiles (home gate array) — the
                    // cabin sprite is drawn over them and no trees should
                    // show underneath.
                    if (isHomeGateTile(c, r)) continue;
                    Sprites.drawTree(
                        g,
                        MAZE_OFFSET_X + c * MAZE_SIZE,
                        MAZE_OFFSET_Y + r * MAZE_SIZE,
                        MAZE_SIZE
                    );
                }
            }
        }

        // Fire tiles (animated; drawn after walls, before light overlays)
        for (int i = 0; i < fireCount; i++) {
            Sprites.drawFire(
                g,
                MAZE_OFFSET_X + fireCols[i] * MAZE_SIZE,
                MAZE_OFFSET_Y + fireRows[i] * MAZE_SIZE,
                MAZE_SIZE
            );
        }

        // Lanterns (drawn before entities so player/enemies appear on top)
        for (int i = 0; i < lanternCount; i++) {
            Sprites.drawLantern(
                g,
                MAZE_OFFSET_X + lanternCols[i] * MAZE_SIZE,
                MAZE_OFFSET_Y + lanternRows[i] * MAZE_SIZE,
                MAZE_SIZE
            );
        }

        // Wanderers
        for (Wanderer w : wanderers) {
            Sprites.drawWanderer(
                g,
                MAZE_OFFSET_X + w.getCol() * MAZE_SIZE,
                MAZE_OFFSET_Y + w.getRow() * MAZE_SIZE,
                MAZE_SIZE,
                w.getFacing()
            );
        }

        // Wolves (not present on all levels)
        if (wolves != null) {
            for (Wolf w : wolves) {
                Sprites.drawWolf(
                    g,
                    MAZE_OFFSET_X + w.getCol() * MAZE_SIZE,
                    MAZE_OFFSET_Y + w.getRow() * MAZE_SIZE,
                    MAZE_SIZE,
                    w.getFacing(),
                    w.isWalking()
                );
            }
        }

        // Regular gateway: invisible once the key is collected (the tile
        // still exists and can be passed through). While locked, draw the
        // level's gate sprite: level 1 uses gate.png, level 2 uses gate2.png.
        if (!keyCollected) {
            for (int i = 0; i < gatewayCount; i++) {
                int gx = MAZE_OFFSET_X + gatewayCols[i] * MAZE_SIZE;
                int gy = MAZE_OFFSET_Y + gatewayRows[i] * MAZE_SIZE;
                if (currentLevel == 2) {
                    Sprites.drawGate2(g, gx, gy, MAZE_SIZE);
                } else {
                    Sprites.drawGate(g, gx, gy, MAZE_SIZE);
                }
            }
        }

        // --- Level 1: Secret V Gate (gate3.png) ---
        // Drawn while locked; disappears once the player has read Sign1 in
        // Level 3 and the text display has expired.
        if (currentLevel == 1 && !gate3Unlocked) {
            Sprites.drawGate3(
                g,
                MAZE_OFFSET_X + gate3Col * MAZE_SIZE,
                MAZE_OFFSET_Y + gate3Row * MAZE_SIZE,
                MAZE_SIZE
            );
        }

        // --- Level 3: Vanishing Gate ---
        // Drawn with gate.png while the level key is not collected.
        // Once the key is collected, it vanishes completely.
        if (vanishGateActive && !keyCollected) {
            int gx = MAZE_OFFSET_X + vanishGateCol * MAZE_SIZE;
            int gy = MAZE_OFFSET_Y + vanishGateRow * MAZE_SIZE;
            Sprites.drawGate(g, gx, gy, MAZE_SIZE);
        }


        // Return gateways ('X' tiles): stepping on one sends the player
        // back to the previous level, above the matching gateway.
        if (returnCount > 0) {
            g.setColor(RETURN_GATEWAY);
            for (int i = 0; i < returnCount; i++) {
                g.fillRect(
                    MAZE_OFFSET_X + returnCols[i] * MAZE_SIZE,
                    MAZE_OFFSET_Y + returnRows[i] * MAZE_SIZE,
                    MAZE_SIZE,
                    MAZE_SIZE
                );
            }
        }

        // Player (drawn after return gateways so the player
        // is visible when positioned on an X tile).
        // Blinks while inside the invincibility window.
        boolean blinkOff = game.getHealth().isInvincible()
                && (System.currentTimeMillis() / 150) % 2 == 1;
        if (!blinkOff) {
            Sprites.drawPlayer(
                g,
                MAZE_OFFSET_X + player.getCol() * MAZE_SIZE,
                MAZE_OFFSET_Y + player.getRow() * MAZE_SIZE,
                MAZE_SIZE,
                player.getFacing(),
                !player.canMove()
            );
        }

        // Level key (drawn only while uncollected)
        if (!keyCollected) {
            Sprites.drawKey(
                g,
                MAZE_OFFSET_X + keyCol * MAZE_SIZE,
                MAZE_OFFSET_Y + keyRow * MAZE_SIZE,
                MAZE_SIZE
            );
        }

        // --- Level 3: Home Key (drawn only while uncollected) ---
        if (homeGateActive && !homeKeyCollected) {
            Sprites.drawRustedKey(
                g,
                MAZE_OFFSET_X + homeKeyCol * MAZE_SIZE,
                MAZE_OFFSET_Y + homeKeyRow * MAZE_SIZE,
                MAZE_SIZE
            );
        }

        // Note (drawn only while uncollected AND its prerequisites are met;
        // hidden entirely when it cannot yet be collected on this level).
        // On level 3 the note is drawn slightly higher so it peeks above
        // the cabin sprite which is drawn on top of it later.
        if (!noteCollected[currentLevel] && isNoteAvailable(currentLevel)) {
            int noteYOffset = (currentLevel == 3) ? -MAZE_SIZE / 4 : 0;
            Sprites.drawNote(
                g,
                MAZE_OFFSET_X + noteCol * MAZE_SIZE,
                MAZE_OFFSET_Y + noteRow * MAZE_SIZE + noteYOffset,
                MAZE_SIZE
            );
        }

        // --- Level 3: Signs (drawn with their respective sprites) ---
        if (signsActive) {
            int s1x = MAZE_OFFSET_X + sign1Col * MAZE_SIZE;
            int s1y = MAZE_OFFSET_Y + sign1Row * MAZE_SIZE;
            Sprites.drawSign1(g, s1x, s1y, MAZE_SIZE);

            int s2x = MAZE_OFFSET_X + sign2Col * MAZE_SIZE;
            int s2y = MAZE_OFFSET_Y + sign2Row * MAZE_SIZE;
            Sprites.drawSign2(g, s2x, s2y, MAZE_SIZE);
        }

        // --- Level 3: Home Gate Array (cabin sprite) ---
        // Drawn after the player and note so it appears on top of both.
        // Anchored at the bottom-middle of the gateway, extending upward
        // over the walls behind it. All H tiles still block movement.
        if (homeGateActive) {
            BufferedImage cabinImg = Sprites.getCabin();
            if (cabinImg != null) {
                int cabinW = cabinImg.getWidth();
                int cabinH = cabinImg.getHeight();
                int centerX = MAZE_OFFSET_X + homeGateWinCol * MAZE_SIZE + MAZE_SIZE / 2;
                int bottomY = MAZE_OFFSET_Y + (homeGateWinRow + 1) * MAZE_SIZE;
                Sprites.drawCabin(g,
                    (int)(centerX - cabinW / 2),
                    bottomY - cabinH,
                    cabinW, cabinH);
            }
        }

        // --- Light map overlays ---
        // Each tile with a light level of 0-4 gets the corresponding
        // lightMap/N.png transparency drawn over it. Level 5 = fully
        // bright, no overlay. Drawn on top of the maze and entities,
        // but beneath the sign text popup.
        for (int r = 0; r < MAZE_ROWS; r++) {
            for (int c = 0; c < MAZE_COLS; c++) {
                int level = getLightValue(c, r);
                if (level <= 4) {
                    Sprites.drawLightOverlay(
                        g,
                        MAZE_OFFSET_X + c * MAZE_SIZE,
                        MAZE_OFFSET_Y + r * MAZE_SIZE,
                        MAZE_SIZE,
                        level
                    );
                }
            }
        }

        // Lanterns (drawn after the light overlays so they remain fully lit,
        // but skipped on tiles occupied by the player or enemies so entities
        // appear on top)
        for (int i = 0; i < lanternCount; i++) {
            int lc = lanternCols[i];
            int lr = lanternRows[i];

            // Skip if player is on this tile
            if (lc == player.getCol() && lr == player.getRow()) continue;

            // Skip if a wanderer is on this tile
            boolean occupied = false;
            for (Wanderer w : wanderers) {
                if (lc == w.getCol() && lr == w.getRow()) {
                    occupied = true;
                    break;
                }
            }
            if (occupied) continue;

            // Skip if a wolf is on this tile
            if (wolves != null) {
                for (Wolf w : wolves) {
                    if (lc == w.getCol() && lr == w.getRow()) {
                        occupied = true;
                        break;
                    }
                }
                if (occupied) continue;
            }

            Sprites.drawLantern(
                g,
                MAZE_OFFSET_X + lc * MAZE_SIZE,
                MAZE_OFFSET_Y + lr * MAZE_SIZE,
                MAZE_SIZE
            );
        }

        // --- Sign text overlay (drawn on top of everything when active) ---
        if (signTextActive) {
            g.setFont(signFont);
            java.awt.FontMetrics fm = g.getFontMetrics();
            String[] lines = signText.split("\n", -1);

            int boxW = 0;
            for (String line : lines) {
                int lw = fm.stringWidth(line);
                if (lw > boxW) boxW = lw;
            }
            boxW += 30;
            int boxH = lines.length * (fm.getHeight() + 4) + 20;

            int boxX = (W - boxW) / 2;
            int boxY = (H - boxH) / 2;

            // Semi-transparent background
            g.setColor(SIGN_TEXT_BG);
            g.fillRoundRect(boxX, boxY, boxW, boxH, 12, 12);

            // Border
            g.setColor(SIGN_TEXT);
            g.drawRoundRect(boxX, boxY, boxW, boxH, 12, 12);

            // Text lines
            int textY = boxY + 18 + fm.getAscent();
            g.setColor(SIGN_TEXT);
            for (String line : lines) {
                int tx = boxX + (boxW - fm.stringWidth(line)) / 2;
                g.drawString(line, tx, textY);
                textY += fm.getHeight() + 4;
            }
        }
    }

    // -----------------------------------------------------------------------
    // Game Over
    // -----------------------------------------------------------------------
    private void drawGameOver(Graphics g) {
        drawCentredTitle(g, "GAME OVER", 260, titleFont, new Color(220, 60, 60));

        String reason = game.getGameOverReason();
        String subtitle;
        if (reason != null && !reason.isEmpty()) {
            subtitle = reason;
        } else {
            subtitle = "The darkness consumed you.";
        }
        drawCentredSubtitle(g, subtitle, 330, hudFont, HUD_TEXT);
    }

    // -----------------------------------------------------------------------
    // Win
    // -----------------------------------------------------------------------
    private void drawWin(Graphics g) {
        drawCentredTitle(g, "YOU WON!", 260, titleFont, new Color(80, 220, 120));
        drawCentredSubtitle(g, "You went home..?", 330, hudFont, HUD_TEXT);
        winSeen = true;
    }

    // -----------------------------------------------------------------------
    // Win 2 (second ending — "You escaped Evernight.")
    // -----------------------------------------------------------------------
    private void drawWin2(Graphics g) {
        drawCentredTitle(g, "YOU WON!", 260, titleFont, new Color(80, 220, 120));
        drawCentredSubtitle(g, "You went back home.", 330, hudFont, HUD_TEXT);
        winSeen = true;
    }

    // -----------------------------------------------------------------------
    // Notes
    // -----------------------------------------------------------------------
    private void drawNotes(Graphics g) {
        drawCentredTitle(g, "NOTES", 80, titleFont, Color.WHITE);

        g.setFont(new Font("SansSerif", Font.PLAIN, 20));
        int y = 180;
        boolean anyCollected = false;

        for (int i = 1; i <= 3; i++) {
            if (!noteCollected[i]) continue; // skip uncollected notes
            anyCollected = true;

            g.setColor(new Color(220, 210, 180));
            g.drawString("Note " + i + ":", 100, y);
            y += 30;

            g.setColor(HUD_TEXT);
            String content = readNoteFile("notes/note" + i + ".txt");
            for (String line : content.split("\n", -1)) {
                g.drawString(line, 130, y);
                y += 28;
            }
            y += 27; // spacing between notes
        }

        // Secret 4th note: appears only after note 3 is collected AND the
        // win screen has been seen AFTER that collection.
        if (winSeen && noteCollected[1] && noteCollected[2] && noteCollected[3]) {
            anyCollected = true;
            g.setColor(new Color(220, 210, 180));
            g.drawString("Note 4:", 100, y);
            y += 30;

            g.setColor(HUD_TEXT);
            String[] lines = {
                "The traveler, or now \"Lost Wanderer\", rested. They called the cabin \"Home.\""
            };
            for (String line : lines) {
                g.drawString(line, 130, y);
                y += 28;
            }
        }

        if (!anyCollected) {
            g.setColor(HUD_TEXT);
            g.drawString("No notes collected yet.", 100, y);
        }
    }

    /** Reads a note text file, returning a fallback message on failure. */
    private String readNoteFile(String path) {
        try (java.io.BufferedReader reader =
                 new java.io.BufferedReader(new java.io.FileReader(path))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(line);
            }
            return sb.toString();
        } catch (java.io.IOException ex) {
            return "(Note not found)";
        }
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /** Returns the current level (1\u20133). */
    private int getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Returns the light level (0-5) for the given tile on the current level.
     * Dispatches to the level's LightMap class: 5 = fully bright (no overlay),
     * 0-4 = draw the corresponding lightMap/N.png overlay.
     */
    public int getLightValue(int col, int row) {
        switch (currentLevel) {
            case 1:  return Level1LightMap.getLight(col, row);
            case 2:  return Level2LightMap.getLight(col, row);
            case 3:  return Level3LightMap.getLight(col, row);
            default: return 5;
        }
    }

    // -----------------------------------------------------------------------
    // Sanity tick
    // -----------------------------------------------------------------------

    /**
     * Ticks the player's sanity based on the light level at the player's
     * current position. Called every 500 ms from Game.update().
     *
     * Light level → sanity delta per tick:
     *   5 → +8, 4 → +5, 3 → +2, 2 → -4, 1 → -7, 0 → -10
     *
     * If sanity drops to 0 the game over screen is shown with the message
     * "The darkness consumed you".
     */
    public void tickSanity() {
        int light = getLightValue(player.getCol(), player.getRow());
        int delta;
        switch (light) {
            case 5:  delta = 10;  break;
            case 4:  delta = 7;  break;
            case 3:  delta = 2;  break;
            case 2:  delta = -2; break;
            case 1:  delta = -5; break;
            case 0:  delta = -7; break;
            default: delta = 0;   break;
        }
        if (player.adjustSanity(delta)) {
            game.gameOver("The darkness consumed you");
        }
    }

    /**
     * Notes form a collection chain: Note 2 can only be collected after
     * Note 1, and Note 3 can only be collected after both Note 1 and Note 2.
     */
    private boolean isNoteAvailable(int level) {
        switch (level) {
            case 1:
                return true;
            case 2:
                return noteCollected[1];
            case 3:
                return noteCollected[1] && noteCollected[2];
            default:
                return true;
        }
    }

    /**
     * Collects all notes at once (cheat/debug: hold N+M).
     * Marks notes 1 through 3 as collected, regardless of prerequisites.
     */
    public void collectAllNotes() {
        noteCollected[1] = true;
        noteCollected[2] = true;
        noteCollected[3] = true;
        checkAllNotesStar();
        repaint();
    }

    /**
     * Sets the winSeen flag (used by the N+K cheat to unlock the 4th note).
     */
    public void setWinSeen(boolean value) {
        winSeen = value;
    }

    /**
     * Awards the "all notes" star if all three notes are collected.
     */
    private void checkAllNotesStar() {
        if (noteCollected[1] && noteCollected[2] && noteCollected[3]) {
            game.awardAllNotesStar();
        }
    }

    // -----------------------------------------------------------------------
    // Sign interaction
    // -----------------------------------------------------------------------

    /**
     * Called when the player presses E. If the player is standing directly
     * up, down, left, or right of a sign, the sign's text is loaded from
     * its file and displayed on screen for Level3.SIGN_DISPLAY_MS.
     */
    public void interactSign() {
        if (currentLevel != 3 || !signsActive) {
            return;
        }

        int pc = player.getCol();
        int pr = player.getRow();

        // Check if the player is directly adjacent to Sign1
        if (isAdjacentTo(pc, pr, sign1Col, sign1Row)) {
            signText = readNoteFile(Level3.SIGN1_FILE);
            if (signText.equals("(Note not found)")) {
                signText = "(Sign unreadable)";
            }
            signTextActive = true;
            signTextExpiry = System.currentTimeMillis() + Level3.SIGN_DISPLAY_MS;
            lastReadSign = 1;
            repaint();
            return;
        }

        // Check if the player is directly adjacent to Sign2
        if (isAdjacentTo(pc, pr, sign2Col, sign2Row)) {
            signText = readNoteFile(Level3.SIGN2_FILE);
            if (signText.equals("(Note not found)")) {
                signText = "(Sign unreadable)";
            }
            signTextActive = true;
            signTextExpiry = System.currentTimeMillis() + Level3.SIGN_DISPLAY_MS;
            lastReadSign = 2;
            repaint();
            return;
        }
    }

    /**
     * Ticks the sign text display timer. Called once per frame from Game.update().
     * If the display has expired, it deactivates and repaints.
     */
    public void tickSignTimer() {
        if (signTextActive) {
            if (System.currentTimeMillis() >= signTextExpiry) {
                signTextActive = false;
                signText = "";
                // If Sign1 was just read, unlock the V gate in Level 1.
                if (lastReadSign == 1) {
                    gate3Unlocked = true;
                }
                lastReadSign = 0;
                repaint();
            }
        }
    }

    /**
     * Returns true if (c1, r1) is directly up, down, left, or right
     * of (c2, r2). Diagonal positions do NOT count.
     */
    private boolean isAdjacentTo(int c1, int r1, int c2, int r2) {
        int dc = Math.abs(c1 - c2);
        int dr = Math.abs(r1 - r2);
        return (dc == 1 && dr == 0) || (dc == 0 && dr == 1);
    }

    /**
     * Returns true if the given tile is occupied by a sign (blocks movement).
     */
    private boolean isSignTile(int col, int row) {
        if (currentLevel != 3 || !signsActive) {
            return false;
        }
        if (col == sign1Col && row == sign1Row) return true;
        if (col == sign2Col && row == sign2Row) return true;
        return false;
    }

    /**
     * Returns true if the given tile is the vanishing gate (blocks movement
     * while the level key is not collected).
     */
    private boolean isVanishGateTile(int col, int row) {
        if (currentLevel != 3 || !vanishGateActive) {
            return false;
        }
        return col == vanishGateCol && row == vanishGateRow;
    }

    /**
     * Returns true if the given tile is part of the home gate array (H tiles).
     * All H tiles block movement (they are walls).
     */
    private boolean isHomeGateTile(int col, int row) {
        if (currentLevel != 3 || !homeGateActive) {
            return false;
        }
        for (int i = 0; i < homeGateCount; i++) {
            if (col == homeGateCols[i] && row == homeGateRows[i]) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the given tile is a fire tile (blocks player movement).
     */
    private boolean isFireTile(int col, int row) {
        for (int i = 0; i < fireCount; i++) {
            if (col == fireCols[i] && row == fireRows[i]) {
                return true;
            }
        }
        return false;
    }

    // -----------------------------------------------------------------------
    // Player movement
    // -----------------------------------------------------------------------

    /** Moves the placeholder player by (dCol, dRow), stopping at walls. */
    public void movePlayer(int dCol, int dRow) {
        int newCol = player.getCol() + dCol;
        int newRow = player.getRow() + dRow;

        if (newCol < 0 || newCol >= MAZE_COLS || newRow < 0 || newRow >= MAZE_ROWS) {
            return;
        }
        // Level 3: Home Gate Array win condition.
        // The player wins by walking UP onto the middle-bottom H tile
        // from directly south (row+1, same col), while holding the Home key.
        if (homeGateActive && dRow == -1
                && newCol == homeGateWinCol && newRow == homeGateWinRow
                && player.getCol() == homeGateWinCol
                && player.getRow() == homeGateWinRow + 1
                && homeKeyCollected) {
            game.win();
            return;
        }

        if (wall[newRow][newCol]) {
            return;
        }

        // Blocked by a fire tile (player cannot walk through fire).
        if (isFireTile(newCol, newRow)) {
            return;
        }

        // Blocked by the secret V gate while it is still locked.
        if (currentLevel == 1 && !gate3Unlocked && newCol == gate3Col && newRow == gate3Row) {
            return;
        }

        // Blocked by a sign tile (player cannot walk on signs).
        if (isSignTile(newCol, newRow)) {
            return;
        }

        // Blocked by a closed vanishing gate (key not yet collected).
        if (isVanishGateTile(newCol, newRow) && !keyCollected) {
            return;
        }

        // Blocked by a closed regular gateway (key not yet collected).
        if (!keyCollected) {
            for (int i = 0; i < gatewayCount; i++) {
                if (newCol == gatewayCols[i] && newRow == gatewayRows[i]) {
                    return;
                }
            }
        }

        // Check if the player is moving into any wanderer's current tile
        // (handles the "passing through each other" swap case), or into any
        // wolf's current tile. While invincible the player passes straight
        // through; otherwise the hit goes through the game's life system.
        String hitReason = null;
        for (Wanderer w : wanderers) {
            if (newCol == w.getCol() && newRow == w.getRow()) {
                hitReason = "You were caught by a Lost Wanderer.";
                break;
            }
        }
        if (hitReason == null && wolves != null) {
            for (Wolf w : wolves) {
                if (newCol == w.getCol() && newRow == w.getRow()) {
                    hitReason = "You were eaten by a Wolf.";
                    break;
                }
            }
        }

        if (hitReason != null && !game.getHealth().isInvincible()) {
            game.gameOver(hitReason);
            if (game.getScreen() == Game.GAME_OVER) {
                return;
            }
            // Survived the hit: invincibility is now active, so complete the
            // move and pass through the enemy.
        }

        player.move(dCol, dRow);

        // Check if the player stepped on the level key.
        if (!keyCollected && player.getCol() == keyCol && player.getRow() == keyRow) {
            keyCollected = true;
            levelKeyCollected[currentLevel] = true;
        }

        // Check if the player stepped on the home key (level 3 only).
        if (homeGateActive && !homeKeyCollected
                && player.getCol() == homeKeyCol && player.getRow() == homeKeyRow) {
            homeKeyCollected = true;
            levelHomeKeyCollected[currentLevel] = true;
        }

        // Check if the player stepped on the note (enemies never interact with it).
        // Collection persists for the rest of the session, so the note
        // disappears permanently from this level. A note can only be picked
        // up once its prerequisites are met (see isNoteAvailable).
        if (!noteCollected[currentLevel]
                && isNoteAvailable(currentLevel)
                && player.getCol() == noteCol && player.getRow() == noteRow) {
            noteCollected[currentLevel] = true;
            // Reset winSeen so the secret 4th note only appears after a win
            // that occurs AFTER note 3 has been collected.
            if (currentLevel == 3) {
                winSeen = false;
            }
            checkAllNotesStar();
        }

        // Check if the player reached a regular gateway (requires the level key).
        // On level 3, the home gateway replaces the regular gateway,
        // so gatewayCount is 0 and this loop is a no-op.
        if (keyCollected) {
            for (int i = 0; i < gatewayCount; i++) {
                if (player.getCol() == gatewayCols[i] && player.getRow() == gatewayRows[i]) {
                    if (currentLevel < 3) {
                        // Advance to the next level.
                        loadLevel(currentLevel + 1);
                        
                        player.setCol(returnCols[i]);
                        player.setRow(returnRows[i]);

                        repaint();
                        return;
                    } else {
                        // Reached the gateway on level 3: win the game.
                        game.win();
                    }
                    return;
                }
            }
        }

        // Check if the player stepped on a return gateway ('X'): sends the
        // player back to the previous level, positioned right above the
        // matching next-level gateway of that level. The previous level's
        // gateway door stays in whatever state it was left in.
        if (returnCount > 0) {
            for (int i = 0; i < returnCount; i++) {
                if (player.getCol() == returnCols[i] && player.getRow() == returnRows[i]) {
                    loadLevel(currentLevel - 1);
                    player.setCol(gatewayCols[i]);
                    player.setRow(gatewayRows[i]);
                    repaint();
                    return;
                }
            }
        }

        // Check if the player stepped on the unlocked V gate (second ending).
        if (currentLevel == 1 && gate3Unlocked
                && player.getCol() == gate3Col && player.getRow() == gate3Row) {
            game.win2();
            return;
        }

        repaint();
    }

    // -----------------------------------------------------------------------
    // Teleport (debug)
    // -----------------------------------------------------------------------

    /**
     * Teleports the player to the tile currently under the mouse cursor.
     * The teleport is cancelled if the mouse is outside the maze play area,
     * or hovering over a wall, a gateway (forward, vanishing, home, or return),
     * a sign, or an enemy.
     */
    public void teleportToMouse() {
        java.awt.Point p = getMousePosition();
        if (p == null) {
            return;
        }

        int col = (p.x - MAZE_OFFSET_X) / MAZE_SIZE;
        int row = (p.y - MAZE_OFFSET_Y) / MAZE_SIZE;

        // Must be within the grid.
        if (col < 0 || col >= MAZE_COLS || row < 0 || row >= MAZE_ROWS) {
            return;
        }

        // Blocked if a wall.
        if (wall[row][col]) {
            return;
        }

        // Blocked if a fire tile.
        if (isFireTile(col, row)) {
            return;
        }

        // Blocked if a sign tile.
        if (isSignTile(col, row)) {
            return;
        }

        // Blocked if the secret V gate tile and it is still locked.
        if (currentLevel == 1 && !gate3Unlocked && col == gate3Col && row == gate3Row) {
            return;
        }

        // Blocked if the vanishing gate tile and the level key is not collected.
        if (isVanishGateTile(col, row) && !keyCollected) {
            return;
        }

        // Blocked if any forward gateway tile.
        for (int i = 0; i < gatewayCount; i++) {
            if (col == gatewayCols[i] && row == gatewayRows[i]) {
                return;
            }
        }

        // Blocked if any return gateway tile.
        if (returnCount > 0) {
            for (int i = 0; i < returnCount; i++) {
                if (col == returnCols[i] && row == returnRows[i]) {
                    return;
                }
            }
        }

        // Blocked if a wanderer occupies the tile.
        for (Wanderer w : wanderers) {
            if (col == w.getCol() && row == w.getRow()) {
                return;
            }
        }

        // Blocked if a wolf occupies the tile.
        if (wolves != null) {
            for (Wolf w : wolves) {
                if (col == w.getCol() && row == w.getRow()) {
                    return;
                }
            }
        }

        // Perform the teleport.
        player.setCol(col);
        player.setRow(row);

        // Collect the level key if the player lands on it.
        if (!keyCollected && col == keyCol && row == keyRow) {
            keyCollected = true;
            levelKeyCollected[currentLevel] = true;
        }

        // Collect the home key if the player lands on it (level 3 only).
        if (homeGateActive && !homeKeyCollected
                && col == homeKeyCol && row == homeKeyRow) {
            homeKeyCollected = true;
            levelHomeKeyCollected[currentLevel] = true;
        }

        // Collect the note if the player lands on it (when available).
        if (!noteCollected[currentLevel]
                && isNoteAvailable(currentLevel)
                && col == noteCol && row == noteRow) {
            noteCollected[currentLevel] = true;
            if (currentLevel == 3) {
                winSeen = false;
            }
            checkAllNotesStar();
        }

        // Trigger regular gateway if the player lands on it.
        if (keyCollected) {
            for (int i = 0; i < gatewayCount; i++) {
                if (col == gatewayCols[i] && row == gatewayRows[i]) {
                    if (currentLevel < 3) {
                        loadLevel(currentLevel + 1);
                        resetPlayer();
                    } else {
                        game.win();
                    }
                    return;
                }
            }
        }

        repaint();
    }

    // -----------------------------------------------------------------------
    // Reset methods
    // -----------------------------------------------------------------------

    /** Places the player at the level's designated start position. */
    public void resetPlayer() {
        player.setCol(playerStartCol);
        player.setRow(playerStartRow);
    }

    /** Places all wanderers at their level start positions, facing right. */
    public void resetWanderer() {
        for (int i = 0; i < wanderers.length; i++) {
            wanderers[i].setCol(wandererStartCols[i]);
            wanderers[i].setRow(wandererStartRows[i]);
            wanderers[i].setDir(1, 0);
            wanderers[i].setMoveCooldown(0);
        }
    }

    /** Places all wolves at their level start positions (no-op if level has no wolves). */
    public void resetWolves() {
        if (wolves != null) {
            for (int i = 0; i < wolves.length; i++) {
                wolves[i].setCol(wolfStartCols[i]);
                wolves[i].setRow(wolfStartRows[i]);
                wolves[i].setMoveCooldown(0);
                wolves[i].setWalking(false);
                wolves[i].setLastMoveWander(false);
            }
        }
    }

    // -----------------------------------------------------------------------
    // Wolf AI
    // -----------------------------------------------------------------------

    /**
     * Advances the wolf at the given index one tile per tick.
     * The wolf chases the player (diagonals only if the wolf allows them)
     * only if the player is within the wolf's detection radius AND has a
     * clear line of sight. When not chasing, the wolf occasionally wanders
     * onto a nearby unoccupied tile.
     * If the wolf lands on the player's tile, the game ends.
     */
    public void tickWolf(int index) {
        if (wolves == null || index >= wolves.length) return;
        Wolf wolf = wolves[index];
        int dx = player.getCol() - wolf.getCol();
        int dy = player.getRow() - wolf.getRow();

        boolean chasing = Math.abs(dx) + Math.abs(dy) <= wolf.getDetectRadius()
                      && hasLineOfSight(wolf.getCol(), wolf.getRow(), player.getCol(), player.getRow());

        int beforeCol = wolf.getCol();
        int beforeRow = wolf.getRow();
        wolf.setLastMoveWander(false);

        if (chasing) {
            moveWolfTowardPlayer(index, dx, dy);
        } else {
            // Occasionally wander onto a nearby unoccupied tile.
            if (Math.random() < Wolf.WANDER_CHANCE) {
                wolf.setLastMoveWander(true);
                wanderWolf(index);
            }
        }

        // Track whether the wolf actually moved this tick (for the walking sprite).
        wolf.setWalking(wolf.getCol() != beforeCol || wolf.getRow() != beforeRow);

        if (wolf.getCol() == player.getCol() && wolf.getRow() == player.getRow()
                && !game.getHealth().isInvincible()) {
            game.gameOver("You were eaten by a Wolf.");
        }
    }

    /**
     * Moves the wolf at the given index one tile toward the player,
     * preferring a diagonal step (when this wolf allows diagonals) if the
     * player is offset on both axes. Falls back to single-axis steps when
     * the diagonal is blocked: first the axis with the larger remaining
     * distance, then the other.
     */
    private void moveWolfTowardPlayer(int index, int dx, int dy) {
        Wolf wolf = wolves[index];
        int signX = (dx > 0) ? 1 : (dx < 0) ? -1 : 0;
        int signY = (dy > 0) ? 1 : (dy < 0) ? -1 : 0;

        // Try a diagonal step when both axes have remaining distance
        // and this wolf is allowed to move diagonally.
        if (wolf.allowsDiagonals() && signX != 0 && signY != 0
                && !isBlockedForWolf(index, wolf.getCol() + signX, wolf.getRow() + signY)) {
            wolf.move(signX, signY);
            return;
        }

        // Main axis = the one with the larger remaining distance.
        int mainX, mainY, altX, altY;
        if (Math.abs(dx) >= Math.abs(dy)) {
            mainX = signX; mainY = 0;
            altX  = 0;     altY  = signY;
        } else {
            mainX = 0;     mainY = signY;
            altX  = signX; altY  = 0;
        }

        if (mainX != 0 || mainY != 0) {
            if (!isBlockedForWolf(index, wolf.getCol() + mainX, wolf.getRow() + mainY)) {
                wolf.move(mainX, mainY);
                return;
            }
        }
        if (altX != 0 || altY != 0) {
            if (!isBlockedForWolf(index, wolf.getCol() + altX, wolf.getRow() + altY)) {
                wolf.move(altX, altY);
                return;
            }
        }
        // All candidate steps blocked: wolf stays in place this tick.
    }

    /**
     * Makes the wolf at the given index take one step to a randomly chosen
     * adjacent tile (diagonals included only if the wolf allows them) that
     * is in bounds, not a wall, and not occupied by another enemy. All open
     * directions are equally likely. Does nothing if no such tile exists.
     */
    private void wanderWolf(int index) {
        Wolf wolf = wolves[index];
        int[] dirsX, dirsY;
        if (wolf.allowsDiagonals()) {
            dirsX = new int[] { -1, 0, 1, -1, 1, -1, 0, 1 };
            dirsY = new int[] { 0, -1, 0, -1, -1, 1, 1, 1 };
        } else {
            // Cardinal directions only.
            dirsX = new int[] { -1, 0, 1, 0 };
            dirsY = new int[] { 0, -1, 0, 1 };
        }

        // While within WANDER_RADIUS of spawn, only allow steps that move
        // further away. Once beyond the radius, all open directions are allowed.
        int distFromSpawn = Math.abs(wolf.getCol() - wolf.getSpawnCol())
                          + Math.abs(wolf.getRow() - wolf.getSpawnRow());
        boolean stillApproachingRadius = distFromSpawn < Wolf.WANDER_RADIUS;

        // Count open candidate directions.
        int candidates = 0;
        for (int i = 0; i < dirsX.length; i++) {
            int nc = wolf.getCol() + dirsX[i];
            int nr = wolf.getRow() + dirsY[i];
            if (isBlockedForWolf(index, nc, nr)) continue;
            if (stillApproachingRadius) {
                int newDist = Math.abs(nc - wolf.getSpawnCol())
                            + Math.abs(nr - wolf.getSpawnRow());
                if (newDist <= distFromSpawn) continue;
            }
            candidates++;
        }
        if (candidates == 0) return;

        // Pick one candidate uniformly at random.
        int pick = (int) (Math.random() * candidates);
        for (int i = 0; i < dirsX.length; i++) {
            int nc = wolf.getCol() + dirsX[i];
            int nr = wolf.getRow() + dirsY[i];
            if (isBlockedForWolf(index, nc, nr)) continue;
            if (stillApproachingRadius) {
                int newDist = Math.abs(nc - wolf.getSpawnCol())
                            + Math.abs(nr - wolf.getSpawnRow());
                if (newDist <= distFromSpawn) continue;
            }
            pick--;
            if (pick < 0) {
                wolf.move(dirsX[i], dirsY[i]);
                return;
            }
        }
    }

    /**
     * True if the tile is out of bounds, a wall, a sign, or occupied by another
     * enemy (wanderer or wolf). The player's tile is walkable; landing on
     * it ends the game. The wolf's own position is not considered.
     */
    private boolean isBlockedForWolf(int index, int col, int row) {
        if (col < 0 || col >= MAZE_COLS || row < 0 || row >= MAZE_ROWS) {
            return true;
        }
        if (wall[row][col]) {
            return true;
        }
        // Signs block wolf movement.
        if (isSignTile(col, row)) {
            return true;
        }
        // Fire blocks wolf movement.
        if (isFireTile(col, row)) {
            return true;
        }
        // Check other wolves (each wolf yields to other wolves' tiles).
        for (int i = 0; i < wolves.length; i++) {
            if (i == index) continue;
            if (col == wolves[i].getCol() && row == wolves[i].getRow()) {
                return true;
            }
        }
        // Check all wanderers (the wolf yields to tiles wanderers hold).
        for (Wanderer w : wanderers) {
            if (col == w.getCol() && row == w.getRow()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if there is a clear tile-to-tile line of sight
     * between (c1,r1) and (c2,r2) using Bresenham's line algorithm.
     * Walls block sight.
     */
    private boolean hasLineOfSight(int c1, int r1, int c2, int r2) {
        int dx = Math.abs(c2 - c1);
        int dy = Math.abs(r2 - r1);
        int sx = (c1 < c2) ? 1 : -1;
        int sy = (r1 < r2) ? 1 : -1;
        int err = dx - dy;

        int c = c1, r = r1;
        while (c != c2 || r != r2) {
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; c += sx; }
            if (e2 < dx)  { err += dx; r += sy; }
            if (c == c2 && r == r2) break; // reached target, stop before checking it
            if (wall[r][c]) return false;
        }
        return true;
    }

    // -----------------------------------------------------------------------
    // Wanderer AI
    // -----------------------------------------------------------------------

    /**
     * Advances all wanderers one tile in their current heading.
     * If the next tile is out of bounds, a wall, a sign, or occupied by another
     * enemy, the wanderer reverses direction and stays in place.
     * If any wanderer lands on the player's tile, the game ends.
     */
    public void tickWanderer() {
        for (int wi = 0; wi < wanderers.length; wi++) {
            Wanderer w = wanderers[wi];
            if (!w.canMove()) continue;

            int newCol = w.getCol() + w.getDirX();
            int newRow = w.getRow() + w.getDirY();

            boolean blocked = newCol < 0
                            || newCol >= MAZE_COLS
                            || newRow < 0
                            || newRow >= MAZE_ROWS
                            || wall[newRow][newCol];

            // Signs block wanderer movement.
            if (!blocked && isSignTile(newCol, newRow)) {
                blocked = true;
            }

            // Fire blocks wanderer movement.
            if (!blocked && isFireTile(newCol, newRow)) {
                blocked = true;
            }

            // Check other wanderers (each wanderer yields to others' tiles).
            if (!blocked) {
                for (int other = 0; other < wanderers.length; other++) {
                    if (other == wi) continue;
                    if (newCol == wanderers[other].getCol() && newRow == wanderers[other].getRow()) {
                        blocked = true;
                        break;
                    }
                }
            }

            // Check all wolves (the wanderer yields to tiles wolves hold).
            if (!blocked && wolves != null) {
                for (Wolf wolf : wolves) {
                    if (newCol == wolf.getCol() && newRow == wolf.getRow()) {
                        blocked = true;
                        break;
                    }
                }
            }

            if (blocked) {
                w.reverseDirection();
            } else {
                w.move(w.getDirX(), w.getDirY());

                // Check for collision with the player.
                if (w.getCol() == player.getCol() && w.getRow() == player.getRow()
                        && !game.getHealth().isInvincible()) {
                    game.gameOver("You were caught by a Lost Wanderer.");
                    return;
                }
            }
            w.startCooldown();
        }
    }

    // -----------------------------------------------------------------------
    // Level loading
    // -----------------------------------------------------------------------

    /**
     * Builds the wall grid and all entity positions for a given level.
     */
    public void loadLevel(int level) {
        currentLevel = level;
        if (level > maxLevelReached) {
            maxLevelReached = level;
        }

        // Deactivate level 3 specific elements by default.
        vanishGateActive = false;
        homeGateActive = false;
        signsActive = false;
        homeKeyCollected = levelHomeKeyCollected[level];
        signTextActive = false;
        signText = "";
        lastReadSign = 0;

        if (level == 1) {
            // Level 1 uses the hardcoded layout from Level1.
            wall = Level1.WALL;
            playerStartCol = Level1.PLAYER_COL;
            playerStartRow = Level1.PLAYER_ROW;
            player.setCol(Level1.PLAYER_COL);
            player.setRow(Level1.PLAYER_ROW);

            // Set up wanderers from Level1 data.
            int wc = Level1.WANDERER_COUNT;
            wanderers = new Wanderer[wc];
            wandererStartCols = new int[wc];
            wandererStartRows = new int[wc];
            for (int i = 0; i < wc; i++) {
                wandererStartCols[i] = Level1.WANDERER_COLS[i];
                wandererStartRows[i] = Level1.WANDERER_ROWS[i];
                wanderers[i] = new Wanderer(Level1.WANDERER_COLS[i], Level1.WANDERER_ROWS[i]);
            }

            // Level 1 has no wolves.
            wolves = null;
            wolfStartCols = null;
            wolfStartRows = null;

            gatewayCount = Level1.GATEWAY_COUNT;
            gatewayCols = Level1.GATEWAY_COLS;
            gatewayRows = Level1.GATEWAY_ROWS;
            keyCol = Level1.KEY_COL;
            keyRow = Level1.KEY_ROW;
            keyCollected = levelKeyCollected[level];
            returnCount = 0;
            returnCols = null;
            returnRows = null;
            noteCol = Level1.NOTE_COL;
            noteRow = Level1.NOTE_ROW;

            fireCount = Level1.FIRE_COUNT;
            fireCols = Level1.FIRE_COLS;
            fireRows = Level1.FIRE_ROWS;

            lanternCount = Level1.LANTERN_COUNT;
            lanternCols = Level1.LANTERN_COLS;
            lanternRows = Level1.LANTERN_ROWS;

            // Secret V gate position (uses gate3.png sprite).
            gate3Col = Level1.GATE3_COL;
            gate3Row = Level1.GATE3_ROW;

        } else if (level == 2) {
            // Level 2 uses the hardcoded layout from Level2.
            wall = Level2.WALL;
            playerStartCol = Level2.PLAYER_COL;
            playerStartRow = Level2.PLAYER_ROW;
            player.setCol(Level2.PLAYER_COL);
            player.setRow(Level2.PLAYER_ROW);

            // Set up wanderers from Level2 data.
            int wc = Level2.WANDERER_COUNT;
            wanderers = new Wanderer[wc];
            wandererStartCols = new int[wc];
            wandererStartRows = new int[wc];
            for (int i = 0; i < wc; i++) {
                wandererStartCols[i] = Level2.WANDERER_COLS[i];
                wandererStartRows[i] = Level2.WANDERER_ROWS[i];
                wanderers[i] = new Wanderer(Level2.WANDERER_COLS[i], Level2.WANDERER_ROWS[i]);
            }

            // Set up wolves from Level2 data.
            int ow = Level2.WOLF_COUNT;
            wolves = new Wolf[ow];
            wolfStartCols = new int[ow];
            wolfStartRows = new int[ow];
            for (int i = 0; i < ow; i++) {
                wolfStartCols[i] = Level2.WOLF_COLS[i];
                wolfStartRows[i] = Level2.WOLF_ROWS[i];
                wolves[i] = new Wolf(Level2.WOLF_COLS[i], Level2.WOLF_ROWS[i]);
            }

            gatewayCount = Level2.GATEWAY_COUNT;
            gatewayCols = Level2.GATEWAY_COLS;
            gatewayRows = Level2.GATEWAY_ROWS;
            returnCount = Level2.RETURN_COUNT;
            returnCols = Level2.RETURN_COLS;
            returnRows = Level2.RETURN_ROWS;
            keyCol = Level2.KEY_COL;
            keyRow = Level2.KEY_ROW;
            keyCollected = levelKeyCollected[level];
            noteCol = Level2.NOTE_COL;
            noteRow = Level2.NOTE_ROW;

            fireCount = Level2.FIRE_COUNT;
            fireCols = Level2.FIRE_COLS;
            fireRows = Level2.FIRE_ROWS;

            lanternCount = Level2.LANTERN_COUNT;
            lanternCols = Level2.LANTERN_COLS;
            lanternRows = Level2.LANTERN_ROWS;

        } else {
            // Level 3 uses the hardcoded layout from Level3.
            wall = Level3.WALL;
            playerStartCol = Level3.PLAYER_COL;
            playerStartRow = Level3.PLAYER_ROW;
            player.setCol(Level3.PLAYER_COL);
            player.setRow(Level3.PLAYER_ROW);

            // Set up wanderers from Level3 data.
            int wc = Level3.WANDERER_COUNT;
            wanderers = new Wanderer[wc];
            wandererStartCols = new int[wc];
            wandererStartRows = new int[wc];
            for (int i = 0; i < wc; i++) {
                wandererStartCols[i] = Level3.WANDERER_COLS[i];
                wandererStartRows[i] = Level3.WANDERER_ROWS[i];
                wanderers[i] = new Wanderer(Level3.WANDERER_COLS[i], Level3.WANDERER_ROWS[i]);
            }

            // Set up wolves from Level3 data.
            int ow = Level3.WOLF_COUNT;
            wolves = new Wolf[ow];
            wolfStartCols = new int[ow];
            wolfStartRows = new int[ow];
            for (int i = 0; i < ow; i++) {
                wolfStartCols[i] = Level3.WOLF_COLS[i];
                wolfStartRows[i] = Level3.WOLF_ROWS[i];
                wolves[i] = new Wolf(Level3.WOLF_COLS[i], Level3.WOLF_ROWS[i]);
                // Level 3 wolves: no diagonal movement, detect radius +2 tiles.
                wolves[i].setAllowsDiagonals(Level3.WOLF_DIAGONAL);
                wolves[i].setDetectRadius(Level3.WOLF_DETECT_RADIUS);
            }

            // No regular gateway on level 3 — the Home gate array replaces it.
            gatewayCount = 0;
            gatewayCols = new int[0];
            gatewayRows = new int[0];

            keyCol = Level3.KEY_COL;
            keyRow = Level3.KEY_ROW;
            keyCollected = levelKeyCollected[level];
            returnCount = Level3.RETURN_COUNT;
            returnCols = Level3.RETURN_COLS;
            returnRows = Level3.RETURN_ROWS;
            noteCol = Level3.NOTE_COL;
            noteRow = Level3.NOTE_ROW;

            // --- Level 3: Vanishing Gate ---
            vanishGateActive = true;
            vanishGateCol = Level3.VANISHING_GATE_COL;
            vanishGateRow = Level3.VANISHING_GATE_ROW;

            // --- Level 3: Home Gate Array ---
            homeGateActive = true;
            homeGateCount = Level3.HOME_GATE_COUNT;
            homeGateCols = Level3.HOME_GATE_COLS;
            homeGateRows = Level3.HOME_GATE_ROWS;
            homeGateWinCol = Level3.HOME_GATE_WIN_COL;
            homeGateWinRow = Level3.HOME_GATE_WIN_ROW;

            // --- Level 3: Home Key ---
            homeKeyCol = Level3.HOME_KEY_COL;
            homeKeyRow = Level3.HOME_KEY_ROW;
            homeKeyCollected = levelHomeKeyCollected[level];

            // --- Level 3: Signs ---
            signsActive = true;
            sign1Col = Level3.SIGN1_COL;
            sign1Row = Level3.SIGN1_ROW;
            sign2Col = Level3.SIGN2_COL;
            sign2Row = Level3.SIGN2_ROW;

            // --- Fire tiles ---
            fireCount = Level3.FIRE_COUNT;
            fireCols = Level3.FIRE_COLS;
            fireRows = Level3.FIRE_ROWS;

            // --- Lantern tiles ---
            lanternCount = Level3.LANTERN_COUNT;
            lanternCols = Level3.LANTERN_COLS;
            lanternRows = Level3.LANTERN_ROWS;
        }
    }

    // -----------------------------------------------------------------------
    // Reset and skip
    // -----------------------------------------------------------------------

    /**
     * Resets the game back to the furthest level reached this session,
     * with that level's entities at their starting positions. Going back
     * via a return gateway and resetting re-enters the later level, not
     * the previous one. Resetting re-locks the furthest level's gateway
     * door; other levels' doors keep their current state. Per-level note
     * collection state is preserved across resets.
     */
    public void resetLevel() {
        // Resetting re-locks all doors (per requirement: doors only lock
        // again on death, reset, or quit/reopen).
        levelKeyCollected = new boolean[4];
        levelHomeKeyCollected = new boolean[4];
        gate3Unlocked = false;
        lastReadSign = 0;
        loadLevel(maxLevelReached);
        resetPlayer();
        resetWanderer();
        resetWolves();
        signTextActive = false;
        signText = "";
        repaint();
    }

    /**
     * Clears all persistent session state (per-level key collections and
     * the furthest level reached). Called when starting a brand new game.
     */
    public void resetSession() {
        levelKeyCollected = new boolean[4];
        levelHomeKeyCollected = new boolean[4];
        maxLevelReached = 1;
        player.resetSanity();
        gate3Unlocked = false;
        lastReadSign = 0;
    }

    /**
     * Wipes all progress (cheat/debug: N+J). Clears note collections
     * (including the secret 4th note's winSeen flag), per-level key and
     * home key collections, the furthest level reached, sanity, and
     * sign/gate state, then reloads level 1 with all entities reset.
     */
    public void resetAllProgress() {
        noteCollected = new boolean[4];
        winSeen = false;
        resetSession();
        loadLevel(1);
        resetPlayer();
        resetWanderer();
        resetWolves();
        signTextActive = false;
        signText = "";
        repaint();
        levelKeyCollected = new boolean[4];
        levelHomeKeyCollected = new boolean[4];
        maxLevelReached = 1;
        player.resetSanity();
        gate3Unlocked = false;
        lastReadSign = 0;
    }

    /**
     * Skips the current level. Advances to the next level when available;
     * on level 3 it ends the game with a win.
     */
    public void skipLevel() {
        if (currentLevel < 3) {
            loadLevel(currentLevel + 1);
            resetPlayer();
            resetWanderer();
            resetWolves();
            repaint();
        } else {
            game.win();
        }
    }

    /**
     * Goes to the previous level. On level 1, returns to the main menu.
     * On level 2, loads level 1. On level 3, loads level 2.
     */
    public void previousLevel() {
        if (currentLevel <= 1) {
            game.backToMenu();
        } else {
            loadLevel(currentLevel - 1);
            resetPlayer();
            resetWanderer();
            resetWolves();
            repaint();
        }
    }

    // -----------------------------------------------------------------------
    // Drawing helpers
    // -----------------------------------------------------------------------

    private void drawCentredTitle(Graphics g, String text, int y, Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        int x = (W - g.getFontMetrics().stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    private void drawCentredSubtitle(Graphics g, String text, int y, Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        int x = (W - g.getFontMetrics().stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }
}
