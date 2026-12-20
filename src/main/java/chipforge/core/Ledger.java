package chipforge.core;

import java.io.Serializable;

/** Lançamento do caixa. */
public final class Ledger implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String label;
    public final double amount;
    public final int day;

    public Ledger(String label, double amount, int day) {
        this.label = label;
        this.amount = amount;
        this.day = day;
    }
}
