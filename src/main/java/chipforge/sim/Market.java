package chipforge.sim;

import java.util.Random;

import chipforge.core.GameState;
import chipforge.data.Cats;
import chipforge.data.Part;
import chipforge.data.PartCatalog;

/** Preços, flutuação diária e estoque dos fornecedores. */
public final class Market {
    private Market() {}

    public static double price(GameState st, Part p) {
        double lvl = 1 + 0.045 * (st.level - 1);
        Double mod = st.priceMod.get(p.cat);
        double m = mod == null ? 1.0 : mod;
        double bulk = st.has("bulk") ? 0.92 : 1.0;
        return Math.max(20, Math.round(p.price * lvl * m * bulk));
    }

    /** preço de atacado (comprar 5) */
    public static double bulkPrice(GameState st, Part p) {
        return Math.max(20, Math.round(price(st, p) * 0.95));
    }

    public static double sellPrice(GameState st, Part p) {
        return Math.max(10, Math.round(p.price * 0.62));
    }

    public static int stockToday(GameState st, Part p) {
        Integer v = st.supply.get(p.id);
        if (v == null) return 4;
        return v;
    }

    public static boolean inStock(GameState st, Part p) {
        return stockToday(st, p) > 0;
    }

    /** -1 caindo, 0 estável, 1 subindo */
    public static int trend(GameState st, Part p) {
        Double mod = st.priceMod.get(p.cat);
        double m = mod == null ? 1 : mod;
        if (m > 1.04) return 1;
        if (m < 0.96) return -1;
        return 0;
    }

    public static String trendLabel(GameState st, Part p) {
        int t = trend(st, p);
        if (t > 0) return chipforge.core.I18n.t("market.trendUp");
        if (t < 0) return chipforge.core.I18n.t("market.trendDown");
        return chipforge.core.I18n.t("market.trendFlat");
    }

    /** rola preços/estoques do dia */
    public static void rollDay(GameState st, Random rnd) {
        for (String cat : Cats.ALL) {
            double prev = st.priceMod.getOrDefault(cat, 1.0);
            // tendência com inércia: preço caminha em volta de 1
            double drift = (1.0 - prev) * 0.5 + (rnd.nextDouble() - 0.5) * 0.22;
            double next = Math.max(0.78, Math.min(1.32, prev + drift));
            st.priceMod.put(cat, Math.round(next * 1000) / 1000.0);
        }
        for (Part p : PartCatalog.all()) {
            int base = 2 + rnd.nextInt(5);
            if (rnd.nextDouble() < 0.10) base = 0;       // fornecedor sem estoque
            st.supply.put(p.id, base);
        }
        // nenhuma categoria fica totalmente sem opção no dia
        for (String cat : Cats.ALL) {
            boolean any = false;
            for (Part p : PartCatalog.all()) {
                if (p.cat.equals(cat) && st.supply.getOrDefault(p.id, 0) > 0) {
                    any = true;
                    break;
                }
            }
            if (any) continue;
            Part cheapest = null;
            for (Part p : PartCatalog.visible(cat, st.level, 99)) {
                if (cheapest == null || price(st, p) < price(st, cheapest)) cheapest = p;
            }
            if (cheapest != null) st.supply.put(cheapest.id, 2);
        }
    }

    /** estoque médio de uma categoria (usado na estimativa de preço) */
    public static double avgVisiblePrice(GameState st, String cat, int targetTier) {
        double best = 0;
        int bestDist = 99;
        for (Part p : PartCatalog.visible(cat, st.level, 99)) {
            int d = Math.abs(p.tier - targetTier);
            if (d < bestDist) {
                bestDist = d;
                best = price(st, p);
            }
        }
        return best;
    }
}
