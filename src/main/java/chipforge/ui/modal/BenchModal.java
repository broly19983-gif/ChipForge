package chipforge.ui.modal;

import java.awt.Color;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.ui.Palette;
import chipforge.ui.Ui;

/**
 * Teste de bancada: pare o marcador na faixa verde.
 * Serve para "programar" tensão e clock da máquina montada.
 */
public final class BenchModal extends Modal {

    private final GameState st;
    private final double sweet;      // metade da faixa verde (0..0.5)
    private final double speed;
    private double pos = 0.12;
    private double dir = 1;
    private double t = 0;
    private double stopT = 0;

    public boolean stopped;
    public boolean finished;
    public double score;

    public BenchModal(GameState st) {
        this.st = st;
        this.sweet = Math.max(0.12, Math.min(0.34, st.benchWindow()));
        this.speed = 0.62 + st.level * 0.045;
        this.width = 780;
        this.height = 360;
        this.closeable = false;
    }

    @Override
    public void update(double dt) {
        t += dt;
        if (!stopped) {
            pos += dir * speed * dt;
            if (pos >= 1) {
                pos = 1;
                dir = -1;
            }
            if (pos <= 0) {
                pos = 0;
                dir = 1;
            }
        } else {
            stopT += dt;
            if (stopT > 1.0) finished = true;
        }
    }

    public void stop() {
        if (stopped) return;
        stopped = true;
        double d = Math.abs(pos - 0.5);
        if (d <= sweet) score = 1 - 0.38 * (d / sweet);
        else score = Math.max(0, 0.55 - (d - sweet) * 2.1);
        Audio.bench();
        if (score > 0.8) Audio.coin();
    }

    @Override
    public boolean onKey(int code) {
        if (code == java.awt.event.KeyEvent.VK_SPACE || code == java.awt.event.KeyEvent.VK_ENTER) {
            stop();
        }
        return false;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 28, pw = w - 56;
        title(ui, I18n.t("bench.title"), px, y + 16, pw);
        ui.text(I18n.t("bench.sub"), px, y + 52, 11, Palette.DIM);

        int tx = px, ty = y + 92, tw = pw, th = 54;
        ui.fill(tx, ty, tw, th, new Color(0x08, 0x0E, 0x17));
        ui.border(tx, ty, tw, th, Palette.LINE, 2);

        int zx = tx + (int) ((0.5 - sweet) * tw);
        int zw = (int) (sweet * 2 * tw);
        ui.fill(zx, ty + 2, zw, th - 4, new Color(0x12, 0x3F, 0x31));
        ui.border(zx, ty + 2, zw, th - 4, new Color(0x3F, 0xBF, 0x8A), 2);
        for (int i = 0; i < zw; i += 6) {
            ui.fill(zx + i, ty + 3, 2, th - 6, Palette.alpha(new Color(0x5B, 0xE0, 0x8A), 40));
        }
        ui.fill(tx + tw / 2 - 1, ty + 2, 2, th - 4, Palette.alpha(Palette.WHITE, 120));

        int nx = tx + (int) (pos * tw);
        ui.fill(nx - 3, ty - 6, 6, th + 12, Palette.WHITE);
        ui.fill(nx - 1, ty - 4, 2, th + 8, Palette.CYAN);

        ui.text("0", tx, ty + th + 6, 9, Palette.DIMMER);
        ui.textRight("100", tx + tw, ty + th + 6, 9, Palette.DIMMER);

        // leituras que reagem ao marcador
        double v = 1.02 + pos * 0.34;
        double ghz = 3.1 + pos * 2.9;
        double temp = 52 + pos * 42 + Math.sin(t * 6) * 1.2;
        int ry = y + 176;
        ui.text(I18n.t("bench.voltage"), px, ry, 10, Palette.DIMMER);
        ui.text(String.format("%.2f V", v), px, ry + 14, 16, Palette.CYAN);
        ui.text(I18n.t("bench.clock"), px + 170, ry, 10, Palette.DIMMER);
        ui.text(String.format("%.2f GHz", ghz), px + 170, ry + 14, 16, Palette.GREEN);
        ui.text(I18n.t("bench.temp"), px + 360, ry, 10, Palette.DIMMER);
        ui.text(String.format("%.0f\u00B0C", temp), px + 360, ry + 14, 16, temp > 86 ? Palette.RED : Palette.AMBER);

        // resultado
        if (stopped) {
            String grade;
            Color gc;
            if (score >= 0.82) { grade = I18n.t("bench.perfect"); gc = Palette.CYAN; }
            else if (score >= 0.6) { grade = I18n.t("bench.good"); gc = Palette.GREEN; }
            else if (score >= 0.35) { grade = I18n.t("bench.ok"); gc = Palette.AMBER; }
            else { grade = I18n.t("bench.bad"); gc = Palette.RED; }
            ui.textShadow(grade, px + 540, ry + 8, 20, gc);
            ui.text(Math.round(score * 100) + "%", px + 540, ry + 36, 12, Palette.DIM);
        } else {
            ui.textCenter(I18n.t("bench.hint"), x + w / 2, ry + 44, 11, Palette.alpha(Palette.INK, 210));
        }

        int by = y + h - 62;
        if (!stopped) {
            if (ui.button(I18n.t("bench.stop"), px + pw - 190, by, 190, 44, Ui.Kind.PRIMARY)) stop();
        } else {
            ui.text(I18n.t("bench.result", "v", Math.round(score * 100) + "%"), px, by + 12, 12, Palette.DIM);
        }

        // clicar na pista também para o marcador
        if (!stopped && ui.takeClick(tx, ty - 10, tw, th + 30)) stop();
    }
}
