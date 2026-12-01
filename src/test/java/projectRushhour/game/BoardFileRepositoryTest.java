package projectRushhour.game;
import projectRushhour.model.Board;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A pályafájl betöltését és mentését ellenőrző tesztek.
 */
class BoardFileRepositoryTest {

    /** A tesztekhez használt, JUnit által létrehozott ideiglenes könyvtár. */
    @TempDir
    Path tempDir;

    /** A pályafájl-műveleteket végző tesztelt repository. */
    private final BoardFileRepository repository = new BoardFileRepository();

    /** Ellenőrzi a classpath alapértelmezett pálya betöltését. */
    @Test
    void shouldLoadDefaultBoard() throws IOException {
        // Betöltjük az alapértelmezett pályát.
        Board board = repository.loadDefault();

        // Ellenőrizzük, hogy a pálya és a szükséges elemek léteznek.
        assertNotNull(board);
        assertEquals(6, board.getRows());
        assertEquals(12, board.getColumns());
        assertNotNull(board.getVehicleById("A"));
        assertNotNull(board.getVehicleById("B"));
        assertNotNull(board.getExitA());
        assertNotNull(board.getExitB());
    }
    /** Ellenőrzi, hogy a mentett pálya visszatölthető és azonos marad. */
    @Test
    void shouldSaveAndLoadBoard() throws IOException {
        // Betöltjük az eredeti pályát, és létrehozzuk a tesztfájl helyét.
        Board original = repository.loadDefault();
        Path file = tempDir.resolve("test-board.txt");

        // Elmentjük, majd újra betöltjük a pályát.
        repository.save(original, file);
        Board loaded = repository.load(file);

        // Ellenőrizzük, hogy a pálya mérete és járműszáma nem változott.
        assertEquals(original.getRows(), loaded.getRows());
        assertEquals(original.getColumns(), loaded.getColumns());
        assertEquals(original.getVehicleCount(), loaded.getVehicleCount());

        // Minden jármű minden mentett adata maradjon változatlan.
        for (var originalVehicle : original.getVehicles()) {
            var loadedVehicle = loaded.getVehicleById(originalVehicle.getId());
            assertNotNull(loadedVehicle);
            assertEquals(originalVehicle.getOrientation(), loadedVehicle.getOrientation());
            assertEquals(originalVehicle.getLength(), loadedVehicle.getLength());
            assertEquals(originalVehicle.getPosition(), loadedVehicle.getPosition());
            assertEquals(
                    originalVehicle.getPosition().hashCode(),
                    loadedVehicle.getPosition().hashCode());
        }

        // Mindkét kijárat koordinátája maradjon változatlan.
        assertEquals(original.getExitA(), loaded.getExitA());
        assertEquals(original.getExitB(), loaded.getExitB());
    }
    /** Ellenőrzi az üres pályafájl elutasítását. */
    @Test
    void shouldRejectEmptyBoardFile() throws IOException {
        Path file = tempDir.resolve("empty.txt");

        // Létrehozunk egy üres fájlt.
        Files.writeString(file, "");

        // Üres fájl betöltésekor IOException kivételt várunk.
        assertThrows(
                IOException.class,
                () -> repository.load(file)
        );
    }

    /** Ellenőrzi a hibás pályaméretet tartalmazó fájl elutasítását. */
    @Test
    void shouldRejectInvalidDimensions() throws IOException {
        Path file = tempDir.resolve("invalid-dimensions.txt");

        // A méret helyett szöveget írunk a fájlba.
        Files.writeString(file, "six six");

        // A hibás méretadatokat a betöltésnek el kell utasítania.
        assertThrows(
                IOException.class,
                () -> repository.load(file)
        );
    }

    /** Ellenőrzi a kötelező kijáratok hiányának kezelését. */
    @Test
    void shouldRejectMissingExits() throws IOException {
        Path file = tempDir.resolve("missing-exits.txt");

        // A fájlban nincs megadva egyik kijárat sem.
        Files.writeString(file, """
                6 12
                A HORIZONTAL 2 2 1
                B HORIZONTAL 1 3 2
                """);

        // A hiányzó kijáratok miatt a betöltésnek hibát kell jeleznie.
        assertThrows(
                IOException.class,
                () -> repository.load(file)
        );
    }
    /** Ellenőrzi a kötelező céljármű hiányának kezelését. */
    @Test
    void shouldRejectMissingTargetVehicle() throws IOException {
        Path file = tempDir.resolve("missing-target.txt");

        // Az A jármű szerepel, de a B jármű hiányzik.
        Files.writeString(file, """
                6 12
                EXIT_A 2 11
                EXIT_B 3 0
                A HORIZONTAL 2 2 1
                """);

        // A hiányzó céljármű miatt a betöltésnek kivételt kell dobnia.
        assertThrows(
                IOException.class,
                () -> repository.load(file)
        );
    }

    /** Ellenőrzi az érvénytelen járműtájolás elutasítását. */
    @Test
    void shouldRejectInvalidVehicleOrientation() throws IOException {
        Path file = tempDir.resolve("invalid-orientation.txt");

        // Az A járműnek érvénytelen, átlós irányt adunk meg.
        Files.writeString(file, """
                6 12
                EXIT_A 2 11
                EXIT_B 3 0
                A DIAGONAL 2 2 1
                B HORIZONTAL 1 3 2
                """);

        // A betöltésnek el kell utasítania az ismeretlen irányt.
        assertThrows(
                IOException.class,
                () -> repository.load(file)
        );
    }
}
