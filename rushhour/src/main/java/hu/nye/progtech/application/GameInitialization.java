package hu.nye.progtech.application;

import hu.nye.progtech.game.GameSetup;
import hu.nye.progtech.model.Player;

public record GameInitialization(
        Player player,
        GameSetup setup
) {
}
