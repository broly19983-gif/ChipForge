package chipforge.ui.modal;

import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Pergunta sim/não genérica. */
public final class ConfirmModal extends Modal {

    private final String titleText, body, yesLabel, noLabel;
    private final Runnable onYes;

    public ConfirmModal(String titleText, String body, String yesLabel, String noLabel, Runnable onYes) {
        this.titleText = titleText;
        this.body = body;
        this.yesLabel = yesLabel;
        this.noLabel = noLabel;
        this.onYes = onYes;
        this.width = 580;
        this.height = 260;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 26, pw = w - 52;
        title(ui, titleText, px, y + 20, pw);
        ui.wrap(body, px, y + 64, pw, 13, Palette.INK, 21);
        int by = y + h - 66;
        if (ui.button(noLabel, px + pw - 170 * 2 - 12, by, 170, 44, Ui.Kind.NORMAL)) closed = true;
        if (ui.button(yesLabel, px + pw - 170, by, 170, 44, Ui.Kind.DANGER)) {
            closed = true;
            if (onYes != null) onYes.run();
        }
    }

    @Override
    public boolean onKey(int code) {
        if (code == java.awt.event.KeyEvent.VK_ESCAPE) {
            closed = true;
            return false;
        }
        if (code == java.awt.event.KeyEvent.VK_ENTER) {
            closed = true;
            if (onYes != null) onYes.run();
        }
        return false;
    }
}
