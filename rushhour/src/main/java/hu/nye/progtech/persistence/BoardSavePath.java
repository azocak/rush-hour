package hu.nye.progtech.persistence;

import java.nio.file.Path;

public final class BoardSavePath {

    private static final Path SAVE_DIRECTORY =
            Path.of("saves");

    private BoardSavePath() {
    }

    public static Path resolve(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Save name cannot be empty."
            );
        }

        String normalizedName = name.trim();

        if (!normalizedName.matches(
                "[a-zA-Z0-9_-]{1,40}"
        )) {
            throw new IllegalArgumentException(
                    "Save name may contain only letters, "
                            + "numbers, hyphens and underscores."
            );
        }

        return SAVE_DIRECTORY.resolve(
                normalizedName + ".txt"
        );
    }
}