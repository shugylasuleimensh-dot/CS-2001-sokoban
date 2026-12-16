package sokoban.logic;

import sokoban.model.Cell;
import sokoban.model.Direction;
import sokoban.model.FloorCell;
import sokoban.model.GameState;
import sokoban.model.Position;
import sokoban.model.WallCell;

import java.util.LinkedHashSet;
import java.util.Set;

public class GameLogicSmokeTest {

    public static void main(String[] args) {
        testMoveAndUndo();
        testWallBlocksPlayer();
        testPushBoxAndUndo();
        testPushIntoWallBlocked();
        testCornerDeadlockAndWin();
        System.out.println("ALL LOGIC TESTS PASSED!");
    }

    private static GameEngine createSampleEngine() {
        // Поле 5x5:
        // #####
        // #@$.#
        // #####
        int rows = 3;
        int cols = 5;
        Cell[][] grid = new Cell[rows][cols];
        Set<Position> boxes = new LinkedHashSet<>();
        Set<Position> goals = new LinkedHashSet<>();
        Position player = new Position(1, 1);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position p = new Position(r, c);
                if (r == 0 || c == 0 || c == cols - 1 || (r == 2 && c != 1)) {
                    grid[r][c] = new WallCell(p);
                } else if (r == 1 && c == 3) {
                    grid[r][c] = new FloorCell(p, true);
                    goals.add(p);
                } else {
                    grid[r][c] = new FloorCell(p, false);
                }
            }
        }
        boxes.add(new Position(1, 2));

        GameState state = new GameState(grid, player, boxes, goals);
        return new GameEngine(state, new CornerDeadlockDetector());
    }

    private static void testMoveAndUndo() {
        GameEngine engine = createSampleEngine();
        assertTrue(engine.move(Direction.DOWN), "Player should be able to move down onto empty floor");
        assertEquals(new Position(2, 1), engine.getState().getPlayerPosition(), "Player should be at (2,1)");
        assertEquals(1, engine.getState().getMoveCount(), "Move count should be 1");

        assertTrue(engine.undo(), "Undo should succeed");
        assertEquals(new Position(1, 1), engine.getState().getPlayerPosition(), "Player should return to (1,1)");
        assertEquals(0, engine.getState().getMoveCount(), "Move count should return to 0");
    }

    private static void testWallBlocksPlayer() {
        GameEngine engine = createSampleEngine();
        assertFalse(engine.move(Direction.UP), "Player should not move into top wall");
        assertEquals(new Position(1, 1), engine.getState().getPlayerPosition(), "Player position unchanged");
        assertEquals(0, engine.getState().getMoveCount(), "Move count unchanged");
    }

    private static void testPushBoxAndUndo() {
        GameEngine engine = createSampleEngine();
        assertTrue(engine.move(Direction.RIGHT), "Player should push box right to (1,3)");
        assertEquals(new Position(1, 2), engine.getState().getPlayerPosition(), "Player should move to (1,2)");
        assertTrue(engine.getState().hasBoxAt(new Position(1, 3)), "Box should move to (1,3)");
        assertTrue(engine.isLevelCompleted(), "Level should be won when box reaches goal");

        assertTrue(engine.undo(), "Undo should revert push");
        assertEquals(new Position(1, 1), engine.getState().getPlayerPosition(), "Player back at (1,1)");
        assertTrue(engine.getState().hasBoxAt(new Position(1, 2)), "Box back at (1,2)");
        assertFalse(engine.isLevelCompleted(), "Level should no longer be completed after undo");
    }

    private static void testPushIntoWallBlocked() {
        // Ставим ящик в (1,3) у правой стены (1,4), а игрока в (1,2)
        Cell[][] grid = new Cell[3][5];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 5; c++) {
                Position p = new Position(r, c);
                grid[r][c] = (r == 0 || r == 2 || c == 0 || c == 4)
                        ? new WallCell(p)
                        : new FloorCell(p, false);
            }
        }
        Set<Position> boxes = Set.of(new Position(1, 3));
        Set<Position> goals = Set.of(new Position(1, 1));
        GameEngine engine = new GameEngine(
                new GameState(grid, new Position(1, 2), boxes, goals),
                new CornerDeadlockDetector()
        );

        assertFalse(engine.move(Direction.RIGHT), "Should not push box into wall");
        assertTrue(engine.getState().hasBoxAt(new Position(1, 3)), "Box stays at (1,3)");
        assertEquals(new Position(1, 2), engine.getState().getPlayerPosition(), "Player stays at (1,2)");
    }

    private static void testCornerDeadlockAndWin() {
        // Угол (1,1) окружён стенами сверху (0,1) и слева (1,0), и не является целью
        Cell[][] grid = new Cell[3][4];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                Position p = new Position(r, c);
                grid[r][c] = (r == 0 || r == 2 || c == 0 || c == 3)
                        ? new WallCell(p)
                        : new FloorCell(p, false);
            }
        }
        Set<Position> boxes = Set.of(new Position(1, 1));
        Set<Position> goals = Set.of(new Position(1, 2));
        GameEngine engine = new GameEngine(
                new GameState(grid, new Position(2, 1), boxes, goals),
                new CornerDeadlockDetector()
        );

        assertTrue(engine.getDeadlockedBoxes().contains(new Position(1, 1)), "Box in non-goal corner is deadlocked");

        engine.restart();
        assertEquals(new Position(2, 1), engine.getState().getPlayerPosition(), "Restart restores initial player position");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError("FAILED: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError("FAILED: " + message + " | expected=" + expected + ", actual=" + actual);
        }
    }
}

