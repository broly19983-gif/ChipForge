package chipforge.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Catálogo de infraestrutura com efeitos numéricos centralizados. */
public final class InfraCatalog {
    private InfraCatalog() {}

    public static final String SOLAR = "solar";
    public static final String BATTERY = "battery";
    public static final String BENCH = "bench";
    public static final String AC = "ac";
    public static final String FIBER = "fiber";
    public static final String RACK = "rack";

    public static final double KWH_PRICE = 1.6;
    public static final double SOLAR_KWH = 14;
    public static final double BATTERY_KWH = 25;
    public static final int BENCH_HOURS = 2;

    private static final List<Infra> ALL = new ArrayList<>();
    private static final Map<String, Infra> ID = new HashMap<>();

    private static void add(Infra i) {
        ALL.add(i);
        ID.put(i.id, i);
    }

    static {
        add(new Infra(SOLAR, 4, 1100, 1));
        add(new Infra(BATTERY, 2, 1300, 2));
        add(new Infra(BENCH, 3, 2400, 2));
        add(new Infra(AC, 2, 1400, 1));
        add(new Infra(FIBER, 1, 2200, 3));
        add(new Infra(RACK, 2, 1700, 3));
    }

    public static List<Infra> all() {
        return ALL;
    }

    public static Infra get(String id) {
        return ID.get(id);
    }
}
