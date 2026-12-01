package projectRushhour.game;
import projectRushhour.model.Board;
import projectRushhour.model.Direction;
import projectRushhour.model.Exit;
import projectRushhour.model.Orientation;
import projectRushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * A Rush Hour játék menetét és parancsait kezeli.
 * Az osztály beolvassa a játékos parancsait, kezeli a játékos és a gép
 * körét, valamint együttműködik a pályát és a ranglistát kezelő osztályokkal.
 * A mozgási szabályokat a Board ellenőrzi.
 */
public class Game {

    /** A játékmenet eseményeinek és hibáinak naplózója. */
    private static final Logger LOGGER =
            LoggerFactory.getLogger(Game.class);

    /** A játékos konzolos bemenetét olvassa. */
    private final Scanner scanner = new Scanner(System.in);

    /** A gépi játékos szabályos lépéseit választja ki. */
    private final AIPlayer aiPlayer;

    /** A játékosok győzelmeit tárolja és a ranglistát jeleníti meg. */
    private final HighScoreRepository highScoreRepository;

    /** A pályák betöltését és mentését végzi. */
    private final BoardFileRepository repository;

    /** Az aktuális játék játéktáblája. */
    private Board board;

    /**
     * Létrehoz egy játékot az alapértelmezett függőségekkel.
     * A ranglistát a helyi H2-adatbázis, a pályakezelést a
     * BoardFileRepository, a gépi játékost pedig az
     * AIPlayer végzi.
     */
    public Game() {
        this(
                new HighScoreRepository(),
                new AIPlayer(),
                new BoardFileRepository());
    }

    /**
     * Létrehoz egy játékot megadott függőségekkel.

     * @param highScoreRepository a győzelmeket kezelő repository
     * @param aiPlayer a gépi játékos
     * @param repository a pályák betöltését és mentését végző repository
     */
    Game(
            HighScoreRepository highScoreRepository,
            AIPlayer aiPlayer,
            BoardFileRepository repository) {
        this.highScoreRepository = highScoreRepository;
        this.aiPlayer = aiPlayer;
        this.repository = repository;
    }

    /**
     * Elindítja a játékot és feldolgozza a játékos parancsait.
     * Betölti a kezdőpályát, kiírja az útmutatót, majd parancsciklusban
     * kezeli a játékos bemenetét. A ciklus a kilépési parancsig vagy valamelyik
     * céljátékos győzelméig tart.
     */
    public void start() {
        if (!loadStartingBoard()) {
            return;
        }
        printInstructions();

        boolean running = true;

        while (running) {
            board.printBoard();

            System.out.print("Parancs: ");
            String command = scanner.nextLine().trim().toLowerCase();
            LOGGER.info("Játékosparancs: {}", command);

            if (command.equals("move")) {
                playerTurn();
            } else if (command.equals("board")) {
                board.printBoard();
            } else if (command.equals("save")) {
                saveBoard();
            } else if (command.equals("load")) {
                loadBoard();
            } else if (command.equals("scores")) {
                highScoreRepository.printTopScores();
            } else if (command.equals("exit")) {
                running = false;
            } else {
                System.out.println("Ismeretlen parancs.");
                LOGGER.warn("Ismeretlen játékosparancs: {}", command);
            }

            // Minden parancs után ellenőrizzük, véget ért-e a játék.
            if (board.isGameWon()) {
                playerWon();
                LOGGER.info("A játékos megnyerte a játékot.");
                running = false;
            } else if (board.isAiWon()) {
                System.out.println("A gép nyert!");
                LOGGER.info("A gépi játékos megnyerte a játékot.");
                running = false;
            }
        }

        System.out.println("A játék véget ért.");
    }
    /**
     * Betölti az alapértelmezett pályát.
     * Ha a pálya betöltése IOException kivétellel meghiúsul, a hiba
     * naplózásra kerül, és a játék üres, 6 soros és 12 oszlopos táblával
     * folytatódik.
     *
     * @return jelenleg minden esetben true, mert betöltési hiba esetén
     *     is létrejön a tartalék tábla
     */
    private boolean loadStartingBoard() {
        try {
            board = repository.loadDefault();
        } catch (IOException e) {
            LOGGER.error("Az alapértelmezett pálya betöltése sikertelen.", e);
            System.out.println(
                    "Nem sikerült betölteni az alap pályát: "
                            + e.getMessage());
            System.out.println("Üres 6x12-os táblával indul a játék.");
            board = new Board(6, 12);
        }

        return true;
    }

