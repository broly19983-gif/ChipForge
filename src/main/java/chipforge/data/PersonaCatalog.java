package chipforge.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Os oito tipos de cliente do jogo e suas preferências. */
public final class PersonaCatalog {
    private PersonaCatalog() {}

    private static final List<Persona> ALL = new ArrayList<>();
    private static final Map<String, Persona> ID = new HashMap<>();

    private static void add(Persona p) {
        ALL.add(p);
        ID.put(p.id, p);
    }

    static {
        add(Persona.of("gamer", 1.06, 1.00, 0)
                .add(Cats.GPU, 3).add(Cats.CPU, 2).add(Cats.COOLER, 1));
        add(Persona.of("streamer", 1.12, 0.95, 2)
                .add(Cats.CPU, 3).add(Cats.COOLER, 2).add(Cats.RAM, 2));
        add(Persona.of("creator", 1.15, 0.92, 3)
                .add(Cats.CPU, 3).add(Cats.RAM, 3).add(Cats.GPU, 2).add(Cats.STORAGE, 2));
        add(Persona.of("office", 0.92, 1.25, 0)
                .add(Cats.PSU, 2).add(Cats.CASE, 1).add(Cats.STORAGE, 1));
        add(Persona.of("student", 0.86, 1.35, 0)
                .add(Cats.STORAGE, 2).add(Cats.RAM, 1).add(Cats.CASE, 1));
        add(Persona.of("dev", 1.18, 1.05, 4)
                .add(Cats.RAM, 3).add(Cats.STORAGE, 3).add(Cats.CPU, 2));
        add(Persona.of("audio", 1.10, 0.98, 2)
                .add(Cats.COOLER, 3).add(Cats.PSU, 2).add(Cats.CPU, 1));
        add(Persona.of("family", 0.95, 1.30, 1)
                .add(Cats.PSU, 2).add(Cats.CASE, 2).add(Cats.STORAGE, 1));
    }

    public static List<Persona> all() {
        return ALL;
    }

    public static Persona get(String id) {
        return ID.get(id);
    }

    /** afinidade 0..1 entre o perfil e as peças escolhidas */
    public static double fit(Persona persona, Map<String, Part> chosen) {
        double sum = 0, wsum = 0;
        for (Map.Entry<String, Integer> e : persona.fav.entrySet()) {
            Part p = chosen.get(e.getKey());
            if (p == null) continue;
            double norm = (p.tier - 1) / 3.0;
            sum += norm * e.getValue();
            wsum += e.getValue();
        }
        if (wsum == 0) return 0.5;
        return Math.max(0, Math.min(1, sum / wsum));
    }
}
