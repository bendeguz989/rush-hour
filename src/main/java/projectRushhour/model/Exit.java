package projectRushhour.model;

import java.util.Objects;

/** A játéktábla egy kijáratának koordinátáját tárolja. */
public class Exit {

    /** A kijárat sorindexe, nullától számozva. */
    private final int row;

    /** A kijárat oszlopindexe, nullától számozva. */
    private final int column;

    /**
     * Létrehoz egy kijáratot a megadott koordinátákkal.
     *
     * @param row a sorindex
     * @param column az oszlopindex
     */
    public Exit(int row, int column) {
        this.row = row;
        this.column = column;
    }

    /**
     * Visszaadja a kijárat sorindexét.
     *
     * @return a sorindex
     */
    public int getRow() {
        return row;
    }

    /**
     * Visszaadja a kijárat oszlopindexét.
     *
     * @return az oszlopindex
     */
    public int getColumn() {
        return column;
    }

    /**
     * Összehasonlítja ezt a kijáratot egy másik kijárattal.
     *
     * @param object az összehasonlítandó objektum
     * @return true, ha a sor- és oszlopindex megegyezik
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Exit exit)) {
            return false;
        }
        return row == exit.row && column == exit.column;
    }

    /**
     * Kiszámítja a kijárat hashkódját.
     *
     * @return a kijárat hashkódja
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }
}
