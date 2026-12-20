package chipforge.data;

import chipforge.core.I18n;

/** Categorias de peças e utilidades. */
public final class Cats {
    private Cats() {}

    public static final String CPU = "cpu";
    public static final String GPU = "gpu";
    public static final String MOBO = "mobo";
    public static final String RAM = "ram";
    public static final String COOLER = "cooler";
    public static final String PSU = "psu";
    public static final String STORAGE = "storage";
    public static final String CASE = "case";
    public static final String MONITOR = "monitor";

    public static final String[] ALL = {CPU, GPU, MOBO, RAM, COOLER, PSU, STORAGE, CASE, MONITOR};

    public static String label(String cat) {
        return I18n.t("cat." + cat);
    }

    public static int index(String cat) {
        for (int i = 0; i < ALL.length; i++) if (ALL[i].equals(cat)) return i;
        return 0;
    }

    /** ITX=1, MATX=2, ATX=3 */
    public static int formRank(String ff) {
        if (ff == null) return 3;
        switch (ff) {
            case "ITX": return 1;
            case "MATX": return 2;
            default: return 3;
        }
    }
}
