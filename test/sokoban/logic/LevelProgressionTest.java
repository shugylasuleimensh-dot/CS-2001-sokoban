package sokoban.logic;

import java.nio.file.Path;
import sokoban.io.Level;
import sokoban.io.LevelCodec;
import sokoban.model.Direction;

public class LevelProgressionTest {
    public static void main(String[] args) throws Exception {
        Level level = LevelCodec.load(Path.of("src", "sokoban", "levels", "level1.txt"));
        if (level.getState().getGravityBoxPositions().size() != 1
                || !level.getState().getGravityBoxPositions()
                .equals(level.getState().getBoxPositions())) {
            throw new AssertionError("Level 1 must have one red gravity box and no regular boxes");
        }

        GameEngine engine = new GameEngine(level.getState(), new CornerDeadlockDetector());
        for (int i = 0; i < 5; i++) {
            if (!engine.move(Direction.RIGHT)) {
                throw new AssertionError("Level 1 push " + (i + 1) + " should succeed");
            }
        }
        if (!engine.isLevelCompleted()) {
            throw new AssertionError("The red gravity box should win level 1 on the goal");
        }
        if (engine.getState().getMoveCount() != 5) {
            throw new AssertionError("Level 1 should take exactly five moves");
        }
        System.out.println("ALL LEVEL PROGRESSION TESTS PASSED!");
    }
}
