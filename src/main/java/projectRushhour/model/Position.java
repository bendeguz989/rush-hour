package projectRushhour.model;

import java.util.Objects;

/** A játéktábla egy mezőjének sor- és oszlopkoordinátáját tárolja. */
public class Position {

    /** A pozíció sorindexe, nullától számozva. */
    private final int row;

    /** A pozíció oszlopindexe, nullától számozva. */
    private final int column;

    /**
     * Létrehoz egy pozíciót a megadott koordinátákkal.
     *
     * @param row a sorindex
     * @param column az oszlopindex
     */
    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    /**
     * Visszaadja a pozíció sorindexét.
     *
     * @return a sorindex
     */
    public int getRow() {
        return row;
    }

    /**
     * Visszaadja a pozíció oszlopindexét.
     *
     * @return az oszlopindex
     */
    public int getColumn() {
        return column;
    }

    /**
     * Összehasonlítja ezt a pozíciót egy másik pozícióval.
     *
     * @param object az összehasonlítandó objektum
     * @return true, ha a sor- és oszlopindex megegyezik
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Position position)) {
            return false;
        }
        return row == position.row && column == position.column;
    }

    /**
     * Kiszámítja a pozíció hashkódját.
     *
     * @return a pozíció hashkódja
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }

}
