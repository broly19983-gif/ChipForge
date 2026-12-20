package chipforge.ui.modal;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.core.Saves;
import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Salvamento automático + três slots manuais. */
public final class SavesModal extends Modal {

    private final GameState current;   // null quando aberto pelo menu
    private final Consumer<GameState> onLoad;
    private final IntConsumer onSaved;
    private int pendingDelete = -1;

    public SavesModal(GameState current, Consumer<GameState> onLoad, IntConsumer onSaved) {
        this.current = current;
        this.onLoad = onLoad;
        this.onSaved = onSaved;
        this.width = 760;
        this.height = 560;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 24, pw = w - 48;
        title(ui, I18n.t("saves.title"), px, y + 16, pw);
        if (current == null) {
            ui.text(I18n.t("saves.noGame"), px, y + 50, 10, Palette.DIMMER);
        }

        int ry = y + 74;
        // salvamento automático
        row(ui, px, ry, pw, 0, I18n.t("saves.autosave"), Palette.VIOLET, false);
        // três slots manuais
        for (int slot = 1; slot <= Saves.SLOTS; slot++) {
            row(ui, px, ry + 76 + (slot - 1) * 104, pw, slot, I18n.t("saves.slot", "n", slot), Palette.CYAN, true);
        }

        ui.text(I18n.t("settings.keys"), px, y + h - 58, 9, Palette.DIMMER);
        if (ui.button(I18n.t("common.close"), px + pw - 170, y + h - 52, 170, 40, Ui.Kind.NORMAL)) {
            closed = true;
        }
    }

    private void row(Ui ui, int px, int sy, int pw, int slot, String label, java.awt.Color accent, boolean canSave) {
        int rowH = 68;
        ui.fill(px, sy, pw, rowH, Palette.PANEL2);
        ui.border(px, sy, pw, rowH, pendingDelete == slot ? Palette.RED : Palette.LINE, 2);
        ui.fill(px, sy, 4, rowH, accent);

        ui.text(label, px + 16, sy + 12, 13, Palette.WHITE);
        String info = Saves.info(slot);
        ui.textClip(info == null ? I18n.t("saves.empty") : info, px + 16, sy + 36, pw - 300, 11,
                info == null ? Palette.DIMMER : Palette.CYAN);

        int bx = px + pw - 300, by = sy + 14;
        if (canSave && current != null) {
            if (ui.button(I18n.t("common.save"), bx, by, 90, 40, Ui.Kind.PRIMARY)) {
                Saves.write(slot, current);
                if (onSaved != null) onSaved.accept(slot);
            }
            bx += 96;
        }
        boolean has = info != null;
        if (ui.button(I18n.t("common.load"), bx, by, 84, 40, Ui.Kind.GOOD, has)) {
            GameState st = Saves.read(slot);
            if (st != null && onLoad != null) {
                closed = true;
                onLoad.accept(st);
            }
        }
        bx += 90;
        if (pendingDelete == slot) {
            if (ui.button(I18n.t("common.yes"), bx, by, 48, 40, Ui.Kind.DANGER)) {
                Saves.delete(slot);
                pendingDelete = -1;
            }
            if (ui.button(I18n.t("common.no"), bx + 54, by, 48, 40, Ui.Kind.NORMAL)) {
                pendingDelete = -1;
            }
        } else if (ui.button(I18n.t("common.delete"), bx, by, 102, 40, Ui.Kind.DANGER, has)) {
            pendingDelete = slot;
        }
    }

    @Override
    public boolean onKey(int code) {
        if (code == java.awt.event.KeyEvent.VK_ESCAPE) {
            closed = true;
            return false;
        }
        return false;
    }
}
