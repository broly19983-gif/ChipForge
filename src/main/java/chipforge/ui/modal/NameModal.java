package chipforge.ui.modal;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.Random;
import java.util.function.Consumer;

import chipforge.core.Audio;
import chipforge.core.I18n;
import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Caixa de texto para o jogador batizar a empresa ou um modelo próprio. */
public final class NameModal extends Modal {

    private static final int MAX = 20;
    private static final String[] A = {"Nexus", "Volt", "Pixel", "Turbo", "Byte", "Forja", "Aurora",
            "Titan", "Nitro", "Quantum", "Alpha", "Delta", "Prisma", "Cometa", "Vórtex", "Radial"};
    private static final String[] B = {"Tech", "Labs", "Hardware", "Brasil", "PCs", "Systems",
            "Works", "Digital", "Station", "Builders"};
    private static final String[] P = {"Prime", "Pro", "X", "Ultra", "Neo", "Max", "Edge", "One",
            "V2", "Signature"};

    private final String titleKey;
    private final String hintKey;
    private final boolean product;
    private final String suggested;
    private final Consumer<String> onDone;
    private String text;
    private double t = 0;

    /**
     * @param product true = nome de modelo próprio, false = nome da empresa
     */
    public NameModal(String titleKey, String hintKey, boolean product, String initial,
                     Consumer<String> onDone) {
        this.titleKey = titleKey;
        this.hintKey = hintKey;
        this.product = product;
        this.text = initial == null ? "" : initial;
        this.onDone = onDone;
        this.suggested = product ? randomProductName() : randomCompanyName();
        if (this.text.isEmpty()) this.text = suggested;
        this.width = 620;
        this.height = 300;
    }

    public static String randomCompanyName() {
        Random r = new Random();
        return A[r.nextInt(A.length)] + " " + B[r.nextInt(B.length)];
    }

    public static String randomProductName() {
        Random r = new Random();
        return A[r.nextInt(A.length)] + " " + P[r.nextInt(P.length)];
    }

    @Override
    public void update(double dt) {
        t += dt;
    }

    @Override
    public void renderBody(Ui ui, int x, int y, int w, int h) {
        int px = x + 28, pw = w - 56;
        title(ui, I18n.t(titleKey), px, y + 20, pw);
        ui.wrap(I18n.t(hintKey), px, y + 56, pw, 10, Palette.DIM, 16);

        int fy = y + 118;
        boolean focus = true;
        ui.fill(px, fy, pw - 120, 56, new Color(0x08, 0x0F, 0x18));
        ui.border(px, fy, pw - 120, 56, focus ? Palette.CYAN : Palette.LINE, 2);
        ui.fill(px + pw - 122, fy, 1, 56, Palette.alpha(Palette.CYAN, 90));

        String shown = text.isEmpty() ? "" : text;
        ui.text(shown.toUpperCase(), px + 14, fy + 18, 22, Palette.WHITE);
        // cursor piscando
        int cx = px + 14 + ui.textWidth(shown.toUpperCase(), 22);
        if (((int) (t * 2)) % 2 == 0) ui.fill(cx + 2, fy + 14, 3, 28, Palette.CYAN);

        int count = text.length();
        ui.textRight(count + "/" + MAX, px + pw - 12, fy + 40, 9,
                count >= MAX ? Palette.RED : Palette.DIMMER);

        if (ui.button(I18n.t("name.random"), px + pw - 108, fy + 14, 108, 28, Ui.Kind.NORMAL, true, 9)) {
            setText(suggested);
            Audio.click();
        }
        ui.text(I18n.t("name.keys"), px + 4, fy + 74, 9, Palette.DIMMER);

        int by = y + h - 66;
        if (ui.button(I18n.t("common.cancel"), px, by, 150, 44, Ui.Kind.NORMAL)) {
            closed = true;
        }
        String ok = product ? I18n.t("name.create") : I18n.t("name.confirm");
        if (ui.button(ok, px + pw - 236, by, 236, 46, Ui.Kind.GOLD, !text.trim().isEmpty())) {
            confirm();
        }
    }

    private void setText(String v) {
        text = v.length() > MAX ? v.substring(0, MAX) : v;
    }

    private void confirm() {
        String v = text.trim();
        if (v.isEmpty()) return;
        closed = true;
        if (onDone != null) onDone.accept(v.toUpperCase());
    }

    @Override
    public boolean onKey(int code) {
        if (code == KeyEvent.VK_ESCAPE) {
            closed = true;
            return false;
        }
        if (code == KeyEvent.VK_ENTER) {
            confirm();
            return false;
        }
        if (code == KeyEvent.VK_BACK_SPACE) {
            if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
            return false;
        }
        if (code == KeyEvent.VK_SPACE) {
            if (text.length() < MAX && !text.endsWith(" ")) text = text + " ";
            return false;
        }
        char c = 0;
        if (code >= KeyEvent.VK_A && code <= KeyEvent.VK_Z) {
            c = (char) ('A' + (code - KeyEvent.VK_A));
        } else if (code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9) {
            c = (char) ('0' + (code - KeyEvent.VK_0));
        } else if (code == KeyEvent.VK_MINUS) {
            c = '-';
        }
        if (c != 0 && text.length() < MAX) text = text + c;
        return false;
    }
}
