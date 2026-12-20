package chipforge.ui;

import java.awt.Color;

/** Ícones pixel desenhados em matriz de caracteres. */
public final class Icons {
    private Icons() {}

    private static final String[] SOLAR = {
            "..........",
            ".########.",
            ".#.#..#.#.",
            ".########.",
            ".#.#..#.#.",
            ".########.",
            "....##....",
            "....##....",
            "...####...",
            ".........."
    };
    private static final String[] BATTERY = {
            "..........",
            "....##....",
            ".########.",
            ".#......#.",
            ".#.####.#.",
            ".#.####.#.",
            ".#.####.#.",
            ".########.",
            "..........",
            ".........."
    };
    private static final String[] BENCH = {
            "..........",
            "##########",
            "#........#",
            "#........#",
            "#........#",
            ".#......#.",
            ".#......#.",
            ".#......#.",
            "..........",
            ".........."
    };
    private static final String[] AC = {
            "..........",
            ".########.",
            ".#......#.",
            ".########.",
            "..#.#.#.#.",
            "..#######.",
            "..........",
            "..#.#.#.#.",
            "..#######.",
            ".........."
    };
    private static final String[] FIBER = {
            "..........",
            "..##......",
            "....##....",
            "......##..",
            ".########.",
            "..........",
            "..##......",
            "....##....",
            "......##..",
            ".........."
    };
    private static final String[] RACK = {
            ".########.",
            ".#.#..#.#.",
            ".#.#..#.#.",
            ".########.",
            ".#.#..#.#.",
            ".#.#..#.#.",
            ".########.",
            ".#......#.",
            ".########.",
            ".........."
    };
    private static final String[] CHIP = {
            "..........",
            "..#....#..",
            "..#....#..",
            ".########.",
            ".#......#.",
            ".#..##..#.",
            ".#..##..#.",
            ".#......#.",
            ".########.",
            "..#....#.."
    };

    private static String[] pattern(String id) {
        switch (id) {
            case "solar": return SOLAR;
            case "battery": return BATTERY;
            case "bench": return BENCH;
            case "ac": return AC;
            case "fiber": return FIBER;
            case "rack": return RACK;
            default: return CHIP;
        }
    }

    /** desenha o ícone em um quadrado de lado size */
    public static void draw(Ui ui, String id, int x, int y, int size, Color c) {
        String[] p = pattern(id);
        int px = Math.max(1, size / 10);
        for (int row = 0; row < p.length; row++) {
            for (int col = 0; col < p[row].length(); col++) {
                if (p[row].charAt(col) == '#') {
                    ui.fill(x + col * px, y + row * px, px, px, c);
                }
            }
        }
    }

    /** enfeite geométrico para cartões de pesquisa */
    public static void motif(Ui ui, int seed, int x, int y, int size, Color c) {
        int cell = Math.max(2, size / 8);
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                int v = (seed * 31 + i * 17 + j * 7) % 11;
                if (v < 3) ui.fill(x + j * cell, y + i * cell, cell - 1, cell - 1, c);
            }
        }
    }

    /* ---------------------------------------------------------------- *
     *  GLIFOS DE MENU (0 = jogar, 1 = salvar, 2 = configurar)
     * ---------------------------------------------------------------- */
    private static final String[] PLAY = {
            "........",
            "..##....",
            "..####..",
            "..######",
            "..######",
            "..####..",
            "..##....",
            "........"
    };
    private static final String[] SAVE = {
            "########",
            "#......#",
            "#.####.#",
            "#.####.#",
            "#......#",
            "#.####.#",
            "#.####.#",
            "########"
    };
    private static final String[] GEAR = {
            "..#..#..",
            "..####..",
            ".######.",
            "###..###",
            "###..###",
            ".######.",
            "..####..",
            "..#..#.."
    };

    private static final String[] AVATAR = {
            "..####..",
            ".######.",
            "##.##.##",
            ".######.",
            "..####..",
            ".######.",
            "########",
            "##....##"
    };

    /** Retrato 8x8 de um funcionário, colorido por função. */
    public static void avatar(Ui ui, int seed, int x, int y, int size, Color c) {
        int px = Math.max(2, size / AVATAR.length);
        for (int row = 0; row < AVATAR.length; row++) {
            for (int col = 0; col < AVATAR[row].length(); col++) {
                if (AVATAR[row].charAt(col) == '#') {
                    Color tone = row < 4 ? c : Palette.mix(c, Palette.BG, 0.35);
                    ui.fill(x + col * px, y + row * px, px, px, tone);
                }
            }
        }
    }

    private static final String[] STAR = {
            "...##...",
            "...##...",
            "########",
            ".######.",
            "..####..",
            ".##..##.",
            ".#....#.",
            "........"
    };

    /** Glifo pequeno usado nos botões do menu e no level up. */
    public static void glyph(Ui ui, int kind, int x, int y, int size, Color c) {
        String[] pat = kind == 0 ? PLAY : kind == 1 ? SAVE : kind == 2 ? GEAR : STAR;
        int px = Math.max(2, size / pat.length);
        for (int row = 0; row < pat.length; row++) {
            for (int col = 0; col < pat[row].length(); col++) {
                if (pat[row].charAt(col) == '#') ui.fill(x + col * px, y + row * px, px, px, c);
            }
        }
    }
}
