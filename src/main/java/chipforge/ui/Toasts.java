package chipforge.ui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Avisos curtos no canto da tela. */
public final class Toasts {

    private static final class T {
        final String text;
        final int type;
        double life = 3.4;

        T(String text, int type) {
            this.text = text;
            this.type = type;
        }
    }

    private final List<T> list = new ArrayList<>();

    public void add(String text, int type) {
        if (text == null || text.isEmpty()) return;
        list.add(0, new T(text, type));
        while (list.size() > 5) list.remove(list.size() - 1);
    }

    public void update(double dt) {
        for (int i = list.size() - 1; i >= 0; i--) {
            list.get(i).life -= dt;
            if (list.get(i).life <= 0) list.remove(i);
        }
    }

    public void render(Ui ui) {
        int x = Ui.W - 430, y = Ui.H - 100;
        for (int i = 0; i < list.size(); i++) {
            T t = list.get(i);
            int w = 410, h = 40;
            int ty = y - i * (h + 6);
            if (t.life < 0.4) {
                // pisca ao sumir
                if (((int) (t.life * 12)) % 2 == 0) continue;
            }
            ui.fill(x + 3, ty + 3, w, h, Palette.alpha(Palette.BLACK, 120));
            ui.fill(x, ty, w, h, new Color(0x10, 0x1D, 0x2C));
            java.awt.Color edge;
            String icon;
            switch (t.type) {
                case 1: edge = Palette.GREEN; icon = "+"; break;
                case 2: edge = Palette.RED; icon = "x"; break;
                case 3: edge = Palette.AMBER; icon = "!"; break;
                default: edge = Palette.CYAN; icon = "i"; break;
            }
            ui.border(x, ty, w, h, edge, 2);
            ui.fill(x + 2, ty + 2, 26, h - 4, Palette.alpha(edge, 40));
            ui.textCenter(icon, x + 15, ty + 13, 14, edge);
            ui.textClip(t.text, x + 36, ty + 12, w - 48, 11, Palette.INK);
        }
    }
}
