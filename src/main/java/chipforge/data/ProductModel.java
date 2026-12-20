package chipforge.data;

/** Modelo de PC pedido em contrato (tamanho do pedido). */
public final class ProductModel {

    public final String id;
    public final String[] cats;
    public final double reqTier;   // média mínima de nível das peças
    public final int hours;        // horas base de montagem
    public final double valueMult; // multiplicador de valor/score
    public final int minQuality;

    public ProductModel(String id, String[] cats, double reqTier, int hours, double valueMult, int minQuality) {
        this.id = id;
        this.cats = cats;
        this.reqTier = reqTier;
        this.hours = hours;
        this.valueMult = valueMult;
        this.minQuality = minQuality;
    }

    public String name() {
        return chipforge.core.I18n.t("model." + id);
    }
}
