package chipforge.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contexto de desenho "immediate mode": cada quadro os painéis desenham e,
 * ao mesmo tempo, registram as áreas clicáveis. Sem componentes Swing.
 */
public final class Ui {

    public static final int W = 1280;
    public static final int H = 720;

    public enum Kind { NORMAL, PRIMARY, GOOD, DANGER, GOLD, GHOST }

    public Graphics2D g;

    /* estado de entrada (preenchido pelo App a cada quadro) */
    public int mx = -100, my = -100;
    public boolean click;        // botão solto neste quadro
    public boolean clickUsed;    // já consumido por um widget
    public boolean pressEdge;    // botão apertado neste quadro
    public int wheel;            // rolagem deste quadro
    public final List<Integer> keys = new ArrayList<>();
    public boolean shift;

    private final Map<String, Font> fontCache = new HashMap<>();

    public Ui(Graphics2D g) {
        this.g = g;
        hints();
    }

    public void hints() {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
    }

    public void beginFrame() {
        clickUsed = false;
        noClip();
    }

    /* ------------------------------------------------------------------ *
     *  FONTES / TEXTO
     * ------------------------------------------------------------------ */

    public Font font(int size) {
        return font(size, true);
    }

    public Font font(int size, boolean bold) {
        String key = size + (bold ? "b" : "n");
        Font f = fontCache.get(key);
        if (f == null) {
            f = new Font("Monospaced", bold ? Font.BOLD : Font.PLAIN, size);
            fontCache.put(key, f);
        }
        return f;
    }

    public int textHeight(int size) {
        return font(size).getSize() + 2;
    }

    public int textWidth(String s, int size) {
        if (s == null || s.isEmpty()) return 0;
        g.setFont(font(size));
        return g.getFontMetrics().stringWidth(s);
    }

    /** texto com y = topo (não baseline) */
    public void text(String s, int x, int y, int size, Color c) {
        if (s == null) return;
        g.setFont(font(size));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(c);
        g.drawString(s, x, y + fm.getAscent());
    }

    public void textShadow(String s, int x, int y, int size, Color c) {
        text(s, x + 2, y + 2, size, Palette.alpha(Palette.BLACK, 200));
        text(s, x, y, size, c);
    }

    public void textCenter(String s, int cx, int y, int size, Color c) {
        text(s, cx - textWidth(s, size) / 2, y, size, c);
    }

    public void textRight(String s, int rx, int y, int size, Color c) {
        text(s, rx - textWidth(s, size), y, size, c);
    }

