package chipforge.ui;

import java.awt.Color;

/** Paleta central do jogo: tons escuros + acentos neon. */
public final class Palette {
    private Palette() {}

    public static final Color BG        = new Color(0x07, 0x0A, 0x10);
    public static final Color BG2       = new Color(0x0A, 0x0F, 0x19);
    public static final Color PANEL     = new Color(0x11, 0x1A, 0x28);
    public static final Color PANEL2    = new Color(0x0D, 0x15, 0x22);
    public static final Color PANEL3    = new Color(0x16, 0x22, 0x33);
    public static final Color LINE      = new Color(0x26, 0x37, 0x4F);
    public static final Color LINE2     = new Color(0x3D, 0x58, 0x78);
    public static final Color INK       = new Color(0xDC, 0xE8, 0xF7);
    public static final Color DIM       = new Color(0x8F, 0xA5, 0xC0);
    public static final Color DIMMER    = new Color(0x63, 0x78, 0x8F);
    public static final Color CYAN      = new Color(0x4D, 0xE2, 0xFF);
    public static final Color AMBER     = new Color(0xFF, 0xB0, 0x3A);
    public static final Color GREEN     = new Color(0x5B, 0xE0, 0x8A);
    public static final Color RED       = new Color(0xFF, 0x5B, 0x73);
    public static final Color VIOLET    = new Color(0xB2, 0x8C, 0xFF);
    public static final Color PINK      = new Color(0xFF, 0x8E, 0xCB);
    public static final Color BLACK     = new Color(0x00, 0x00, 0x00);
    public static final Color WHITE     = new Color(0xF2, 0xF8, 0xFF);

    /** cor do nível de peça (1=C … 4=S) */
    public static Color tier(int t) {
        switch (t) {
            case 4: return VIOLET;
            case 3: return CYAN;
            case 2: return GREEN;
            default: return AMBER;
        }
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color mix(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }
}
