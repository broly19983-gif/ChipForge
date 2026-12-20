package chipforge.data;

import java.util.HashMap;
import java.util.Map;

/** Os quatro modelos montados pela oficina. */
public final class ModelCatalog {
    private ModelCatalog() {}

    private static final Map<String, ProductModel> M = new HashMap<>();

    public static final String OFFICE = "office";
    public static final String GAMER = "gamer";
    public static final String CREATOR = "creator";
    public static final String WORKSTATION = "workstation";

    static {
        M.put(OFFICE, new ProductModel(OFFICE,
                new String[]{Cats.CPU, Cats.MOBO, Cats.RAM, Cats.PSU, Cats.CASE, Cats.STORAGE},
                1.35, 3, 1.00, 35));
        M.put(GAMER, new ProductModel(GAMER,
                new String[]{Cats.CPU, Cats.MOBO, Cats.RAM, Cats.PSU, Cats.CASE, Cats.STORAGE, Cats.GPU, Cats.COOLER},
                1.90, 5, 1.30, 45));
        M.put(CREATOR, new ProductModel(CREATOR,
                new String[]{Cats.CPU, Cats.MOBO, Cats.RAM, Cats.PSU, Cats.CASE, Cats.STORAGE, Cats.GPU, Cats.COOLER},
                2.40, 6, 1.60, 55));
        M.put(WORKSTATION, new ProductModel(WORKSTATION,
                new String[]{Cats.CPU, Cats.MOBO, Cats.RAM, Cats.PSU, Cats.CASE, Cats.STORAGE, Cats.GPU, Cats.COOLER, Cats.MONITOR},
                2.75, 8, 2.00, 60));
    }

    public static ProductModel get(String id) {
        return M.get(id);
    }

    public static String[] ids() {
        return new String[]{OFFICE, GAMER, CREATOR, WORKSTATION};
    }
}
