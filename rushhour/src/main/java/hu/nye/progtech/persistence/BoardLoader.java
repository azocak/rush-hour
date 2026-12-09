package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BoardLoader {

    private final BoardFileParser parser;

    public BoardLoader() {
        this(new BoardFileParser());
    }

    public BoardLoader(BoardFileParser parser) {
        this.parser = Objects.requireNonNull(parser, "parser");
    }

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
        return parser.parse(readLines(inputStream));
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
                lines.add(line);
            }
        }

        return lines;
    }
}
