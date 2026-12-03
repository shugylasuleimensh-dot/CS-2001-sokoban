package sokoban.logic;

import sokoban.model.GameState;

public interface GameCommand {
    boolean execute(GameState state);
    void undo(GameState state);
}
