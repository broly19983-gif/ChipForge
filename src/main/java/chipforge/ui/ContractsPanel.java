package chipforge.ui;

import java.awt.Color;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.sim.Contract;
import chipforge.sim.Simulator;

/** Aba 2: pedidos disponíveis e contratos em produção. */
public final class ContractsPanel implements Panel {

    private final GameScreen screen;
    private int scroll = 0;

    public ContractsPanel(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public String id() { return "contracts"; }

    @Override
    public String titleKey() { return "contracts.title"; }

    @Override
    public String shortKey() { return "tab.contracts"; }

    @Override
    public String subKey() { return "contracts.sub"; }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GameState st = screen.st;
        int leftW = 750;
        int rightW = w - leftW - 16;

        /* ------------------------- ofertas ------------------------- */
        ui.text(I18n.t("contracts.offers") + " (" + st.offers.size() + ")", x, y, 11, Palette.DIM);
        ui.textRight(I18n.t("contracts.refreshNote"), x + leftW, y, 9, Palette.DIMMER);

        int listY = y + 22, listH = h - 26;
        ui.fill(x, listY, leftW, listH, new Color(0x0A, 0x11, 0x1B));
        ui.border(x, listY, leftW, listH, Palette.LINE, 2);

        int ch = 112;
        int contentH = st.offers.size() * (ch + 8) + 8;
        int maxScroll = Math.max(0, contentH - listH + 4);
        if (ui.hover(x, listY, leftW, listH)) scroll -= ui.wheel * 48;
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        ui.clip(x + 2, listY + 2, leftW - 4, listH - 4);
        for (int i = 0; i < st.offers.size(); i++) {
            offerCard(ui, st, st.offers.get(i), x + 8, listY + 8 + i * (ch + 8) - scroll, leftW - 16, ch);
        }
        ui.noClip();

        if (st.offers.isEmpty()) {
            ui.text(I18n.t("contracts.noOffers"), x + 16, listY + 22, 12, Palette.DIMMER);
        }
        if (maxScroll > 0) {
            int barH = Math.max(28, (int) ((double) listH / contentH * listH));
            int barY = listY + (int) ((double) scroll / maxScroll * (listH - barH));
            ui.fill(x + leftW - 8, barY, 6, barH, Palette.LINE2);
        }

        /* ------------------------- ativos ------------------------- */
        int ax = x + leftW + 16;
        ui.text(I18n.t("contracts.active") + " (" + st.active.size() + "/" + st.maxActive() + ")", ax, y, 11, Palette.DIM);

        int ay = y + 22;
        if (st.active.isEmpty()) {
            ui.fill(ax, ay, rightW, 84, Palette.PANEL2);
            ui.border(ax, ay, rightW, 84, Palette.LINE, 2);
            ui.text(I18n.t("workshop.noContract"), ax + 14, ay + 34, 11, Palette.DIMMER);
        }
        for (int i = 0; i < st.active.size(); i++) {
            activeCard(ui, st, st.active.get(i), ax, ay + i * 118, rightW, 110);
        }
    }

    private void offerCard(Ui ui, GameState st, Contract c, int x, int y, int w, int h) {
        boolean full = st.active.size() >= st.maxActive();
        ui.fill(x, y, w, h, new Color(0x10, 0x1A, 0x28));
        ui.border(x, y, w, h, full ? Palette.LINE : new Color(0x2A, 0x4A, 0x60), 2);

        // cliente e perfil
        ui.textClip(c.client, x + 12, y + 12, w - 330, 13, Palette.WHITE);
        Widgets.tierBadge(ui, 2, x + 12, y + 32);
        ui.textClip(c.persona().name(), x + 44, y + 34, 160, 10, new Color(0xFF, 0x8E, 0xCB));

        // modelo e quantidade
        ui.text(c.model().name().toUpperCase() + "  ×" + c.qty, x + 12, y + 54, 12, Palette.CYAN);
        ui.textClip(I18n.t("contracts.estHours", "h", c.estHours) + "  ·  "
                        + I18n.t("contracts.minQuality") + " " + c.minQuality + "%",
                x + 12, y + 76, w - 220, 9, Palette.DIM);
        ui.textClip(I18n.t("contracts.penalty", "v", I18n.money(c.penalty)), x + 12, y + 92, 200, 8, Palette.DIMMER);
        ui.wrap(c.persona().desc(), x + 220, y + 90, w - 380, 8, Palette.DIMMER, 11);

        // valores
        ui.textRight(I18n.money(c.unitPrice), x + w - 12, y + 10, 15, Palette.AMBER);
        ui.textRight(I18n.t("contracts.reward") + " " + I18n.money(c.totalValue()), x + w - 12, y + 32, 9, Palette.DIM);
        int days = c.daysLeft(st.day);
        ui.textRight(I18n.t("contracts.deadlineVal", "d", days, "end", c.deadlineDay),
                x + w - 12, y + 50, 9, Palette.INK);

        if (ui.button(I18n.t("contracts.accept"), x + w - 166, y + 72, 154, 32, Ui.Kind.GOOD, !full, 11)) {
            if (Simulator.acceptOffer(st, c)) {
                screen.selectContract(c.id);
                screen.tab = 0;
                screen.toast(I18n.t("contracts.accepted", "name", c.client), 1);
                Audio.accept();
            } else {
                screen.toast(I18n.t("contracts.slotsFull", "n", st.maxActive()), 2);
                Audio.error();
            }
        }
    }

    private void activeCard(Ui ui, GameState st, Contract c, int x, int y, int w, int h) {
        int left = c.daysLeft(st.day);
        boolean late = left < 0;
        ui.fill(x, y, w, h, new Color(0x0F, 0x1C, 0x29));
        ui.border(x, y, w, h, late ? Palette.RED : new Color(0x2B, 0x6D, 0x84), 2);

        ui.textClip(c.client, x + 12, y + 10, w - 150, 12, Palette.WHITE);
        ui.text(c.model().name() + " ×" + c.qty, x + 12, y + 28, 10, Palette.CYAN);
        ui.text(I18n.t("contracts.units", "a", c.done, "b", c.qty), x + 12, y + 46, 9, Palette.DIM);
        ui.bar(x + 12, y + 62, w - 160, 8, c.progress(), late ? Palette.RED : Palette.GREEN);

        ui.textRight(late ? I18n.t("contracts.late") : I18n.t("workshop.daysLeft", "d", left),
                x + w - 12, y + 10, 10, late ? Palette.RED : Palette.INK);
        ui.textRight(I18n.money(c.unitPrice) + "/un", x + w - 12, y + 28, 9, Palette.AMBER);

        if (ui.button(I18n.t("contracts.open"), x + 12, y + 76, w - 160, 26, Ui.Kind.NORMAL, true, 9)) {
            screen.selectContract(c.id);
            screen.tab = 0;
            Audio.click();
        }
        if (ui.button("x", x + w - 62, y + 76, 26, 26, Ui.Kind.DANGER, true, 11)) {
            final Contract target = c;
            screen.open(new chipforge.ui.modal.ConfirmModal(
                    I18n.t("workshop.cancelContract"),
                    I18n.t("workshop.cancelWarn", "fee", I18n.money(Math.round(target.penalty * 2))),
                    I18n.t("workshop.cancelContract"), I18n.t("common.cancel"),
                    () -> {
                        Simulator.abandon(st, target);
                        Audio.error();
                    }));
        }
    }
}
