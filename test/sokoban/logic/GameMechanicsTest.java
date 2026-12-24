package sokoban.logic;

import java.util.Set;
import sokoban.model.Cell;
import sokoban.model.Direction;
import sokoban.model.FloorCell;
import sokoban.model.GameState;
import sokoban.model.Position;
import sokoban.model.WallCell;

public class GameMechanicsTest {
    public static void main(String[] args) {
        testGravityFallsAndUndoRestoresIt();
        testPurpleSupportsGravityBox();
        testSupportBoxDoesNotCountTowardWinning();
        testPlayerOnlyTile();
        testPurpleGateEntryDirection();
        testBoxesCanEnterPurpleGate();
        testGravityBoxCanBePushedThroughPurple();
        testBoxChainCanMoveGravityBox();
        System.out.println("ALL GAME MECHANICS TESTS PASSED!");
    }

    private static void testPurpleSupportsGravityBox() {
        Cell[][] grid = openGrid(5, 4);
        Position purple = new Position(3, 1);
        Position gravityBox = new Position(1, 1);
        Position player = new Position(2, 2);
        grid[purple.getRow()][purple.getCol()] =
                new FloorCell(purple, false, false, true);

        GameState state = new GameState(
                grid, player, Set.of(gravityBox), Set.of(), Set.of(gravityBox));
        GameEngine engine = new GameEngine(state, new NoOpDeadlockDetector());

        assertTrue(engine.move(Direction.RIGHT), "Player move should trigger gravity");
        Position restingPosition = new Position(2, 1);
        assertTrue(state.hasBoxAt(restingPosition),
                "Gravity box should stop on top of the purple tile");
        assertFalse(state.hasBoxAt(purple),
                "Gravity box must not fall through the purple tile");
        assertTrue(engine.move(Direction.DOWN), "A second move should be possible");
        assertTrue(state.hasBoxAt(restingPosition),
                "Gravity box should remain supported on the purple tile");
    }

