package chipforge.ui;

import java.awt.Color;
import java.util.List;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.data.OwnedProduct;
import chipforge.data.Part;
import chipforge.data.PartCatalog;
import chipforge.sim.Build;
import chipforge.sim.Contract;
import chipforge.sim.Market;
import chipforge.sim.Simulator;

/** Catálogo dos modelos próprios: batizar, produzir para a vitrine e vender. */
public final class ProductsPanel implements Panel {

    private final GameScreen screen;
    private int selected = 0;
    private double scroll = 0;

    public ProductsPanel(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public String id() { return "products"; }

    @Override
    public String titleKey() { return "products.title"; }

    @Override
    public String shortKey() { return "tab.products"; }

    @Override
    public String subKey() { return "products.sub"; }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GameState st = screen.st;
        List<OwnedProduct> list = st.products;

        int leftW = 720;
        ui.text(I18n.t("products.brand", "name", st.companyName()), x, y, 11, Palette.CYAN);
        ui.textRight(I18n.t("products.count", "n", list.size()), x + leftW, y, 10, Palette.DIM);
        ui.textRight(I18n.t("products.showcase", "n", st.showcaseTotal()), x + w, y, 10, Palette.AMBER);

        int listY = y + 22, listH = h - 26;
        ui.fill(x, listY, leftW, listH, new Color(0x0A, 0x11, 0x1B));
        ui.border(x, listY, leftW, listH, Palette.LINE, 2);

        if (list.isEmpty()) {
            ui.text(I18n.t("products.emptyTitle"), x + 18, listY + 26, 13, Palette.DIM);
            ui.wrap(I18n.t("products.emptyBody"), x + 18, listY + 52, leftW - 40, 11, Palette.DIMMER, 17);
            if (ui.button(I18n.t("products.goWorkshop"), x + 18, listY + 118, 240, 40, Ui.Kind.PRIMARY)) {
                screen.tab = 0;
            }
        }

        int rowH = 96;
        int contentH = list.size() * (rowH + 8) + 8;
        int maxScroll = Math.max(0, contentH - listH + 8);
        if (ui.hover(x, listY, leftW, listH)) scroll -= ui.wheel * 44;
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        ui.clip(x + 2, listY + 2, leftW - 4, listH - 4);
        for (int i = 0; i < list.size(); i++) {
            OwnedProduct p = list.get(i);
            int ry = listY + 8 + i * (rowH + 8) - (int) scroll;
            if (ry + rowH < listY || ry > listY + listH) continue;
            card(ui, st, p, i, x + 8, ry, leftW - 16, rowH);
        }
        ui.noClip();
        if (maxScroll > 0) {
            int barH = Math.max(28, (int) ((double) listH / contentH * listH));
            int barY = listY + (int) (scroll / maxScroll * (listH - barH));
            ui.fill(x + leftW - 8, barY, 6, barH, Palette.LINE2);
        }

        /* ---------------- vitrine ---------------- */
        int rx = x + leftW + 16, rw = w - leftW - 16;
        ui.fill(rx, listY, rw, listH, Palette.PANEL2);
        ui.border(rx, listY, rw, listH, Palette.LINE, 2);
        ui.text(I18n.t("products.vitrine"), rx + 14, listY + 10, 11, Palette.DIM);

        int vy = listY + 34;
        if (st.showcaseTotal() == 0) {
            ui.wrap(I18n.t("products.vitrineEmpty"), rx + 14, vy, rw - 28, 10, Palette.DIMMER, 16);
        } else {
            int line = 0;
            for (OwnedProduct p : list) {
                int units = st.showcaseUnits(p.id);
                if (units <= 0) continue;
                int ly = vy + line * 40;
                if (ly > listY + listH - 120) break;
                ui.fill(rx + 10, ly, rw - 20, 34, new Color(0x0F, 0x1A, 0x27));
                ui.textClip(p.name, rx + 18, ly + 6, rw - 130, 11, Palette.WHITE);
                ui.text(I18n.t("products.unitsShort", "n", units), rx + 18, ly + 21, 9, Palette.CYAN);
                ui.textRight(I18n.money(p.price()), rx + rw - 18, ly + 10, 11, Palette.AMBER);
                line++;
            }
        }

        double revenue = st.shopRevenue;
        ui.text(I18n.t("products.shopRevenue", "v", I18n.money(revenue)), rx + 14, listY + listH - 66, 10, Palette.GREEN);
        ui.text(I18n.t("products.sold", "n", st.unitsSold), rx + 14, listY + listH - 48, 10, Palette.DIM);
        boolean anyUnits = st.showcaseTotal() > 0;
        if (ui.button(I18n.t("products.sellAll"), rx + rw - 214, listY + listH - 58, 200, 40,
                Ui.Kind.GOOD, anyUnits, 10)) {
            double total = 0;
            int n = 0;
            for (OwnedProduct p : list) {
                int units = st.showcaseUnits(p.id);
                if (units <= 0) continue;
                total += p.price() * units * 0.92;
                n += units;
                st.showcase.put(p.id, 0);
            }
            if (n > 0) {
                st.earn(total, I18n.t("products.vitrine"));
                st.unitsSold += n;
                st.shopRevenue += total;
                screen.toast(I18n.t("products.soldToast", "n", n, "v", I18n.money(total)), 1);
                Audio.coin();
            }
        }
    }

