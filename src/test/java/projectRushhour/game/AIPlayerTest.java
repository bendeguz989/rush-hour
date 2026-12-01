package projectRushhour.game;

import projectRushhour.model.Board;
import projectRushhour.model.Orientation;
import projectRushhour.model.Position;
import projectRushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Az AIPlayer szabályos lépésválasztását ellenőrző tesztek. */
class AIPlayerTest {

    /** Ellenőrzi, hogy az AI lép, de a játékos A járművét nem mozgatja. */
    @Test
    void shouldMoveVehicleWithoutMovingPlayerTarget() {
        // Létrehozunk egy 6 soros, 12 oszlopos játéktáblát.
        Board board = new Board(6, 12);

        // A jármű a játékosé, ezért a gép nem mozgathatja.
        Vehicle a = new Vehicle(
                "A",
                Orientation.HORIZONTAL,
                2,
                new Position(2, 0)
        );

        // B a gép céljárműve.
        Vehicle b = new Vehicle(
                "B",
                Orientation.HORIZONTAL,
                2,
                new Position(4, 0)
        );

        // C egy másik jármű, amelyet a gép megpróbálhat mozgatni.
        Vehicle c = new Vehicle(
                "C",
                Orientation.VERTICAL,
                2,
                new Position(0, 4)
        );

        // Hozzáadjuk a járműveket a táblához.
        board.addVehicle(a);
        board.addVehicle(b);
        board.addVehicle(c);

        // Elmentjük A eredeti helyét, hogy később ellenőrizhessük.
        Position originalA = new Position(
                a.getPosition().getRow(),
                a.getPosition().getColumn()
        );
        Position originalB = new Position(
                b.getPosition().getRow(),
                b.getPosition().getColumn()
        );
        Position originalC = new Position(
                c.getPosition().getRow(),
                c.getPosition().getColumn()
        );
        AIPlayer aiPlayer = new AIPlayer();

        // Megkérjük a gépet, hogy tegyen egy lépést.
        boolean moved = aiPlayer.makeMove(board);

        // A gépnek sikeresen kell lépnie.
        assertTrue(moved);

        // A játékos A járművének helye nem változhatott meg.
        assertEquals(originalA.getRow(), a.getPosition().getRow());
        assertEquals(originalA.getColumn(), a.getPosition().getColumn());
        assertTrue(
                !originalB.equals(b.getPosition())
                        || !originalC.equals(c.getPosition()));
    }
    /** Ellenőrzi, hogy az AI false értéket ad, ha nincs végrehajtható lépése. */
    @Test
    void shouldReturnFalseWhenNoVehicleCanMove() {
        // Egy 2x2-es táblán két, teljes sort elfoglaló jármű van.
        Board board = new Board(2);

        Vehicle a = new Vehicle(
                "A",
                Orientation.HORIZONTAL,
                2,
                new Position(0, 0)
        );

        Vehicle b = new Vehicle(
                "B",
                Orientation.HORIZONTAL,
                2,
                new Position(1, 0)
        );

        board.addVehicle(a);
        board.addVehicle(b);

        AIPlayer aiPlayer = new AIPlayer();

        // A gép nem mozgathatja A-t, B pedig nem fér el máshol.
        // Ezért a gép nem tud szabályos lépést tenni.
        assertFalse(aiPlayer.makeMove(board));
    }
}
