package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleType;

import java.io.PrintStream;
import java.util.Objects;

public class ConsoleBoardRenderer {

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
        String horizontalBorder = createHorizontalBorder(
                columns,
                cellWidth
        );

        output.println();
        output.println("CURRENT BOARD");
        output.println();

        displayVehicleLegend(board);
        output.println();

        printColumnNumbers(columns, cellWidth);
        output.println(horizontalBorder);

        for (int row = 0; row < rows; row++) {
            printBoardRow(board, cells[row], row, cellWidth);
            output.println();
            output.println(horizontalBorder);
        }

        displayBottomExits(board, cellWidth);
        output.println();
    }

    private String[][] createCells(Board board) {
        int rows = board.rows();
        int columns = board.columns();
        String[][] cells = new String[rows][columns];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                cells[row][column] = " ";
            }
        }

        for (Vehicle vehicle : board.vehicles()) {
            fillVehicleCells(vehicle, cells, rows, columns);
        }

        return cells;
    }

    private void fillVehicleCells(
            Vehicle vehicle,
            String[][] cells,
            int rows,
            int columns
    ) {
        String symbol = getVehicleSymbol(vehicle);

        for (int offset = 0; offset < vehicle.length(); offset++) {
            int row = vehicle.position().row();
            int column = vehicle.position().column();

            if (vehicle.orientation() == Orientation.HORIZONTAL) {
                column += offset;
            } else {
                row += offset;
            }

            // The winning vehicle may extend one cell beyond the board.
            if (isInsideBoard(row, column, rows, columns)) {
                cells[row][column] = symbol;
            }
        }
    }

    private boolean isInsideBoard(
            int row,
            int column,
            int rows,
            int columns
    ) {
        return row >= 0
                && row < rows
                && column >= 0
                && column < columns;
    }

    private void printBoardRow(
            Board board,
            String[] cells,
            int row,
            int cellWidth
    ) {
        output.printf("%" + cellWidth + "d ", row + 1);
        output.print("|");

        for (String cell : cells) {
            output.printf(" %-" + cellWidth + "s |", cell);
        }

        board.exits().stream()
                .filter(exit -> exit.direction() == Direction.RIGHT)
                .filter(exit -> exit.position().row() == row)
                .findFirst()
                .ifPresent(exit -> output.print(" (EXIT)"));
    }

    private void displayBottomExits(Board board, int cellWidth) {
        board.exits().stream()
                .filter(exit -> exit.direction() == Direction.DOWN)
                .forEach(exit -> {
                    int spaces = cellWidth + 1
                            + exit.position().column() * (cellWidth + 3);

                    output.print(" ".repeat(spaces));
                    output.println("(EXIT)");
                });
    }

    private String getVehicleSymbol(Vehicle vehicle) {
        if (vehicle.vehicleType() == VehicleType.HERO) {
            return vehicle.heroCar() == HeroCar.A_CAR ? "A" : "B";
        }

        return vehicle.id();
    }

    private int calculateCellWidth(Board board) {
        return board.vehicles().stream()
                .mapToInt(vehicle -> vehicle.id().length())
                .max()
                .orElse(1);
    }

    private void printColumnNumbers(int columns, int cellWidth) {
        output.printf("%" + cellWidth + "s ", "");
        output.print(" ");

        int contentWidth = cellWidth + 2;

        for (int column = 1; column <= columns; column++) {
            String number = String.valueOf(column);
            int totalPadding = contentWidth - number.length();
            int leftPadding = totalPadding / 2;
            int rightPadding = totalPadding - leftPadding;

            output.print(" ".repeat(leftPadding));
            output.print(number);
            output.print(" ".repeat(rightPadding));
            output.print(" ");
        }

        output.println();
    }

    private String createHorizontalBorder(int columns, int cellWidth) {
        StringBuilder border = new StringBuilder("  +");

        for (int column = 0; column < columns; column++) {
            border.append("-".repeat(cellWidth + 2));
            border.append("+");
        }

        return border.toString();
    }

    private void displayVehicleLegend(Board board) {
        output.println();
        output.println("VEHICLES:");

        for (Vehicle vehicle : board.vehicles()) {
            String description = vehicle.vehicleType() == VehicleType.HERO
                    ? "Hero car " + vehicle.heroCar()
                    : "Obstacle";

            output.println(
                    "  " + getVehicleSymbol(vehicle)
                            + " - " + vehicle.id()
                            + " (" + description + ")"
            );
        }
    }
}
