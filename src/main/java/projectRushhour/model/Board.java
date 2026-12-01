package projectRushhour.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Rush Hour jatek jatektablajat kezelo osztaly.
 * Tarolja a jarmuveket es a kijaratokat, ellenorzi
 * a jarmuvek mozgatasat, valamint kezeli a gyozelmi allapotot.
 */

public class Board {

    /** A játéktábla sorainak száma. */
    private final int rows;

    /** A játéktábla oszlopainak száma. */
    private final int columns;

    /** A táblán található járművek listája. */
    private final List<Vehicle> vehicles;

    /** Az A céljármű kijárata. */
    private Exit exitA;

    /** A B céljármű kijárata. */
    private Exit exitB;

    /** Azt jelzi, hogy az A céljármű kijutott-e. */
    private boolean aWon;

    /** Azt jelzi, hogy a B céljármű kijutott-e. */
    private boolean bWon;

    /**
     * Letrehoz egy negyzet alaku jatektablat.
     *
     * @param size A palya sorainak es oszlopainak szama.
     */

    public Board(int size) {
        this(size, size);
    }

    /**
     * Letrehoz egy jatektablat a megadott sor- es oszlopszammal.
     *
     * @param size A palya sorainak es oszlopainak szama.
     * @throws IllegalArgumentException Ha valamelyik meret nem pozitiv.
     */

