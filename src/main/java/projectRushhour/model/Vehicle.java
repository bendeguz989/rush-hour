package projectRushhour.model;

/**
 *  Egy járművének adatait tárolja.
 * Minden jármű rendelkezik azonosítóval, tájolással,
 * hosszal és aktuális pozícióval.
 */

public class Vehicle {

    /** A jármű egyedi azonosítója. */
    private String id;

    /** A jármű vízszintes vagy függőleges tájolása. */
    private Orientation orientation;

    /** A jármű által elfoglalt mezők száma. */
    private int length;

    /** A jármű bal szélső vagy felső mezőjének koordinátája. */
    private Position position;

    /**
     * Létrehoz egy új járművet a megadott adatokkal.
     *
     * @param id a jármű egyedi azonosítója
     * @param orientation a jármű tájolása
     * @param length a jármű hossza mezőkben
     * @param position a jármű kezdőpozíciója
     */

    public Vehicle(String id, Orientation orientation, int length, Position position) {
        this.id = id;
        this.orientation = orientation;
        this.length = length;
        this.position = position;
    }
    /**
     * Visszaadja a jármű azonosítóját.
     *
     * @return a jármű azonosítója
     */
    public String getId() {
        return id;
    }

    /**
     * Visszaadja a jármű tájolását.
     *
     * @return a jármű tájolása
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Visszaadja a jármű hosszát mezőkben.
     *
     * @return a jármű által elfoglalt mezők száma
     */
    public int getLength() {
        return length;
    }

    /**
     * Visszaadja a jármű aktuális kezdőpozícióját.
     *
     * @return a jármű bal szélső vagy felső mezőjének pozíciója
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Beállítja a jármű új kezdőpozícióját.
     *
     * @param position az új pozíció
     */
    public void setPosition(Position position) {
        this.position = position;
    }
}