    /** quebra texto e devolve o y (topo) da próxima linha */
    public int wrap(String s, int x, int y, int w, int size, Color c, int lineH) {
        if (s == null) return y;
        g.setFont(font(size));
        FontMetrics fm = g.getFontMetrics();
        String[] words = s.split(" ");
        StringBuilder line = new StringBuilder();
        int cy = y;
        g.setColor(c);
        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(test) > w && line.length() > 0) {
                g.drawString(line.toString(), x, cy + fm.getAscent());
                cy += lineH;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            g.drawString(line.toString(), x, cy + fm.getAscent());
            cy += lineH;
        }
        return cy;
    }

    /** desenha texto truncado com ".." */
    public void textClip(String s, int x, int y, int w, int size, Color c) {
        if (s == null) return;
        g.setFont(font(size));
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(s) <= w) { text(s, x, y, size, c); return; }
        String cut = s;
        while (cut.length() > 1 && fm.stringWidth(cut + "..") > w) cut = cut.substring(0, cut.length() - 1);
        text(cut + "..", x, y, size, c);
    }

    /* ------------------------------------------------------------------ *
     *  FORMAS
     * ------------------------------------------------------------------ */

    public void fill(int x, int y, int w, int h, Color c) {
        g.setColor(c);
        g.fillRect(x, y, w, h);
    }

    public void border(int x, int y, int w, int h, Color c, int t) {
        g.setColor(c);
        g.fillRect(x, y, w, t);
        g.fillRect(x, y + h - t, w, t);
        g.fillRect(x, y, t, h);
        g.fillRect(x + w - t, y, t, h);
    }

    public void panel(int x, int y, int w, int h) {
        fill(x, y, w, h, Palette.PANEL);
        border(x, y, w, h, Palette.LINE, 2);
        fill(x + 2, y + 2, w - 4, 2, Palette.alpha(Palette.WHITE, 10));
        // sombrinha pixel
        fill(x + 4, y + h, w, 3, Palette.alpha(Palette.BLACK, 120));
    }

    public void panelEdge(int x, int y, int w, int h, Color edge) {
        fill(x, y, w, h, Palette.PANEL);
        border(x, y, w, h, edge, 2);
        fill(x + 2, y + 2, w - 4, 2, Palette.alpha(edge, 60));
    }

    public void panelFlat(int x, int y, int w, int h) {
        fill(x, y, w, h, Palette.PANEL2);
        border(x, y, w, h, Palette.LINE, 2);
    }

    public void hline(int x, int y, int w, Color c) {
        fill(x, y, w, 2, c);
    }

    public void bar(int x, int y, int w, int h, double v, Color c) {
        fill(x, y, w, h, Palette.alpha(Palette.BLACK, 160));
        border(x, y, w, h, Palette.LINE, 1);
        int fw = (int) Math.round((w - 2) * Math.max(0, Math.min(1, v)));
        if (fw > 0) fill(x + 1, y + 1, fw, h - 2, c);
    }

    public void badge(String s, int x, int y, Color fg, Color bg) {
        int w = textWidth(s, 10) + 10;
        fill(x, y, w, 16, bg);
        border(x, y, w, 16, Palette.alpha(fg, 120), 1);
        text(s, x + 5, y + 3, 10, fg);
    }

    public void chipLabel(String s, int x, int y, Color fg) {
        int w = textWidth(s, 10) + 10;
        fill(x, y, w, 15, Palette.alpha(Palette.BLACK, 90));
        text(s, x + 5, y + 3, 10, fg);
    }

    public void dim(int alpha) {
        fill(0, 0, W, H, Palette.alpha(Palette.BLACK, alpha));
    }

    public void clip(int x, int y, int w, int h) {
        g.setClip(x, y, w, h);
    }

    public void noClip() {
        g.setClip(0, 0, W, H);
    }

    /* ------------------------------------------------------------------ *
     *  INTERAÇÃO
     * ------------------------------------------------------------------ */

    public boolean hover(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public boolean clicked(int x, int y, int w, int h) {
        return click && !clickUsed && hover(x, y, w, h);
    }

    public boolean takeClick(int x, int y, int w, int h) {
        if (clicked(x, y, w, h)) { clickUsed = true; return true; }
        return false;
    }

    public boolean key(int code) {
        return keys.contains(code);
    }

    /* ------------------------------------------------------------------ *
     *  WIDGETS
     * ------------------------------------------------------------------ */

    public Color face(Kind k) {
        switch (k) {
            case PRIMARY: return new Color(0x12, 0x65, 0x7A);
            case GOOD:    return new Color(0x17, 0x6B, 0x41);
            case DANGER:  return new Color(0x7A, 0x1D, 0x2C);
            case GOLD:    return new Color(0x8A, 0x5A, 0x11);
            case GHOST:   return new Color(0x0D, 0x15, 0x22);
            default:      return new Color(0x1B, 0x2A, 0x3D);
        }
    }

    public Color edge(Kind k) {
        switch (k) {
            case PRIMARY: return new Color(0x39, 0xB6, 0xD6);
            case GOOD:    return new Color(0x41, 0xC4, 0x83);
            case DANGER:  return new Color(0xD2, 0x49, 0x5F);
            case GOLD:    return new Color(0xE5, 0xA8, 0x3C);
            case GHOST:   return new Color(0x24, 0x37, 0x4F);
            default:      return new Color(0x2F, 0x49, 0x64);
        }
    }

    public boolean button(String label, int x, int y, int w, int h, Kind k) {
        return button(label, x, y, w, h, k, true, 12);
    }

    public boolean button(String label, int x, int y, int w, int h, Kind k, boolean enabled) {
        return button(label, x, y, w, h, k, enabled, 12);
    }

    public boolean button(String label, int x, int y, int w, int h, Kind k, boolean enabled, int fs) {
        boolean hov = enabled && hover(x, y, w, h);
        boolean pressNow = hov && pressEdge;
        int oy = pressNow ? 2 : 0;

        Color f = face(k);
        if (!enabled) f = Palette.mix(f, Palette.BG, 0.72);
        else if (hov) f = Palette.mix(f, Palette.WHITE, 0.12);

        fill(x + 3, y + h - 2, w, 4, Palette.alpha(Palette.BLACK, 170)); // sombra
        fill(x, y + oy, w, h, f);
        Color e = enabled ? edge(k) : Palette.LINE;
        border(x, y + oy, w, h, e, 2);
        fill(x + 2, y + oy + 2, w - 4, 1, Palette.alpha(Palette.WHITE, enabled ? 26 : 8));

        Color ink = enabled ? (k == Kind.GHOST ? Palette.INK : Palette.WHITE) : Palette.DIMMER;
        textCenter(label, x + w / 2 + oy, y + oy + (h - textHeight(fs)) / 2 + 1, fs, ink);

        return enabled && takeClick(x, y, w, h);
    }

    /** botão pequeno de ícone (quadrado) */
    public boolean iconButton(String glyph, int x, int y, int s, boolean on) {
        boolean hov = hover(x, y, s, s);
        fill(x, y, s, s, hov ? new Color(0x23, 0x3A, 0x56) : new Color(0x16, 0x25, 0x3A));
        border(x, y, s, s, on ? Palette.LINE2 : Palette.LINE, 2);
        textCenter(glyph, x + s / 2, y + (s - textHeight(13)) / 2, 13, hov ? Palette.WHITE : Palette.INK);
        return takeClick(x, y, s, s);
    }

    /** "chip" selecionável; devolve true se clicado */
    public boolean chip(String label, int x, int y, int h, boolean active) {
        int w = textWidth(label, 11) + 18;
        return chipSized(label, x, y, w, h, active);
    }

    public boolean chipSized(String label, int x, int y, int w, int h, boolean active) {
        boolean hov = hover(x, y, w, h);
        fill(x, y, w, h, active ? new Color(0x12, 0x38, 0x4A) : (hov ? new Color(0x17, 0x27, 0x3C) : new Color(0x10, 0x1A, 0x29)));
        border(x, y, w, h, active ? new Color(0x3F, 0x8F, 0xAC) : Palette.LINE, 2);
        if (active) fill(x + 2, y + h - 4, w - 4, 2, Palette.CYAN);
        textCenter(label, x + w / 2, y + (h - textHeight(11)) / 2, 11, active ? Palette.WHITE : Palette.DIM);
        return takeClick(x, y, w, h);
    }

    public int chipWidth(String label) {
        return textWidth(label, 11) + 18;
    }

    /** linha de estatística (rótulo à esquerda, valor à direita) */
    public void kv(String k, String v, int x, int y, int w, Color vc) {
        text(k, x, y, 11, Palette.DIM);
        textRight(v, x + w, y, 11, vc == null ? Palette.INK : vc);
    }

    /** etapas de "1 2 3" para navegação por teclado */
    public void keyHint(String label, int x, int y) {
        text(label, x, y, 9, Palette.alpha(Palette.DIMMER, 220));
    }

    /** efeito de scanlines de CRT */
    public void scanlines() {
        g.setColor(Palette.alpha(Palette.BLACK, 52));
        for (int y = 0; y < H; y += 3) g.fillRect(0, y, W, 1);
    }

    /** vinheta suave nas bordas */
    public void vignette() {
        for (int i = 0; i < 70; i++) {
            g.setColor(Palette.alpha(Palette.BLACK, (int) (1.6 * (70 - i))));
            g.drawRect(i, i, W - 1 - i * 2, H - 1 - i * 2);
        }
    }
}
