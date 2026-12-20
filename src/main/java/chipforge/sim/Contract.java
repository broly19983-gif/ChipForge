package chipforge.sim;

import java.io.Serializable;

import chipforge.data.ModelCatalog;
import chipforge.data.Persona;
import chipforge.data.PersonaCatalog;
import chipforge.data.ProductModel;

/** Pedido de um cliente: modelo, quantidade, prazo e pagamento. */
public final class Contract implements Serializable {
    private static final long serialVersionUID = 1L;

    public long id;
    public String personaId;
    public String modelId;
    public String client;
    public int qty;
    public int done;
    public int startDay;
    public int deadlineDay;
    public int minQuality;
    public double unitPrice;
    public double penalty;      // multa por dia de atraso
    public int estHours;        // horas estimadas de montagem

    public Contract() {}

    public ProductModel model() {
        return ModelCatalog.get(modelId);
    }

    public Persona persona() {
        return PersonaCatalog.get(personaId);
    }

    public int remaining() {
        return Math.max(0, qty - done);
    }

    public int daysLeft(int today) {
        return deadlineDay - today;
    }

    public boolean isLate(int today) {
        return today > deadlineDay;
    }

    public double totalValue() {
        return unitPrice * qty;
    }

    public double progress() {
        return qty <= 0 ? 0 : (double) done / qty;
    }

    public String displayName() {
        return client + " · " + model().name() + " ×" + qty;
    }
}
