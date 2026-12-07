package hu.nye.progtech.game;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.HeroCar;

import java.util.Objects;

public record GameSetup(
        Board board,
        HeroCar humanCar
) {

    public GameSetup {
        Objects.requireNonNull(board, "Board cannot be null");
        Objects.requireNonNull(humanCar, "Human car cannot be null");
    }

    public HeroCar computerCar() {
        return humanCar == HeroCar.A_CAR
                ? HeroCar.B_CAR
                : HeroCar.A_CAR;
    }

    public PlayerType playerFor(HeroCar car) {
        Objects.requireNonNull(car, "Car cannot be null");

        return car == humanCar
                ? PlayerType.HUMAN
                : PlayerType.COMPUTER;
    }
}
