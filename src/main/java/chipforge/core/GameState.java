package chipforge.core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import chipforge.data.Cats;
import chipforge.data.InfraCatalog;
import chipforge.data.Part;
import chipforge.data.PartCatalog;
import chipforge.data.ResearchCatalog;
import chipforge.data.Staff;
import chipforge.data.StaffCatalog;
import chipforge.sim.Contract;
import chipforge.sim.ContractFactory;
import chipforge.sim.Market;

/** Todo o estado de uma partida. Serializável para os saves. */
public final class GameState implements Serializable {
    private static final long serialVersionUID = 4L;
    public static final int SAVE_VERSION = 4;

    public int saveVersion = SAVE_VERSION;

    /* identidade da marca */
    public String company = "ChipForge";

    /* progresso */
    public int day = 1;
    public int level = 1;
    public int score = 0;
    public double rep = 0;
    public double rp = 0;
    public double cash = 4500;
    public double debt = 0;
    public double hoursLeft = 10;
    public int tempC = 24;
    public int negativeDays = 0;
    public boolean gameOver = false;
    public boolean won = false;
    public boolean tutorialSeen = false;
    public int guideStep = 0;

    /* estatísticas */
    public double totalRevenue = 0;
    public double totalExpense = 0;
    public int unitsBuilt = 0;
    public int contractsDone = 0;
    public int contractsFailed = 0;
    public int contractsAbandoned = 0;
    public double bestQuality = 0;
    public long contractSeq = 1;

    /* conteúdo */
    public final Map<String, Integer> inventory = new LinkedHashMap<>();
    public final Set<String> research = new LinkedHashSet<>();
    public final List<Staff> staff = new ArrayList<>();
    public final List<Staff> candidates = new ArrayList<>();
    public final Map<String, Integer> infra = new LinkedHashMap<>();
    public final List<Contract> active = new ArrayList<>();
    public final List<Contract> offers = new ArrayList<>();
    public final List<Ledger> ledger = new ArrayList<>();
    public final List<Double> cashHistory = new ArrayList<>();
    public final Map<String, Double> priceMod = new LinkedHashMap<>();
    public final Map<String, Integer> supply = new LinkedHashMap<>();
    public final Map<Long, Map<String, String>> drafts = new LinkedHashMap<>();
    public final List<chipforge.data.OwnedProduct> products = new ArrayList<>();
    public final Map<String, Integer> showcase = new LinkedHashMap<>();
    public int unitsSold = 0;
    public double shopRevenue = 0;
    public long productSeq = 1;

    public GameState() {}

    /** Copia todo o estado de um save para esta instância (mantém a referência viva na tela). */
    public void copyFrom(GameState o) {
        saveVersion = o.saveVersion;
        day = o.day; level = o.level; score = o.score; rep = o.rep; rp = o.rp;
        cash = o.cash; debt = o.debt; hoursLeft = o.hoursLeft; tempC = o.tempC;
        negativeDays = o.negativeDays; gameOver = o.gameOver; won = o.won; tutorialSeen = o.tutorialSeen;
        guideStep = o.guideStep;
        totalRevenue = o.totalRevenue; totalExpense = o.totalExpense;
        unitsBuilt = o.unitsBuilt; contractsDone = o.contractsDone;
        contractsFailed = o.contractsFailed; contractsAbandoned = o.contractsAbandoned;
        bestQuality = o.bestQuality; contractSeq = o.contractSeq;
        inventory.clear(); inventory.putAll(o.inventory);
        research.clear(); research.addAll(o.research);
        staff.clear(); staff.addAll(o.staff);
        candidates.clear(); candidates.addAll(o.candidates);
        infra.clear(); infra.putAll(o.infra);
        active.clear(); active.addAll(o.active);
        offers.clear(); offers.addAll(o.offers);
        ledger.clear(); ledger.addAll(o.ledger);
        cashHistory.clear(); cashHistory.addAll(o.cashHistory);
        priceMod.clear(); priceMod.putAll(o.priceMod);
        supply.clear(); supply.putAll(o.supply);
        drafts.clear();
        for (Map.Entry<Long, Map<String, String>> e : o.drafts.entrySet()) {
            drafts.put(e.getKey(), new LinkedHashMap<>(e.getValue()));
        }
        company = o.company;
        products.clear(); products.addAll(o.products);
        showcase.clear(); showcase.putAll(o.showcase);
        unitsSold = o.unitsSold;
        shopRevenue = o.shopRevenue;
        productSeq = o.productSeq;
    }

