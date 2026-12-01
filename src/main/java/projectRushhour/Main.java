package projectRushhour;
import projectRushhour.game.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Az alkalmazás belépési pontja. */
public class Main {

    /** A váratlan indítási hibákat naplózó logger. */
    private static final Logger LOGGER =
            LoggerFactory.getLogger(Main.class);

    /**
     * Elindítja a Rush Hour alkalmazást.
     *
     * @param args parancssori argumentumok; a program jelenleg nem használja őket
     */
    public static void main(String[] args) {
        try {
            Game game = new Game();
            game.start();
        } catch (RuntimeException e) {
            LOGGER.error("Váratlan hiba történt a játék futása közben.", e);
            throw e;
        }
    }
}
