package chipforge.ui;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.data.Cats;
import chipforge.data.Part;
import chipforge.data.PartCatalog;
import chipforge.sim.Build;
import chipforge.sim.Contract;
import chipforge.sim.Market;
import chipforge.sim.Simulator;
import chipforge.ui.modal.NameModal;
import chipforge.ui.modal.PartPickerModal;

/** Aba 1: montar o PC do contrato selecionado. */
public final class WorkshopPanel implements Panel {

    private final GameScreen screen;

    public WorkshopPanel(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public String id() { return "workshop"; }

    @Override
    public String titleKey() { return "workshop.title"; }

    @Override
    public String shortKey() { return "tab.workshop"; }

    @Override
    public String subKey() { return "workshop.sub"; }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GameState st = screen.st;
        if (st.active.isEmpty()) {
            ui.fill(x, y, w, h, Palette.PANEL2);
            ui.border(x, y, w, h, Palette.LINE, 2);
            ui.textCenter(I18n.t("workshop.noContract"), x + w / 2, y + h / 2 - 34, 15, Palette.DIM);
            if (ui.button(I18n.t("workshop.goContracts"), x + w / 2 - 130, y + h / 2 + 4, 260, 46, Ui.Kind.PRIMARY)) {
                screen.tab = 1;
                Audio.click();
            }
            ui.textCenter(I18n.t("contracts.noOffers"), x + w / 2, y + h / 2 + 62, 10, Palette.DIMMER);
            return;
        }

        Contract c = screen.contract();
        if (c == null) return;
        Map<String, Part> parts = st.chosenParts(c.id);
        Build.Result est = Build.evaluate(st, c, parts, 0.62);

        int sideW = 306;
        int leftW = w - sideW - 16;

        int top = y;
        {
            int cx = x;
            for (Contract other : st.active) {
                String label = other.client + " · " + other.model().name();
                int cw = ui.chipWidth(label);
                if (cx + cw > x + leftW - 174) break;
                if (ui.chipSized(label, cx, top, cw, 26, other.id == c.id)) {
                    screen.selectContract(other.id);
                    Audio.click();
                }
                cx += cw + 6;
            }
        }
        final Contract cc0 = c;
        final Map<String, Part> pp0 = new LinkedHashMap<>(parts);
        if (ui.button(I18n.t("workshop.register"), x + leftW - 166, top, 166, 26,
                Ui.Kind.GOLD, est.complete, 9)) {
            screen.open(new NameModal("name.productTitle", "name.productHint", true,
                    NameModal.randomProductName(), nm -> {
                        ProductsPanel.register(st, nm, cc0, pp0, est.quality);
                        screen.tab = screen.panels.length - 1;
                        screen.toast(I18n.t("products.registered", "name", nm), 1);
                        Audio.levelUp();
                    }));
        }
        top += 34;

        /* ---- slots de componentes ---- */
        int cols = 3;
        int sw = (leftW - (cols - 1) * 10) / cols;
        int sh = 76;
        String[] cats = c.model().cats;
        for (int i = 0; i < cats.length; i++) {
            int col = i % cols, row = i / cols;
            int sx = x + col * (sw + 10);
            int sy = top + row * (sh + 8);
            drawSlot(ui, st, c, cats[i], parts.get(cats[i]), sx, sy, sw, sh);
        }

        /* ---- rodapé informativo ---- */
        int rows = (cats.length + cols - 1) / cols;
        int fy = top + rows * (sh + 8) + 6;
        if (fy + 26 < y + h) {
            ui.fill(x, fy, leftW, 24, Palette.alpha(Palette.BLACK, 90));
            ui.border(x, fy, leftW, 24, Palette.LINE, 1);
            if (!st.products.isEmpty()) {
                ui.text(I18n.t("products.myModels"), x + 10, fy + 7, 9, Palette.CYAN);
                int chx = x + 10 + ui.textWidth(I18n.t("products.myModels"), 9) + 10;
                int shown = 0;
                for (chipforge.data.OwnedProduct pr : st.products) {
                    if (shown >= 4) break;
                    int cwid = ui.chipWidth(pr.name);
                    if (chx + cwid > x + leftW - 200) break;
                    if (ui.chipSized(pr.name, chx, fy, cwid, 20, false)) {
                        for (Map.Entry<String, String> e : pr.parts.entrySet()) {
                            if (PartCatalog.get(e.getValue()) != null) st.draft(c.id).put(e.getKey(), e.getValue());
                        }
                        screen.toast(I18n.t("products.applied", "name", pr.name), 1);
                        Audio.click();
                    }
                    chx += cwid + 6;
                    shown++;
                }
                if (shown == 0) {
                    ui.text(I18n.t("workshop.tab_hint"), x + 10, fy + 7, 9, Palette.DIMMER);
                }
            } else {
                ui.textClip(I18n.t("workshop.tab_hint"), x + 10, fy + 7, leftW - 330, 9, Palette.DIMMER);
            }
            ui.textRight(I18n.t("market.invTitle") + ": " + st.inventoryCount() + " · "
                    + I18n.moneyShort(st.inventoryValue()), x + leftW - 10, fy + 7, 9, Palette.DIM);
        }

        /* ---- lateral ---- */
        drawSide(ui, st, c, parts, est, x + leftW + 16, y, sideW, h);
    }

