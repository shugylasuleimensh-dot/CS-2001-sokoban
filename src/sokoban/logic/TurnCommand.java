package sokoban.logic;

import java.util.Set;
import sokoban.model.GameState;
import sokoban.model.Position;

final class TurnCommand implements GameCommand {
    private final Position playerBefore;
    private final Set<Position> boxesBefore;
    private final Set<Position> gravityBoxesBefore;
    private final Set<Position> supportBoxesBefore;
    private final int movesBefore;

    TurnCommand(Position playerBefore, Set<Position> boxesBefore,
                Set<Position> gravityBoxesBefore, Set<Position> supportBoxesBefore,
                int movesBefore) {
        this.playerBefore = playerBefore;
        this.boxesBefore = Set.copyOf(boxesBefore);
        this.gravityBoxesBefore = Set.copyOf(gravityBoxesBefore);
        this.supportBoxesBefore = Set.copyOf(supportBoxesBefore);
        this.movesBefore = movesBefore;
    }

    @Override
    public boolean execute(GameState state) {
        throw new UnsupportedOperationException("Turn commands are recorded after execution");
    }

    @Override
    public void undo(GameState state) {
        state.restoreTurn(playerBefore, boxesBefore, gravityBoxesBefore,
                supportBoxesBefore, movesBefore);
    }
}
