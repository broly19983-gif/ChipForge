package chipforge.ui.modal;

import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Comemoração de subida de nível. */
public final class LevelUpModal extends Modal {

    private final GameState st;
    private final int level;

    public LevelUpModal(GameState st, int level) {
        this.st = st;
        this.level = level;
        this.width = 620;
        this.height = 300;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 28, pw = w - 56;
        for (int i = 0; i < 6; i++) {
            ui.fill(px, y + 22 + i * 7, pw, 4, Palette.alpha(Palette.AMBER, 46 - i * 6));
        }
        ui.textShadow(I18n.t("level.upTitle", "n", level), px, y + 62, 34, Palette.AMBER);
        ui.text(I18n.t("level.upSub", "name", st.levelName(level)), px, y + 112, 12, Palette.CYAN);
        ui.wrap(I18n.t("level.desc"), px, y + 140, pw, 11, Palette.DIM, 17);
        ui.text(I18n.t("hud.score") + ": " + I18n.num(st.score), px, y + 186, 12, Palette.INK);

        if (ui.button(I18n.t("common.ok"), px + pw - 200, y + h - 62, 200, 44, Ui.Kind.GOLD)) {
            closed = true;
        }
    }

    @Override
    public boolean onKey(int code) {
        if (code == java.awt.event.KeyEvent.VK_ENTER || code == java.awt.event.KeyEvent.VK_ESCAPE
                || code == java.awt.event.KeyEvent.VK_SPACE) {
            closed = true;
            return false;
        }
        return false;
    }
}
