package chipforge;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.core.Settings;
import chipforge.ui.GameScreen;
import chipforge.ui.MenuScreen;
import chipforge.ui.Palette;
import chipforge.ui.Ui;

/** Janela principal, laço de jogo e entrada de teclado/mouse. */
public final class App {

    private enum Scene { MENU, GAME }

    private final JFrame frame = new JFrame("CHIPFORGE");
    private final Canvas canvas = new Canvas();
    private final BufferedImage buffer =
            new BufferedImage(Ui.W, Ui.H, BufferedImage.TYPE_INT_RGB);
    private final Ui ui;

    private final Settings settings;
    private MenuScreen menu;
    private GameScreen game;
    private Scene scene = Scene.MENU;
    private String lastCompany;

    private boolean clickPending, pressPending;
    private int wheelPending;
    private int mouseX = -100, mouseY = -100;
    private final List<Integer> keyPending = new ArrayList<>();

    private long lastTick = System.nanoTime();

    public App(boolean fullscreen) {
        settings = Settings.load();
        I18n.set(settings.lang);
        Audio.init();
        Audio.setSfx(settings.sfx);
        Audio.setMusic(settings.music);

        ui = new Ui(buffer.createGraphics());
        newMenu();

        canvas.setPreferredSize(new Dimension(Ui.W, Ui.H));
        canvas.setBackground(Color.BLACK);
        canvas.setFocusable(true);
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                updateMouse(e);
                pressPending = true;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                updateMouse(e);
                clickPending = true;
            }
        });
        canvas.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateMouse(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                updateMouse(e);
            }
        });
        canvas.addMouseWheelListener((MouseWheelEvent e) -> wheelPending += e.getWheelRotation());
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_F11) {
                    toggleFullscreen();
                    return;
                }
                keyPending.add(e.getKeyCode());
            }
        });

        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (scene == Scene.GAME && game != null) {
                    chipforge.core.Saves.write(0, game.st);
                }
                frame.dispose();
                System.exit(0);
            }
        });
        frame.setContentPane(canvas);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setMinimumSize(new Dimension(960, 540));
        frame.setBackground(Color.BLACK);
        try {
            frame.setIconImage(icon());
        } catch (Exception ignored) {
        }
        if (fullscreen) {
            frame.setUndecorated(true);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        frame.setVisible(true);
        canvas.requestFocusInWindow();

        Timer timer = new Timer(16, e -> tick());
        timer.start();
    }

    private BufferedImage icon() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0x0B, 0x13, 0x20));
        g.fillRect(0, 0, 32, 32);
        g.setColor(Palette.CYAN);
        g.fillRect(6, 6, 20, 20);
        g.setColor(new Color(0x0B, 0x13, 0x20));
        g.fillRect(12, 12, 8, 8);
        g.dispose();
        return img;
    }

    private void toggleFullscreen() {
        frame.dispose();
        boolean fs = !frame.isUndecorated();
        frame.setUndecorated(fs);
        frame.setVisible(true);
        if (fs) frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        else {
            frame.setExtendedState(JFrame.NORMAL);
            frame.setSize(Ui.W, Ui.H);
            frame.setLocationRelativeTo(null);
        }
        canvas.requestFocusInWindow();
    }

    /* ================================================================== *
     *  TELAS
     * ================================================================== */
    private void newMenu() {
        menu = new MenuScreen(settings);
        menu.onNewGame = this::newGame;
        menu.onLoadGame = this::loadGame;
    }

    private void newGame(String company) {
        GameState st = GameState.newGame(new java.util.Random());
        if (company != null && !company.trim().isEmpty()) {
            st.company = company.trim();
            lastCompany = st.company;
        } else if (lastCompany != null) {
            st.company = lastCompany;
        }
        startGame(st);
        if (game != null) {
            game.toast(I18n.t("toast.welcomeCompany", "name", st.companyName()), 1);
            game.toast(I18n.t("level.upTitle", "n", 1) + " · " + I18n.t("level.name1"), 1);
        }
    }

    private void loadGame(GameState st) {
        startGame(st);
        if (game != null) game.toast(I18n.t("saves.loaded"), 1);
    }

    private void startGame(GameState st) {
        game = new GameScreen(settings, st);
        game.onExitToMenu = () -> {
            scene = Scene.MENU;
            game = null;
            newMenu();
            Audio.click();
        };
        game.onRestart = () -> newGame(lastCompany);
        scene = Scene.GAME;
    }

    /* ================================================================== *
     *  LAÇO
     * ================================================================== */
    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - lastTick) / 1e9);
        lastTick = now;

        if (scene == Scene.MENU) menu.update(dt);
        else if (game != null) game.update(dt);

        render();
        canvas.repaint();

        clickPending = false;
        pressPending = false;
        wheelPending = 0;
        keyPending.clear();
    }

    private void render() {
        Graphics2D g = buffer.createGraphics();
        g.setColor(Palette.BG);
        g.fillRect(0, 0, Ui.W, Ui.H);
        ui.g = g;
        ui.beginFrame();
        ui.mx = mouseX;
        ui.my = mouseY;
        ui.click = clickPending;
        ui.pressEdge = pressPending;
        ui.wheel = wheelPending;
        ui.keys.clear();
        ui.keys.addAll(keyPending);

        if (scene == Scene.MENU) {
            menu.render(ui);
        } else if (game != null) {
            game.render(ui);
        }

        // teclado global das telas (depois do desenho para usar o mesmo estado)
        for (int code : keyPending) {
            if (scene == Scene.MENU) menu.key(code);
            else if (game != null) game.key(code);
        }

        g.dispose();
    }

    private void updateMouse(MouseEvent e) {
        double s = scale();
        int offX = (int) ((canvas.getWidth() - Ui.W * s) / 2);
        int offY = (int) ((canvas.getHeight() - Ui.H * s) / 2);
        mouseX = (int) ((e.getX() - offX) / s);
        mouseY = (int) ((e.getY() - offY) / s);
    }

    private double scale() {
        return Math.min(canvas.getWidth() / (double) Ui.W, canvas.getHeight() / (double) Ui.H);
    }

    /* ================================================================== *
     *  CANVAS
     * ================================================================== */
    private final class Canvas extends JPanel {
        private static final long serialVersionUID = 1L;

        Canvas() {
            setDoubleBuffered(true);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
            double s = scale();
            int dw = (int) Math.round(Ui.W * s);
            int dh = (int) Math.round(Ui.H * s);
            int dx = (getWidth() - dw) / 2;
            int dy = (getHeight() - dh) / 2;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g.drawImage(buffer, dx, dy, dw, dh, null);
        }
    }

    public static void main(String[] args) {
        boolean fs = false;
        for (String a : args) if (a.equals("--fullscreen") || a.equals("-f")) fs = true;
        final boolean fullscreen = fs;
        SwingUtilities.invokeLater(() -> new App(fullscreen));
        Toolkit.getDefaultToolkit().setDynamicLayout(true);
    }
}