    /* ================================================================== *
     *  MARCA / PRODUTOS PRÓPRIOS
     * ================================================================== */
    public String companyName() {
        if (company == null || company.trim().isEmpty()) return I18n.t("app.name");
        return company.trim();
    }

    public chipforge.data.OwnedProduct product(String id) {
        for (chipforge.data.OwnedProduct p : products) if (p.id.equals(id)) return p;
        return null;
    }

    /** Modelo registrado cujas peças batem exatamente com o rascunho informado. */
    public chipforge.data.OwnedProduct matchProduct(Map<String, String> parts) {
        if (parts == null || parts.isEmpty()) return null;
        for (chipforge.data.OwnedProduct p : products) {
            if (p.parts.equals(parts)) return p;
        }
        return null;
    }

    public int showcaseUnits(String productId) {
        Integer v = showcase.get(productId);
        return v == null ? 0 : v;
    }

    public int showcaseTotal() {
        int n = 0;
        for (int v : showcase.values()) n += v;
        return n;
    }

    public int stockOfProduct(chipforge.data.OwnedProduct p) {
        for (Map.Entry<String, String> e : p.parts.entrySet()) {
            if (stock(e.getValue()) < 1) return 0;
        }
        return 1;
    }


    /* ================================================================== *
     *  NOVA PARTIDA
     * ================================================================== */
    public static GameState newGame(Random rnd) {
        GameState s = new GameState();
        s.cash = 4500;
        s.hoursLeft = s.hoursPerDay();
        s.tempC = 24 + rnd.nextInt(9);
        Market.rollDay(s, rnd);
        for (int i = 0; i < 2; i++) s.candidates.add(StaffCatalog.random(1, rnd));
        ContractFactory.refillOffers(s, rnd);
        if (!s.offers.isEmpty()) {
            // começa com um pedido já aceito para o jogador ter o que fazer
            Contract first = s.offers.get(0);
            if (s.active.size() < s.maxActive()) {
                s.active.add(first);
                s.offers.remove(first);
            }
        }
        s.cashHistory.add(s.cash);
        s.addLedger(I18n.t("finance.start"), s.cash);
        return s;
    }

    /* ================================================================== *
     *  PESQUISA
     * ================================================================== */
    public boolean has(String researchId) {
        return research.contains(researchId);
    }

    public boolean canResearch(String researchId, StringBuilder why) {
        chipforge.data.Research r = ResearchCatalog.get(researchId);
        if (r == null) return false;
        if (has(researchId)) {
            if (why != null) why.append(I18n.t("research.done"));
            return false;
        }
        if (level < r.reqLevel) {
            if (why != null) why.append(I18n.t("research.needLevel", "n", r.reqLevel));
            return false;
        }
        for (String pre : r.prereq) {
            if (!has(pre)) {
                if (why != null) why.append(I18n.t("research.requires", "v", ResearchCatalog.get(pre).name()));
                return false;
            }
        }
        if (rp < r.rp) {
            if (why != null) why.append(I18n.t("research.needRp", "n", r.rp));
            return false;
        }
        if (cash < r.money) {
            if (why != null) why.append(I18n.t("research.needMoney", "v", I18n.money(r.money)));
            return false;
        }
        return true;
    }

    public boolean buyResearch(String researchId) {
        if (!canResearch(researchId, null)) return false;
        chipforge.data.Research r = ResearchCatalog.get(researchId);
        rp -= r.rp;
        spend(r.money, I18n.t("finance.researchSpend"));
        research.add(researchId);
        return true;
    }

    /* ================================================================== *
     *  INFRAESTRUTURA / DERIVADOS
     * ================================================================== */
    public int infra(String id) {
        Integer v = infra.get(id);
        return v == null ? 0 : v;
    }

    public int benches() {
        return infra(InfraCatalog.BENCH);
    }

    public int staffIn(String role) {
        int n = 0;
        for (Staff s : staff) if (s.role.equals(role)) n++;
        return n;
    }

    public int skill(String role) {
        int n = 0;
        for (Staff s : staff) if (s.role.equals(role)) n += s.skill;
        return n;
    }

