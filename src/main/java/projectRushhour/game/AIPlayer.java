package projectRushhour.game;
import projectRushhour.model.Board;
import projectRushhour.model.Direction;
import projectRushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** A gépi játékos véletlenszerű, szabályos lépését választja ki. */
public class AIPlayer {

    /** A gép lépését naplózó logger. */
    private static final Logger LOGGER =
            LoggerFactory.getLogger(AIPlayer.class);

    /** A lehetséges gépi lépések véletlenszerű kiválasztására szolgál. */
    private final Random random = new Random();

    /**
     * Véletlenszerű, szabályos lépést hajt végre egy nem játékosjárművel.
     *
     * @param board az aktuális játéktábla
     * @return true, ha a gép lépett; false, ha egyik választható jármű sem tudott lépni
     */
    public boolean makeMove(Board board) {
        List<Vehicle> candidates = new ArrayList<>();

        for (Vehicle vehicle : board.getVehicles()) {
            // Az AI ne mozgassa a humán játékos A járművét.
            if (!vehicle.getId().equalsIgnoreCase("A")) {
                candidates.add(vehicle);
            }
        }

        // Véletlen sorrendben vizsgáljuk a járműveket
        Collections.shuffle(candidates);

        for (Vehicle vehicle : candidates) {
            List<MoveOption> options = new ArrayList<>();

            for (Direction direction : Direction.values()) {
                for (int steps = 1;
                     steps < board.getRows() + board.getColumns();
                     steps++) {

                    if (board.canMove(vehicle, direction, steps)) {
                        options.add(new MoveOption(vehicle, direction, steps));
                    } else {
                        break;
                    }
                }
            }

            // Ha van lépés, véletlenül lépünk vele
            if (!options.isEmpty()) {
                MoveOption selected = options.get(
                        random.nextInt(options.size())
                );

                board.moveVehicle(
                        selected.vehicle,
                        selected.direction,
                        selected.steps
                );

                LOGGER.info(
                        "A gép lépése: jármű={}, irány={}, mezők={}",
                        selected.vehicle.getId(),
                        selected.direction,
                        selected.steps);
                return true;
            }
        }
        // Egyik választható jármű sem tudott lépni.
        return false;
    }

    /** Egy lehetséges gépi lépés adatait tárolja. */
    private static class MoveOption {

        /** A lépés során mozgatandó jármű. */
        private final Vehicle vehicle;

        /** A lépés iránya. */
        private final Direction direction;

        /** A lépés távolsága mezőkben. */
        private final int steps;

        /**
         * Létrehoz egy lehetséges lépést.
         *
         * @param vehicle a mozgatandó jármű
         * @param direction a mozgás iránya
         * @param steps a lépés távolsága mezőkben
         */
        private MoveOption(Vehicle vehicle, Direction direction, int steps) {
            this.vehicle = vehicle;
            this.direction = direction;
            this.steps = steps;
        }
    }
}
