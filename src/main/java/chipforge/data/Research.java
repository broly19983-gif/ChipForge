package chipforge.data;

import chipforge.core.I18n;

/** Nó da árvore de pesquisa. */
public final class Research {

    public final String id;
    public final int rp;
    public final double money;
    public final int reqLevel;
    public final String[] prereq;

    public Research(String id, int rp, double money, int reqLevel, String... prereq) {
        this.id = id;
        this.rp = rp;
        this.money = money;
        this.reqLevel = reqLevel;
        this.prereq = prereq;
    }

    public String name() {
        return I18n.t("tech." + id + ".name");
    }

    public String desc() {
        return I18n.t("tech." + id + ".desc");
    }
}