    public Board(int rows, int columns) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException(
                    "A palya merete pozitiv legyen.");
        }
        this.rows = rows;
        this.columns = columns;
        this.vehicles = new ArrayList<>();
    }

    /**
     * Visszaadja a palya meretet a sorok szama alapjan.
     *
     * @return A palya sorainak szama.
     */
    public int getSize() {
        return rows;
    }


    /**
     * Visszaadja a palya sorainak szamat.
     *
     * @return A sorok szama.
     */

    public int getRows() {
        return rows;
    }

    /**
     * Visszaadja a palya oszlopainak szamat.
     *
     * @return Az oszlopok szama.
     */

    public int getColumns() {
        return columns;
    }

    /**
     * Visszaadja a palyan talalhato jarmuvek szamat.
     *
     * @return A jarmuvek darabszama.
     */

    public int getVehicleCount() {
        return vehicles.size();
    }

    /**
     * Visszaadja a jarmuvek listajanak nem modositathato nezetét.
     *
     * @return A jarmuveket tartalmazo lista nem modositathato nezete.
     */
    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    /**
     * Torli a palyan talalhato osszes jarmuvet,
     * es visszaallitja a gyozelmi allapotokat.
     */
    public void clearVehicles() {
        vehicles.clear();
        aWon = false;
        bWon = false;
    }

    /**
     * Beallitja az A jarmu kijaratajat.
     *
     * @param exit Az A jarmuhoz tartozo kijarat.
     * @throws IllegalArgumentException Ha a kijarat ervenytelen.
     */
    public void setExitA(Exit exit) {
        validateExit(exit);
        exitA = exit;
    }

    /**
     * Beallitja a B jarmu kijaratajat.
     *
     * @param exit A B jarmuhoz tartozo kijarat.
     * @throws IllegalArgumentException Ha a kijarat ervenytelen.
     */
    public void setExitB(Exit exit) {
        validateExit(exit);
        exitB = exit;
    }

    /**
     * Visszaadja az A jarmu kijaratajat.
     *
     * @return Az A jarmu kijarata.
     */

    public Exit getExitA() {
        return exitA;
    }

    /**
     * Visszaadja a B jarmu kijaratajat.
     *
     * @return A B jarmu kijarata.
     */

    public Exit getExitB() {
        return exitB;
    }

    /**
     * Hozzaad egy uj jarmuvet a jatektablahoz.
     * Ellenorzi az egyedi azonositot es a jarmu ervenyes poziciojat.
     *
     * @param vehicle A hozzaadni kivant jarmu.
     * @throws IllegalArgumentException Ha a jarmu null, azonositoja
     *         mar letezik, vagy a pozicioja ervenytelen.
     */
    public void addVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException(
                    "A jarmu nem lehet null.");
        }

        if (getVehicleById(vehicle.getId()) != null) {
            throw new IllegalArgumentException(
                    "Ismetlodo jarmuazonosito: " + vehicle.getId());
        }

        // Hozzáadjuk, hogy az ellenőrzés a többi járművel is összevesse.
        vehicles.add(vehicle);

        if (!isPositionValid(vehicle)) {
            // Hibás jármű esetén visszavonjuk a hozzáadást.
            vehicles.remove(vehicle);
            throw new IllegalArgumentException(
                    "Ervenytelen jarmupozicio: " + vehicle.getId());
        }
    }

    /**
     * Megkeres egy jarmuvet az azonositoja alapjan.
     *
     * @param id A keresett jarmu azonositja.
     * @return A megtalalt jarmu, vagy null, ha nincs ilyen jarmu.
     */

    public Vehicle getVehicleById(String id) {
        if (id == null) {
            return null;
        }

        for (Vehicle vehicle : vehicles) {
            if (vehicle.getId().equalsIgnoreCase(id)) {
                return vehicle;
            }
        }

        return null;
    }
    /**
     * Ellenorzi, hogy a jarmu egy mezovel elmozdithato-e
     * a megadott iranyba.
     *
     * @param vehicle A mozgatni kivant jarmu.
     * @param direction A mozgas iranya.
     * @return true, ha a mozgas szabalyos, kulonben false.
     */

    public boolean canMove(Vehicle vehicle, Direction direction) {
        return canMove(vehicle, direction, 1);
    }

    /**
     * Ellenorzi, hogy a jarmu a megadott szamu mezovel
     * elmozdithato-e a megadott iranyba.
     *
     * @param vehicle A mozgatni kivant jarmu.
     * @param direction A mozgas iranya.
     * @param steps A mozgas lepeseinek szama.
     * @return true, ha minden lepest szabalyosan megtehet,
     *         kulonben false.
     */

    public boolean canMove(
            Vehicle vehicle, Direction direction, int steps) {

        // Érvénytelen adatokkal nem lehet lépni.
        if (vehicle == null || direction == null || steps <= 0) {
            return false;
        }

        // Csak a táblán szereplő jármű mozgatható.
        if (!vehicles.contains(vehicle)) {
            return false;
        }

        // A vízszintes jármű csak jobbra-balra,
        // a függőleges csak fel-le mozoghat.
        if (!directionMatches(vehicle, direction)) {
            return false;
        }

        int row = vehicle.getPosition().getRow();
        int column = vehicle.getPosition().getColumn();

        // Egyesével végigpróbáljuk a lépéseket.
        // Így azt is észrevesszük, ha útközben akadály van.
        for (int i = 0; i < steps; i++) {
            if (direction == Direction.LEFT) {
                column--;
            } else if (direction == Direction.RIGHT) {
                column++;
            } else if (direction == Direction.UP) {
                row--;
            } else if (direction == Direction.DOWN) {
                row++;
            }

            // Ha bármelyik köztes helyzet hibás, a teljes lépés hibás.
            if (!isPositionValidAt(vehicle, row, column)) {
                return false;
            }
        }

        return true;
    }
    /**
     * Egy mezovel elmozditja a megadott jarmuvet.
     *
     * @param vehicle A mozgatni kivant jarmu.
     * @param direction A mozgas iranya.
     * @return true, ha a mozgas sikeres, kulonben false.
     */

    public boolean moveVehicle(Vehicle vehicle, Direction direction) {
        return moveVehicle(vehicle, direction, 1);
    }

    /**
     * A megadott szamu mezovel elmozditja a jarmuvet,
     * ha a teljes mozgas szabalyos.
     *
     * @param vehicle A mozgatni kivant jarmu.
     * @param direction A mozgas iranya.
     * @param steps A mozgas lepeseinek szama.
     * @return true, ha a mozgas sikeres, kulonben false.
     */
    public boolean moveVehicle(
            Vehicle vehicle, Direction direction, int steps) {

        if (!canMove(vehicle, direction, steps)) {
            return false;
        }

        Position position = vehicle.getPosition();
        int newRow = position.getRow();
        int newColumn = position.getColumn();

        if (direction == Direction.LEFT) {
            newColumn -= steps;
        } else if (direction == Direction.RIGHT) {
            newColumn += steps;
        } else if (direction == Direction.UP) {
            newRow -= steps;
        } else if (direction == Direction.DOWN) {
            newRow += steps;
        }

        vehicle.setPosition(new Position(newRow, newColumn));
        return true;
    }

    /**
     * Ellenorzi, hogy a megadott mozgasi irany megfelel-e
     * a jarmu tajolasanak.
     *
     * @param vehicle Az ellenorizni kivant jarmu.
     * @param direction A mozgas iranya.
     * @return true, ha az irany megfelelo, kulonben false.
     */
    private boolean directionMatches(
            Vehicle vehicle, Direction direction) {

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT
                    || direction == Direction.RIGHT;
        }

        return direction == Direction.UP || direction == Direction.DOWN;
    }

    /**
     * Ellenorzi, hogy a jarmu aktualis pozicioja ervenyes-e
     * a jatektablan.
     *
     * @param vehicle Az ellenorizni kivant jarmu.
     * @return true, ha a pozicio ervenyes, kulonben false.
     */

    private boolean isPositionValid(Vehicle vehicle) {
        return isPositionValidAt(
                vehicle,
                vehicle.getPosition().getRow(),
                vehicle.getPosition().getColumn());
    }

    /**
     * Ellenorzi, hogy a jarmu a megadott pozicioban
     * a palyan belul helyezkedik-e el, es nem utkozik-e
     * masik jarmuvel.
     *
     * @param vehicle Az ellenorizni kivant jarmu.
     * @param row A vizsgalt kezdo sor.
     * @param column A vizsgalt kezdo oszlop.
     * @return true, ha a pozicio ervenyes, kulonben false.
     */

    private boolean isPositionValidAt(
            Vehicle vehicle, int row, int column) {

        int length = vehicle.getLength();

        // A jármű nem kerülhet negatív sorba vagy oszlopba.
        if (row < 0 || column < 0) {
            return false;
        }

        // Ellenőrizzük a tábla határait a jármű iránya szerint.
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if (row >= rows || column + length > columns) {
                return false;
            }
        } else {
            if (column >= columns || row + length > rows) {
                return false;
            }
        }
        // Végignézzük a jármű által elfoglalt összes mezőt.
        for (int i = 0; i < length; i++) {
            int checkRow = row;
            int checkColumn = column;

            if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
                checkColumn = column + i;
            } else {
                checkRow = row + i;
            }

            // Ha egy mezőn másik jármű áll, ez a helyzet nem szabályos.
            if (isCellOccupiedByOtherVehicle(
                    checkRow, checkColumn, vehicle)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Ellenorzi, hogy a megadott mezo foglalt-e egy masik jarmu altal.
     *
     * @param row A vizsgalt sor.
     * @param column A vizsgalt oszlop.
     * @param movingVehicle Az eppen mozgatott jarmu,
     *                      amelyet nem kell utkozesnek tekinteni.
     * @return true, ha masik jarmu foglalja a mezot,
     *         kulonben false.
     */

    private boolean isCellOccupiedByOtherVehicle(
            int row, int column, Vehicle movingVehicle) {

        for (Vehicle other : vehicles) {
            // A mozgó járművet nem szabad saját magával ütköztetni.
            if (other == movingVehicle) {
                continue;
            }

            int otherRow = other.getPosition().getRow();
            int otherColumn = other.getPosition().getColumn();

            // Végignézzük a másik jármű összes elfoglalt mezőjét.
            for (int i = 0; i < other.getLength(); i++) {
                int occupiedRow = otherRow;
                int occupiedColumn = otherColumn;

                if (other.getOrientation() == Orientation.HORIZONTAL) {
                    occupiedColumn = otherColumn + i;
                } else {
                    occupiedRow = otherRow + i;
                }

                if (occupiedRow == row && occupiedColumn == column) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Ellenorzi, hogy a kijarat a jatektabla hatarain belul van-e.
     *
     * @param exit Az ellenorizni kivant kijarat.
     * @throws IllegalArgumentException Ha a kijarat null
     *         vagy a palyan kivul helyezkedik el.
     */

    private void validateExit(Exit exit) {
        if (exit == null
                || exit.getRow() < 0
                || exit.getColumn() < 0
                || exit.getRow() >= rows
                || exit.getColumn() >= columns) {
            throw new IllegalArgumentException(
                    "A kijarat a palyan kivul van.");
        }
    }
    /**
     * Ellenorzi, hogy az A vagy B jarmu teljesiti-e
     * a kijutasi felteteleket a hozza tartozo kijaratnal.
     *
     * @param vehicleId A kijutni kivant jarmu azonositja.
     * @param direction A kijutas iranya.
     * @return true, ha a kijutasi feltetelek teljesulnek,
     *         kulonben false.
     */

    public boolean tryExit(String vehicleId, Direction direction) {
        if (vehicleId == null || direction == null) {
            return false;
        }

        Vehicle vehicle = getVehicleById(vehicleId);

        if (vehicle == null) {
            return false;
        }

        // A és B külön kijáratot használ.
        Exit exit;

        if (vehicleId.equalsIgnoreCase("A")) {
            exit = exitA;
        } else if (vehicleId.equalsIgnoreCase("B")) {
            exit = exitB;
        } else {
            // Más jármű nem fejezheti be a játékot.
            return false;
        }

        if (exit == null || !directionMatches(vehicle, direction)) {
            return false;
        }
        int row = vehicle.getPosition().getRow();
        int column = vehicle.getPosition().getColumn();
        int length = vehicle.getLength();

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            // A vízszintes járműnek a kijárat sorában kell lennie.
            if (row != exit.getRow()) {
                return false;
            }

            // Jobb oldali kijárat.
            if (direction == Direction.RIGHT
                    && exit.getColumn() == columns - 1
                    && column + length == columns) {
                return markWinner(vehicleId);
            }

            // Bal oldali kijárat.
            if (direction == Direction.LEFT
                    && exit.getColumn() == 0
                    && column == 0) {
                return markWinner(vehicleId);
            }
        } else {
            // A függőleges járműnek a kijárat oszlopában kell lennie.
            if (column != exit.getColumn()) {
                return false;
            }

            // Alsó kijárat.
            if (direction == Direction.DOWN
                    && exit.getRow() == rows - 1
                    && row + length == rows) {
                return markWinner(vehicleId);
            }

            // Felső kijárat.
            if (direction == Direction.UP
                    && exit.getRow() == 0
                    && row == 0) {
                return markWinner(vehicleId);
            }
        }

        return false;
    }

    /**
     * Beallitja a megfelelo jarmu gyozelmi allapotat.
     *
     * @param vehicleId A gyoztes jarmu azonositja.
     * @return true, ha a gyozelmi allapot beallitasa megtortent.
     */

    private boolean markWinner(String vehicleId) {
        if (vehicleId.equalsIgnoreCase("A")) {
            aWon = true;
        } else if (vehicleId.equalsIgnoreCase("B")) {
            bWon = true;
        }

        return true;
    }

    /**
     * Ellenorzi, hogy az A jarmu kijutott-e.
     *
     * @return true, ha A gyozott, kulonben false.
     */

    public boolean isGameWon() {
        return aWon;
    }

    /**
     * Ellenorzi, hogy a B jarmu kijutott-e.
     *
     * @return true, ha B gyozott, kulonben false.
     */

    public boolean isAiWon() {
        return bWon;
    }

    /**
     * Megjeleniti a jatektablat a konzolon.
     * A jarmuveket azok azonositoja, a kijaratokat
     * kisbetuk, az ures mezoket pontok jelolik.
     */
    public void printBoard() {
        System.out.println();
        System.out.println("Jelenlegi palya:");

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                Vehicle vehicle = getVehicleAt(row, column);

                if (vehicle != null) {
                    // Ha van jármű, annak azonosítóját írjuk ki.
                    System.out.print(vehicle.getId() + " ");
                } else if (isExitAt(exitA, row, column)) {
                    // Az A kijáratát kis a betű jelöli.
                    System.out.print("a ");
                } else if (isExitAt(exitB, row, column)) {
                    // A B kijáratát kis b betű jelöli.
                    System.out.print("b ");
                } else {
                    // Az üres mezőt pont jelöli.
                    System.out.print(". ");
                }
            }

            System.out.println();
        }
        System.out.println();
    }

    /**
     * Ellenorzi, hogy a megadott koordinatan talalhato-e
     * a megadott kijarat.
     *
     * @param exit A vizsgalt kijarat.
     * @param row A vizsgalt sor.
     * @param column A vizsgalt oszlop.
     * @return true, ha a kijarat a megadott koordinatan van,
     *         kulonben false.
     */

    private boolean isExitAt(Exit exit, int row, int column) {
        return exit != null
                && exit.getRow() == row
                && exit.getColumn() == column;
    }

    /**
     * Megkeresi, hogy melyik jarmu foglalja el a megadott mezot.
     *
     * @param row A keresett sor.
     * @param column A keresett oszlop.
     * @return A mezot elfoglalo jarmu, vagy null, ha ures.
     */

    private Vehicle getVehicleAt(int row, int column) {
        for (Vehicle vehicle : vehicles) {
            int vehicleRow = vehicle.getPosition().getRow();
            int vehicleColumn = vehicle.getPosition().getColumn();

            for (int i = 0; i < vehicle.getLength(); i++) {
                int occupiedRow = vehicleRow;
                int occupiedColumn = vehicleColumn;

                if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
                    occupiedColumn = vehicleColumn + i;
                } else {
                    occupiedRow = vehicleRow + i;
                }

                if (occupiedRow == row && occupiedColumn == column) {
                    return vehicle;
                }
            }
        }
        return null;
    }
}
