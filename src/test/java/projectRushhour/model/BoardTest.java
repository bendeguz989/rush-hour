package projectRushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A Board osztály működését ellenőrző tesztek.
 */
class BoardTest {

    /** Ellenőrzi, hogy egy szabályos jármű hozzáadható a táblához. */
    @Test
    void shouldAddVehicleToBoard() {
        Board board = new Board(6,12);

        // Létrehozunk egy vízszintesen mozgó, két mező hosszú járművet.
        Vehicle vehicle = new Vehicle(
                "A",
                Orientation.HORIZONTAL,
                2,
                new Position(2, 1)
        );

        // Hozzáadjuk a járművet a táblához.
        board.addVehicle(vehicle);

        // Ellenőrizzük, hogy egy jármű került a táblára, és az A megtalálható.
        assertEquals(1, board.getVehicleCount());
        assertNotNull(board.getVehicleById("A"));
    }

    /** Ellenőrzi a táblán kívülre nyúló jármű elutasítását. */
    @Test
    void shouldRejectVehicleOutsideBoard() {
        Board board = new Board(6,12);

        // A jármű a 5. oszlopban kezdődik, és két mező hosszú,
        // ezért kilógna a 6 oszlopos tábláról.
        Vehicle vehicle = new Vehicle(
                "A",
                Orientation.HORIZONTAL,
                2,
                new Position(2, 11)
        );

        // A táblának el kell utasítania a kilógó járművet.
        assertThrows(
                IllegalArgumentException.class,
                () -> board.addVehicle(vehicle)
        );
    }
    /** Ellenőrzi, hogy a jármű üres cellára mozgatható. */
    @Test
    void shouldMoveVehicleToEmptyCell() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 1)
        );
        board.addVehicle(vehicle);

        // Egy mezővel jobbra mozgatjuk a járművet.
        assertTrue(board.moveVehicle(vehicle, Direction.RIGHT, 1));

        // Az új kezdőoszlopnak 2-nek kell lennie.
        assertEquals(2, vehicle.getPosition().getColumn());
    }

    /** Ellenőrzi, hogy a jármű nem haladhat át másik járművön. */
    @Test
    void shouldNotMoveVehicleThroughAnotherVehicle() {
        Board board = new Board(6,12);

        Vehicle first = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 0)
        );
        Vehicle second = new Vehicle(
                "B", Orientation.VERTICAL, 2,
                new Position(1, 2)
        );

        board.addVehicle(first);
        board.addVehicle(second);

        // Az A jármű útját a B elzárja.
        assertFalse(board.moveVehicle(first, Direction.RIGHT, 2));

        // Sikertelen mozgás esetén A helyzete nem változhat meg.
        assertEquals(0, first.getPosition().getColumn());
    }
    /** Ellenőrzi a tájolással ellentétes irányú mozgás elutasítását. */
    @Test
    void shouldNotMoveVehicleInWrongDirection() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 1)
        );
        board.addVehicle(vehicle);

        // A vízszintes jármű nem mozgatható felfelé.
        assertFalse(board.moveVehicle(vehicle, Direction.UP, 1));
        assertEquals(1, vehicle.getPosition().getColumn());
    }

    /** Ellenőrzi a járműazonosító szerinti keresést. */
    @Test
    void shouldFindVehicleById() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 1)
        );
        board.addVehicle(vehicle);

        // A létező azonosítóhoz ugyanazt a járművet kapjuk vissza.
        assertSame(vehicle, board.getVehicleById("A"));

        // Nem létező azonosító esetén null az eredmény.
        assertNull(board.getVehicleById("X"));
    }

    /** Ellenőrzi a jármű több mezővel történő mozgatását. */
    @Test
    void shouldMoveVehicleMultipleCells() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 0)
        );
        board.addVehicle(vehicle);

        // A járművet három mezővel jobbra mozgatjuk.
        assertTrue(board.moveVehicle(vehicle, Direction.RIGHT, 3));
        assertEquals(3, vehicle.getPosition().getColumn());
    }
    /** Ellenőrzi a tábla határán túli mozgás elutasítását. */
    @Test
    void shouldRejectMoveOutsideBoard() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 10)
        );
        board.addVehicle(vehicle);

        // A jármű már majdnem a tábla jobb szélén van, ezért nem léphet tovább.
        assertFalse(board.moveVehicle(vehicle, Direction.RIGHT, 1));
        assertEquals(10, vehicle.getPosition().getColumn());
    }

    /** Ellenőrzi a nulla lépésszámú mozgás elutasítását. */
    @Test
    void shouldRejectZeroStepMove() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 1)
        );
        board.addVehicle(vehicle);

        // Nulla mezőnyi mozgás nem érvényes lépés.
        assertFalse(board.moveVehicle(vehicle, Direction.RIGHT, 0));
    }

    /** Ellenőrzi a másik járművel átfedő elhelyezés elutasítását. */
    @Test
    void shouldRejectOverlappingVehicle() {
        Board board = new Board(6,12);

        // Az A jármű elfoglalja a (2, 1) és (2, 2) mezőt.
        board.addVehicle(new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 1)
        ));

        // A függőleges B jármű szintén elfoglalná a (2, 2) mezőt.
        Vehicle overlapping = new Vehicle(
                "B", Orientation.VERTICAL, 2,
                new Position(1, 2)
        );

        // A két jármű nem fedheti egymást.
        assertThrows(
                IllegalArgumentException.class,
                () -> board.addVehicle(overlapping)
        );
    }
    /** Ellenőrzi az ismétlődő járműazonosító elutasítását. */
    @Test
    void shouldRejectDuplicateVehicleId() {
        Board board = new Board(6,12);

        // Felvesszük az A azonosítójú járművet.
        board.addVehicle(new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 0)
        ));

        // Egy másik jármű nem kaphatja meg ugyanazt az azonosítót.
        Vehicle duplicate = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(4, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> board.addVehicle(duplicate)
        );
    }

    /** Ellenőrzi, hogy akadálymentes útvonalon a mozgás megengedett. */
    @Test
    void shouldAllowMoveWhenPathIsClear() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 1)
        );
        board.addVehicle(vehicle);

        // Két mezővel jobbra szabad az út.
        assertTrue(board.canMove(vehicle, Direction.RIGHT, 2));
    }
    /** Ellenőrzi a köztes akadály által blokkolt mozgás elutasítását. */
    @Test
    void shouldRejectMoveWhenPathIsBlocked() {
        Board board = new Board(6,12);

        Vehicle first = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 0)
        );
        Vehicle second = new Vehicle(
                "B", Orientation.VERTICAL, 2,
                new Position(1, 3)
        );

        board.addVehicle(first);
        board.addVehicle(second);

        // A B jármű útban van, ezért A nem tehet meg két mezőt jobbra.
        assertFalse(board.canMove(first, Direction.RIGHT, 2));
    }

    /** Ellenőrzi a jármű tájolásához nem illő mozgási tengely elutasítását. */
    @Test
    void shouldRejectMoveInWrongOrientation() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 1)
        );
        board.addVehicle(vehicle);

        // A vízszintes jármű nem mozgatható függőleges irányba.
        assertFalse(board.canMove(vehicle, Direction.UP, 1));
    }

    /** Ellenőrzi a negatív lépésszámú mozgás elutasítását. */
    @Test
    void shouldRejectNegativeStepCount() {
        Board board = new Board(6,12);
        Vehicle vehicle = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 1)
        );
        board.addVehicle(vehicle);

        // Negatív lépésszám nem megengedett.
        assertFalse(board.canMove(vehicle, Direction.RIGHT, -1));
    }

    /** Ellenőrzi, hogy a megfelelő helyzetből A kijutása győzelmet jelent. */
    @Test
    void shouldMarkPlayerWinnerWhenTargetCanExit() {
        Board board = new Board(6, 12);
        board.setExitA(new Exit(2, 11));

        Vehicle target = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 10)
        );
        board.addVehicle(target);

        assertTrue(board.tryExit("A", Direction.RIGHT));
        assertTrue(board.isGameWon());
        assertFalse(board.isAiWon());
    }

    /** Ellenőrzi, hogy a szél elérése előtt A nem tud kijutni. */
    @Test
    void shouldRejectExitBeforeTargetReachesBoardEdge() {
        Board board = new Board(6, 12);
        board.setExitA(new Exit(2, 11));

        Vehicle target = new Vehicle(
                "A", Orientation.HORIZONTAL, 2,
                new Position(2, 9)
        );
        board.addVehicle(target);

        assertFalse(board.tryExit("A", Direction.RIGHT));
        assertFalse(board.isGameWon());
    }
}
