package projectRushhour.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ranglistatárolási és -megjelenítési tesztek. */
class HighScoreRepositoryTest {

    /** A tesztek adatbázisfájljainak ideiglenes könyvtára. */
    @TempDir
    Path tempDir;

    /** Ellenőrzi a null adatbázis-URL elutasítását. */
    @Test
    void shouldRejectNullDatabaseUrl() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new HighScoreRepository(null)
        );
    }

    /** Ellenőrzi az üres adatbázis-URL elutasítását. */
    @Test
    void shouldRejectEmptyDatabaseUrl() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new HighScoreRepository("  ")
        );
    }

    /** Ellenőrzi az üres játékosnév elutasítását. */
    @Test
    void shouldRejectEmptyPlayerName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository().recordWin("")
        );
    }

    /** Ellenőrzi a null játékosnév elutasítását. */
    @Test
    void shouldRejectNullPlayerName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository().recordWin(null)
        );
    }

    /** Ellenőrzi a csak whitespace karakterekből álló név elutasítását. */
    @Test
    void shouldRejectWhitespaceOnlyPlayerName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository().recordWin("   ")
        );
    }

    /** Ellenőrzi a győzelmek összesítését és a játékosok sorrendjét. */
    @Test
    void shouldAggregateWinsAndSortPlayers() {
        HighScoreRepository repository = repository();
        repository.recordWin("Alma");
        repository.recordWin("Alma");
        repository.recordWin("Bela");
        repository.recordWin("Bela");
        repository.recordWin("Zoli");

        String output = captureOutput(repository::printTopScores);

        assertTrue(output.contains("Alma - 2 gyozelem"));
        assertTrue(output.contains("Bela - 2 gyozelem"));
        assertTrue(output.contains("Zoli - 1 gyozelem"));
        assertTrue(
                output.indexOf("Alma") < output.indexOf("Bela"));
        assertTrue(
                output.indexOf("Bela") < output.indexOf("Zoli"));
    }

    /** Ellenőrzi az üres ranglistához tartozó tájékoztató üzenetet. */
    @Test
    void shouldDisplayMessageWhenNoWinsExist() {
        String output = captureOutput(repository()::printTopScores);

        assertTrue(output.contains("=== Ranglista ==="));
        assertTrue(output.contains("Meg nincs rogzitett gyozelem."));
    }

    /**
     * Létrehoz egy, a tesztekhez elkülönített adatbázist használó repositoryt.
     *
     * @return a tesztadatbázishoz kapcsolódó ranglista-repository
     */
    private HighScoreRepository repository() {
        String databasePath = tempDir.resolve("scores")
                .toAbsolutePath()
                .toString()
                .replace('\\', '/');
        String url = "jdbc:h2:file:" + databasePath;
        return new HighScoreRepository(url);
    }

    /**
     * Végrehajt egy műveletet, és visszaadja az általa kiírt konzolszöveget.
     *
     * @param action a végrehajtandó művelet
     * @return a művelet közben rögzített szabványos kimenet
     */
    private String captureOutput(Runnable action) {
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(
                    capturedOutput, true, StandardCharsets.UTF_8));
            action.run();
            return capturedOutput.toString(StandardCharsets.UTF_8);
        } finally {
            System.setOut(originalOutput);
        }
    }
}
