package projectRushhour.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import projectRushhour.model.Board;
import projectRushhour.model.Direction;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** A konzolos játék parancsainak integrációs tesztjei. */
class GameTest {

    /** A tesztekhez fájlokat és az adatbázist tároló ideiglenes könyvtár. */
    @TempDir
    Path tempDir;

    /** Ellenőrzi a játék elindítását és az exit paranccsal való lezárását. */
    @Test
    void shouldStartAndExitGame() {
        String output = runGameWithInput("exit\n");

        assertTrue(output.contains("=== Rush Hour ==="));
        assertTrue(output.contains("A játék véget ért."));
    }

    /** Ellenőrzi a játéktábla megjelenítését. */
    @Test
    void shouldDisplayBoard() {
        String output = runGameWithInput("board\nexit\n");

        assertTrue(output.contains("Jelenlegi palya:"));
        assertTrue(output.contains("A A"));
    }

    /** Ellenőrzi a scores parancs ranglistamegjelenítését. */
    @Test
    void shouldDisplayScores() {
        String output = runGameWithInput("scores\nexit\n");

        assertTrue(output.contains("=== Ranglista ==="));
        assertTrue(output.contains("Meg nincs rogzitett gyozelem."));
    }

    /** Ellenőrzi az ismeretlen parancsra adott visszajelzést. */
    @Test
    void shouldReportUnknownCommand() {
        String output = runGameWithInput("unknown\nexit\n");

        assertTrue(output.contains("Ismeretlen parancs."));
    }

    /** Ellenőrzi a nem létező járműazonosító kezelését. */
    @Test
    void shouldReportUnknownVehicle() {
        String output = runGameWithInput("move\nX\nexit\n");

        assertTrue(output.contains("Nincs ilyen jarmű."));
    }

    /** Ellenőrzi, hogy a játékos nem mozgathatja a B járművet. */
    @Test
    void shouldPreventPlayerFromMovingAiVehicle() {
        String output = runGameWithInput("move\nB\nexit\n");

        assertTrue(output.contains("A B járművet a gép irányitja."));
    }

    /** Ellenőrzi az érvénytelen mozgási irány visszajelzését. */
    @Test
    void shouldReportInvalidDirection() {
        String output = runGameWithInput("move\nA\nDIAGONAL\nexit\n");

        assertTrue(output.contains("Érvénytelen irány."));
    }

    /** Ellenőrzi a nem egész lépésszám visszautasítását. */
    @Test
    void shouldReportNonNumericStepCount() {
        String output = runGameWithInput("move\nA\nRIGHT\nabc\nexit\n");

        assertTrue(output.contains(
                "A lepések számának egész számnak kell lennie."));
    }

    /** Ellenőrzi a nulla lépésszám visszautasítását. */
    @Test
    void shouldRejectZeroStepCount() {
        String output = runGameWithInput("move\nA\nRIGHT\n0\nexit\n");

        assertTrue(output.contains("A lépések száma legalább 1 legyen."));
    }

    /** Ellenőrzi a negatív lépésszám visszautasítását. */
    @Test
    void shouldRejectNegativeStepCount() {
        String output = runGameWithInput("move\nA\nRIGHT\n-1\nexit\n");

        assertTrue(output.contains("A lépések száma legalább 1 legyen."));
    }

    /** Ellenőrzi, hogy a játék által mentett pálya visszatölthető formátumú. */
    @Test
    void shouldSaveCurrentBoardInLoadableFormat() throws Exception {
        Path file = tempDir.resolve("saved-board.txt");
        String output = runGameWithInput(
                "save\n" + file + "\nexit\n");

        assertTrue(output.contains("A pálya mentése sikerült."));
        assertTrue(Files.exists(file));
        assertTrue(Files.readString(file).startsWith("6 12"));
        assertTrue(Files.readString(file).contains("EXIT_A 2 11"));
    }

    /** Ellenőrzi a pálya játék közbeni betöltését és megjelenítését. */
    @Test
    void shouldLoadBoardAndDisplayItsContents() throws Exception {
        Path file = tempDir.resolve("small-board.txt");
        Files.writeString(file, """
                4 8
                EXIT_A 1 7
                EXIT_B 2 0
                A HORIZONTAL 2 1 0
                B HORIZONTAL 1 2 2
                """);

        String output = runGameWithInput(
                "load\n" + file + "\nexit\n");

        assertTrue(output.contains("A pálya betöltése sikerült."));
        assertTrue(output.contains("A A . . . . . a"));
        assertTrue(output.contains("b . B . . . . ."));
    }

    /** Ellenőrzi az üres 6×12-es táblára történő tartalék indulást. */
    @Test
    void shouldStartWithEmptyBoardWhenDefaultBoardCannotLoad() throws IOException {
        BoardFileRepository missingRepository = new BoardFileRepository() {
            @Override
            public Board loadDefault() throws IOException {
                throw new IOException("Pályafájl nem található.");
            }
        };

        String output = runGameWithInput(
                "exit\n", new AIPlayer(), missingRepository);

        assertTrue(output.contains("Üres 6x12-os táblával indul a játék."));
        assertTrue(output.contains("A játék véget ért."));
    }