    /** Kiírja a játék elején a szerepeket és az elérhető parancsokat. */
    private void printInstructions() {
        System.out.println("=== Rush Hour ===");
        System.out.println("Te iranyitod az A járművet.");
        System.out.println("A gép járműve a B.");
        System.out.println(
                "Parancsok: move, board, save, load, scores, exit");
    }

    /**
     * Bekéri a győztes játékos nevét
     * Üres név esetén a győzelem rögzítése kimarad.
     */
    private void playerWon() {
        System.out.println("Gratulálok, nyertél!");
        System.out.print("Add meg a játékosneved: ");

        String playerName = scanner.nextLine().trim();

        if (playerName.isEmpty()) {
            System.out.println(
                    "Üres nével nem lehet menteni a győzelmet.");
            LOGGER.warn("A győzelem mentése üres játékosnév miatt kimaradt.");
        } else {
            highScoreRepository.recordWin(playerName);
            System.out.println("A gyözelmedet elmentettük.");
            LOGGER.info("Győzelem rögzítve ehhez a játékoshoz: {}", playerName);
        }

        highScoreRepository.printTopScores();
    }
    /**
     * Bekéri és megkísérli végrehajtani a játékos egy lépését.
     * Ellenőrzi a járműazonosítót, az irányt és a lépésszámot. A játékos nem
     * mozgathatja a B járművet. A szabálytalan lépés nem indít AI-kört; sikeres
     * normál lépés után a gépi játékos következik.
     */
    private void playerTurn() {
        System.out.print("Jarmű azonositója: ");
        String vehicleId = scanner.nextLine().trim().toUpperCase();

        Vehicle vehicle = board.getVehicleById(vehicleId);

        if (vehicle == null) {
            System.out.println("Nincs ilyen jarmű.");
            LOGGER.warn("Ismeretlen járműazonosító: {}", vehicleId);
            return;
        }

        // A B járművet csak a gép irányíthatja.
        if (vehicleId.equals("B")) {
            System.out.println("A B járművet a gép irányitja.");
            LOGGER.warn("A játékos megpróbálta mozgatni a gép B járművét.");
            return;
        }

        Direction direction = readDirection();

        if (direction == null) {
            return;
        }

        int steps = readSteps();

        if (steps <= 0) {
            return;
        }

        // Ha A eléri a kijáratát, a tábla rögzíti a győzelmet.
        if (vehicleId.equals("A") && board.tryExit("A", direction)) {
            System.out.println("Sikerült kijutnod!");
            LOGGER.info("Az A céljármű kijutott a tábláról.");
            return;
        }

        // Ha a lépés szabálytalan, nem következik gépi lépés.
        if (!board.moveVehicle(vehicle, direction, steps)) {
            System.out.println("Ez a lépés nem szabályos.");
            LOGGER.warn(
                    "Érvénytelen lépés: jármű={}, irány={}, mezők={}",
                    vehicleId, direction, steps);
            return;
        }
        LOGGER.info(
                "Játékoslépés: jármű={}, irány={}, mezők={}",
                vehicleId, direction, steps);

        // A játékos sikeres lépése után a gép is megpróbál lépni.
        makeAiTurn();
    }
    /**
     * Bekéri és Direction értékké alakítja a mozgás irányát.
     *
     * @return a megadott irány, vagy null, ha a bemenet érvénytelen
     */
    private Direction readDirection() {
        System.out.print("Irány (UP, DOWN, LEFT, RIGHT): ");

        String input = scanner.nextLine().trim();
        try {
            return Direction.valueOf(input.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Érvénytelen irány.");
            LOGGER.warn("Érvénytelen irányt adott meg a játékos: {}", input);
            return null;
        }
    }
    /**
     * Bekéri és ellenőrzi a lépések számát.
     *
     * @return a pozitív lépésszám, vagy 0 , ha a bemenet nem egész szám,
     *     nulla vagy negatív
     */
    private int readSteps() {
        System.out.print("Lépések száma: ");

        int steps;
        String input = scanner.nextLine().trim();

        try {
            steps = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println(
                    "A lepések számának egész számnak kell lennie.");
            LOGGER.warn("A lépésszám nem egész szám: {}", input, e);
            return 0;
        }

        if (steps <= 0) {
            System.out.println("A lépések száma legalább 1 legyen.");
            LOGGER.warn("Nem pozitív lépésszámot adott meg a játékos: {}", steps);
            return 0;
        }

        return steps;
    }

    /**
     * Elvégzi a gép lépését, majd ellenőrzi, hogy a B céljármű kijutott-e.
     * Ha az AI nem tud lépni, a metódus figyelmeztetést ír ki és visszatér.
     * Sikeres AI-lépés után meghatározza a B kijáratának irányát, majd a táblával
     * ellenőrizteti a kijutást.
     */
    private void makeAiTurn() {
        boolean moved = aiPlayer.makeMove(board);

        if (!moved) {
            System.out.println("A gép nem tud szabályosan lépni.");
            LOGGER.warn("A gépi játékos nem talált végrehajtható lépést.");
            return;
        }

        Vehicle vehicleB = board.getVehicleById("B");
        Exit exitB = board.getExitB();
        if (vehicleB == null || exitB == null) {
            return;
        }

        // Megkeressük, melyik irányban van B kijárata.
        Direction exitDirection = getExitDirection(vehicleB, exitB);
        if (exitDirection != null && board.tryExit("B", exitDirection)) {
            LOGGER.info("A B céljármű kijutott a tábláról.");
        }
    }

    /**
     * Meghatározza, melyik irányban található a kijárat a tábla szélén.
     *
     * @param vehicle a kijárathoz tartozó jármű
     * @param exit a jármű kijárata
     * @return a kijutás iránya, vagy null , ha nincs megadva kijárat,
     */
    private Direction getExitDirection(Vehicle vehicle, Exit exit) {
        if (exit == null) {
            return null;
        }

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if (exit.getColumn() == 0) {
                return Direction.LEFT;
            }

            if (exit.getColumn() == board.getColumns() - 1) {
                return Direction.RIGHT;
            }
        } else {
            if (exit.getRow() == 0) {
                return Direction.UP;
            }

            if (exit.getRow() == board.getRows() - 1) {
                return Direction.DOWN;
            }
        }

        return null;
    }
    /**
     * Bekéri a mentési fájl nevét, majd elmenti az aktuális pályát.
     * Üres fájlnév esetén a művelet megszakad. Fájlírási hiba esetén a
     * felhasználó üzenetet kap, a kivétel pedig naplózásra kerül.
     */
    private void saveBoard() {
        System.out.print("Mentési fájl neve (pl. saved-board.txt): ");
        String fileName = scanner.nextLine().trim();
        LOGGER.info("Pályamentési kérés: {}", fileName);

        if (fileName.isEmpty()) {
            System.out.println("A fájlnév nem lehet üres.");
            LOGGER.warn("Pályamentés üres fájlnévvel megszakítva.");
            return;
        }

        try {
            repository.save(board, Path.of(fileName));
            System.out.println("A pálya mentése sikerült.");
            LOGGER.info("Pálya sikeresen elmentve: {}", fileName);
        } catch (IOException e) {
            System.out.println("Mentési hiba: " + e.getMessage());
            LOGGER.error("A pálya mentése sikertelen: {}", fileName, e);
        }
    }

    /**
     * Bekéri a betöltendő fájl nevét, majd betölti az abban tárolt pályát.
     * Betöltési hiba esetén az aktuális tábla változatlan marad.
     */
    private void loadBoard() {
        System.out.print("Betöltendő fájl neve: ");
        String fileName = scanner.nextLine().trim();
        LOGGER.info("Pályabetöltési kérés: {}", fileName);

        if (fileName.isEmpty()) {
            System.out.println("A fájlnév nem lehet üres.");
            LOGGER.warn("Pályabetöltés üres fájlnévvel megszakítva.");
            return;
        }

        try {
            board = repository.load(Path.of(fileName));
            System.out.println("A pálya betöltése sikerült.");
            LOGGER.info("Pálya sikeresen betöltve: {}", fileName);
        } catch (IOException e) {
            System.out.println("Betöltési hiba: " + e.getMessage());
            LOGGER.error("A pálya betöltése sikertelen: {}", fileName, e);
        }
    }
}
