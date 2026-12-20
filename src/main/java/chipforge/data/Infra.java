package chipforge.data;

import chipforge.core.I18n;

/** Item de infraestrutura (energia, bancadas, rede). */
public final class Infra {

    public final String id;
    public final int max;
    public final double cost;
    public final int reqLevel;

    public Infra(String id, int max, double cost, int reqLevel) {
        this.id = id;
        this.max = max;
        this.cost = cost;
        this.reqLevel = reqLevel;
    }

    public String name() {
        return I18n.t("infra.items." + id);
    }

    public String desc() {
        String key = "infra.items." + id + ".desc";
        switch (id) {
            case "solar": return I18n.t(key, "v", 14);
            case "battery": return I18n.t(key, "v", "25 kWh");
            case "ac": return I18n.t(key, "v", 4);
            case "fiber": return I18n.t(key, "v", "0,8");
            case "rack": return I18n.t(key, "v", "12%");
            default: return I18n.t(key);
        }
    }
}
