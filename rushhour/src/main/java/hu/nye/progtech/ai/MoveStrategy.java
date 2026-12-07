
package hu.nye.progtech.ai;

import hu.nye.progtech.game.Move;
import hu.nye.progtech.model.Board;

import java.util.Optional;

public interface MoveStrategy {

    Optional<Move> chooseMove(Board board);
}
