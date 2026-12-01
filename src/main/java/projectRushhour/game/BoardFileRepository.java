package projectRushhour.game;
import projectRushhour.model.Board;
import projectRushhour.model.Exit;
import projectRushhour.model.Orientation;
import projectRushhour.model.Position;
import projectRushhour.model.Vehicle;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Pályákat olvas be szövegfájlból, illetve ment szövegfájlba. */
public class BoardFileRepository {

    /**
     * Betölti a programhoz mellékelt alapértelmezett pályát.
     *
     * @return a betöltött játéktábla
     * @throws IOException ha az alapértelmezett pálya hiányzik vagy hibás
     */
    public Board loadDefault() throws IOException {
        InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("board.txt");

        if (input == null) {
            throw new IOException("A board.txt fajl nem talalhato.");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input))) {
            return parse(reader);
        }
    }

    /**
     * Betölti a megadott pályafájlt.
     *
     * @param path a pályafájl elérési útja
     * @return a betöltött játéktábla
     * @throws IOException ha a fájl nem olvasható vagy hibás
     */
    public Board load(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            return parse(reader);
        }
    }
    /**
     * Fájlba menti a pálya méretét, kijáratait és járműveit.
     *
     * @param board a mentendő játéktábla
     * @param path a célfájl elérési útja
     * @throws IOException ha a fájl nem írható
     */
    public void save(Board board, Path path) throws IOException {
        List<String> lines = new ArrayList<>();

        // Első sor: a pálya sorainak és oszlopainak száma.
        lines.add(board.getRows() + " " + board.getColumns());

        // Kijáratok
        if (board.getExitA() != null) {
            lines.add("EXIT_A " + board.getExitA().getRow()
                    + " " + board.getExitA().getColumn());
        }

        if (board.getExitB() != null) {
            lines.add("EXIT_B " + board.getExitB().getRow()
                    + " " + board.getExitB().getColumn());
        }

        // Minden jármű adatait külön sorba írjuk.
        for (Vehicle vehicle : board.getVehicles()) {
            lines.add(vehicle.getId() + " "
                    + vehicle.getOrientation() + " "
                    + vehicle.getLength() + " "
                    + vehicle.getPosition().getRow() + " "
                    + vehicle.getPosition().getColumn());
        }

        Files.write(path, lines);
    }
    /**
     * Beolvassa a fájl sorait, majd létrehozza belőlük a pályát.
     *
     * @param reader a pályaadatokat szolgáltató olvasó
     * @return a beolvasott adatokból létrehozott játéktábla
     * @throws IOException ha a fájl üres, hibás vagy hiányos adatokat tartalmaz
     */
    private Board parse(BufferedReader reader) throws IOException {
        String firstLine = reader.readLine();

        if (firstLine == null) {
            throw new IOException("A palyafajl ures.");
        }

        // Az első sorban két számnak kell lennie: sorok és oszlopok.
        String[] dimensions = splitLine(firstLine);

        if (dimensions.length != 2) {
            throw new IOException(
                    "Az elso sorban a sorok es oszlopok szamat kell megadni.");
        }

        int rows;
        int columns;

        try {
            rows = Integer.parseInt(dimensions[0]);
            columns = Integer.parseInt(dimensions[1]);
        } catch (NumberFormatException e) {
            throw new IOException("Hibas palyameret.", e);
        }

        Board board;

        try {
            board = new Board(rows, columns);
        } catch (IllegalArgumentException e) {
            throw new IOException("Hibas palyameret.", e);
        }
        // Először eltároljuk a járművek sorait.
        List<String> vehicleLines = new ArrayList<>();
        String line;

        while ((line = reader.readLine()) != null) {
            line = line.trim();

            // Az üres sorokat és a megjegyzéseket kihagyjuk.
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = splitLine(line);

            if (parts[0].equalsIgnoreCase("EXIT_A")
                    || parts[0].equalsIgnoreCase("EXIT_B")) {
                parseExit(board, parts, line);
            } else {
                vehicleLines.add(line);
            }
        }
        for (String vehicleLine : vehicleLines) {
            parseVehicle(board, vehicleLine);
        }

        // A játékhoz mindkét kijáratnak és mindkét céljárműnek léteznie kell.
        if (board.getExitA() == null || board.getExitB() == null) {
            throw new IOException("Mindket kijaratot meg kell adni.");
        }

        if (board.getVehicleById("A") == null
                || board.getVehicleById("B") == null) {
            throw new IOException("Az A es B celjarmu is kotelezo.");
        }

        return board;
    }
    /**
     * Vesszők és whitespace karakterek mentén mezőkre bont egy sort.
     *
     * @param line a feldolgozandó sor
     * @return a sor mezőinek tömbje
     */
    private String[] splitLine(String line) {
        return line.trim().split("[,\\s]+");
    }

    /**
     * Feldolgoz egy EXIT_A vagy EXIT_B kijáratsort.
     *
     * @param board a kijáratot fogadó játéktábla
     * @param parts a feldarabolt sor mezői
     * @param originalLine az eredeti sor, amely hibaüzenethez használható
     * @throws IOException ha a sor formátuma vagy valamelyik koordinátája hibás
     */
    private void parseExit(
            Board board, String[] parts, String originalLine)
            throws IOException {

        if (parts.length != 3) {
            throw new IOException("Hibas kijaratadat: " + originalLine);
        }

        try {
            int row = Integer.parseInt(parts[1]);
            int column = Integer.parseInt(parts[2]);
            Exit exit = new Exit(row, column);

            if (parts[0].equalsIgnoreCase("EXIT_A")) {
                board.setExitA(exit);
            } else {
                board.setExitB(exit);
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("Hibas kijaratadat: " + originalLine, e);
        }
    }
    /**
     * Feldolgoz egy járműadatokat tartalmazó sort.
     *
     * @param board a járművet fogadó játéktábla
     * @param line a feldolgozandó járműsor
     * @throws IOException ha a sor formátuma vagy valamelyik adata hibás
     */
    private void parseVehicle(Board board, String line) throws IOException {
        String[] parts = splitLine(line);

        if (parts.length != 5) {
            throw new IOException("Hibas jarmuadat: " + line);
        }

        try {
            String id = parts[0];
            Orientation orientation =
                    Orientation.valueOf(parts[1].toUpperCase());
            int length = Integer.parseInt(parts[2]);
            int row = Integer.parseInt(parts[3]);
            int column = Integer.parseInt(parts[4]);

            Position position = new Position(row, column);
            Vehicle vehicle = new Vehicle(
                    id, orientation, length, position);

            board.addVehicle(vehicle);
        } catch (IllegalArgumentException e) {
            throw new IOException("Hibas jarmuadat: " + line, e);
        }
    }
}
