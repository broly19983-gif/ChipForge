package chipforge.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

/** Carrega e desenha a arte do quarto em escala pixelada. */
public final class Art {
    private Art() {}

    private static BufferedImage bedroom;
    private static boolean tried;
    private static final java.util.Map<String, BufferedImage> cache = new java.util.HashMap<>();
    private static final java.util.Set<String> missing = new java.util.HashSet<>();

    /** Cenário do momento da carreira: garagem -> quarto -> laboratório. */
    public static BufferedImage scene(int level) {
        if (level <= 3) return load("bg-garage");
        if (level <= 6) return bedroom();
        return load("bg-lab");
    }

    public static String sceneNameKey(int level) {
        if (level <= 3) return "scene.place.garage";
        if (level <= 6) return "scene.place.bedroom";
        return "scene.place.lab";
    }

    public static BufferedImage portrait() {
        return load("portrait-player");
    }

    /** Carrega um PNG de assets/ (arquivo ou classpath), com cache. */
    public static BufferedImage load(String name) {
        BufferedImage img = cache.get(name);
        if (img != null) return img;
        if (missing.contains(name)) return placeholder();
        String file = name + ".png";
        String[] paths = {
                "assets/" + file,
                "../assets/" + file,
                System.getProperty("user.dir") + "/assets/" + file,
                System.getProperty("user.dir") + "/../assets/" + file
        };
        for (String p : paths) {
            try {
                File f = new File(p);
                if (f.isFile()) {
                    img = ImageIO.read(f);
                    if (img != null) break;
                }
            } catch (Exception ignored) {
            }
        }
        if (img == null) {
            try (java.io.InputStream in = Art.class.getResourceAsStream("/assets/" + file)) {
                if (in != null) img = ImageIO.read(in);
            } catch (Exception ignored) {
            }
        }
        if (img == null) {
            missing.add(name);
            return placeholder();
        }
        cache.put(name, img);
        return img;
    }

    public static BufferedImage bedroom() {
        if (tried) return bedroom;
        tried = true;
        String[] paths = {
                "assets/bg-bedroom.png",
                "../assets/bg-bedroom.png",
                System.getProperty("user.dir") + "/assets/bg-bedroom.png",
                System.getProperty("user.dir") + "/../assets/bg-bedroom.png"
        };
        for (String p : paths) {
            try {
                File f = new File(p);
                if (f.isFile()) {
                    bedroom = ImageIO.read(f);
                    break;
                }
            } catch (Exception ignored) {
            }
        }
        if (bedroom == null) {
            try (java.io.InputStream in = Art.class.getResourceAsStream("/assets/bg-bedroom.png")) {
                if (in != null) bedroom = ImageIO.read(in);
            } catch (Exception ignored) {
            }
        }
        if (bedroom == null) bedroom = placeholder();
        return bedroom;
    }

    private static BufferedImage placeholder() {
        BufferedImage img = new BufferedImage(320, 180, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        for (int y = 0; y < 180; y++) {
            g.setColor(Palette.mix(new Color(0x1a, 0x24, 0x3a), new Color(0x07, 0x0a, 0x10), y / 180.0));
            g.fillRect(0, y, 320, 1);
        }
        g.setColor(new Color(0x2a, 0x3a, 0x55));
        for (int i = 0; i < 40; i++) {
            int x = (i * 53) % 320, y = (i * 97) % 110;
            g.fillRect(x, y, 2, 2);
        }
        g.dispose();
        return img;
    }

    /** desenha cobrindo a área (recorte centralizado), sem suavizar */
    public static void cover(Graphics2D g, BufferedImage img, int x, int y, int w, int h) {
        if (img == null) return;
        java.awt.Shape old = g.getClip();
        g.clipRect(x, y, w, h);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double s = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
        int dw = (int) Math.ceil(img.getWidth() * s);
        int dh = (int) Math.ceil(img.getHeight() * s);
        int dx = x + (w - dw) / 2;
        int dy = y + (h - dh) / 2;
        g.drawImage(img, dx, dy, dw, dh, null);
        g.setClip(old);
    }

    /** estica exatamente no retângulo */
    public static void stretch(Graphics2D g, BufferedImage img, int x, int y, int w, int h) {
        if (img == null) return;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(img, x, y, w, h, null);
    }

    /** sombra vertical em degraus (estilo pixel) */
    public static void shade(Graphics2D g, int x, int y, int w, int h, int topAlpha, int bottomAlpha, int steps) {
        int sh = Math.max(1, h / steps);
        for (int i = 0; i < steps; i++) {
            double t = (double) i / Math.max(1, steps - 1);
            int a = (int) (topAlpha + (bottomAlpha - topAlpha) * t);
            g.setColor(Palette.alpha(Palette.BLACK, a));
            g.fillRect(x, y + i * sh, w, sh);
        }
    }

    /** vinheta retangular em degraus */
    public static void vignette(Graphics2D g, int w, int h, int strength) {
        for (int i = 0; i < 90; i++) {
            int a = (int) (strength * (1 - i / 90.0));
            g.setColor(Palette.alpha(Palette.BLACK, a));
            g.drawRect(i, i, w - 1 - i * 2, h - 1 - i * 2);
        }
    }
}
