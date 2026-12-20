package chipforge.data;

import java.util.LinkedHashMap;
import java.util.Map;

/** Perfil de cliente: define o que ele valoriza e quanto paga. */
public final class Persona {

    public final String id;
    public final Map<String, Integer> fav = new LinkedHashMap<>();
    public final double payMult;
    public final double deadlineMult;
    public final int extraMinQuality;

    private Persona(String id, double payMult, double deadlineMult, int extraMinQuality) {
        this.id = id;
        this.payMult = payMult;
        this.deadlineMult = deadlineMult;
        this.extraMinQuality = extraMinQuality;
    }

    public String name() {
        return chipforge.core.I18n.t("persona." + id);
    }

    public String desc() {
        return chipforge.core.I18n.t("persona." + id + ".desc");
    }

    public static Persona of(String id, double pay, double deadline, int extraQ) {
        return new Persona(id, pay, deadline, extraQ);
    }

    public Persona add(String cat, int weight) {
        fav.put(cat, weight);
        return this;
    }
}
