package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.BoardValidationException;
import hu.nye.progtech.model.Direction;
import hu.nye.progtech.model.Exit;
import hu.nye.progtech.model.HeroCar;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.model.VehicleType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BoardLoader {

    public Board load(Path path) throws IOException {
        return load(Files.newInputStream(path));
    }

    public Board loadResource(String resourcePath) throws IOException {
        InputStream inputStream = BoardLoader.class
                .getClassLoader()
                .getResourceAsStream(resourcePath);

        if (inputStream == null) {
            throw new IOException(
                    "Classpath resource not found: " + resourcePath
            );
        }

        return load(inputStream);
    }

    private Board load(InputStream inputStream) throws IOException {
        List<String> lines = readLines(inputStream);

        Map<String, Integer> vehicleLineNumbers = new HashMap<>();
        Map<HeroCar, Integer> exitLineNumbers = new HashMap<>();

        try {
            int[] cursor = {0};

            String[] header = readTokens(lines, cursor, 2);
            if (!header[0].equals("RUSHHOUR")
                    || !header[1].equals("1")) {
                throw new BoardFormatException(
                        "Line " + cursor[0]
                                + ": Invalid file header. Expected RUSHHOUR 1."
                );
            }

            String[] size = readTokens(lines, cursor, 3);
            if (!size[0].equals("SIZE")) {
                throw new BoardFormatException(
                        "Line " + cursor[0]
                                + ": Expected SIZE declaration."
                );
            }

            int rows = parsePositiveInteger(
                    size[1],
                    "Rows",
                    cursor[0]
            );

            int columns = parsePositiveInteger(
                    size[2],
                    "Columns",
                    cursor[0]
            );

            String[] vehicleCountLine =
                    readTokens(lines, cursor, 2);

            if (!vehicleCountLine[0].equals("VEHICLES")) {
                throw new BoardFormatException(
                        "Line " + cursor[0]
                                + ": Expected VEHICLES declaration."
                );
            }

            int vehicleCount = parseCount(
                    vehicleCountLine[1],
                    "Vehicle count",
                    cursor[0]
            );

            if (vehicleCount < 2) {
                throw new BoardFormatException(
                        "Line " + cursor[0]
                                + ": At least two vehicles are required."
                );
            }

            long maxVehicleCount = (long) rows * columns;

            if (vehicleCount > maxVehicleCount) {
                throw new BoardFormatException(
                        "Line " + cursor[0]
                                + ": Vehicle count cannot exceed the number "
                                + "of board cells. Maximum: "
                                + maxVehicleCount
                );
            }

            List<Vehicle> vehicles = new ArrayList<>();

            for (int i = 0; i < vehicleCount; i++) {
                String[] data = readTokens(lines, cursor, 7);

                String id = data[0];
                Integer previousLine = vehicleLineNumbers.putIfAbsent(
                        id,
                        cursor[0]
                );

                if (previousLine != null) {
                    throw new BoardFormatException(
                            "Lines " + previousLine + " and " + cursor[0]
                                    + ": Duplicate vehicle ID: " + id
                    );
                }
                VehicleType type = parseEnum(
                        data[1],
                        VehicleType.class,
                        "vehicle type",
                        cursor[0]
                );

                HeroCar heroCar = null;

                if (!data[2].equals("-")) {
                    heroCar = parseEnum(
                            data[2],
                            HeroCar.class,
                            "hero car",
                            cursor[0]
                    );
                }

                Position position = new Position(
                        parseInteger(data[3], "Vehicle row", cursor[0]),
                        parseInteger(data[4], "Vehicle column", cursor[0])
                );

                Orientation orientation = parseEnum(
                        data[5],
                        Orientation.class,
                        "orientation",
                        cursor[0]
                );

                int length = parsePositiveInteger(
                        data[6],
                        "Vehicle length",
                        cursor[0]
                );

                vehicles.add(new Vehicle(
                        id,
                        type,
                        heroCar,
                        position,
                        orientation,
                        length
                ));
            }

            String[] exitCountLine =
                    readTokens(lines, cursor, 2);

            if (!exitCountLine[0].equals("EXITS")) {
                throw new BoardFormatException(
                        "Line " + cursor[0]
                                + ": Expected EXITS declaration."
                );
            }

            int exitCount = parseCount(
                    exitCountLine[1],
                    "Exit count",
                    cursor[0]
            );

            if (exitCount != 2) {
                throw new BoardFormatException(
                        "Line " + cursor[0]
                                + ": Exactly two exits are required."
                );
            }

            List<Exit> exits = new ArrayList<>();

            for (int i = 0; i < exitCount; i++) {
                String[] data = readTokens(lines, cursor, 4);

                HeroCar targetCar = parseEnum(
                        data[0],
                        HeroCar.class,
                        "exit target",
                        cursor[0]
                );

                exitLineNumbers.putIfAbsent(targetCar, cursor[0]);

                Position position = new Position(
                        parseInteger(data[1], "Exit row", cursor[0]),
                        parseInteger(data[2], "Exit column", cursor[0])
                );

                Direction direction = parseEnum(
                        data[3],
                        Direction.class,
                        "exit direction",
                        cursor[0]
                );

                exits.add(new Exit(
                        position,
                        direction,
                        targetCar
                ));
            }

            while (cursor[0] < lines.size()) {
                int lineNumber = cursor[0] + 1;
                String line = lines.get(cursor[0]);

                cursor[0]++;

                if (!line.isBlank()) {
                    throw new BoardFormatException(
                            "Line " + lineNumber
                                    + ": Unexpected data after the exits."
                    );
                }
            }

            return new Board(rows, columns, vehicles, exits);

        } catch (BoardValidationException exception) {

            Integer firstLine = vehicleLineNumbers.get(
                    exception.subjectId()
            );

            Integer secondLine = exception.relatedId() == null
                    ? null
                    : vehicleLineNumbers.get(exception.relatedId());

            String message;

            if (firstLine != null && secondLine != null) {
                message = "Lines " + firstLine + " and " + secondLine
                        + ": " + exception.getMessage();

            } else if (firstLine != null) {
                message = "Line " + firstLine
                        + ": " + exception.getMessage();

            } else if (exception.heroCar() != null
                    && exitLineNumbers.containsKey(exception.heroCar())) {
                message = "Line " + exitLineNumbers.get(exception.heroCar())
                        + ": " + exception.getMessage();
            } else {
                message = "Invalid board: " + exception.getMessage();
            }

            throw new BoardFormatException(message, exception);

        } catch (IllegalArgumentException exception) {
            throw new BoardFormatException(
                    "Invalid data in the board file: "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    private List<String> readLines(InputStream inputStream)
            throws IOException {

        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8
                )
        )) {
            String line;

            while ((line = reader.readLine()) != null) {
                lines.add(line.trim());
            }
        }

        return lines;
    }

    private <T extends Enum<T>> T parseEnum(
            String value,
            Class<T> enumClass,
            String fieldName,
            int lineNumber
    ) {
        try {
            return Enum.valueOf(enumClass, value);
        } catch (IllegalArgumentException exception) {
            throw new BoardFormatException(
                    "Line " + lineNumber
                            + ": Invalid " + fieldName
                            + ": " + value,
                    exception
            );
        }
    }

    private int parseCount(
            String value,
            String fieldName,
            int lineNumber
    ) {
        int count = parseInteger(value, fieldName, lineNumber);

        if (count < 0) {
            throw new BoardFormatException(
                    "Line " + lineNumber
                            + ": " + fieldName
                            + " cannot be negative."
            );
        }

        return count;
    }

    private int parseInteger(
            String value,
            String fieldName,
            int lineNumber
    ) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new BoardFormatException(
                    "Line " + lineNumber
                            + ": " + fieldName
                            + " must be a valid integer. Received: "
                            + value,
                    exception
            );
        }
    }

    private int parsePositiveInteger(
            String value,
            String fieldName,
            int lineNumber
    ) {
        int number = parseInteger(value, fieldName, lineNumber);

        if (number <= 0) {
            throw new BoardFormatException(
                    "Line " + lineNumber
                            + ": " + fieldName
                            + " must be a positive integer. Received: "
                            + number
            );
        }

        return number;
    }

    private String[] readTokens(
            List<String> lines,
            int[] cursor,
            int expectedCount
    ) {
        while (cursor[0] < lines.size()) {

            int lineNumber = cursor[0] + 1;
            String line = lines.get(cursor[0]);

            cursor[0]++;

            if (line.isBlank()) {
                continue;
            }

            String[] tokens = line.split("\\s+");

            if (tokens.length != expectedCount) {
                throw new BoardFormatException(
                        "Line " + lineNumber
                                + ": Invalid number of values. Expected "
                                + expectedCount
                                + ", received "
                                + tokens.length
                                + "."
                );
            }

            return tokens;
        }

        throw new BoardFormatException(
                "Unexpected end of file at line "
                        + (cursor[0] + 1)
                        + "."
        );
    }
}
