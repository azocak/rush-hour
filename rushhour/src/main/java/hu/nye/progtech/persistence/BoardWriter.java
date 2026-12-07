package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.Vehicle;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;


public class BoardWriter {

    public void write(Board board, Path path) throws IOException {
        Objects.requireNonNull(board, "Board cannot be null");
        Objects.requireNonNull(path, "Path cannot be null");

        Path parent = path.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardCharsets.UTF_8
        )) {
            writeHeader(writer, board);
            writeVehicles(writer, board);
            writeExits(writer, board);
        }
    }

    private void writeHeader(
            BufferedWriter writer,
            Board board
    ) throws IOException {
        writer.write("RUSHHOUR 1");
        writer.newLine();

        writer.write("SIZE " + board.rows() + " " + board.columns());
        writer.newLine();

        writer.write("VEHICLES " + board.vehicles().size());
        writer.newLine();
    }

    private void writeVehicles(
            BufferedWriter writer,
            Board board
    ) throws IOException {
        for (Vehicle vehicle : board.vehicles()) {
            String heroCar = vehicle.heroCar() == null
                    ? "-"
                    : vehicle.heroCar().name();

            String line = String.join(
                    " ",
                    vehicle.id(),
                    vehicle.vehicleType().name(),
                    heroCar,
                    String.valueOf(vehicle.position().row()),
                    String.valueOf(vehicle.position().column()),
                    vehicle.orientation().name(),
                    String.valueOf(vehicle.length())
            );

            writer.write(line);
            writer.newLine();
        }
    }

    private void writeExits(
            BufferedWriter writer,
            Board board
    ) throws IOException {
        writer.write("EXITS " + board.exits().size());
        writer.newLine();

        for (Exit exit : board.exits()) {
            String line = String.join(
                    " ",
                    exit.targetCar().name(),
                    String.valueOf(exit.position().row()),
                    String.valueOf(exit.position().column()),
                    exit.direction().name()
            );

            writer.write(line);
            writer.newLine();
        }
    }
}