    private void card(Ui ui, GameState st, OwnedProduct p, int idx, int x, int y, int w, int h) {
        boolean sel = idx == selected;
        ui.fill(x, y, w, h, sel ? new Color(0x10, 0x28, 0x33) : new Color(0x0F, 0x19, 0x27));
        ui.border(x, y, w, h, sel ? new Color(0x3F, 0x8F, 0xAC) : Palette.LINE, 2);
        if (ui.hover(x, y, w, h) && ui.pressEdge) selected = idx;

        ui.textClip(p.name, x + 14, y + 10, w - 300, 15, Palette.WHITE);
        ui.text(p.serialLabel(), x + w - 268, y + 12, 9, Palette.DIMMER);
        ui.textClip(p.model().name(), x + 14, y + 34, 220, 10, Palette.CYAN);

        int units = st.showcaseUnits(p.id);
        ui.text(I18n.t("products.quality", "v", Math.round(p.quality)), x + 14, y + 54, 10,
                p.quality >= 70 ? Palette.GREEN : p.quality >= 50 ? Palette.AMBER : Palette.RED);
        ui.text(I18n.t("products.cost", "v", I18n.money(p.cost)), x + 132, y + 54, 10, Palette.DIM);
        ui.text(I18n.t("products.price", "v", I18n.money(p.price())), x + 300, y + 54, 10, Palette.AMBER);
        ui.text(I18n.t("products.unitsShort", "n", units), x + 470, y + 54, 10,
                units > 0 ? Palette.CYAN : Palette.DIMMER);

        ui.textClip(specs(p), x + 14, y + 72, w - 300, 9, Palette.DIMMER);

        boolean canBuild = canProduce(st, p);
        if (ui.button(I18n.t("products.produce"), x + w - 300, y + 14, 138, 36,
                Ui.Kind.PRIMARY, canBuild, 9)) {
            produce(st, p);
        }
        Contract c = screen.contract();
        boolean fits = c != null && sameCats(p, c);
        if (ui.button(I18n.t("products.useInContract"), x + w - 152, y + 14, 138, 36,
                Ui.Kind.GOOD, fits, 9)) {
            for (java.util.Map.Entry<String, String> e : p.parts.entrySet()) {
                st.draft(c.id).put(e.getKey(), e.getValue());
            }
            screen.tab = 0;
            screen.toast(I18n.t("products.applied", "name", p.name), 1);
            Audio.accept();
        }
        ui.textRight(canBuild ? I18n.t("products.readyToBuild") : I18n.t("products.missingParts"),
                x + w - 14, y + 64, 9, canBuild ? Palette.GREEN : Palette.DIMMER);
    }

    private static boolean sameCats(OwnedProduct p, Contract c) {
        return p.modelId.equals(c.modelId);
    }

