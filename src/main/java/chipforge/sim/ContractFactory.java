package chipforge.sim;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import chipforge.core.GameState;
import chipforge.data.ModelCatalog;
import chipforge.data.Part;
import chipforge.data.PartCatalog;
import chipforge.data.Persona;
import chipforge.data.PersonaCatalog;
import chipforge.data.ProductModel;
import chipforge.sim.Market;

/**
 * Gera pedidos com prazo e pagamento coerentes:
 * preço = custo estimado das peças do modelo + mão de obra + margem do cliente.
 * prazo  = horas de montagem / horas por dia + folga (que encolhe com o nível).
 */
public final class ContractFactory {
    private ContractFactory() {}

    private static final String[] FIRST = {
            "Ana", "Beto", "Clara", "Davi", "Elisa", "Fábio", "Gabi", "Hugo", "Iara",
            "João", "Kelly", "Lucas", "Marina", "Nando", "Olga", "Pedro", "Rita",
            "Sérgio", "Tânia", "Ugo", "Vera", "Wesley", "Yuri", "Zilda"
    };
    private static final String[] LAST = {
            "Almeida", "Barbosa", "Carvalho", "Dias", "Esteves", "Fonseca", "Gomes",
            "Henriques", "Iglesias", "Jardim", "Klein", "Lopes", "Mendes", "Neves",
            "Oliveira", "Pereira", "Quaresma", "Ribeiro", "Santos", "Tavares"
    };

    public static String randomClient(Random rnd) {
        return FIRST[rnd.nextInt(FIRST.length)] + " " + LAST[rnd.nextInt(LAST.length)];
    }

    private static String pickModel(int level, Random rnd) {
        double r = rnd.nextDouble();
        if (level <= 2) return r < 0.55 ? ModelCatalog.OFFICE : ModelCatalog.GAMER;
        if (level <= 4) return r < 0.32 ? ModelCatalog.OFFICE : (r < 0.82 ? ModelCatalog.GAMER : ModelCatalog.CREATOR);
        if (level <= 6) {
            if (r < 0.18) return ModelCatalog.OFFICE;
            if (r < 0.58) return ModelCatalog.GAMER;
            if (r < 0.86) return ModelCatalog.CREATOR;
            return ModelCatalog.WORKSTATION;
        }
        if (r < 0.10) return ModelCatalog.OFFICE;
        if (r < 0.40) return ModelCatalog.GAMER;
        if (r < 0.72) return ModelCatalog.CREATOR;
        return ModelCatalog.WORKSTATION;
    }

    private static Persona pickPersona(String model, Random rnd) {
        List<Persona> pool = new ArrayList<>();
        switch (model) {
            case ModelCatalog.GAMER:
                pool.add(PersonaCatalog.get("gamer"));
                pool.add(PersonaCatalog.get("gamer"));
                pool.add(PersonaCatalog.get("streamer"));
                break;
            case ModelCatalog.CREATOR:
                pool.add(PersonaCatalog.get("creator"));
                pool.add(PersonaCatalog.get("creator"));
                pool.add(PersonaCatalog.get("dev"));
                pool.add(PersonaCatalog.get("audio"));
                break;
            case ModelCatalog.WORKSTATION:
                pool.add(PersonaCatalog.get("dev"));
                pool.add(PersonaCatalog.get("creator"));
                pool.add(PersonaCatalog.get("audio"));
                break;
            default:
                pool.add(PersonaCatalog.get("office"));
                pool.add(PersonaCatalog.get("office"));
                pool.add(PersonaCatalog.get("student"));
                pool.add(PersonaCatalog.get("family"));
                break;
        }
        if (rnd.nextDouble() < 0.25) return PersonaCatalog.all().get(rnd.nextInt(PersonaCatalog.all().size()));
        return pool.get(rnd.nextInt(pool.size()));
    }

    /** custo estimado das peças para montar um modelo neste nível */
    public static double estimateBom(GameState st, ProductModel model) {
        int target = (int) Math.round(model.reqTier);
        double sum = 0;
        for (String cat : model.cats) {
            double v = Market.avgVisiblePrice(st, cat, target);
            if (v <= 0) v = 200;
            sum += v;
        }
        return sum;
    }

    public static Contract generate(GameState st, Random rnd) {
        ProductModel model = ModelCatalog.get(pickModel(st.level, rnd));
        Persona per = pickPersona(model.id, rnd);

        int maxQty = 1 + Math.min(3, st.level / 3) + (st.level >= 5 ? 1 : 0);
        int qty = 1 + rnd.nextInt(Math.max(1, maxQty));
        if (model.id.equals(ModelCatalog.WORKSTATION)) qty = Math.min(qty, 2);
        if (model.id.equals(ModelCatalog.CREATOR)) qty = Math.min(qty, 3);

        double bom = estimateBom(st, model);
        double unit = bom * (1.38 + 0.016 * st.level) * per.payMult + model.hours * 44;
        unit = Math.round(unit / 10) * 10;

        int estHours = qty * model.hours;
        int workDays = (int) Math.ceil(estHours / 10.0);
        int buffer = Math.max(2, 6 - st.level / 2);
        int days = Math.max(2, (int) Math.round((workDays + buffer) * per.deadlineMult));

        Contract c = new Contract();
        c.id = st.contractSeq++;
        c.personaId = per.id;
        c.modelId = model.id;
        c.client = randomClient(rnd);
        c.qty = qty;
        c.done = 0;
        c.startDay = st.day;
        c.deadlineDay = st.day + days;
        c.minQuality = (int) Math.max(20, Math.min(85,
                model.minQuality + per.extraMinQuality + st.level * 2));
        c.unitPrice = unit;
        c.penalty = Math.round(unit * 0.16 / 10) * 10;
        c.estHours = estHours;
        return c;
    }

    /** completa a lista de ofertas até o limite do nível */
    public static void refillOffers(GameState st, Random rnd) {
        // descarta pedidos velhos (mais de 4 dias) para o mercado girar
        st.offers.removeIf(c -> st.day - c.startDay > 4);
        int guard = 0;
        while (st.offers.size() < st.maxOffers() && guard++ < 12) {
            st.offers.add(generate(st, rnd));
        }
    }

    public static void refreshCandidates(GameState st, Random rnd) {
        st.candidates.clear();
        int n = 3;
        for (int i = 0; i < n; i++) st.candidates.add(chipforge.data.StaffCatalog.random(st.level, rnd));
    }
}