    public int capacity() {
        return StaffCatalog.capacity(benches(), has("automation"));
    }

    public int hoursPerDay() {
        return 10 + benches() * InfraCatalog.BENCH_HOURS + (has("automation") ? 2 : 0);
    }

    public double wages() {
        double v = 0;
        for (Staff s : staff) v += s.salary;
        return Math.round(v);
    }

    public double rent() {
        return 40 + (level - 1) * 25;
    }

    public double energyUse() {
        return 16 + staff.size() * 2.5 + benches() * 2.0;
    }

    public double solarKwh() {
        return infra(InfraCatalog.SOLAR) * InfraCatalog.SOLAR_KWH * (has("solareff") ? 1.5 : 1.0);
    }

    public double batteryKwh() {
        return infra(InfraCatalog.BATTERY) * InfraCatalog.BATTERY_KWH;
    }

    public double energyBill() {
        double used = Math.max(0, energyUse() - solarKwh());
        double bill = used * InfraCatalog.KWH_PRICE;
        bill *= Math.max(0.3, 1 - skill("electrician") * 0.05);
        return Math.round(bill);
    }

    public double blackoutRisk() {
        if (has("batterybank")) return 0;
        double r = 0.05 + level * 0.018;
        r *= Math.max(0.15, 1 - infra(InfraCatalog.BATTERY) * 0.4);
        return r;
    }

    public double interestRate() {
        return 0.012;
    }

    public double dailyCosts() {
        return wages() + rent() + energyBill() + debt * interestRate();
    }

    public double buildTimeMult() {
        double m = 1.0;
        m *= Math.max(0.4, 1 - skill("builder") * 0.07);
        if (has("benchpro")) m *= 0.8;
        if (has("automation")) m *= 0.9;
        return m;
    }

    public double qualityBonus() {
        double q = skill("tech") * 1.6;
        if (has("diag")) q += 5;
        if (has("qa")) q += 10;
        return q;
    }

    public double payoutMult() {
        double m = 1 + skill("sales") * 0.012;
        if (has("marketing")) m += 0.05;
        if (has("brand")) m += 0.15;
        return m;
    }

    public double rpPerDay() {
        double r = 1.0 + skill("researcher") * 0.35;
        r += infra(InfraCatalog.FIBER) * 0.8;
        if (has("fibernet")) r += 1.0;
        return r;
    }

    public double benchWindow() {
        return 0.14 + infra(InfraCatalog.RACK) * 0.12 + (has("ocprofile") ? 0.06 : 0);
    }

    public boolean autoSuggest() {
        return has("compat");
    }

    public double lateFineMult() {
        return has("warranty") ? 0.5 : 1.0;
    }

    public int effectiveTemp() {
        return tempC - infra(InfraCatalog.AC) * 4;
    }

    public double heatPenalty() {
        int t = effectiveTemp();
        return t <= 29 ? 0 : Math.min(9, (t - 29) * 0.9);
    }

    public int maxOffers() {
        return 3 + (level >= 4 ? 1 : 0) + (has("marketing") ? 1 : 0);
    }

    public int maxActive() {
        return 1 + (level >= 3 ? 1 : 0) + (has("marketing") ? 1 : 0);
    }

    public int marketGen() {
        return Math.min(5, 1 + level / 2 + (has("nextgen") ? 1 : 0));
    }

    /* ================================================================== *
     *  NÍVEIS E REPUTAÇÃO
     * ================================================================== */
    public static final int[] REP_TO_LEVEL = {0, 100, 250, 450, 700, 1000, 1350, 1750, 2200, 2700};

    public int levelForRep(double r) {
        int l = 1;
        for (int i = 1; i < REP_TO_LEVEL.length; i++) {
            if (r >= REP_TO_LEVEL[i]) l = i + 1;
        }
        return l;
    }

    public double repForNext() {
        if (level >= 10) return REP_TO_LEVEL[9];
        return REP_TO_LEVEL[level];
    }

    public double repForCurrent() {
        return REP_TO_LEVEL[Math.max(0, level - 1)];
    }

    public double levelProgress() {
        double a = repForCurrent();
        double b = repForNext();
        if (level >= 10) return 1;
        return Math.max(0, Math.min(1, (rep - a) / Math.max(1, b - a)));
    }

