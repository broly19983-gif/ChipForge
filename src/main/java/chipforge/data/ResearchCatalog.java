package chipforge.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 14 tecnologias que mudam como a oficina funciona. */
public final class ResearchCatalog {
    private ResearchCatalog() {}

    private static final List<Research> ALL = new ArrayList<>();
    private static final Map<String, Research> ID = new HashMap<>();

    private static void add(Research r) {
        ALL.add(r);
        ID.put(r.id, r);
    }

    static {
        add(new Research("benchpro", 4, 1100, 1));
        add(new Research("diag", 5, 1400, 1));
        add(new Research("ocprofile", 6, 1700, 2));
        add(new Research("bulk", 6, 1900, 2));
        add(new Research("marketing", 8, 2100, 2));
        add(new Research("solareff", 6, 1900, 2));
        add(new Research("batterybank", 8, 2300, 3, "solareff"));
        add(new Research("nextgen", 10, 2500, 3, "diag"));
        add(new Research("qa", 12, 2900, 4, "diag"));
        add(new Research("compat", 12, 3100, 4, "diag"));
        add(new Research("warranty", 10, 2700, 4, "marketing"));
        add(new Research("fibernet", 9, 2500, 5, "marketing"));
        add(new Research("automation", 15, 3900, 6, "benchpro"));
        add(new Research("brand", 20, 4900, 7, "marketing"));
    }

    public static List<Research> all() {
        return ALL;
    }

    public static Research get(String id) {
        return ID.get(id);
    }
}
