package chipforge.ui.modal;

import java.awt.Color;

import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.ui.Icons;
import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Comemoração de subida de nível. */
public final class LevelUpModal extends Modal {

    private final GameState st;
    private final int level;
    private double t = 0;
    private final double[] sparkX = new double[34];
    private final double[] sparkY = new double[34];
    private final int[] sparkC = new int[34];

    public LevelUpModal(GameState st, int level) {
        this.st = st;
        this.level = level;
        this.width = 660;
        this.height = 330;
        java.util.Random r = new java.util.Random(level * 7919L);
        for (int i = 0; i < sparkX.length; i++) {
            sparkX[i] = r.nextDouble();
            sparkY[i] = r.nextDouble();
            sparkC[i] = r.nextInt(3);
        }
    }

    @Override
    public void update(double dt) {
        t += dt;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 28, pw = w - 56;

        // confete pixel caindo devagar
        Color[] cols = {Palette.AMBER, Palette.CYAN, Palette.GREEN};
        for (int i = 0; i < sparkX.length; i++) {
            double yy = (sparkY[i] + t * 0.06 + i * 0.013) % 1.0;
            int sx = x + 8 + (int) (sparkX[i] * (w - 24));
            int sy = y + 8 + (int) (yy * (h - 16));
            Color c = cols[sparkC[i]];
            if (i % 3 == 0) ui.fill(sx, sy, 4, 4, Palette.alpha(c, 150));
            else ui.fill(sx, sy, 3, 3, Palette.alpha(c, 110));
        }

        for (int i = 0; i < 6; i++) {
            ui.fill(px, y + 22 + i * 7, pw, 4, Palette.alpha(Palette.AMBER, 46 - i * 6));
        }
        Icons.glyph(ui, 3, px, y + 72, 44, Palette.alpha(Palette.AMBER, 230));
        ui.textShadow(I18n.t("level.upTitle", "n", level), px + 54, y + 62, 34, Palette.AMBER);
        ui.text(I18n.t("level.upSub", "name", st.levelName(level)), px + 54, y + 116, 12, Palette.CYAN);
        ui.wrap(I18n.t("level.desc"), px, y + 148, pw - 150, 11, Palette.DIM, 17);
        ui.text(I18n.t("hud.score") + ": " + I18n.num(st.score), px, y + 196, 12, Palette.INK);
        ui.text(I18n.t("level.perk", "n", level), px, y + 218, 10, Palette.GREEN);

        java.awt.image.BufferedImage por = chipforge.ui.Art.portrait();
        if (por != null) {
            int size = 120, ix = px + pw - size - 4, iy = y + 46;
            ui.fill(ix - 4, iy - 4, size + 8, size + 8, Palette.alpha(Palette.BLACK, 150));
            ui.border(ix - 2, iy - 2, size + 4, size + 4, Palette.alpha(Palette.AMBER, 170), 2);
            chipforge.ui.Art.cover(ui.g, por, ix, iy, size, size);
        }
        ui.text(I18n.t("level.company", "name", st.companyName()), px, y + h - 40, 10,
                Palette.alpha(Palette.CYAN, 220));

        if (ui.button(I18n.t("common.ok"), px + pw - 200, y + h - 66, 200, 46, Ui.Kind.GOLD)) {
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