    private String specs(OwnedProduct p) {
        StringBuilder sb = new StringBuilder();
        for (java.util.Map.Entry<String, String> e : p.parts.entrySet()) {
            Part part = PartCatalog.get(e.getValue());
            if (part == null) continue;
            if (sb.length() > 0) sb.append("  ·  ");
            sb.append(part.name);
        }
        return sb.toString();
    }

    private static boolean canProduce(GameState st, OwnedProduct p) {
        if (st.hoursLeft < Build.hoursFor(st, p.model()) * 0.7) return false;
        for (String partId : p.parts.values()) {
            if (st.stock(partId) < 1) return false;
        }
        return true;
    }

    private void produce(GameState st, OwnedProduct p) {
        if (!canProduce(st, p)) {
            screen.toast(I18n.t("products.cantProduce"), 2);
            Audio.error();
            return;
        }
        for (String partId : p.parts.values()) st.addStock(partId, -1);
        st.hoursLeft = Math.max(0, st.hoursLeft - Build.hoursFor(st, p.model()) * 0.7);
        st.showcase.merge(p.id, 1, Integer::sum);
        screen.toast(I18n.t("products.produced", "name", p.name), 1);
        Audio.accept();
    }

    /** Registra o rascunho atual como modelo da marca. */
    public static OwnedProduct register(GameState st, String name, Contract c,
                                        java.util.Map<String, Part> parts, double quality) {
        java.util.LinkedHashMap<String, String> ids = new java.util.LinkedHashMap<>();
        double cost = 0;
        for (java.util.Map.Entry<String, Part> e : parts.entrySet()) {
            ids.put(e.getKey(), e.getValue().id);
            cost += Market.price(st, e.getValue());
        }
        st.productSeq++;
        OwnedProduct p = new OwnedProduct("pr" + st.productSeq, name, c.modelId, ids,
                quality, cost, st.day, st.productSeq - 1);
        st.products.add(p);
        return p;
    }

    /** Vendas automáticas do dia (chamado no fim do dia). */
    public static double dailySales(GameState st, java.util.Random rnd, int[] unitsOut) {
        double total = 0;
        int sold = 0;
        for (OwnedProduct p : new java.util.ArrayList<>(st.products)) {
            int units = st.showcaseUnits(p.id);
            if (units <= 0) continue;
            double chance = 0.40 + Math.min(0.45, p.quality / 220.0) + st.payoutMult() * 0.05;
            int n = 0;
            for (int i = 0; i < units && i < 2; i++) {
                if (rnd.nextDouble() < chance) n++;
            }
            if (n > 0) {
                double value = p.price() * n;
                total += value;
                sold += n;
                st.showcase.put(p.id, units - n);
            }
        }
        if (unitsOut != null && unitsOut.length > 0) unitsOut[0] = sold;
        return total;
    }

    /** Se o rascunho entregue é um modelo registrado, devolve o nome dele. */
    public static String matchName(GameState st, java.util.Map<String, Part> parts) {
        if (parts == null) return null;
        java.util.LinkedHashMap<String, String> ids = new java.util.LinkedHashMap<>();
        for (java.util.Map.Entry<String, Part> e : parts.entrySet()) ids.put(e.getKey(), e.getValue().id);
        OwnedProduct p = st.matchProduct(ids);
        return p == null ? null : p.name;
    }

    @Override
    public void key(int code) {
        if (code == java.awt.event.KeyEvent.VK_DOWN) selected++;
        if (code == java.awt.event.KeyEvent.VK_UP) selected--;
        int n = screen.st.products.size();
        if (n == 0) {
            selected = 0;
            return;
        }
        selected = (selected % n + n) % n;
    }

    /** usado pelo painel da oficina */
    public static boolean hasProducts(GameState st) {
        return !st.products.isEmpty();
    }

    /** peças do modelo, para o seletor rápido */
    public static java.util.Map<String, Part> partsOf(OwnedProduct p) {
        java.util.LinkedHashMap<String, Part> out = new java.util.LinkedHashMap<>();
        for (java.util.Map.Entry<String, String> e : p.parts.entrySet()) {
            Part part = PartCatalog.get(e.getValue());
            if (part != null) out.put(e.getKey(), part);
        }
        return out;
    }
}
