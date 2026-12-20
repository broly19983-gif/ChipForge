package chipforge.data;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

import chipforge.core.I18n;

/** Um modelo de PC criado e batizado pelo jogador. */
public final class OwnedProduct implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String id;
    public final String name;       // nome escolhido pelo jogador
    public final String modelId;    // modelo base (gabarito de categorias/horas)
    public final Map<String, String> parts;   // categoria -> id da peça
    public final double quality;    // qualidade estimada na criação
    public final double cost;       // custo de referência das peças
    public final int day;
    public final long serial;

    public OwnedProduct(String id, String name, String modelId, Map<String, String> parts,
                        double quality, double cost, int day, long serial) {
        this.id = id;
        this.name = name;
        this.modelId = modelId;
        this.parts = new LinkedHashMap<>(parts);
        this.quality = quality;
        this.cost = cost;
        this.day = day;
        this.serial = serial;
    }

    public ProductModel model() {
        return ModelCatalog.get(modelId);
    }

    /** Preço que a vitrine cobra por unidade. */
    public double price() {
        return Math.round(cost * (1.20 + quality / 320.0));
    }

    public String label() {
        return name + " · " + model().name();
    }

    public String serialLabel() {
        return "#" + serial;
    }
}
