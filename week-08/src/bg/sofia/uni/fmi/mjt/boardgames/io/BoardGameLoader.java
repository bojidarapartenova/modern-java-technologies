package bg.sofia.uni.fmi.mjt.boardgames.io;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;

public class BoardGameLoader {

    /**
     * Loads board games from the supplied Reader.
     * <p>
     * Skips the header row, blank lines and lines for which
     * BoardGame.of throws IllegalArgumentException.
     * <p>
     * Preserves the order of the valid records in the dataset.
     * <p>
     * Does not close the supplied Reader.
     *
     * @param reader the Reader containing board game data
     * @return a list of the successfully loaded board games,
     * or an empty list if there are no valid records
     * @throws IllegalArgumentException if reader is null
     * @throws IOException              if an I/O error occurs
     */
    public static List<BoardGame> load(Reader reader) throws IOException {
        if (reader == null) {
            throw new IllegalArgumentException("Reader cannot be null");
        }

        BufferedReader bufferedReader = new BufferedReader(reader);

        try {
            return bufferedReader.lines()
                .skip(1)
                .filter(l -> !l.isBlank())
                .map(l -> {
                    try {
                        return BoardGame.of(l);
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }
}