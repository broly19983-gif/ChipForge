package chipforge.sim;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.data.Part;

/** Regras de entrega, fim de dia, custos fixos e falência. */
public final class Simulator {
    private Simulator() {}

    public static final int EV_INFO = 0, EV_GOOD = 1, EV_BAD = 2, EV_WARN = 3;

    public static final class Event {
        public final String text;
        public final int type;

        public Event(String text, int type) {
            this.text = text;
            this.type = type;
        }
    }

    public static final class Outcome {
        public boolean ok;
        public boolean needSleep;
        public boolean completed;
        public boolean late;
        public double payment;
        public double bonus;
        public double quality;
        public double scoreGain;
        public double repGain;
        public int levelUps;
        public String failReason;
        public Build.Result result;
    }

    public static boolean hasStockFor(GameState st, Map<String, Part> parts) {
        Map<String, Integer> need = new HashMap<>();
        for (Part p : parts.values()) need.merge(p.id, 1, Integer::sum);
        for (Map.Entry<String, Integer> e : need.entrySet()) {
            if (st.stock(e.getKey()) < e.getValue()) return false;
        }
        return true;
    }

    /** pagamento estimado por unidade para uma qualidade qualquer */
    public static double estimateUnitPayment(GameState st, Contract c, double quality, double fit) {
        double pay = c.unitPrice * (0.72 + 0.42 * quality / 100) * (1 + fit * 0.12) * st.payoutMult();
        if (quality < c.minQuality) pay *= 0.70;
        if (c.isLate(st.day)) pay *= 0.88;
        return Math.round(pay);
    }

    /** monta e entrega uma unidade */
    public static Outcome deliver(GameState st, Contract c, Map<String, Part> parts, double bench, Random rnd) {
        Outcome o = new Outcome();
        Build.Result r = Build.evaluate(st, c, parts, bench);
        o.result = r;
        o.quality = r.quality;

        if (!r.complete) {
            o.failReason = "incomplete";
            return o;
        }
        if (!hasStockFor(st, parts)) {
            o.failReason = "stock";
            return o;
        }
        double hours = Build.hoursFor(st, c);
        if (st.hoursLeft + 1e-6 < hours) {
            o.needSleep = true;
            return o;
        }

        st.hoursLeft = Math.max(0, Math.round((st.hoursLeft - hours) * 10) / 10.0);
        for (Part p : parts.values()) st.addStock(p.id, -1);
        st.clearDraft(c.id);

        boolean late = c.isLate(st.day);
        o.late = late;
        double q = r.quality;
        double pay = c.unitPrice * (0.72 + 0.40 * q / 100) * (1 + r.fit * 0.12) * st.payoutMult();
        if (q < c.minQuality) pay *= 0.75;
        if (late) pay *= 0.88;
        pay = Math.round(pay);

        st.earn(pay, I18n.t("finance.sales"));
        double scoreGain = q * 2.2 * c.model().valueMult;
        st.score += Math.round(scoreGain);
        double repGain = Math.max(1.5, q / 4.0);
        if (q < c.minQuality) repGain = -3;
        if (late) repGain -= 2;
        o.levelUps = st.addRep(repGain);

        st.unitsBuilt++;
        st.bestQuality = Math.max(st.bestQuality, q);
        c.done++;

        o.ok = true;
        o.payment = pay;
        o.scoreGain = scoreGain;
        o.repGain = repGain;

        if (c.done >= c.qty) {
            st.active.remove(c);
            st.contractsDone++;
            double bonus = 0;
            if (!late) bonus = Math.round(c.unitPrice * 0.08 * c.qty);
            if (bonus > 0) st.earn(bonus, I18n.t("contracts.bonus", "v", I18n.money(bonus)));
            st.score += Math.round(300 * c.model().valueMult);
            st.addRep(8 + c.qty * 3);
            o.completed = true;
            o.bonus = bonus;
        }
        return o;
    }