    public String levelName(int l) {
        return I18n.t("level.name" + Math.max(1, Math.min(10, l)));
    }

    /** aplica ganho de reputação e devolve quantos níveis subiu */
    public int addRep(double amount) {
        rep += amount;
        int nl = Math.min(10, levelForRep(rep));
        int gained = 0;
        while (level < nl) {
            level++;
            gained++;
            score += 400 * level;
            if (level >= 10 && !won) {
                won = true;
                score += 5000;
            }
        }
        return gained;
    }

    /* ================================================================== *
     *  DINHEIRO
     * ================================================================== */
    public void earn(double v, String label) {
        cash += v;
        totalRevenue += v;
        addLedger(label, v);
    }

    public void spend(double v, String label) {
        cash -= v;
        totalExpense += v;
        addLedger(label, -v);
    }

    public void addLedger(String label, double amount) {
        ledger.add(0, new Ledger(label, amount, day));
        while (ledger.size() > 40) ledger.remove(ledger.size() - 1);
    }

    public double creditLimit() {
        return 2500 + level * 1400 + Math.min(6000, score / 3.0);
    }

    public double creditAvailable() {
        return Math.max(0, creditLimit() - debt);
    }

    public void takeLoan(double amount) {
        if (amount <= 0 || amount > creditAvailable()) return;
        debt += amount;
        earn(amount, I18n.t("finance.loan"));
    }

    public void repay(double amount) {
        double v = Math.min(amount, Math.min(debt, cash));
        if (v <= 0) return;
        debt -= v;
        spend(v, I18n.t("finance.loanRepay", "v", I18n.money(v)));
    }

    public double assetsValue() {
        double inv = 0;
        for (Map.Entry<String, Integer> e : inventory.entrySet()) {
            Part p = PartCatalog.get(e.getKey());
            if (p != null) inv += Market.sellPrice(this, p) * e.getValue();
        }
        double eq = 0;
        for (Map.Entry<String, Integer> e : infra.entrySet()) {
            chipforge.data.Infra def = chipforge.data.InfraCatalog.get(e.getKey());
            if (def != null) eq += def.cost * e.getValue() * 0.5;
        }
        for (String rid : research) {
            chipforge.data.Research r = ResearchCatalog.get(rid);
            if (r != null) eq += r.money * 0.4;
        }
        return Math.round(inv + eq);
    }

    public double netWorth() {
        return cash + assetsValue() - debt;
    }

    /* ================================================================== *
     *  ESTOQUE
     * ================================================================== */
    public int stock(String partId) {
        Integer v = inventory.get(partId);
        return v == null ? 0 : v;
    }

    public void addStock(String partId, int n) {
        inventory.put(partId, Math.max(0, stock(partId) + n));
        if (inventory.get(partId) == 0) inventory.remove(partId);
    }

    public int inventoryCount() {
        int n = 0;
        for (int v : inventory.values()) n += v;
        return n;
    }

    public double inventoryValue() {
        double v = 0;
        for (Map.Entry<String, Integer> e : inventory.entrySet()) {
            Part p = PartCatalog.get(e.getKey());
            if (p != null) v += Market.sellPrice(this, p) * e.getValue();
        }
        return v;
    }

    /* ================================================================== *
     *  RASCUNHO DE MONTAGEM (peças escolhidas por contrato)
     * ================================================================== */
    public Map<String, String> draft(long contractId) {
        Map<String, String> d = drafts.get(contractId);
        if (d == null) {
            d = new LinkedHashMap<>();
            drafts.put(contractId, d);
        }
        return d;
    }

    public void clearDraft(long contractId) {
        drafts.remove(contractId);
    }

    public Map<String, Part> chosenParts(long contractId) {
        Map<String, Part> out = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : draft(contractId).entrySet()) {
            Part p = PartCatalog.get(e.getValue());
            if (p != null) out.put(e.getKey(), p);
        }
        return out;
    }

    public Contract activeContract(long id) {
        for (Contract c : active) if (c.id == id) return c;
        return null;
    }

    public boolean usesCat(String cat) {
        for (String c : Cats.ALL) if (c.equals(cat)) {
            for (Contract a : active) {
                for (String mc : a.model().cats) if (mc.equals(cat)) return true;
            }
        }
        return false;
    }
}
