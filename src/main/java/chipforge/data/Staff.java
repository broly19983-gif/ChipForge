package chipforge.data;

import java.io.Serializable;

import chipforge.core.I18n;

/** Técnico contratado (ou candidato). */
public final class Staff implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String id;
    public final String name;
    public final String role;
    public final int skill;      // 1..5
    public final double salary;  // por dia

    public Staff(String id, String name, String role, int skill, double salary) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.skill = skill;
        this.salary = salary;
    }

    public String roleName() {
        return I18n.t("team.roles." + role);
    }

    public String effectText() {
        String key = "team.eff." + role;
        switch (role) {
            case "builder": return I18n.t(key, "v", Math.round(skill * 7) + "%");
            case "tech": return I18n.t(key, "v", "+" + Math.round(skill * 1.6));
            case "sales": return I18n.t(key, "v", Math.round(skill * 1.2) + "%");
            case "researcher": return I18n.t(key, "v", String.format("%.1f", skill * 0.35));
            case "electrician": return I18n.t(key, "v", Math.round(skill * 5) + "%");
            default: return "";
        }
    }
}
