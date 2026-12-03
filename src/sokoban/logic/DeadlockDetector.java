package sokoban.logic;

import sokoban.model.GameState;
import sokoban.model.Position;
import java.util.Set;

public interface DeadlockDetector {
    Set<Position> findDeadlockedBoxes(GameState state);

    default boolean hasDeadlock(GameState state) {
        return !findDeadlockedBoxes(state).isEmpty();
    }
}
