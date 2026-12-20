package chipforge.ui.modal;

import chipforge.core.I18n;
import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Regras rápidas, acessível com F1. */
public final class HelpModal extends Modal {

    public HelpModal() {
        width = 700;
        height = 420;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 26, pw = w - 52;
        title(ui, I18n.t("help.title"), px, y + 18, pw);
        int ty = ui.wrap(I18n.t("help.body"), px, y + 58, pw, 12, Palette.INK, 20);

        String[][] tips = {
                {"1", I18n.t("workshop.title")},
                {"2", I18n.t("contracts.title")},
                {"3", I18n.t("market.title")},
                {"4", I18n.t("team.title")},
                {"5", I18n.t("research.title")},
                {"6", I18n.t("infra.title")},
                {"7", I18n.t("finance.title")}
        };
        int gy = ty + 14;
        for (int i = 0; i < tips.length; i++) {
            int gx = px + (i % 2) * (pw / 2);
            int gyy = gy + (i / 2) * 22;
            ui.fill(gx, gyy, 20, 18, Palette.PANEL3);
            ui.border(gx, gyy, 20, 18, Palette.LINE2, 1);
            ui.textCenter(tips[i][0], gx + 10, gyy + 3, 10, Palette.CYAN);
            ui.text(tips[i][1], gx + 28, gyy + 4, 10, Palette.DIM);
        }

        ui.text(I18n.t("help.keys"), px, y + h - 84, 9, Palette.DIMMER);
        if (ui.button(I18n.t("common.close"), px + pw - 190, y + h - 66, 190, 44, Ui.Kind.PRIMARY)) {
            closed = true;
        }
    }

    @Override
    public boolean onKey(int code) {
        if (code == java.awt.event.KeyEvent.VK_ESCAPE || code == java.awt.event.KeyEvent.VK_F1) {
            closed = true;
            return false;
        }
        return false;
    }
}
