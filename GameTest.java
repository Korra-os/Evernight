import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

/*
 * GameTest.java
 *
 * Tests Evernight core gameplay and twist mechanics.
 *
 * @author Troy Cole
 * @version 12/12/2026
 */

public class GameTest {

    @Test
    public void damageReducesLives() {
        Health health = new Health();
        health.takeDamage();

        assertEquals(2, health.getLives());
    }

    @Test
    public void invincibilityFrame() {
        Health health = new Health();
        health.takeDamage();
        health.takeDamage();

        assertEquals(2, health.getLives());
        assertTrue(health.isInvincible());
    }

    @Test
    public void sanityDecreases() {
        Player player = new Player(5, 7);
        player.adjustSanity(-20);

        assertEquals(80, player.getSanity());
    }

    @Test
    public void sanityLimit() {
        Player player = new Player(5, 7);
        boolean lost = player.adjustSanity(-150);

        assertEquals(0, player.getSanity());
        assertTrue(lost);
    }

    @Test
    public void lightMapsCorrectBrightness() {
        assertEquals(5, Level1LightMap.getLight(-1, -1));
        assertEquals(5, Level2LightMap.getLight(-1, -1));
        assertEquals(5, Level3LightMap.getLight(-1, -1));

        assertEquals(0.0f, Level1LightMap.toBrightness(0), 0.001f);
        assertEquals(0.4f, Level2LightMap.toBrightness(2), 0.001f);
        assertEquals(1.0f, Level3LightMap.toBrightness(5), 0.001f);
    }

    @Test
    public void wandererMovementUpdates() {
        Wanderer wanderer = new Wanderer(5, 7);
        wanderer.move(-1, 0);

        assertEquals(4, wanderer.getCol());
        assertEquals(7, wanderer.getRow());
        assertEquals(-1, wanderer.getFacing());
    }

    @Test
    public void wolfLongerCooldown() {
        Wolf wolf = new Wolf(5, 7);
        wolf.setLastMoveWander(true);
        wolf.startCooldown();

        assertEquals(Wolf.WANDER_COOLDOWN, wolf.getMoveCooldown());
        assertFalse(wolf.canMove());
    }

    @Test
    public void playerMovementChangesPos() {
        Player player = new Player(5, 7);
        player.move(1, 0);

        assertEquals(6, player.getCol());
        assertEquals(7, player.getRow());
    }

    @Test
    public void normalEnding() {
        Game game = new Game();
        Display display = new Display(game);
        display.loadLevel(3);
        Player player = display.getPlayer();

        player.setCol(Level3.HOME_KEY_COL + 1);
        player.setRow(Level3.HOME_KEY_ROW);
        display.movePlayer(-1, 0);

        player.setCol(Level3.HOME_GATE_WIN_COL);
        player.setRow(Level3.HOME_GATE_WIN_ROW + 1);

        display.movePlayer(0, -1);

        assertEquals(Game.WIN, game.getScreen());
    }

    @Test
    public void secretEnding() throws InterruptedException {
        Game game = new Game();
        Display display = new Display(game);
        display.loadLevel(3);

        Player player = display.getPlayer();
        player.setCol(Level3.SIGN1_COL);
        player.setRow(Level3.SIGN1_ROW + 1);
        display.interactSign();

        Thread.sleep(Level3.SIGN_DISPLAY_MS + 100);
        display.tickSignTimer();
        display.loadLevel(1);
        player = display.getPlayer();

        int gateCol = Level1.GATE3_COL;
        int gateRow = Level1.GATE3_ROW;
        int rows = Level1.WALL.length;
        int cols = Level1.WALL[0].length;

        assertTrue(gateCol >= 0 && gateCol < cols,"Secret gate column is outside the map.");
        assertTrue(gateRow >= 0 && gateRow < rows,"Secret gate row is outside the map.");
        boolean enteredGate = false;

        if (gateCol > 0 && !Level1.WALL[gateRow][gateCol - 1]) {
            player.setCol(gateCol - 1);
            player.setRow(gateRow);
            display.movePlayer(1, 0);
            enteredGate = true;
        } else if (gateCol < cols - 1
                && !Level1.WALL[gateRow][gateCol + 1]) {
            player.setCol(gateCol + 1);
            player.setRow(gateRow);
            display.movePlayer(-1, 0);
            enteredGate = true;
        } else if (gateRow > 0 && !Level1.WALL[gateRow - 1][gateCol]) {
            player.setCol(gateCol);
            player.setRow(gateRow - 1);
            display.movePlayer(0, 1);
            enteredGate = true;
        } else if (gateRow < rows - 1 && !Level1.WALL[gateRow + 1][gateCol]) {
            player.setCol(gateCol);
            player.setRow(gateRow + 1);
            display.movePlayer(0, -1);
            enteredGate = true;
        }
    assertTrue(enteredGate, "No open tile was found next to the secret gate.");
    assertEquals(Game.WIN2, game.getScreen());
    }
}