    private void drawSlot(Ui ui, GameState st, Contract c, String cat, Part p, int x, int y, int w, int h) {
        boolean filled = p != null;
        boolean hov = ui.hover(x, y, w, h);
        ui.fill(x, y, w, h, filled ? new Color(0x0F, 0x1F, 0x2C) : new Color(0x0D, 0x16, 0x22));
        ui.border(x, y, w, h, filled ? new Color(0x2B, 0x6D, 0x84)
                : (hov ? Palette.LINE2 : new Color(0x4A, 0x22, 0x2C)), 2);

        ui.text(Cats.label(cat).toUpperCase(), x + 9, y + 8, 8, Palette.DIMMER);
        if (filled) {
            ui.textClip(p.fullName(), x + 9, y + 22, w - 50, 12, new Color(0xC8, 0xF6, 0xFF));
            ui.textClip(Widgets.specLine(p), x + 9, y + 40, w - 20, 9, Palette.DIM);
            Widgets.tierBadge(ui, p.tier, x + w - 34, y + 8);
            int stock = st.stock(p.id);
            ui.text(I18n.t("workshop.inStock", "n", stock), x + 9, y + 58, 9,
                    stock > 0 ? Palette.GREEN : Palette.AMBER);
        } else {
            ui.text(I18n.t("workshop.slotEmpty"), x + 9, y + 26, 10, Palette.DIMMER);
            ui.text("+", x + w - 26, y + 22, 18, Palette.alpha(Palette.RED, 170));
        }

        if (ui.takeClick(x, y, w, h)) {
            Audio.click();
            screen.open(new PartPickerModal(st, c, cat, part -> st.draft(c.id).put(cat, part.id)));
        }
    }

    private void drawSide(Ui ui, GameState st, Contract c, Map<String, Part> parts,
                          Build.Result est, int x, int y, int w, int h) {
        ui.fill(x, y, w, h, new Color(0x0D, 0x15, 0x22, 245));
        ui.border(x, y, w, h, Palette.LINE, 2);

        /* qualidade */
        ui.text(I18n.t("workshop.quality").toUpperCase() + " · " + I18n.t("workshop.estimate"), x + 12, y + 8, 8, Palette.DIMMER);
        int q = (int) Math.round(est.quality);
        Color qc = q >= c.minQuality ? Palette.GREEN : Palette.RED;
        ui.textShadow(q + "%", x + 12, y + 22, 28, qc);
        ui.bar(x + 100, y + 26, w - 116, 12, est.quality / 100.0,
                q >= 75 ? Palette.GREEN : q >= 50 ? Palette.AMBER : Palette.RED);
        ui.text(I18n.t("contracts.minQuality") + " " + c.minQuality + "%", x + 100, y + 42, 9, Palette.DIM);

        /* números */
        int ry = y + 64;
        double reqTier = c.model().reqTier;
        Color tc = est.avgTier + 0.01 >= reqTier ? Palette.GREEN : Palette.AMBER;
        ui.kv(I18n.t("workshop.avgTier"), String.format("%.1f / %.1f", est.avgTier, reqTier), x + 12, ry, w - 24, tc);
        ui.kv(I18n.t("workshop.fit"), Math.round(est.fit * 100) + "%", x + 12, ry + 18, w - 24, Palette.CYAN);
        ui.kv(I18n.t("workshop.power"), est.powerDraw + "W / " + est.psuWatts + "W", x + 12, ry + 36, w - 24,
                est.psuWatts >= est.powerDraw * 1.25 ? Palette.GREEN : Palette.RED);
        ui.kv(I18n.t("workshop.hoursCost", "h", fmt(Build.hoursFor(st, c))),
                I18n.t("workshop.hoursLeft", "h", fmt(st.hoursLeft)), x + 12, ry + 54, w - 24, Palette.INK);

        /* compatibilidade */
        int cy = ry + 78;
        ui.fill(x + 12, cy, w - 24, 1, Palette.LINE);
        ui.text(I18n.t("workshop.compat"), x + 12, cy + 6, 8, Palette.DIMMER);
        if (est.issues.isEmpty() && est.missing.isEmpty()) {
            ui.text(I18n.t("workshop.ok"), x + 12, cy + 20, 11, Palette.GREEN);
        } else {
            int iy = cy + 20;
            for (String issue : est.issues) {
                ui.textClip("x " + Build.issueLabel(issue), x + 12, iy, w - 24, 10, Palette.RED);
                iy += 15;
            }
            if (!est.missing.isEmpty()) {
                StringBuilder sb = new StringBuilder(I18n.t("workshop.missing") + ": ");
                for (String m : est.missing) sb.append(Cats.label(m)).append(" ");
                ui.textClip(sb.toString(), x + 12, iy, w - 24, 9, Palette.AMBER);
            }
        }

        /* resumo do pedido */
        int py = cy + 74;
        ui.fill(x + 12, py, w - 24, 1, Palette.LINE);
        ui.textClip(c.client, x + 12, py + 6, w - 24, 11, Palette.WHITE);
        ui.kv(c.model().name(), c.done + "/" + c.qty, x + 12, py + 24, w - 24, Palette.CYAN);
        ui.kv(I18n.t("workshop.payment"), I18n.money(c.unitPrice), x + 12, py + 40, w - 24, Palette.AMBER);
        int left = c.daysLeft(st.day);
        ui.kv(I18n.t("workshop.deadline"),
                left >= 0 ? I18n.t("workshop.daysLeft", "d", left) : I18n.t("workshop.overdue", "d", -left),
                x + 12, py + 56, w - 24, left >= 0 ? Palette.INK : Palette.RED);

        /* botões */
        boolean complete = est.complete;
        boolean stockOk = Simulator.hasStockFor(st, parts);
        boolean hoursOk = st.hoursLeft + 1e-6 >= Build.hoursFor(st, c);
        int by = y + h - 94;
        if (ui.button(I18n.t("workshop.benchTest"), x + 12, by, w - 24, 44,
                Ui.Kind.GOOD, complete && stockOk && hoursOk)) {
            screen.startBench(c, parts);
        }

        int by2 = by + 50;
        int half = (w - 30) / 2;
        if (st.autoSuggest()) {
            if (ui.button(I18n.t("workshop.suggest"), x + 12, by2, half, 34, Ui.Kind.NORMAL, true, 9)) {
                Map<String, Part> sug = Simulator.suggest(st, c);
                for (Map.Entry<String, Part> e : sug.entrySet()) st.draft(c.id).put(e.getKey(), e.getValue().id);
                Audio.click();
            }
        } else {
            ui.fill(x + 12, by2, half, 34, Palette.PANEL3);
            ui.border(x + 12, by2, half, 34, Palette.LINE, 2);
            ui.textCenter("IA · " + I18n.t("common.locked"), x + 12 + half / 2, by2 + 11, 8, Palette.DIMMER);
        }
        double missingCost = missingCost(st, parts, c);
        boolean canBuy = missingCost > 0 && st.cash >= missingCost;
        if (ui.button(missingCost > 0 ? I18n.moneyShort(missingCost) : I18n.t("workshop.buyAll"),
                x + 12 + half + 6, by2, half, 34, Ui.Kind.PRIMARY, canBuy, 9)) {
            if (buyMissing(st, c)) {
                Audio.coin();
                screen.status(I18n.t("market.bought", "n", 1, "name", I18n.t("common.parts")));
            } else {
                Audio.error();
            }
        }
    }

