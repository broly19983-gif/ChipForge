package chipforge.ui;

import java.awt.Color;

import chipforge.core.I18n;
import chipforge.data.Part;

/** Peças de interface reutilizadas pelos painéis. */
public final class Widgets {
    private Widgets() {}

    public static String tierLabel(int t) {
        switch (t) {
            case 4: return I18n.t("tier.S");
            case 3: return I18n.t("tier.A");
            case 2: return I18n.t("tier.B");
            default: return I18n.t("tier.C");
        }
    }

    public static int tierBadge(Ui ui, int tier, int x, int y) {
        Color c = Palette.tier(tier);
        String label = tierLabel(tier);
        int w = ui.textWidth(label, 10) + 12;
        ui.fill(x, y, w, 16, Palette.alpha(c, 40));
        ui.border(x, y, w, 16, Palette.alpha(c, 190), 1);
        ui.textCenter(label, x + w / 2, y + 3, 10, c);
        return w;
    }

    public static boolean toggle(Ui ui, String label, int x, int y, int w, boolean on) {
        ui.text(label, x, y + 6, 12, Palette.INK);
        int sw = 60, sh = 28;
        int sx = x + w - sw;
        boolean hov = ui.hover(sx, y, sw, sh);
        ui.fill(sx, y, sw, sh, on ? new Color(0x0D, 0x2B, 0x36) : new Color(0x0A, 0x13, 0x1F));
        ui.border(sx, y, sw, sh, on ? new Color(0x3F, 0x8F, 0xAC) : Palette.LINE, 2);
        ui.fill(sx + (on ? 32 : 4), y + 4, 22, sh - 8, on ? Palette.CYAN : (hov ? Palette.LINE2 : new Color(0x41, 0x56, 0x6F)));
        return ui.takeClick(sx, y, sw, sh) || ui.takeClick(x, y, w - sw - 8, sh);
    }

    /** caixa de número grande (usada no HUD/painéis) */
    public static void stat(Ui ui, String label, String value, Color vc, int x, int y, int w, int h) {
        ui.fill(x, y, w, h, Palette.PANEL2);
        ui.border(x, y, w, h, Palette.LINE, 2);
        ui.text(label, x + 10, y + 7, 10, Palette.DIMMER);
        ui.text(value, x + 10, y + 22, 17, vc);
    }

    public static void thinBar(Ui ui, int x, int y, int w, double v, Color c) {
        ui.bar(x, y, w, 8, v, c);
    }

    /** título de seção com linha */
    public static void section(Ui ui, String label, int x, int y, int w) {
        ui.text(label, x, y, 11, Palette.DIM);
        int tw = ui.textWidth(label, 11);
        ui.fill(x + tw + 8, y + 7, Math.max(0, w - tw - 8), 2, Palette.LINE);
    }

    /** descrição de uma peça em uma linha */
    public static String specLine(Part p) {
        StringBuilder sb = new StringBuilder();
        switch (p.cat) {
            case chipforge.data.Cats.CPU:
                sb.append(p.socket).append(" · ").append(p.tdp).append("W");
                break;
            case chipforge.data.Cats.GPU:
                sb.append(p.tdp).append("W");
                break;
            case chipforge.data.Cats.MOBO:
                sb.append(p.socket).append(" · ").append(p.ramType).append(" · ").append(p.formFactor);
                break;
            case chipforge.data.Cats.RAM:
                sb.append(p.ramType).append(" · ").append(p.gb).append(" GB");
                break;
            case chipforge.data.Cats.COOLER:
                sb.append(p.coolerTdp).append("W TDP");
                break;
            case chipforge.data.Cats.PSU:
                sb.append(p.watts).append("W");
                break;
            case chipforge.data.Cats.STORAGE:
                sb.append(p.gb >= 1000 ? (p.gb / 1000) + " TB" : p.gb + " GB");
                break;
            case chipforge.data.Cats.CASE:
                sb.append(p.formFactor);
                break;
            case chipforge.data.Cats.MONITOR:
                sb.append(p.hz).append(" Hz");
                break;
            default:
                break;
        }
        if (p.extra != null && !p.extra.isEmpty()) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(p.extra);
        }
        return sb.toString();
    }
}
