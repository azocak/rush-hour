package hu.nye.progtech.model;

import java.util.List;

public enum Orientation {

    HORIZONTAL(List.of(Direction.LEFT, Direction.RIGHT)),
    VERTICAL(List.of(Direction.UP, Direction.DOWN));

    private final List<Direction> allowedDirections;

    Orientation(List<Direction> allowedDirections) {
        this.allowedDirections = allowedDirections;
    }

    public List<Direction> allowedDirections() {
        return allowedDirections;
    }

    public boolean allows(Direction direction) {
        return allowedDirections.contains(direction);
    }
}
