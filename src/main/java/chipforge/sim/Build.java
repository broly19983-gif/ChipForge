package chipforge.sim;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.data.Cats;
import chipforge.data.ModelCatalog;
import chipforge.data.Part;
import chipforge.data.PersonaCatalog;
import chipforge.data.ProductModel;

/**
 * Avaliação de uma montagem: compatibilidade, nível das peças, afinidade
 * com o cliente, calor e nota do teste de bancada.
 */
public final class Build {
    private Build() {}

    public static final String I_SOCKET = "socket";
    public static final String I_RAM = "ram";
    public static final String I_PSU = "psu";
    public static final String I_COOLER = "cooler";
    public static final String I_CASE = "case";

    public static String issueLabel(String key) {
        switch (key) {
            case I_SOCKET: return I18n.t("workshop.incompatible") + " · socket";
            case I_RAM: return I18n.t("workshop.incompatible") + " · " + I18n.t("cat.ram");
            case I_PSU: return I18n.t("workshop.psuWeak");
            case I_COOLER: return I18n.t("workshop.overheat");
            case I_CASE: return I18n.t("workshop.incompatible") + " · " + I18n.t("cat.case");
            default: return key;
        }
    }

    public static final class Result {
        public boolean complete;
        public boolean fatal;
        public double quality;
        public double avgTier;
        public double fit;
        public double bench;
        public int powerDraw;
        public int psuWatts;
        public int cpuTdp;
        public int coolerTdp = 85;
        public final List<String> issues = new ArrayList<>();
        public final List<String> missing = new ArrayList<>();
    }

    /** soma de watts aproximada de tudo que está ligado */
    public static int powerDraw(Map<String, Part> parts) {
        int w = 55;
        Part cpu = parts.get(Cats.CPU);
        Part gpu = parts.get(Cats.GPU);
        Part mon = parts.get(Cats.MONITOR);
        Part st = parts.get(Cats.STORAGE);
        Part ram = parts.get(Cats.RAM);
        if (cpu != null) w += cpu.tdp;
        if (gpu != null) w += gpu.tdp;
        if (mon != null) w += 35;
        if (st != null) w += 8;
        if (ram != null) w += 6;
        return w;
    }

    public static Result evaluate(GameState st, Contract c, Map<String, Part> parts, double benchScore) {
        ProductModel model = c.model();
        Result r = new Result();
        r.bench = benchScore;

        for (String cat : model.cats) {
            if (!parts.containsKey(cat)) r.missing.add(cat);
        }
        r.complete = r.missing.isEmpty();

        double tierSum = 0;
        int n = 0;
        for (String cat : model.cats) {
            Part p = parts.get(cat);
            if (p != null) {
                tierSum += p.tier;
                n++;
            }
        }
        r.avgTier = n == 0 ? 1 : tierSum / n;
        r.fit = PersonaCatalog.fit(c.persona(), parts);

        Part cpu = parts.get(Cats.CPU);
        Part mobo = parts.get(Cats.MOBO);
        Part ram = parts.get(Cats.RAM);
        Part psu = parts.get(Cats.PSU);
        Part cooler = parts.get(Cats.COOLER);
        Part cs = parts.get(Cats.CASE);

        r.powerDraw = powerDraw(parts);
        r.psuWatts = psu == null ? 0 : psu.watts;
        r.cpuTdp = cpu == null ? 0 : cpu.tdp;
        r.coolerTdp = cooler == null ? 85 : cooler.coolerTdp;

        if (cpu != null && mobo != null && !cpu.socket.equals(mobo.socket)) {
            r.issues.add(I_SOCKET);
            r.fatal = true;
        }
        if (ram != null && mobo != null && !ram.ramType.equals(mobo.ramType)) {
            r.issues.add(I_RAM);
            r.fatal = true;
        }
        if (psu != null && r.psuWatts < r.powerDraw * 1.25) r.issues.add(I_PSU);
        if (cpu != null && r.coolerTdp < r.cpuTdp) r.issues.add(I_COOLER);
        if (cs != null && mobo != null && Cats.formRank(cs.formFactor) < Cats.formRank(mobo.formFactor)) {
            r.issues.add(I_CASE);
        }

        double q = 45;
        q += Math.max(0, Math.min(1, (r.avgTier - 1) / 3.0)) * 38;
        q += r.fit * 12;
        if (r.avgTier < model.reqTier) q -= (model.reqTier - r.avgTier) * 20;
        for (String issue : r.issues) {
            switch (issue) {
                case I_SOCKET: q -= 30; break;
                case I_RAM: q -= 26; break;
                case I_PSU: q -= 17; break;
                case I_COOLER: q -= 15; break;
                default: q -= 11;
            }
        }
        q += st.qualityBonus();
        q -= st.heatPenalty();
        q += Math.max(0, Math.min(1, benchScore)) * 16;

        if (r.fatal) q = Math.min(q, 30);
        if (!r.complete) q = Math.min(q, 20);
        r.quality = Math.max(0, Math.min(100, q));
        return r;
    }

    /** rótulo curto para a nota */
    public static String grade(double q) {
        if (q >= 90) return I18n.t("bench.perfect");
        if (q >= 75) return I18n.t("bench.good");
        if (q >= 55) return I18n.t("bench.ok");
        return I18n.t("bench.bad");
    }

    public static double hoursFor(GameState st, Contract c) {
        return Math.round(c.model().hours * st.buildTimeMult() * 10) / 10.0;
    }

    /** horas para montar um modelo próprio (um pouco mais rápido que um contrato) */
    public static double hoursFor(GameState st, chipforge.data.ProductModel m) {
        return Math.round(m.hours * st.buildTimeMult() * 7) / 10.0;
    }

    public static boolean isGamer(String modelId) {
        return !ModelCatalog.OFFICE.equals(modelId);
    }
}
