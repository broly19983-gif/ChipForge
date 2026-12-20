package chipforge.ui.modal;

import chipforge.core.Audio;
import chipforge.core.I18n;
import chipforge.core.Saves;
import chipforge.core.Settings;
import chipforge.ui.Palette;
import chipforge.ui.Ui;
import chipforge.ui.Widgets;

/** Idioma, efeitos, música e reset dos saves. */
public final class SettingsModal extends Modal {

    private final Settings settings;
    private boolean confirmReset = false;

    public SettingsModal(Settings settings) {
        this.settings = settings;
        this.width = 640;
        this.height = 450;
    }

    private void apply() {
        I18n.set(settings.lang);
        Audio.setSfx(settings.sfx);
        Audio.setMusic(settings.music);
        settings.save();
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 26, pw = w - 52;
        title(ui, I18n.t("settings.title"), px, y + 18, pw);

        ui.text(I18n.t("settings.language"), px, y + 60, 12, Palette.DIM);
        int cw = (pw - 16) / 3;
        I18n.Lang[] langs = I18n.Lang.values();
        for (int i = 0; i < langs.length; i++) {
            I18n.Lang l = langs[i];
            if (ui.chipSized(l.label, px + i * (cw + 8), y + 80, cw, 42, settings.lang == l)) {
                settings.lang = l;
                apply();
                Audio.accept();
            }
        }

        int sy = y + 148;
        Widgets.section(ui, I18n.t("settings.audio"), px, sy, pw);
        if (Widgets.toggle(ui, I18n.t("settings.sfx"), px, sy + 20, pw, settings.sfx)) {
            settings.sfx = !settings.sfx;
            apply();
            Audio.click();
        }
        if (Widgets.toggle(ui, I18n.t("settings.music"), px, sy + 60, pw, settings.music)) {
            settings.music = !settings.music;
            apply();
            Audio.click();
        }

        int ry = y + 292;
        Widgets.section(ui, I18n.t("settings.danger"), px, ry, pw);
        if (!confirmReset) {
            if (ui.button(I18n.t("settings.reset"), px, ry + 22, 270, 42, Ui.Kind.DANGER)) {
                confirmReset = true;
            }
        } else {
            ui.wrap(I18n.t("settings.resetConfirm"), px, ry + 24, pw - 240, 11, Palette.RED, 16);
            if (ui.button(I18n.t("common.no"), px + pw - 240, ry + 22, 110, 42, Ui.Kind.NORMAL)) {
                confirmReset = false;
            }
            if (ui.button(I18n.t("common.yes"), px + pw - 120, ry + 22, 120, 42, Ui.Kind.DANGER)) {
                Saves.deleteAll();
                confirmReset = false;
                Audio.warn();
            }
        }

        ui.text(I18n.t("settings.keys"), px, y + h - 80, 9, Palette.DIMMER);
        if (ui.button(I18n.t("common.close"), px + pw - 180, y + h - 66, 180, 44, Ui.Kind.PRIMARY)) {
            closed = true;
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