    /** Ellenőrzi a játékos győzelmének névvel történő rögzítését. */
    @Test
    void shouldRecordPlayerWinAfterTargetLeavesBoard() throws Exception {
        Path file = tempDir.resolve("player-win-board.txt");
        Files.writeString(file, """
                6 12
                EXIT_A 2 11
                EXIT_B 3 0
                A HORIZONTAL 2 2 9
                B HORIZONTAL 2 3 0
                C HORIZONTAL 2 3 2
                D HORIZONTAL 2 3 4
                E HORIZONTAL 2 3 6
                F HORIZONTAL 2 3 8
                G HORIZONTAL 2 3 10
                """);
        AIPlayer noMovePlayer = new AIPlayer() {
            @Override
            public boolean makeMove(Board board) {
                return false;
            }
        };

        String output = runGameWithInput(
                "load\n" + file
                        + "\nmove\nA\nRIGHT\n1"
                        + "\nmove\nA\nRIGHT\n1\nAda\n",
                noMovePlayer,
                new BoardFileRepository());

        assertTrue(output.contains("Gratulálok, nyertél!"));
        assertTrue(output.contains("Ada - 1 gyozelem"));
    }

    /** Ellenőrzi a gépi győzelem felismerését jobb oldali kijáratnál. */
    @Test
    void shouldDetectAiWinThroughRightExit() throws Exception {
        Path file = tempDir.resolve("ai-right-exit-board.txt");
        Files.writeString(file, """
                6 12
                EXIT_A 2 11
                EXIT_B 3 11
                A HORIZONTAL 2 2 0
                B HORIZONTAL 2 3 10
                C HORIZONTAL 2 4 0
                """);
        AIPlayer movesAnotherVehicle = moveVehicleRight("C");

        String output = runGameWithInput(
                "load\n" + file + "\nmove\nA\nRIGHT\n1\n",
                movesAnotherVehicle,
                new BoardFileRepository());

        assertTrue(output.contains("A gép nyert!"));
    }

    /** Ellenőrzi a gépi győzelem felismerését alsó kijáratnál. */
    @Test
    void shouldDetectAiWinThroughBottomExit() throws Exception {
        Path file = tempDir.resolve("ai-bottom-exit-board.txt");
        Files.writeString(file, """
                6 12
                EXIT_A 2 11
                EXIT_B 5 0
                A HORIZONTAL 2 2 0
                B VERTICAL 2 4 0
                C HORIZONTAL 2 3 2
                """);
        AIPlayer movesAnotherVehicle = moveVehicleRight("C");

        String output = runGameWithInput(
                "load\n" + file + "\nmove\nA\nRIGHT\n1\n",
                movesAnotherVehicle,
                new BoardFileRepository());

        assertTrue(output.contains("A gép nyert!"));
    }

    /** Ellenőrzi az üres mentési fájlnév elutasítását. */
    @Test
    void shouldRejectEmptySaveFileName() {
        String output = runGameWithInput("save\n\nexit\n");

        assertTrue(output.contains("A fájlnév nem lehet üres."));
    }

    /** Ellenőrzi az üres betöltési fájlnév elutasítását. */
    @Test
    void shouldRejectEmptyLoadFileName() {
        String output = runGameWithInput("load\n\nexit\n");

        assertTrue(output.contains("A fájlnév nem lehet üres."));
    }

    /** Ellenőrzi a másik jármű által blokkolt játékoslépés elutasítását. */
    @Test
    void shouldRejectMoveBlockedByAnotherVehicle() {
        String output = runGameWithInput(
                "move\nA\nRIGHT\n5\nexit\n");

        assertTrue(output.contains("Ez a lépés nem szabályos."));
    }

    /** Ellenőrzi a jármű tájolásával ellentétes lépés elutasítását. */
    @Test
    void shouldRejectMoveInWrongOrientation() {
        String output = runGameWithInput("move\nA\nUP\n1\nexit\n");

        assertTrue(output.contains("Ez a lépés nem szabályos."));
    }

    /**
     * Lefuttatja a játékot a megadott konzolbemenettel, alapértelmezett
     * tesztfüggőségekkel.
     *
     * @param input a játéknak átadandó bemeneti sorok
     * @return a futás során rögzített konzolkimenet
     */
    private String runGameWithInput(String input) {
        return runGameWithInput(
                input, new AIPlayer(), new BoardFileRepository());
    }

    /**
     * Lefuttatja a játékot szimulált bemenettel és megadott függőségekkel.
     *
     * @param input a játéknak átadandó bemeneti sorok
     * @param aiPlayer a teszt során használt gépi játékos
     * @param repository a teszt során használt pályarepository
     * @return a futás során rögzített konzolkimenet
     */
    private String runGameWithInput(
            String input, AIPlayer aiPlayer, BoardFileRepository repository) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(
                    input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(
                    capturedOutput, true, StandardCharsets.UTF_8));

            new Game(scoreRepository(), aiPlayer, repository).start();
            return capturedOutput.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    /**
     * Létrehoz egy, az ideiglenes tesztkönyvtárhoz tartozó ranglista-repositoryt.
     *
     * @return a tesztadatbázist használó repository
     */
    private HighScoreRepository scoreRepository() {
        String databasePath = tempDir.resolve("scores")
                .toAbsolutePath()
                .toString()
                .replace('\\', '/');
        return new HighScoreRepository("jdbc:h2:file:" + databasePath);
    }

    /**
     * Olyan teszt-AI-t hoz létre, amely a megadott járművet egy mezővel jobbra
     * próbálja mozgatni.
     *
     * @param vehicleId a teszt-AI által mozgatandó jármű azonosítója
     * @return a determinisztikus lépést végző AI
     */
    private AIPlayer moveVehicleRight(String vehicleId) {
        return new AIPlayer() {
            @Override
            public boolean makeMove(Board board) {
                return board.moveVehicle(
                        board.getVehicleById(vehicleId),
                        Direction.RIGHT,
                        1);
            }
        };
    }
}
