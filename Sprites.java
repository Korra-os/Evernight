import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/*
 * Sprites.java
 *
 * Central sprite loader and drawer for Evernight.
 * All sprites are loaded once and cached for efficient repeated drawing.
 *
 * @author Troy Cole, qwen3
 * @version 12/12/2026
 */

public class Sprites {

    private static final String TREE_PATH = "sprites/tree.png";
    private static final String GATE_PATH = "sprites/gate.png";
    private static final String GATE2_PATH = "sprites/gate2.png";
    private static final String GATE3_PATH = "sprites/gate3.png";
    private static final String SIGN1_PATH = "sprites/sign1.png";
    private static final String SIGN2_PATH = "sprites/sign2.png";
    private static final String FIRE_PATH = "sprites/fireAnimated.png";
    private static final String LANTERN_PATH = "sprites/lantern.png";
    private static final String WOLF_L_PATH = "sprites/wolfL.png";
    private static final String WOLF_R_PATH = "sprites/wolfR.png";
    private static final String WOLF_L2_PATH = "sprites/wolfL2.png";
    private static final String WOLF_R2_PATH = "sprites/wolfR2.png";
    private static final String WANDERER_L_PATH = "sprites/wanderL.png";
    private static final String WANDERER_R_PATH = "sprites/wanderR.png";
    private static final String NOTE_PATH = "sprites/note.png";
    private static final String LOST_L_PATH = "sprites/lostL.png";
    private static final String LOST_R_PATH = "sprites/lostR.png";
    private static final String CABIN_PATH = "sprites/cabin.png";
    private static final String KEY_PATH = "sprites/key.png";
    private static final String RUSTED_KEY_PATH = "sprites/rustedKey.png";
    private static final String STAR_PATH = "sprites/star.png";

    /** Size of each animation frame in the fire sprite sheet (pixels). */
    private static final int FIRE_FRAME = 32;

    /** Number of animation frames for the fire block (loops 0..4 then repeats). */
    private static final int FIRE_FRAME_COUNT = 5;

    /** Milliseconds to display each fire frame before advancing (animation speed). */
    private static final long FIRE_FRAME_MS = 1000;

    /** Base path for light overlay images (lightMap/0.png through lightMap/4.png). */
    private static final String LIGHT_MAP_DIR = "lightMap/";

    /** Cached tree sprite image. */
    private static BufferedImage tree;

    /** Cached gate sprite image. */
    private static BufferedImage gate;

    /** Cached gate2 sprite image (used for level 2 gateway). */
    private static BufferedImage gate2;

    /** Cached gate3 sprite image (used for the level 1 secret V gate). */
    private static BufferedImage gate3;

    /** Cached sign1 sprite image. */
    private static BufferedImage sign1;

    /** Cached sign2 sprite image. */
    private static BufferedImage sign2;

    /** Cached lantern sprite image. */
    private static BufferedImage lantern;

    /** Cached wolf-facing-left sprite image. */
    private static BufferedImage wolfL;

    /** Cached wolf-facing-right sprite image. */
    private static BufferedImage wolfR;

    /** Cached wolf-facing-left walking sprite image. */
    private static BufferedImage wolfL2;

    /** Cached wolf-facing-right walking sprite image. */
    private static BufferedImage wolfR2;

    /** Cached wanderer-facing-left sprite image. */
    private static BufferedImage wandererL;

    /** Cached wanderer-facing-right sprite image. */
    private static BufferedImage wandererR;

    /** Cached light overlay images indexed 0-4 (5 = no overlay). */
    private static BufferedImage[] lightOverlays = new BufferedImage[5];

    /** Pre-cut fire animation frames in display order (0 = top-left, 4 = bottom-left). */
    private static BufferedImage[] fireFrames;

    /** Cached note sprite image. */
    private static BufferedImage note;

    /** Cached cabin sprite image. */
    private static BufferedImage cabin;

    /** Cached key sprite image. */
    private static BufferedImage key;

    /** Cached rusted key sprite image. */
    private static BufferedImage rustedKey;

    /** Cached star sprite image. */
    private static BufferedImage star;

    /** Pre-cut player frames (top = idle, bottom = walking) for left and right. */
    private static BufferedImage lostLIdle;
    private static BufferedImage lostLWalk;
    private static BufferedImage lostRIdle;
    private static BufferedImage lostRWalk;

