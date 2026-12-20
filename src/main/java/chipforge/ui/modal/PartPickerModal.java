package chipforge.ui.modal;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.data.Cats;
import chipforge.data.Part;
import chipforge.data.PartCatalog;
import chipforge.sim.Contract;
import chipforge.sim.Market;
import chipforge.ui.Palette;
import chipforge.ui.Ui;
import chipforge.ui.Widgets;

/** Lista de peças de uma categoria para encaixar no PC. */
public final class PartPickerModal extends Modal {

    private final GameState st;
    private final Contract contract;
    private final String cat;
    private final Consumer<Part> onPick;
    private final List<Part> parts;
    private int scroll = 0;

    public PartPickerModal(GameState st, Contract contract, String cat, Consumer<Part> onPick) {
        this.st = st;
        this.contract = contract;
        this.cat = cat;
        this.onPick = onPick;
        this.parts = new ArrayList<>(PartCatalog.visible(cat, st.level, 99));
        this.width = 840;
        this.height = 560;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 24, pw = w - 48;
        title(ui, I18n.t("workshop.choose") + " · " + Cats.label(cat), px, y + 14, pw);

        String current = st.draft(contract.id).get(cat);
        ui.text(contract.client + " · " + contract.model().name(), px, y + 46, 10, Palette.DIMMER);
        if (current != null) {
            if (ui.button(I18n.t("workshop.remove"), px + pw - 150, y + 39, 150, 32, Ui.Kind.DANGER, true, 10)) {
                st.draft(contract.id).remove(cat);
                closed = true;
            }
        }

        int listY = y + 82, rowH = 62, listH = h - 82 - 76;
        ui.fill(px, listY, pw, listH, new Color(0x0A, 0x11, 0x1B));
        ui.border(px, listY, pw, listH, Palette.LINE, 2);

        int contentH = parts.size() * (rowH + 4);
        int maxScroll = Math.max(0, contentH - listH + 12);
        if (ui.hover(px, listY, pw, listH)) {
            scroll -= ui.wheel * 46;
        }
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        ui.clip(px + 2, listY + 2, pw - 4, listH - 4);
        for (int i = 0; i < parts.size(); i++) {
            Part p = parts.get(i);
            int ry = listY + 8 + i * (rowH + 4) - scroll;
            if (ry < listY - rowH || ry > listY + listH) continue;
            drawRow(ui, p, px + 8, ry, pw - 16, rowH, p.id.equals(current));
        }
        ui.noClip();

        if (maxScroll > 0) {
            int barH = Math.max(30, (int) ((double) listH / contentH * listH));
            int barY = listY + (int) ((double) scroll / maxScroll * (listH - barH));
            ui.fill(px + pw - 8, barY, 6, barH, Palette.LINE2);
        }

        if (parts.isEmpty()) {
            ui.text(I18n.t("market.noParts"), px + 16, listY + 20, 12, Palette.DIMMER);
        }

        if (ui.button(I18n.t("common.close"), px + pw - 180, y + h - 60, 180, 42, Ui.Kind.NORMAL)) {
            closed = true;
        }
        ui.text(I18n.t("workshop.tab_hint"), px, y + h - 44, 9, Palette.DIMMER);
    }

    private void drawRow(Ui ui, Part p, int x, int y, int w, int rowH, boolean selected) {
        boolean hov = ui.hover(x, y, w, rowH);
        ui.fill(x, y, w, rowH, selected ? new Color(0x10, 0x2C, 0x36) : (hov ? new Color(0x14, 0x20, 0x2F) : new Color(0x0D, 0x16, 0x22)));
        ui.border(x, y, w, rowH, selected ? new Color(0x3F, 0x8F, 0xAC) : Palette.LINE, 2);

        Widgets.tierBadge(ui, p.tier, x + 12, y + 24);
        ui.textClip(p.fullName(), x + 42, y + 8, 320, 13, Palette.WHITE);
        ui.textClip(Widgets.specLine(p), x + 42, y + 26, 340, 10, Palette.DIM);
        ui.text(I18n.t("market.gen", "n", p.gen), x + 42, y + 43, 9, Palette.DIMMER);

        int price = (int) Market.price(st, p);
        int stock = st.stock(p.id);
        int supply = Market.stockToday(st, p);

        ui.textRight(I18n.money(price), x + w - 300, y + 10, 13, Palette.AMBER);
        ui.textRight(I18n.t("workshop.inStock", "n", stock), x + w - 300, y + 28, 10,
                stock > 0 ? Palette.GREEN : Palette.DIMMER);
        if (supply <= 0) {
            ui.textRight(I18n.t("workshop.noStock"), x + w - 300, y + 44, 9, Palette.RED);
        }

        boolean canInstall = stock > 0;
        if (ui.button(I18n.t("workshop.install"), x + w - 206, y + 13, 96, 36, Ui.Kind.GOOD, canInstall, 11)) {
            onPick.accept(p);
            Audio.click();
            closed = true;
        }
        boolean canBuy = st.cash >= price && supply > 0;
        if (ui.button(I18n.t("common.buy"), x + w - 104, y + 13, 96, 36, Ui.Kind.PRIMARY, canBuy, 11)) {
            st.spend(price, I18n.t("finance.parts"));
            st.addStock(p.id, 1);
            st.supply.put(p.id, Math.max(0, supply - 1));
            onPick.accept(p);
            Audio.coin();
            closed = true;
        }
    }
}
