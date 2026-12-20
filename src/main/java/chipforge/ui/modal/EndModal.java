package chipforge.ui.modal;

import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Fim de jogo (falência) e vitória. */
public final class EndModal extends Modal {

    private final GameState st;
    private final boolean win;
    private final Runnable onRestart;
    private final Runnable onMenu;
    private final Runnable onContinue;

    public EndModal(GameState st, boolean win, Runnable onRestart, Runnable onMenu, Runnable onContinue) {
        this.st = st;
        this.win = win;
        this.onRestart = onRestart;
        this.onMenu = onMenu;
        this.onContinue = onContinue;
        this.width = 640;
        this.height = 420;
        this.closeable = false;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 28, pw = w - 56;
        String titleText = win ? I18n.t("gameover.winTitle") : I18n.t("gameover.title");
        String sub = win ? I18n.t("gameover.winSub") : I18n.t("gameover.sub");

        int bars = 5;
        for (int i = 0; i < bars; i++) {
            ui.fill(px, y + 26 + i * 6, pw, 3, Palette.alpha(win ? Palette.CYAN : Palette.RED, 40 - i * 6));
        }
        ui.textShadow(titleText, px, y + 64, 30, win ? Palette.CYAN : Palette.RED);
        ui.wrap(sub, px, y + 108, pw, 12, Palette.DIM, 18);

        int sy = y + 168;
        ui.fill(px, sy, pw, 118, Palette.PANEL2);
        ui.border(px, sy, pw, 118, Palette.LINE, 2);
        ui.kv(I18n.t("gameover.score"), I18n.num(st.score), px + 14, sy + 14, pw - 28, Palette.AMBER);
        ui.kv(I18n.t("gameover.level"), I18n.t("level.name" + st.level) + " (" + st.level + ")", px + 14, sy + 40, pw - 28, Palette.CYAN);
        ui.kv(I18n.t("gameover.days"), I18n.num(st.day), px + 14, sy + 66, pw - 28, Palette.INK);
        ui.kv(I18n.t("finance.cash"), I18n.money(st.cash), px + 14, sy + 92, pw - 28, st.cash < 0 ? Palette.RED : Palette.GREEN);

        int by = y + h - 66;
        if (win) {
            if (ui.button(I18n.t("gameover.continue"), px + pw - 210, by, 210, 44, Ui.Kind.PRIMARY)) {
                closed = true;
                if (onContinue != null) onContinue.run();
            }
            if (ui.button(I18n.t("gameover.menu"), px, by, 200, 44, Ui.Kind.NORMAL)) {
                closed = true;
                if (onMenu != null) onMenu.run();
            }
        } else {
            if (ui.button(I18n.t("gameover.restart"), px + pw - 210, by, 210, 44, Ui.Kind.GOOD)) {
                closed = true;
                if (onRestart != null) onRestart.run();
            }
            if (ui.button(I18n.t("gameover.menu"), px, by, 200, 44, Ui.Kind.NORMAL)) {
                closed = true;
                if (onMenu != null) onMenu.run();
            }
        }
    }
}