    /**
     * Loads the tree sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the tree sprite image, or null if loading failed
     */
    public static BufferedImage getTree() {
        if (tree == null) {
            try {
                File file = new File(TREE_PATH);
                tree = ImageIO.read(file);
                if (tree == null) {
                    System.err.println("[Sprites] Failed to load tree sprite: " + TREE_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading tree sprite: " + e.getMessage());
            }
        }
        return tree;
    }

    /**
     * Loads the gate sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the gate sprite image, or null if loading failed
     */
    public static BufferedImage getGate() {
        if (gate == null) {
            try {
                File file = new File(GATE_PATH);
                gate = ImageIO.read(file);
                if (gate == null) {
                    System.err.println("[Sprites] Failed to load gate sprite: " + GATE_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading gate sprite: " + e.getMessage());
            }
        }
        return gate;
    }

    /**
     * Loads the gate2 sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the gate2 sprite image, or null if loading failed
     */
    public static BufferedImage getGate2() {
        if (gate2 == null) {
            try {
                File file = new File(GATE2_PATH);
                gate2 = ImageIO.read(file);
                if (gate2 == null) {
                    System.err.println("[Sprites] Failed to load gate2 sprite: " + GATE2_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading gate2 sprite: " + e.getMessage());
            }
        }
        return gate2;
    }

    /**
     * Draws the tree sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawTree(Graphics g, int x, int y, int size) {
        BufferedImage img = getTree();
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Draws the gate sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawGate(Graphics g, int x, int y, int size) {
        BufferedImage img = getGate();
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Draws the gate2 sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawGate2(Graphics g, int x, int y, int size) {
        BufferedImage img = getGate2();
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Loads the gate3 sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the gate3 sprite image, or null if loading failed
     */
    public static BufferedImage getGate3() {
        if (gate3 == null) {
            try {
                File file = new File(GATE3_PATH);
                gate3 = ImageIO.read(file);
                if (gate3 == null) {
                    System.err.println("[Sprites] Failed to load gate3 sprite: " + GATE3_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading gate3 sprite: " + e.getMessage());
            }
        }
        return gate3;
    }

    /**
     * Draws the gate3 sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawGate3(Graphics g, int x, int y, int size) {
        BufferedImage img = getGate3();
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Loads the sign1 sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the sign1 sprite image, or null if loading failed
     */
    public static BufferedImage getSign1() {
        if (sign1 == null) {
            try {
                File file = new File(SIGN1_PATH);
                sign1 = ImageIO.read(file);
                if (sign1 == null) {
                    System.err.println("[Sprites] Failed to load sign1 sprite: " + SIGN1_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading sign1 sprite: " + e.getMessage());
            }
        }
        return sign1;
    }

    /**
     * Loads the sign2 sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the sign2 sprite image, or null if loading failed
     */
    public static BufferedImage getSign2() {
        if (sign2 == null) {
            try {
                File file = new File(SIGN2_PATH);
                sign2 = ImageIO.read(file);
                if (sign2 == null) {
                    System.err.println("[Sprites] Failed to load sign2 sprite: " + SIGN2_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading sign2 sprite: " + e.getMessage());
            }
        }
        return sign2;
    }

    /**
     * Draws the sign1 sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawSign1(Graphics g, int x, int y, int size) {
        BufferedImage img = getSign1();
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Draws the sign2 sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawSign2(Graphics g, int x, int y, int size) {
        BufferedImage img = getSign2();
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Loads the lantern sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the lantern sprite image, or null if loading failed
     */
    public static BufferedImage getLantern() {
        if (lantern == null) {
            try {
                File file = new File(LANTERN_PATH);
                lantern = ImageIO.read(file);
                if (lantern == null) {
                    System.err.println("[Sprites] Failed to load lantern sprite: " + LANTERN_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading lantern sprite: " + e.getMessage());
            }
        }
        return lantern;
    }

    /**
     * Draws the lantern sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawLantern(Graphics g, int x, int y, int size) {
        BufferedImage img = getLantern();
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Draws the wolf sprite facing the given direction at the specified
     * screen position, scaled to fill a tile of the given size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     * @param facing -1 = left (wolfL.png), 1 = right (wolfR.png)
     * @param walking true if the wolf is moving (uses wolfL2/wolfR2)
     */
    public static void drawWolf(Graphics g, int x, int y, int size, int facing, boolean walking) {
        BufferedImage img;
        if (facing < 0) {
            img = walking ? getWolfL2() : getWolfL();
        } else {
            img = walking ? getWolfR2() : getWolfR();
        }
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Loads the wolf-facing-left sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the wolfL sprite image, or null if loading failed
     */
    private static BufferedImage getWolfL() {
        if (wolfL == null) {
            try {
                File file = new File(WOLF_L_PATH);
                wolfL = ImageIO.read(file);
                if (wolfL == null) {
                    System.err.println("[Sprites] Failed to load wolfL sprite: " + WOLF_L_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading wolfL sprite: " + e.getMessage());
            }
        }
        return wolfL;
    }

    /**
     * Loads the wolf-facing-right sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the wolfR sprite image, or null if loading failed
     */
    private static BufferedImage getWolfR() {
        if (wolfR == null) {
            try {
                File file = new File(WOLF_R_PATH);
                wolfR = ImageIO.read(file);
                if (wolfR == null) {
                    System.err.println("[Sprites] Failed to load wolfR sprite: " + WOLF_R_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading wolfR sprite: " + e.getMessage());
            }
        }
        return wolfR;
    }

    /**
     * Loads the wolf-facing-left walking sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the wolfL2 sprite image, or null if loading failed
     */
    private static BufferedImage getWolfL2() {
        if (wolfL2 == null) {
            try {
                File file = new File(WOLF_L2_PATH);
                wolfL2 = ImageIO.read(file);
                if (wolfL2 == null) {
                    System.err.println("[Sprites] Failed to load wolfL2 sprite: " + WOLF_L2_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading wolfL2 sprite: " + e.getMessage());
            }
        }
        return wolfL2;
    }

    /**
     * Loads the wolf-facing-right walking sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the wolfR2 sprite image, or null if loading failed
     */
    private static BufferedImage getWolfR2() {
        if (wolfR2 == null) {
            try {
                File file = new File(WOLF_R2_PATH);
                wolfR2 = ImageIO.read(file);
                if (wolfR2 == null) {
                    System.err.println("[Sprites] Failed to load wolfR2 sprite: " + WOLF_R2_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading wolfR2 sprite: " + e.getMessage());
            }
        }
        return wolfR2;
    }

    // --- Wanderer ------------------------------------------------------------

    /**
     * Draws the wanderer sprite facing the given direction at the specified
     * screen position, scaled to fill a tile of the given size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     * @param facing -1 = left (wanderL.png), 1 = right (wanderR.png)
     */
    public static void drawWanderer(Graphics g, int x, int y, int size, int facing) {
        BufferedImage img;
        if (facing < 0) {
            img = getWandererL();
        } else {
            img = getWandererR();
        }
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    /**
     * Loads the wanderer-facing-left sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the wanderL sprite image, or null if loading failed
     */
    private static BufferedImage getWandererL() {
        if (wandererL == null) {
            try {
                File file = new File(WANDERER_L_PATH);
                wandererL = ImageIO.read(file);
                if (wandererL == null) {
                    System.err.println("[Sprites] Failed to load wanderL sprite: " + WANDERER_L_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading wanderL sprite: " + e.getMessage());
            }
        }
        return wandererL;
    }

    /**
     * Loads the wanderer-facing-right sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the wanderR sprite image, or null if loading failed
     */
    private static BufferedImage getWandererR() {
        if (wandererR == null) {
            try {
                File file = new File(WANDERER_R_PATH);
                wandererR = ImageIO.read(file);
                if (wandererR == null) {
                    System.err.println("[Sprites] Failed to load wanderR sprite: " + WANDERER_R_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading wanderR sprite: " + e.getMessage());
            }
        }
        return wandererR;
    }

    // --- Fire animation ----------------------------------------------------
    // fireAnimated.png is a 64x96 sheet: a 2x3 grid of 32x32 frames.
    // The 5 frames are used in this display order (loops back to frame 0):
    //   0 = top-left (0,0)      1 = top-right (32,0)
    //   2 = middle-left (0,32)  3 = middle-right (32,32)
    //   4 = bottom-left (0,64)
    // The bottom-right cell (32,64) is unused.

    /**
     * Loads and pre-cuts the fire animation frames.
     * Called once lazily; subsequent calls return the cached frames.
     *
     * @return the pre-cut frame array, or null if loading failed
     */
    private static BufferedImage[] getFireFrames() {
        if (fireFrames == null) {
            try {
                File file = new File(FIRE_PATH);
                BufferedImage sheet = ImageIO.read(file);
                if (sheet == null) {
                    System.err.println("[Sprites] Failed to load fire sprite: " + FIRE_PATH);
                    return null;
                }
                // Source offsets in the sheet, in the specified display order.
                int[] sx = { 0, 32, 0, 32, 0 };
                int[] sy = { 0, 0, 32, 32, 64 };
                fireFrames = new BufferedImage[FIRE_FRAME_COUNT];
                for (int i = 0; i < FIRE_FRAME_COUNT; i++) {
                    fireFrames[i] = sheet.getSubimage(sx[i], sy[i], FIRE_FRAME, FIRE_FRAME);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading fire sprite: " + e.getMessage());
            }
        }
        return fireFrames;
    }

    /**
     * Draws the current fire animation frame at the given screen position,
     * scaled to fill a tile of the specified size. The frame advances on a
     * time basis (one frame every {@link #FIRE_FRAME_MS} ms) and loops after
     * the fifth frame back to the first.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawFire(Graphics g, int x, int y, int size) {
        BufferedImage[] frames = getFireFrames();
        if (frames == null) return;
        int index = (int) (System.currentTimeMillis() / FIRE_FRAME_MS) % FIRE_FRAME_COUNT;
        BufferedImage img = frames[index];
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    // --- Light map overlays ------------------------------------------------
    // lightMap/0.png through lightMap/4.png are semi-transparent darkness
    // overlays. A light level of 5 means no overlay (fully bright).
    // A light level of 0..4 maps to the corresponding numbered PNG.

    /**
     * Loads the light overlay image for the given level (0-4).
     * Called lazily; subsequent calls return the cached image.
     *
     * @param level overlay level 0 (darkest) through 4 (slightly light)
     * @return the overlay image, or null if loading failed
     */
    private static BufferedImage getLightOverlay(int level) {
        if (level < 0 || level > 4) return null;
        if (lightOverlays[level] == null) {
            try {
                File file = new File(LIGHT_MAP_DIR + level + ".png");
                lightOverlays[level] = ImageIO.read(file);
                if (lightOverlays[level] == null) {
                    System.err.println("[Sprites] Failed to load light overlay: " + LIGHT_MAP_DIR + level + ".png");
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading light overlay: " + e.getMessage());
            }
        }
        return lightOverlays[level];
    }

    /**
     * Draws the light overlay for a given light level (0-5) at the
     * specified screen position, scaled to fill a tile.
     * A light level of 5 means fully bright and draws nothing.
     * Levels 0-4 draw the corresponding lightMap/N.png overlay.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     * @param level  the light level for this tile (0-5); 5 = no overlay
     */
    public static void drawLightOverlay(Graphics g, int x, int y, int size, int level) {
        if (level < 0 || level >= 5) return; // level 5 (or out of range) = no overlay
        BufferedImage img = getLightOverlay(level);
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    // --- Note ------------------------------------------------------------

    /**
     * Draws the note sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawNote(Graphics g, int x, int y, int size) {
        if (note == null) {
            try {
                File file = new File(NOTE_PATH);
                note = ImageIO.read(file);
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading note sprite: " + e.getMessage());
            }
        }
        if (note != null) {
            g.drawImage(note, x, y, size, size, null);
        }
    }

    // --- Key ---------------------------------------------------------------

    /**
     * Draws the key sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawKey(Graphics g, int x, int y, int size) {
        if (key == null) {
            try {
                File file = new File(KEY_PATH);
                key = ImageIO.read(file);
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading key sprite: " + e.getMessage());
            }
        }
        if (key != null) {
            g.drawImage(key, x, y, size, size, null);
        }
    }

    /**
     * Draws the rusted key sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawRustedKey(Graphics g, int x, int y, int size) {
        if (rustedKey == null) {
            try {
                File file = new File(RUSTED_KEY_PATH);
                rustedKey = ImageIO.read(file);
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading rustedKey sprite: " + e.getMessage());
            }
        }
        if (rustedKey != null) {
            g.drawImage(rustedKey, x, y, size, size, null);
        }
    }

    // --- Player ------------------------------------------------------------
    // lostL.png and lostR.png are 32x64 sheets.
    // Top 32x32 = idle, Bottom 32x32 = walking.

    /**
     * Draws the player sprite at the given screen position.
     *
     * @param g       the Graphics context
     * @param x       the left pixel position on screen
     * @param y       the top pixel position on screen
     * @param size    the tile size in pixels (width and height)
     * @param facing  1 = right (lostR.png), -1 = left (lostL.png)
     * @param walking true if the player is moving (bottom half of sheet)
     */
    public static void drawPlayer(Graphics g, int x, int y, int size, int facing, boolean walking) {
        BufferedImage img;
        if (facing < 0) {
            img = walking ? getLostLWalk() : getLostLIdle();
        } else {
            img = walking ? getLostRWalk() : getLostRIdle();
        }
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }

    private static BufferedImage getLostLIdle() {
        if (lostLIdle == null) {
            lostLIdle = cutPlayerFrame(LOST_L_PATH, 0);
        }
        return lostLIdle;
    }

    private static BufferedImage getLostLWalk() {
        if (lostLWalk == null) {
            lostLWalk = cutPlayerFrame(LOST_L_PATH, 32);
        }
        return lostLWalk;
    }

    private static BufferedImage getLostRIdle() {
        if (lostRIdle == null) {
            lostRIdle = cutPlayerFrame(LOST_R_PATH, 0);
        }
        return lostRIdle;
    }

    private static BufferedImage getLostRWalk() {
        if (lostRWalk == null) {
            lostRWalk = cutPlayerFrame(LOST_R_PATH, 32);
        }
        return lostRWalk;
    }

    /**
     * Loads a 32x64 player sheet and returns the top (y=0) or bottom (y=32) 32x32 frame.
     */
    private static BufferedImage cutPlayerFrame(String path, int yOffset) {
        try {
            File file = new File(path);
            BufferedImage sheet = ImageIO.read(file);
            if (sheet == null) {
                System.err.println("[Sprites] Failed to load player sprite: " + path);
                return null;
            }
            return sheet.getSubimage(0, yOffset, 32, 32);
        } catch (Exception e) {
            System.err.println("[Sprites] Error loading player sprite: " + e.getMessage());
            return null;
        }
    }

    // --- Cabin ------------------------------------------------------------

    /**
     * Loads the cabin sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the cabin sprite image, or null if loading failed
     */
    public static BufferedImage getCabin() {
        if (cabin == null) {
            try {
                File file = new File(CABIN_PATH);
                cabin = ImageIO.read(file);
                if (cabin == null) {
                    System.err.println("[Sprites] Failed to load cabin sprite: " + CABIN_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading cabin sprite: " + e.getMessage());
            }
        }
        return cabin;
    }

    /**
     * Draws the cabin sprite at the given screen position with the specified
     * width and height. The cabin is taller than a single tile and is meant
     * to overlap walls behind the home gateway.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param width  the width in pixels to draw the cabin
     * @param height the height in pixels to draw the cabin
     */
    public static void drawCabin(Graphics g, int x, int y, int width, int height) {
        BufferedImage img = getCabin();
        if (img != null) {
            g.drawImage(img, x, y, width, height, null);
        }
    }

    // --- Star ------------------------------------------------------------

    /**
     * Loads the star sprite from the sprites folder.
     * Called once lazily; subsequent calls return the cached image.
     *
     * @return the star sprite image, or null if loading failed
     */
    public static BufferedImage getStar() {
        if (star == null) {
            try {
                File file = new File(STAR_PATH);
                star = ImageIO.read(file);
                if (star == null) {
                    System.err.println("[Sprites] Failed to load star sprite: " + STAR_PATH);
                }
            } catch (Exception e) {
                System.err.println("[Sprites] Error loading star sprite: " + e.getMessage());
            }
        }
        return star;
    }

    /**
     * Draws the star sprite at the given screen position, scaled to
     * fill a tile of the specified size.
     *
     * @param g      the Graphics context
     * @param x      the left pixel position on screen
     * @param y      the top pixel position on screen
     * @param size   the tile size in pixels (width and height)
     */
    public static void drawStar(Graphics g, int x, int y, int size) {
        BufferedImage img = getStar();
        if (img != null) {
            g.drawImage(img, x, y, size, size, null);
        }
    }
}
