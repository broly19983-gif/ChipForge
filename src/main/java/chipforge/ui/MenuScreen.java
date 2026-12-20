package chipforge.ui;

import java.awt.Color;
import java.util.function.Consumer;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.core.Settings;
import chipforge.ui.modal.Modal;
import chipforge.ui.modal.SavesModal;
import chipforge.ui.modal.SettingsModal;

/** Tela inicial: novo jogo, carregar/salvar, configurações. */
public final class MenuScreen {

    private final Settings settings;
    private Modal modal;
    private int sel = 0;

    public Runnable onNewGame;
    public Consumer<GameState> onLoadGame;

    public MenuScreen(Settings settings) {
        this.settings = settings;
    }

    public boolean hasModal() {
        return modal != null;
    }

    public void update(double dt) {
        if (modal != null) {
            modal.update(dt);
            if (modal.closed) modal = null;
        }
    }

    public void render(Ui ui) {
        // fundo: quarto em pixel art
        ui.fill(0, 0, Ui.W, Ui.H, Palette.BG);
        Art.cover(ui.g, Art.bedroom(), 0, 0, Ui.W, Ui.H);
        // escurece para o texto ficar legível
        Art.shade(ui.g, 0, 0, Ui.W, Ui.H, 120, 210, 40);
        ui.fill(0, 0, Ui.W, Ui.H, new Color(4, 7, 13, 92));
        Art.vignette(ui.g, Ui.W, Ui.H, 60);

        drawLogo(ui);

        int bw = 420, bh = 62, gap = 16;
        int bx = (Ui.W - bw) / 2;
        int by = 356;
        for (int i = 0; i < 3; i++) {
            int y = by + i * (bh + gap);
            boolean hovered = ui.hover(bx, y, bw, bh);
            if (hovered && sel != i) sel = i;
            if (hovered) ui.fill(bx - 6, y - 6, bw + 12, bh + 12, Palette.alpha(Palette.CYAN, 18));
            if (sel == i) ui.fill(bx - 6, y - 6, 4, bh + 12, Palette.CYAN);

            Ui.Kind kind = i == 0 ? Ui.Kind.PRIMARY : Ui.Kind.NORMAL;
            String label = I18n.t(i == 0 ? "menu.new" : i == 1 ? "menu.load" : "menu.settings");
            if (ui.button(label, bx, y, bw, bh, kind, true, 16)) {
                activate(i);
            }
            Icons.glyph(ui, i, bx + 30, y + (bh - 16) / 2, 16,
                    i == 0 ? Palette.BG : Palette.alpha(Palette.CYAN, 220));
        }

        ui.textCenter(I18n.t("menu.hint"), Ui.W / 2, 590, 11, Palette.alpha(Palette.INK, 190));

        ui.text(I18n.t("menu.version"), 18, Ui.H - 28, 10, Palette.alpha(Palette.INK, 130));
        ui.textRight(I18n.t("menu.controls"), Ui.W - 18, Ui.H - 28, 10, Palette.alpha(Palette.INK, 130));

        if (modal != null) {
            modal.renderFrame(ui);
            if (modal.closed) modal = null;
        }
        ui.scanlines();
    }

    private void drawLogo(Ui ui) {
        // "chip" desenhado em blocos
        int cx = Ui.W / 2, cy = 150;
        ui.fill(cx - 26, cy + 6, 52, 52, new Color(0x0B, 0x13, 0x20));
        ui.border(cx - 26, cy + 6, 52, 52, Palette.CYAN, 3);
        for (int i = 0; i < 4; i++) {
            int yy = cy + 14 + i * 11;
            ui.fill(cx - 34, yy, 8, 5, Palette.CYAN);
            ui.fill(cx + 26, yy, 8, 5, Palette.CYAN);
        }
        ui.fill(cx - 9, cy + 23, 18, 18, Palette.CYAN);
        ui.fill(cx - 4, cy + 28, 8, 8, new Color(0x0B, 0x13, 0x20));

        String a = "CHIP", b = "FORGE";
        int size = 62;
        int wa = ui.textWidth(a, size), wb = ui.textWidth(b, size);
        int tx = cx - (wa + wb) / 2;
        ui.textShadow(a, tx + 6, 236, size, Palette.WHITE);
        ui.textShadow(b, tx + wa, 236, size, Palette.CYAN);
        ui.textCenter(I18n.t("menu.tagline"), cx, 314, 12, new Color(0x9F, 0xD8, 0xE8));
        ui.fill(cx - 130, 334, 260, 2, Palette.alpha(Palette.CYAN, 90));
    }

    private void activate(int i) {
        Audio.accept();
        if (i == 0) {
            if (onNewGame != null) onNewGame.run();
        } else if (i == 1) {
            modal = new SavesModal(null, st -> {
                if (onLoadGame != null) onLoadGame.accept(st);
            }, null);
        } else {
            modal = new SettingsModal(settings);
        }
    }

    public void key(int code) {
        if (modal != null) {
            modal.onKey(code);
            return;
        }
        if (code == java.awt.event.KeyEvent.VK_DOWN || code == java.awt.event.KeyEvent.VK_S) {
            sel = (sel + 1) % 3;
            Audio.hover();
        } else if (code == java.awt.event.KeyEvent.VK_UP || code == java.awt.event.KeyEvent.VK_W) {
            sel = (sel + 2) % 3;
            Audio.hover();
        } else if (code == java.awt.event.KeyEvent.VK_ENTER || code == java.awt.event.KeyEvent.VK_SPACE) {
            activate(sel);
        }
    }
}
