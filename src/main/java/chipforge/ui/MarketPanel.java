package chipforge.ui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.data.Cats;
import chipforge.data.Part;
import chipforge.data.PartCatalog;
import chipforge.sim.Market;

/** Aba 3: comprar e vender peças. */
public final class MarketPanel implements Panel {

    private final GameScreen screen;
    private String filter = "all";
    private int sortMode = 0;   // 0 preço, 1 nível, 2 nome
    private int scroll = 0;

    public MarketPanel(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public String id() { return "market"; }

    @Override
    public String titleKey() { return "market.title"; }

    @Override
    public String shortKey() { return "tab.market"; }

    @Override
    public String subKey() { return "market.sub"; }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GameState st = screen.st;

        /* filtros */
        int cx = x;
        if (ui.chipSized(I18n.t("market.filters") + ": " + I18n.t("market.all"), cx, y, 132, 26, "all".equals(filter))) {
            filter = "all";
            scroll = 0;
            Audio.click();
        }
        cx += 138;
        for (String cat : Cats.ALL) {
            String label = Cats.label(cat);
            int cw = ui.chipWidth(label);
            if (ui.chipSized(label, cx, y, cw, 26, cat.equals(filter))) {
                filter = cat;
                scroll = 0;
                Audio.click();
            }
            cx += cw + 4;
            if (cx > x + w - 320) break;
        }

        String sortLabel = sortMode == 0 ? I18n.t("market.sortPrice")
                : sortMode == 1 ? I18n.t("market.sortTier") : I18n.t("market.sortName");
        if (ui.button(I18n.t("market.sort", "v", sortLabel), x + w - 300, y, 170, 26, Ui.Kind.NORMAL, true, 10)) {
            sortMode = (sortMode + 1) % 3;
            Audio.click();
        }
        ui.textRight(I18n.t("market.gen", "n", st.marketGen()), x + w, y + 6, 11, Palette.CYAN);
        if (st.has("bulk")) {
            ui.textRight(I18n.t("market.bulk", "v", "8%"), x + w, y + 20, 9, Palette.GREEN);
        }

        /* lista */
        List<Part> parts = new ArrayList<>();
        for (Part p : PartCatalog.visible(null, st.level, 99)) {
            if (!"all".equals(filter) && !p.cat.equals(filter)) continue;
            parts.add(p);
        }
        final GameState fs = st;
        if (sortMode == 0) parts.sort(Comparator.comparingDouble(p -> Market.price(fs, p)));
        else if (sortMode == 1) parts.sort((a, b) -> b.tier != a.tier ? b.tier - a.tier
                : Double.compare(Market.price(fs, a), Market.price(fs, b)));
        else parts.sort(Comparator.comparing(Part::fullName));

        int listY = y + 34, listH = h - 38;
        ui.fill(x, listY, w, listH, new Color(0x0A, 0x11, 0x1B));
        ui.border(x, listY, w, listH, Palette.LINE, 2);

        // cabeçalho
        ui.fill(x + 2, listY + 2, w - 4, 20, new Color(0x0F, 0x18, 0x26));
        ui.text(I18n.t("market.brand"), x + 12, listY + 7, 9, Palette.DIMMER);
        ui.text(I18n.t("market.supplier"), x + w - 486, listY + 7, 9, Palette.DIMMER);
        ui.textRight(I18n.t("common.price"), x + w - 330, listY + 7, 9, Palette.DIMMER);

        int rowH = 46;
        int avail = listH - 26;
        int contentH = parts.size() * rowH;
        int maxScroll = Math.max(0, contentH - avail);
        if (ui.hover(x, listY, w, listH)) scroll -= ui.wheel * 52;
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        ui.clip(x + 2, listY + 24, w - 4, avail);
        for (int i = 0; i < parts.size(); i++) {
            int ry = listY + 26 + i * rowH - scroll;
            if (ry < listY + 20 || ry > listY + listH) continue;
            row(ui, st, parts.get(i), x + 4, ry, w - 18, rowH - 2, i);
        }
        ui.noClip();

        if (parts.isEmpty()) ui.text(I18n.t("market.noParts"), x + 16, listY + 40, 12, Palette.DIMMER);

        if (maxScroll > 0) {
            int barH = Math.max(28, (int) ((double) avail / contentH * avail));
            int barY = listY + 24 + (int) ((double) scroll / maxScroll * (avail - barH));
            ui.fill(x + w - 9, barY, 6, barH, Palette.LINE2);
        }
    }