    private static void testSupportBoxDoesNotCountTowardWinning() {
        Cell[][] grid = new Cell[3][4];
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                Position position = new Position(row, col);
                grid[row][col] = new FloorCell(position, false);
            }
        }
        Position goal = new Position(1, 1);
        Position support = new Position(1, 2);
        GameState state = new GameState(
                grid,
                new Position(2, 1),
                Set.of(goal, support),
                Set.of(goal),
                Set.of(),
                Set.of(support));
        assertTrue(state.isWon(), "An extra support box should not prevent a win");

        GameState extraGravityBox = new GameState(
                grid,
                new Position(2, 1),
                Set.of(goal, new Position(0, 0)),
                Set.of(goal),
                Set.of(goal, new Position(0, 0)));
        assertTrue(extraGravityBox.isWon(),
                "Either gravity box can satisfy the goal while the other remains elsewhere");

        GameState missingGoal = new GameState(
                grid,
                new Position(2, 1),
                Set.of(support),
                Set.of(goal),
                Set.of(),
                Set.of(support));
        assertFalse(missingGoal.isWon(), "The required goal still needs its box");
    }

    private static void testGravityFallsAndUndoRestoresIt() {
        Cell[][] grid = new Cell[5][3];
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                Position position = new Position(row, col);
                grid[row][col] = row == 4 ? new WallCell(position) : new FloorCell(position, false);
            }
        }

        Position gravityBox = new Position(1, 1);
        Position player = new Position(2, 2);
        Position underBox = new Position(2, 1);
        Position goal = new Position(3, 1);
        GameState state = new GameState(
                grid, player, Set.of(gravityBox), Set.of(goal), Set.of(gravityBox));
        GameEngine engine = new GameEngine(state, new CornerDeadlockDetector());

        assertTrue(engine.move(Direction.LEFT), "Player should move under the G box");
        assertTrue(state.hasBoxAt(gravityBox), "Player underneath should hold the G box up");
        assertTrue(engine.move(Direction.RIGHT), "Player should move out from under the G box");
        assertTrue(state.hasBoxAt(goal), "G box should fall to the lowest floor");
        assertTrue(engine.isLevelCompleted(), "Fallen G box should complete the level");

        assertTrue(engine.undo(), "Undo should restore the turn");
        assertEquals(underBox, state.getPlayerPosition(), "Undo should restore player position");
        assertTrue(state.hasBoxAt(gravityBox), "Undo should restore the G box position");
        assertTrue(state.getGravityBoxPositions().contains(gravityBox), "Undo should restore G box identity");
        assertEquals(1, state.getMoveCount(), "Undo should restore the move counter");

        assertTrue(engine.undo(), "Undo should restore the initial turn");
        assertEquals(player, state.getPlayerPosition(), "Second undo should restore the initial player");
        assertEquals(0, state.getMoveCount(), "Second undo should reset the move counter");
        assertTrue(engine.move(Direction.LEFT), "Gravity turn should be repeatable after undo");
        engine.restart();
        assertEquals(player, state.getPlayerPosition(), "Restart should restore the player");
        assertTrue(state.hasBoxAt(gravityBox), "Restart should restore the G box");
        assertTrue(state.getGravityBoxPositions().contains(gravityBox),
                "Restart should restore the G box identity");
    }

    private static void testPlayerOnlyTile() {
        Cell[][] grid = new Cell[4][5];
        Position specialTile = new Position(1, 3);
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                Position position = new Position(row, col);
                grid[row][col] = position.equals(specialTile)
                        ? new FloorCell(position, false, true)
                        : new FloorCell(position, false);
            }
        }

        Position box = new Position(1, 2);
        GameState state = new GameState(
                grid, new Position(1, 1), Set.of(box), Set.of(new Position(3, 4)));
        GameEngine engine = new GameEngine(state, new NoOpDeadlockDetector());

        assertFalse(engine.move(Direction.RIGHT), "A box must not be pushed onto a player-only tile");
        assertTrue(engine.move(Direction.DOWN), "Player should use the lower path");
        assertTrue(engine.move(Direction.RIGHT), "Player should walk around the box");
        assertTrue(engine.move(Direction.RIGHT), "Player should reach the tile below");
        assertTrue(engine.move(Direction.UP), "Player should be allowed onto the player-only tile");
        assertEquals(specialTile, state.getPlayerPosition(), "Player should stand on the special tile");
        assertTrue(state.hasBoxAt(box), "Blocked box should remain in place");
    }

    private static void testPurpleGateEntryDirection() {
        Position gate = new Position(2, 2);
        assertFalse(tryMoveIntoPurple(gate, new Position(2, 1), Direction.RIGHT),
                "Player must not enter purple from the left");
        assertFalse(tryMoveIntoPurple(gate, new Position(2, 3), Direction.LEFT),
                "Player must not enter purple from the right");
        assertFalse(tryMoveIntoPurple(gate, new Position(1, 2), Direction.DOWN),
                "Player must not enter purple from above");
        assertTrue(tryMoveIntoPurple(gate, new Position(3, 2), Direction.UP),
                "Player should enter purple from below");

        for (Direction direction : Direction.values()) {
            Cell[][] grid = openGrid(5, 5);
            grid[2][2] = new FloorCell(gate, false, false, true);
            GameState state = new GameState(grid, gate, Set.of(), Set.of());
            GameEngine engine = new GameEngine(state, new NoOpDeadlockDetector());
            assertTrue(engine.move(direction), "Player should leave purple in direction " + direction);
        }
    }

    private static boolean tryMoveIntoPurple(Position gate, Position player, Direction direction) {
        Cell[][] grid = openGrid(5, 5);
        grid[gate.getRow()][gate.getCol()] = new FloorCell(gate, false, false, true);
        GameState state = new GameState(grid, player, Set.of(), Set.of());
        GameEngine engine = new GameEngine(state, new NoOpDeadlockDetector());
        return engine.move(direction) && state.getPlayerPosition().equals(gate);
    }

    private static void testBoxesCanEnterPurpleGate() {
        Cell[][] grid = openGrid(5, 5);
        Position gate = new Position(2, 2);
        Position box = new Position(2, 3);
        Position player = new Position(2, 4);
        grid[gate.getRow()][gate.getCol()] = new FloorCell(gate, false, false, true);
        GameState state = new GameState(grid, player, Set.of(box), Set.of());
        GameEngine engine = new GameEngine(state, new NoOpDeadlockDetector());

        assertTrue(engine.move(Direction.LEFT), "Player should push a box into the purple tile");
        assertTrue(state.hasBoxAt(gate), "Box should be allowed to occupy purple");
    }

    private static void testGravityBoxCanBePushedThroughPurple() {
        Cell[][] grid = openGrid(5, 5);
        Position gate = new Position(2, 2);
        Position gravityBox = new Position(2, 3);
        Position player = new Position(2, 4);
        grid[gate.getRow()][gate.getCol()] =
                new FloorCell(gate, false, false, true);
        grid[3][2] = new WallCell(new Position(3, 2));
        GameState state = new GameState(
                grid, player, Set.of(gravityBox), Set.of(), Set.of(gravityBox));
        GameEngine engine = new GameEngine(state, new NoOpDeadlockDetector());

        assertTrue(engine.move(Direction.LEFT),
                "Gravity box should be pushable through purple from the side");
        assertTrue(state.hasBoxAt(gate), "Gravity box should be able to occupy purple when pushed");
    }

    private static void testBoxChainCanMoveGravityBox() {
        Cell[][] grid = new Cell[4][7];
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                Position position = new Position(row, col);
                grid[row][col] = row == 3
                        ? new WallCell(position)
                        : new FloorCell(position, false);
            }
        }

        Position player = new Position(1, 1);
        Position supportBox = new Position(1, 2);
        Position gravityBox = new Position(1, 3);
        Position gravityLanding = new Position(2, 4);
        GameState state = new GameState(
                grid,
                player,
                Set.of(supportBox, gravityBox),
                Set.of(),
                Set.of(gravityBox),
                Set.of(supportBox));
        GameEngine engine = new GameEngine(state, new NoOpDeadlockDetector());

        assertTrue(engine.move(Direction.RIGHT), "Player should push the adjacent box chain");
        assertTrue(state.hasBoxAt(new Position(1, 3)),
                "The first box should push the gravity box forward");
        assertTrue(state.hasBoxAt(gravityLanding),
                "The moved gravity box should fall after the chain push");
        assertTrue(state.getGravityBoxPositions().contains(gravityLanding),
                "The gravity box identity should be preserved after falling");

        assertTrue(engine.undo(), "Undo should revert the chain push and gravity");
        assertEquals(player, state.getPlayerPosition(), "Undo should restore the player");
        assertTrue(state.hasBoxAt(supportBox), "Undo should restore the support box");
        assertTrue(state.hasBoxAt(gravityBox), "Undo should restore the G box");
        assertTrue(state.getGravityBoxPositions().contains(gravityBox),
                "Undo should restore the G box identity");
    }

    private static Cell[][] openGrid(int rows, int cols) {
        Cell[][] grid = new Cell[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                grid[row][col] = new FloorCell(new Position(row, col), false);
            }
        }
        return grid;
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + ": expected " + expected + ", got " + actual);
        }
    }
}
