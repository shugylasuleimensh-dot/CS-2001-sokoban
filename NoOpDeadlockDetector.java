package sokoban.logic;

import sokoban.model.GameState;
import sokoban.model.Position;
import java.util.Collections;
import java.util.Set;

public class NoOpDeadlockDetector implements DeadlockDetector {
    @Override
    public Set<Position> findDeadlockedBoxes(GameState state) {
        return Collections.emptySet();
    }
}