    private void row(Ui ui, GameState st, Part p, int x, int y, int w, int rowH, int idx) {
        boolean hov = ui.hover(x, y, w, rowH);
        ui.fill(x, y, w, rowH, idx % 2 == 0 ? new Color(0x0D, 0x16, 0x22) : new Color(0x0F, 0x19, 0x27));
        if (hov) ui.fill(x, y, w, 1, Palette.alpha(Palette.CYAN, 60));

        Widgets.tierBadge(ui, p.tier, x + 8, y + 6);
        ui.textClip(p.brand, x + 34, y + 6, 150, 11, Palette.DIM);
        ui.textClip(p.name, x + 34, y + 22, 300, 12, Palette.WHITE);
        ui.textClip(Widgets.specLine(p), x + 190, y + 8, 300, 9, Palette.DIMMER);
        ui.text(I18n.t("market.gen", "n", p.gen), x + 190, y + 24, 9, Palette.DIMMER);

        int supply = Market.stockToday(st, p);
        double price = Market.price(st, p);
        int trend = Market.trend(st, p);
        int px = x + w - 486;

        ui.text(I18n.t("market.supplyLeft", "n", Math.max(0, supply)), px, y + 8, 10,
                supply > 0 ? Palette.DIM : Palette.RED);
        if (supply <= 0) ui.text(I18n.t("workshop.noStock"), px, y + 24, 9, Palette.RED);
        else ui.text(Market.trendLabel(st, p), px, y + 24, 9,
                trend > 0 ? Palette.RED : trend < 0 ? Palette.GREEN : Palette.DIMMER);

        ui.textRight(I18n.money(price), x + w - 330, y + 6, 13, Palette.AMBER);
        int stock = st.stock(p.id);
        ui.textRight(I18n.t("market.yours", "n", stock), x + w - 330, y + 24, 9,
                stock > 0 ? Palette.GREEN : Palette.DIMMER);

        boolean afford = st.cash >= price && supply > 0;
        if (ui.button(I18n.t("market.buy1"), x + w - 296, y + 8, 84, 30, Ui.Kind.PRIMARY, afford, 9)) {
            buy(st, p, 1);
        }
        if (ui.button(I18n.t("market.buy5"), x + w - 206, y + 8, 62, 30, Ui.Kind.NORMAL,
                st.cash >= price * 5 && supply >= 5, 9)) {
            buy(st, p, 5);
        }
        if (ui.button(I18n.t("market.sell"), x + w - 138, y + 8, 130, 30, Ui.Kind.DANGER, stock > 0, 9)) {
            sell(st, p);
        }
    }

    private void buy(GameState st, Part p, int qty) {
        int avail = Market.stockToday(st, p);
        int n = Math.min(qty, avail);
        if (n <= 0) {
            screen.toast(I18n.t("market.outOfStock"), 2);
            Audio.error();
            return;
        }
        double unit = n >= 5 ? Market.bulkPrice(st, p) : Market.price(st, p);
        double cost = unit * n;
        if (st.cash < cost) {
            screen.toast(I18n.t("common.notEnoughCash"), 2);
            Audio.error();
            return;
        }
        st.spend(cost, I18n.t("finance.parts"));
        st.addStock(p.id, n);
        st.supply.put(p.id, avail - n);
        screen.toast(I18n.t("market.bought", "n", n, "name", p.fullName()), 1);
        Audio.coin();
    }

    private void sell(GameState st, Part p) {
        if (st.stock(p.id) <= 0) return;
        st.addStock(p.id, -1);
        st.earn(Market.sellPrice(st, p), I18n.t("finance.sales"));
        screen.toast(I18n.t("market.sold", "name", p.fullName(), "v", I18n.money(Market.sellPrice(st, p))), 1);
        Audio.coin();
    }
}
