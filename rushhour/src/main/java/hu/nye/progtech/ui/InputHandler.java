
package hu.nye.progtech.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

public class InputHandler {

    private final BufferedReader reader;

    public InputHandler() {
        this(System.in);
    }

    public InputHandler(InputStream input) {
        Objects.requireNonNull(input, "Input stream cannot be null");

        this.reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8)
        );
    }

    public Optional<String> readLine() throws IOException {
        return Optional.ofNullable(reader.readLine());
    }
}
