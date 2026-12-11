
package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleType;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.Objects;

public class ConsoleBoardRenderer {

    private static final int LEFT_EXIT_WIDTH = 7;

    private final PrintStream output;

    public ConsoleBoardRenderer(PrintStream output) {
        this.output = Objects.requireNonNull(
                output,
                "Output stream cannot be null"
        );
    }

    public void render(Board board) {
        Objects.requireNonNull(board, "Board cannot be null");

        int rows = board.rows();
        int columns = board.columns();
        int cellWidth = calculateCellWidth(board);

        String[][] cells = createCells(board);
        String border = createHorizontalBorder(columns, cellWidth);

        output.println();
        output.println("CURRENT BOARD");

        displayVehicleLegend(board);
        output.println();

        displayTopExits(board, cellWidth);
        printColumnLabels(columns, cellWidth);
        output.println(border);

        for (int row = 0; row < rows; row++) {
            printBoardRow(board, cells[row], row, cellWidth);
            output.println();
            output.println(border);
        }

        displayBottomExits(board, cellWidth);
        output.println();
    }

    private String[][] createCells(Board board) {
        String[][] cells = new String[board.rows()][board.columns()];

        for (String[] row : cells) {
            Arrays.fill(row, " ");
        }

        for (Vehicle vehicle : board.vehicles()) {
            fillVehicleCells(vehicle, cells, board);
        }

        return cells;
    }

    private void fillVehicleCells(
            Vehicle vehicle,
            String[][] cells,
            Board board
    ) {
        for (int offset = 0; offset < vehicle.length(); offset++) {
            int row = vehicle.position().row();
            int column = vehicle.position().column();

            if (vehicle.orientation() == Orientation.HORIZONTAL) {
                column += offset;
            } else {
                row += offset;
            }

            if (row >= 0 && row < board.rows()
                    && column >= 0 && column < board.columns()) {
                cells[row][column] = getVehicleSymbol(vehicle);
            }
        }
    }

    private void printBoardRow(
            Board board,
            String[] cells,
            int row,
            int cellWidth
    ) {
        output.printf(
                "%-" + LEFT_EXIT_WIDTH + "s",
                hasExit(board, Direction.LEFT, row) ? "(EXIT)" : ""
        );

        output.printf("%" + cellWidth + "d |", row + 1);

        for (String cell : cells) {
            output.printf(" %-" + cellWidth + "s |", cell);
        }

        if (hasExit(board, Direction.RIGHT, row)) {
            output.print(" (EXIT)");
        }
    }

    private boolean hasExit(Board board, Direction direction, int position) {
        return board.exits().stream().anyMatch(exit ->
                exit.direction() == direction
                        && (direction == Direction.LEFT
                        || direction == Direction.RIGHT
                        ? exit.position().row() == position
                        : exit.position().column() == position)
        );
    }

    private void displayTopExits(Board board, int cellWidth) {
        board.exits().stream()
                .filter(exit -> exit.direction() == Direction.UP)
                .forEach(exit -> {
                    int spaces = LEFT_EXIT_WIDTH + cellWidth + 2
                            + exit.position().column() * (cellWidth + 3);

                    output.print(" ".repeat(spaces));
                    output.println("(EXIT)");
                });
    }

    private void displayBottomExits(Board board, int cellWidth) {
        board.exits().stream()
                .filter(exit -> exit.direction() == Direction.DOWN)
                .forEach(exit -> {
                    int spaces = LEFT_EXIT_WIDTH + cellWidth + 1
                            + exit.position().column() * (cellWidth + 3);

                    output.print(" ".repeat(spaces));
                    output.println("(EXIT)");
                });
    }

    private void printColumnLabels(int columns, int cellWidth) {
        output.print(" ".repeat(LEFT_EXIT_WIDTH + cellWidth + 2));

        for (int column = 0; column < columns; column++) {
            output.printf(
                    "%" + (cellWidth + 2) + "s ",
                    String.valueOf((char) ('a' + column))
            );
        }

        output.println();
    }

    private String createHorizontalBorder(int columns, int cellWidth) {
        StringBuilder border = new StringBuilder(
                " ".repeat(LEFT_EXIT_WIDTH + cellWidth + 1) + "+"
        );

        for (int column = 0; column < columns; column++) {
            border.append("-".repeat(cellWidth + 2)).append("+");
        }

        return border.toString();
    }

    private int calculateCellWidth(Board board) {
        return board.vehicles().stream()
                .mapToInt(vehicle -> vehicle.id().length())
                .max()
                .orElse(1);
    }

    private String getVehicleSymbol(Vehicle vehicle) {
        if (vehicle.vehicleType() == VehicleType.HERO) {
            return vehicle.heroCar() == HeroCar.A_CAR ? "A" : "B";
        }

        return vehicle.id();
    }

    private void displayVehicleLegend(Board board) {
        output.println();
        output.println("VEHICLES:");

        for (Vehicle vehicle : board.vehicles()) {
            String description = vehicle.vehicleType() == VehicleType.HERO
                    ? "Hero car " + vehicle.heroCar()
                    : "Obstacle";

            output.printf(
                    "  %s - %s (%s)%n",
                    getVehicleSymbol(vehicle),
                    vehicle.id(),
                    description
            );
        }
    }
}
