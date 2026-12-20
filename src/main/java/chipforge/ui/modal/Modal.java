package chipforge.ui.modal;

import java.awt.Color;

import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Base das janelas sobrepostas. */
public abstract class Modal {

    public boolean closeable = true;
    public boolean closed = false;
    public int width = 560;
    public int height = 380;

    public abstract void renderBody(Ui ui, int x, int y, int w, int h);

    public void update(double dt) {}

    /** true = fecha a janela */
    public boolean onKey(int code) { return false; }

    public int frameX() { return (Ui.W - width) / 2; }
    public int frameY() { return (Ui.H - height) / 2; }

    public final void renderFrame(Ui ui) {
        int x = frameX(), y = frameY(), w = width, h = height;
        ui.dim(160);
        ui.fill(x + 6, y + 8, w, h, Palette.alpha(Palette.BLACK, 140));
        ui.fill(x, y, w, h, new Color(0x10, 0x1A, 0x28));
        ui.border(x, y, w, h, new Color(0x2B, 0x41, 0x5C), 2);
        ui.border(x + 5, y + 5, w - 10, h - 10, new Color(0x0A, 0x11, 0x1B), 2);
        ui.fill(x + 7, y + 7, w - 14, 1, Palette.alpha(Palette.WHITE, 16));
        renderBody(ui, x, y, w, h);
    }

    protected void title(Ui ui, String text, int x, int y, int w) {
        ui.textShadow(text, x, y, 16, Palette.WHITE);
        ui.fill(x, y + 24, w, 2, Palette.LINE);
    }
}