    private int panelsCount() {
        return screen.panels.length;
    }

    @Override
    public void key(int code) {
        if (code != java.awt.event.KeyEvent.VK_SPACE && code != java.awt.event.KeyEvent.VK_ENTER) return;
        Contract c = screen.contract();
        if (c == null) return;
        Map<String, Part> parts = screen.st.chosenParts(c.id);
        Build.Result est = Build.evaluate(screen.st, c, parts, 0.62);
        if (!est.complete) {
            screen.toast(I18n.t("workshop.fillAll"), 3);
            return;
        }
        if (!Simulator.hasStockFor(screen.st, parts)) {
            screen.toast(I18n.t("toast.needStock"), 3);
            return;
        }
        if (screen.st.hoursLeft + 1e-6 < Build.hoursFor(screen.st, c)) {
            screen.toast(I18n.t("toast.noHours"), 3);
            return;
        }
        screen.startBench(c, parts);
    }

    private static String fmt(double v) {
        return String.format("%.1f", v).replace(',', '.');
    }

    private double missingCost(GameState st, Map<String, Part> parts, Contract c) {
        double sum = 0;
        for (String cat : c.model().cats) {
            Part p = parts.get(cat);
            if (p == null) continue;
            if (st.stock(p.id) < 1 && Market.stockToday(st, p) > 0) sum += Market.price(st, p);
        }
        return Math.round(sum);
    }

    /** compra as peças escolhidas que faltam no estoque */
    private boolean buyMissing(GameState st, Contract c) {
        Map<String, Integer> need = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : st.draft(c.id).entrySet()) {
            Part p = PartCatalog.get(e.getValue());
            if (p == null) continue;
            need.merge(p.id, 1, Integer::sum);
        }
        double cost = 0;
        for (Map.Entry<String, Integer> e : need.entrySet()) {
            Part p = PartCatalog.get(e.getKey());
            int missing = e.getValue() - st.stock(e.getKey());
            if (missing > 0 && p != null) cost += Market.price(st, p) * missing;
        }
        if (cost <= 0 || st.cash < cost) return false;
        for (Map.Entry<String, Integer> e : need.entrySet()) {
            Part p = PartCatalog.get(e.getKey());
            int missing = e.getValue() - st.stock(e.getKey());
            if (missing <= 0 || p == null) continue;
            int avail = Market.stockToday(st, p);
            if (avail < missing) return false;
            st.spend(Market.price(st, p) * missing, I18n.t("finance.parts"));
            st.addStock(e.getKey(), missing);
            st.supply.put(e.getKey(), avail - missing);
        }
        return true;
    }
}