    /** fecha o dia: custos, eventos, mercado, prazos e falência */
    public static List<Event> endDay(GameState st, Random rnd) {
        List<Event> ev = new ArrayList<>();
        if (st.gameOver) return ev;

        double wages = st.wages();
        double rent = st.rent();
        double energy = st.energyBill();
        double interest = Math.round(st.debt * st.interestRate());

        double total = wages + rent + energy + interest;
        if (wages > 0) {
            st.spend(wages, I18n.t("finance.wages"));
            ev.add(new Event(I18n.t("day.wages", "v", I18n.money(wages)), EV_INFO));
        }
        st.spend(rent, I18n.t("finance.rent"));
        st.spend(energy, I18n.t("finance.energy"));
        if (interest > 0) st.spend(interest, I18n.t("finance.interest"));

        st.day++;
        st.tempC = 22 + rnd.nextInt(17);
        st.hoursLeft = st.hoursPerDay();
        st.rp += st.rpPerDay();

        // apagão
        if (rnd.nextDouble() < st.blackoutRisk()) {
            if (st.batteryKwh() + 1e-6 >= st.energyUse()) {
                ev.add(new Event(I18n.t("infra.blackoutSafe"), EV_GOOD));
            } else {
                st.hoursLeft = Math.max(0, st.hoursLeft - 3);
                double dmg = Math.round(50 + st.level * 25);
                st.spend(dmg, I18n.t("finance.fines"));
                ev.add(new Event(I18n.t("infra.blackoutMsg", "h", 3, "money", I18n.money(dmg)), EV_BAD));
            }
        }

        // vitrine da marca vende sozinha
        int[] sold = new int[1];
        double shop = chipforge.ui.ProductsPanel.dailySales(st, rnd, sold);
        if (sold[0] > 0) {
            st.earn(shop, I18n.t("products.vitrine"));
            st.unitsSold += sold[0];
            st.shopRevenue += shop;
            ev.add(new Event(I18n.t("day.showcaseSales", "n", sold[0], "v", I18n.money(shop)), EV_GOOD));
        }

        Market.rollDay(st, rnd);
        ContractFactory.refillOffers(st, rnd);
        ContractFactory.refreshCandidates(st, rnd);

        // contratos atrasados
        for (Contract c : new ArrayList<>(st.active)) {
            if (c.isLate(st.day)) {
                double fine = Math.round(c.penalty * st.lateFineMult());
                st.spend(fine, I18n.t("finance.fines"));
                st.addRep(-2);
                ev.add(new Event(I18n.t("toast.contractLate", "name", c.client), EV_WARN));
                if (st.day > c.deadlineDay + 3) {
                    st.active.remove(c);
                    st.contractsFailed++;
                    st.addRep(-8);
                    ev.add(new Event(I18n.t("contracts.failed", "name", c.client), EV_BAD));
                }
            }
        }

        if (st.cash < 0) {
            st.negativeDays++;
            ev.add(new Event(I18n.t("toast.negative"), EV_WARN));
        } else {
            st.negativeDays = 0;
        }
        if (st.negativeDays >= 3) {
            st.gameOver = true;
            ev.add(new Event(I18n.t("gameover.title"), EV_BAD));
        }

        st.cashHistory.add(st.cash);
        while (st.cashHistory.size() > 40) st.cashHistory.remove(0);

        ev.add(new Event(I18n.t("day.advanced", "n", st.day, "v", I18n.money(total)), EV_INFO));
        return ev;
    }

    /** aceita um pedido das ofertas */
    public static boolean acceptOffer(GameState st, Contract c) {
        if (c == null || !st.offers.contains(c)) return false;
        if (st.active.size() >= st.maxActive()) return false;
        st.offers.remove(c);
        st.active.add(c);
        return true;
    }

    /** abandona um contrato ativo pagando multa */
    public static void abandon(GameState st, Contract c) {
        if (c == null) return;
        st.active.remove(c);
        st.clearDraft(c.id);
        double fee = Math.round(c.penalty * 2 * st.lateFineMult());
        st.spend(fee, I18n.t("finance.fines"));
        st.contractsAbandoned++;
        st.addRep(-6);
    }

    /** sugere as peças mais baratas que atendem o modelo (pesquisa IA) */
    public static Map<String, Part> suggest(GameState st, Contract c) {
        Map<String, Part> out = new java.util.LinkedHashMap<>();
        int target = (int) Math.round(c.model().reqTier);
        for (String cat : c.model().cats) {
            Part best = null;
            double bestScore = Double.MAX_VALUE;
            for (Part p : chipforge.data.PartCatalog.visible(cat, st.level, 99)) {
                double price = Market.price(st, p);
                double tierGap = Math.abs(p.tier - target);
                if (p.tier < target - 1) continue;
                // peças já em estoque ou disponíveis no fornecedor são bem mais úteis
                boolean usable = st.stock(p.id) > 0 || Market.stockToday(st, p) > 0;
                double score = price + tierGap * 900 + (usable ? 0 : 60000);
                if (score < bestScore) {
                    bestScore = score;
                    best = p;
                }
            }
            if (best == null) {
                List<Part> opts = chipforge.data.PartCatalog.visible(cat, st.level, 99);
                if (!opts.isEmpty()) best = opts.get(opts.size() - 1);
            }
            if (best != null) out.put(cat, best);
        }
        return out;
    }
}
