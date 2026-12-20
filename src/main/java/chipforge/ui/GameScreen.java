package chipforge.ui;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.core.Saves;
import chipforge.core.Settings;
import chipforge.data.Part;
import chipforge.sim.Contract;
import chipforge.sim.Simulator;
import chipforge.ui.modal.BenchModal;
import chipforge.ui.modal.ConfirmModal;
import chipforge.ui.modal.EndModal;
import chipforge.ui.modal.LevelUpModal;
import chipforge.ui.modal.Modal;
import chipforge.ui.modal.SavesModal;

/** Tela principal do jogo: HUD, cena, abas e painéis. */
public final class GameScreen {

    public static final int HUD_H = 58;
    public static final int SCENE_H = 156;
    public static final int TABS_H = 50;
    public static final int PANEL_Y = HUD_H + SCENE_H + TABS_H;   // 264
    public static final int STATUS_H = 26;

    public final GameState st;
    public final Settings settings;
    public final Random rnd = new Random();
    public final Toasts toasts = new Toasts();
    public final Panel[] panels;

    public Modal modal;
    public int tab = 0;
    public long selectedContract = -1;

    public Runnable onExitToMenu;
    public Runnable onRestart;

    private Contract benchContract;
    private Map<String, Part> benchParts;
    private boolean winShown;
    private String statusMsg = "";
    private double statusTimer = 0;

    public GameScreen(Settings settings, GameState st) {
        this.settings = settings;
        this.st = st;
        panels = new Panel[]{
                new WorkshopPanel(this),
                new ContractsPanel(this),
                new MarketPanel(this),
                new TeamPanel(this),
                new ResearchPanel(this),
                new InfraPanel(this),
                new FinancePanel(this),
                new ProductsPanel(this)
        };
    }

    /* ================================================================== *
     *  FLUXO
     * ================================================================== */
    public void status(String msg) {
        statusMsg = msg;
        statusTimer = 5;
    }

    public void toast(String msg, int type) {
        toasts.add(msg, type);
    }

    public void open(Modal m) {
        modal = m;
    }

    public void startBench(Contract c, Map<String, Part> parts) {
        benchContract = c;
        benchParts = parts;
        modal = new BenchModal(st);
        Audio.click();
    }

    private void resolveBench(double score) {
        if (benchContract == null || benchParts == null) return;
        final String clientName = benchContract.client;
        final Map<String, Part> partsDelivered = benchParts;
        Simulator.Outcome o = Simulator.deliver(st, benchContract, benchParts, score, rnd);
        benchContract = null;
        benchParts = null;

        if (o.needSleep) {
            toast(I18n.t("toast.noHours"), 3);
            Audio.warn();
            return;
        }
        if (!o.ok) {
            toast(I18n.t("workshop.needPart"), 2);
            Audio.error();
            return;
        }

        String quality = Math.round(o.quality) + "%";
        toast(I18n.money(o.payment) + " · " + I18n.t("workshop.quality") + " " + quality, 1);
        Audio.coin();

        if (partsDelivered != null && !o.needSleep && o.ok) {
            String brand = ProductsPanel.matchName(st, partsDelivered);
            if (brand != null) toast(I18n.t("deliver.product", "name", brand), 1);
        }
        if (o.completed) {
            toast(I18n.t("contracts.completed", "name", clientName), 1);
            if (o.bonus > 0) toast(I18n.t("contracts.bonus", "v", I18n.money(o.bonus)), 1);
            Audio.accept();
        }
        if (o.quality < 10) Audio.error();
        if (o.late) toast(I18n.t("workshop.late"), 3);

        if (o.levelUps > 0) {
            Audio.levelUp();
            modal = new LevelUpModal(st, st.level);
            status(I18n.t("toast.levelup"));
        }
        if (st.won && !winShown) {
            winShown = true;
            modal = new EndModal(st, true,
                    () -> { if (onRestart != null) onRestart.run(); },
                    () -> { if (onExitToMenu != null) onExitToMenu.run(); },
                    () -> { });
        }
        if (st.gameOver) {
            modal = endModal(false);
        }
        selectedContract = -1;
    }

    private EndModal endModal(boolean win) {
        return new EndModal(st, win,
                () -> { if (onRestart != null) onRestart.run(); },
                () -> { if (onExitToMenu != null) onExitToMenu.run(); },
                () -> { });
    }

    public void nextDay() {
        List<Simulator.Event> evs = Simulator.endDay(st, rnd);
        for (Simulator.Event e : evs) {
            toasts.add(e.text, e.type);
            if (e.type == Simulator.EV_BAD) Audio.blackout();
            else if (e.type == Simulator.EV_GOOD) Audio.coin();
            else if (e.type == Simulator.EV_WARN) Audio.warn();
        }
        if (st.gameOver) {
            Audio.error();
            modal = endModal(false);
        }
        status(I18n.t("day.advanced", "n", st.day, "v", I18n.money(0)));
        Saves.write(0, st);
        tab = 0;
    }

    public Contract contract() {
        if (selectedContract > 0) {
            Contract c = st.activeContract(selectedContract);
            if (c != null) return c;
        }
        return st.active.isEmpty() ? null : st.active.get(0);
    }

    public void selectContract(long id) {
        selectedContract = id;
    }

    public void openSaves() {
        modal = new SavesModal(st, loaded -> {
            if (loaded == null) return;
            st.copyFrom(loaded);
            selectedContract = -1;
            toast(I18n.t("saves.loaded"), 1);
        }, slot -> toast(I18n.t("saves.saved", "n", slot), 1));
    }

    public void quickSave() {
        Saves.write(1, st);
        toast(I18n.t("toast.saved"), 1);
        Audio.accept();
    }

    public void requestQuit() {
        modal = new ConfirmModal(I18n.t("quit.title"), I18n.t("quit.sub"),
                I18n.t("quit.saveExit"), I18n.t("common.back"), () -> {
                    Saves.write(1, st);
                    if (onExitToMenu != null) onExitToMenu.run();
                });
    }

    /* ================================================================== *
     *  LOOP
     * ================================================================== */
    public void update(double dt) {
        toasts.update(dt);
        if (statusTimer > 0) statusTimer -= dt;
        updateGuide();
        for (Panel p : panels) p.update(dt);
        if (modal != null) {
            modal.update(dt);
            if (modal instanceof BenchModal) {
                BenchModal b = (BenchModal) modal;
                if (b.finished) {
                    modal = null;
                    resolveBench(b.score);
                    return;
                }
            }
            if (modal.closed) modal = null;
        }
    }

    public void key(int code) {
        if (modal != null) {
            modal.onKey(code);
            if (modal instanceof BenchModal && ((BenchModal) modal).finished) {
                BenchModal b = (BenchModal) modal;
                modal = null;
                resolveBench(b.score);
                return;
            }
            if (modal != null && modal.closed) modal = null;
            return;
        }
        if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_9 && code - KeyEvent.VK_1 < panels.length) {
            tab = code - KeyEvent.VK_1;
            Audio.click();
            return;
        }
        switch (code) {
            case KeyEvent.VK_LEFT:
                tab = (tab + panels.length - 1) % panels.length;
                Audio.click();
                break;
            case KeyEvent.VK_RIGHT:
                tab = (tab + 1) % panels.length;
                Audio.click();
                break;
            case KeyEvent.VK_N:
                nextDay();
                break;
            case KeyEvent.VK_S:
                quickSave();
                break;
            case KeyEvent.VK_F1:
                modal = new chipforge.ui.modal.HelpModal();
                break;
            case KeyEvent.VK_M:
                settings.sfx = !settings.sfx;
                settings.save();
                Audio.setSfx(settings.sfx);
                toast(I18n.t("settings.sfx") + ": " + (settings.sfx ? I18n.t("common.yes") : I18n.t("common.no")), 0);
                break;
            case KeyEvent.VK_ESCAPE:
                requestQuit();
                break;
            default:
                panels[tab].key(code);
                break;
        }
    }

    /* ================================================================== *
     *  DESENHO
     * ================================================================== */
    public void render(Ui ui) {
        // fundo (quarto escurecido)
        ui.fill(0, 0, Ui.W, Ui.H, Palette.BG);
        Art.cover(ui.g, Art.bedroom(), 0, 0, Ui.W, Ui.H);
        ui.fill(0, 0, Ui.W, Ui.H, new Color(5, 8, 14, 214));

        drawScene(ui);
        drawHud(ui);
        drawTabs(ui);
        drawPanel(ui);
        drawStatus(ui);

        if (modal != null) {
            modal.renderFrame(ui);
            if (modal.closed) modal = null;
        }
        toasts.render(ui);
        ui.scanlines();
    }

    private void drawScene(Ui ui) {
        int y = HUD_H, h = SCENE_H;
        Art.cover(ui.g, Art.scene(st.level), 0, y, Ui.W, h);
        ui.fill(0, y, Ui.W, h, new Color(5, 9, 15, 60));
        Art.shade(ui.g, 0, y, Ui.W, h, 90, 170, 26);
        ui.fill(0, y + h - 2, Ui.W, 2, Palette.alpha(Palette.BLACK, 200));

        ui.textShadow(st.companyName(), 22, y + h - 76, 24, Palette.WHITE);
        ui.text(I18n.t("scene.place", "place", I18n.t(Art.sceneNameKey(st.level)),
                        "city", I18n.t("scene.city")),
                22, y + h - 48, 13, new Color(0x9F, 0xDC, 0xF0));
        ui.text(I18n.t("scene.status", "n", st.level, "name", st.levelName(st.level),
                        "a", st.staff.size(), "b", st.capacity()),
                22, y + h - 26, 11, new Color(0xA9, 0xC4, 0xDC));

        int hour = 8 + (int) Math.round((1 - st.hoursLeft / Math.max(1, st.hoursPerDay())) * 12);
        hour = Math.max(8, Math.min(23, hour));
        String clock = String.format("%02d:%02d", hour, (int) ((st.hoursLeft % 1) * 60));
        String info = I18n.dayLabel(st.day) + "  ·  " + clock + "  ·  " + st.tempC + "\u00B0C";
        ui.textRight(info, Ui.W - 22, y + 16, 11, new Color(0xBF, 0xE6, 0xF5));

        // barra de horas do dia
        double frac = st.hoursLeft / Math.max(1.0, st.hoursPerDay());
        ui.bar(Ui.W - 262, y + 36, 240, 10, frac, Palette.CYAN);
        ui.textRight(I18n.t("workshop.hoursLeft", "h", String.format("%.1f", st.hoursLeft)),
                Ui.W - 22, y + 50, 9, Palette.DIM);
    }

    private void drawHud(Ui ui) {
        ui.fill(0, 0, Ui.W, HUD_H, new Color(0x0B, 0x13, 0x20, 246));
        ui.fill(0, HUD_H - 2, Ui.W, 2, Palette.alpha(Palette.BLACK, 210));
        ui.fill(0, HUD_H - 3, Ui.W, 1, Palette.LINE);

        ui.text("CHIP", 18, 18, 17, Palette.WHITE);
        ui.text("FORGE", 18 + ui.textWidth("CHIP", 17), 18, 17, Palette.CYAN);

        // dia
        int x = 152;
        ui.fill(x, 13, 96, 32, new Color(0x0A, 0x12, 0x1D));
        ui.border(x, 13, 96, 32, Palette.LINE, 2);
        ui.text(I18n.t("hud.day"), x + 8, 18, 8, Palette.DIMMER);
        ui.text(I18n.num(st.day), x + 8, 28, 13, Palette.INK);

        // nível + reputação
        x = 258;
        ui.fill(x, 13, 360, 32, new Color(0x0A, 0x12, 0x1D));
        ui.border(x, 13, 360, 32, Palette.LINE, 2);
        ui.text(I18n.t("hud.level") + " " + st.level, x + 8, 18, 9, Palette.CYAN);
        ui.textClip(st.levelName(st.level), x + 78, 18, 150, 9, Palette.DIM);
        ui.bar(x + 8, 31, 240, 8, st.levelProgress(), Palette.GREEN);
        ui.textRight(I18n.num(Math.round(st.rep)), x + 348, 28, 9, Palette.DIM);

        // caixa e pontos
        boolean neg = st.cash < 0;
        int cx = 634;
        ui.fill(cx, 13, 150, 32, neg ? new Color(0x1A, 0x08, 0x10) : new Color(0x07, 0x16, 0x0F));
        ui.border(cx, 13, 150, 32, neg ? new Color(0x4C, 0x20, 0x30) : new Color(0x1D, 0x44, 0x33), 2);
        ui.text(I18n.t("hud.cash"), cx + 8, 18, 8, Palette.DIMMER);
        ui.text(I18n.moneyShort(st.cash), cx + 8, 28, 14, neg ? Palette.RED : Palette.GREEN);

        int sx = 794;
        ui.fill(sx, 13, 130, 32, new Color(0x17, 0x0F, 0x04));
        ui.border(sx, 13, 130, 32, new Color(0x46, 0x34, 0x12), 2);
        ui.text(I18n.t("hud.score"), sx + 8, 18, 8, Palette.DIMMER);
        ui.text(I18n.num(st.score), sx + 8, 28, 14, Palette.AMBER);

        int bx = Ui.W - 18;
        bx -= 34;
        boolean menuHover = ui.hover(bx, 12, 34, 34);
        ui.fill(bx, 12, 34, 34, menuHover ? new Color(0x23, 0x3A, 0x56) : new Color(0x16, 0x25, 0x3A));
        ui.border(bx, 12, 34, 34, Palette.LINE, 2);
        for (int i = 0; i < 3; i++) ui.fill(bx + 9, 19 + i * 6, 16, 3, menuHover ? Palette.WHITE : Palette.INK);
        if (ui.takeClick(bx, 12, 34, 34)) requestQuit();
        bx -= 42;
        if (ui.iconButton("S", bx, 12, 34, false)) openSaves();
        bx -= 42;
        if (ui.iconButton(settings.sfx ? "~" : "x", bx, 12, 34, !settings.sfx)) {
            settings.sfx = !settings.sfx;
            settings.save();
            Audio.setSfx(settings.sfx);
        }

        if (st.negativeDays > 0) {
            ui.textRight(I18n.t("finance.bankruptWarn", "n", Math.max(1, 3 - st.negativeDays)),
                    bx - 14, 20, 10, Palette.RED);
        }
    }

    private void drawTabs(Ui ui) {
        int y = HUD_H + SCENE_H;
        ui.fill(0, y, Ui.W, TABS_H, new Color(0x0A, 0x11, 0x1B, 250));
        ui.fill(0, y + TABS_H - 2, Ui.W, 2, Palette.alpha(Palette.BLACK, 200));

        int x = 16;
        for (int i = 0; i < panels.length; i++) {
            String label = (i + 1) + " " + I18n.t(panels[i].shortKey());
            int w = ui.textWidth(label, 11) + 34;
            boolean active = i == tab;
            boolean hov = ui.hover(x, y + 8, w, TABS_H - 16);

            ui.fill(x, y + 8, w, TABS_H - 16, active ? new Color(0x12, 0x38, 0x4A)
                    : (hov ? new Color(0x17, 0x27, 0x3C) : new Color(0x10, 0x1A, 0x29)));
            ui.border(x, y + 8, w, TABS_H - 16, active ? new Color(0x3F, 0x8F, 0xAC) : Palette.LINE, 2);
            if (active) ui.fill(x + 2, y + TABS_H - 12, w - 4, 3, Palette.CYAN);
            ui.textCenter(label, x + w / 2, y + 17, 11, active ? Palette.WHITE : Palette.DIM);
            if (ui.takeClick(x, y + 8, w, TABS_H - 16) && !active) {
                tab = i;
                Audio.click();
            }
            x += w + 4;
        }

        // botão dormir
        int nb = 150;
        if (ui.button(I18n.t("hud.nextDay") + " [N]", Ui.W - nb - 16, y + 8, nb, TABS_H - 16, Ui.Kind.GOLD, true, 11)) {
            nextDay();
        }
    }

    private void drawPanel(Ui ui) {
        int y = PANEL_Y, h = Ui.H - PANEL_Y - STATUS_H;
        ui.fill(0, y, Ui.W, h, new Color(7, 10, 16, 226));
        // cabeçalho do painel
        int hy = y + 12;
        Panel p = panels[tab];
        ui.text(I18n.t(p.titleKey()), 22, hy, 14, Palette.WHITE);
        int tw = ui.textWidth(I18n.t(p.titleKey()), 14);
        ui.fill(22 + tw + 10, hy + 8, Math.min(560, Ui.W - 400 - tw), 1, Palette.LINE);
        int cx = 24, cy = hy + 26, cw = Ui.W - 48, ch = h - 44;
        p.render(ui, cx, cy, cw, ch);
    }

    /** guia dos primeiros passos: mostra o próximo objetivo no rodapé */
    private void updateGuide() {
        if (st.guideStep < 0) return;
        if (st.day > 12) {
            st.guideStep = -1;
            return;
        }
        if (st.guideStep == 0 && !st.active.isEmpty()) st.guideStep = 1;
        if (st.guideStep == 1 && draftComplete()) st.guideStep = 2;
        if (st.guideStep == 2 && st.unitsBuilt > 0) st.guideStep = 3;
        if (st.guideStep == 3 && !st.products.isEmpty()) st.guideStep = 4;
        if (st.guideStep == 4 && st.showcaseTotal() > 0) st.guideStep = -1;
    }

    private boolean draftComplete() {
        Contract c = contract();
        if (c == null) return false;
        for (String cat : c.model().cats) {
            if (st.draft(c.id).get(cat) == null) return false;
        }
        return true;
    }

    private void drawStatus(Ui ui) {
        int y = Ui.H - STATUS_H;
        ui.fill(0, y, Ui.W, STATUS_H, new Color(0x08, 0x0E, 0x16));
        ui.fill(0, y, Ui.W, 2, Palette.alpha(Palette.BLACK, 200));
        String msg = statusMsg != null && !statusMsg.isEmpty() ? statusMsg : I18n.t("level.desc");
        boolean guide = st.guideStep >= 0;
        if (guide) {
            ui.text(I18n.t("guide.label", "n", st.guideStep + 1, "total", 5), 14, y + 7, 9, Palette.AMBER);
            msg = I18n.t("guide.step" + st.guideStep);
        }
        ui.textClip(msg, guide ? 120 : 14, y + 7, Ui.W - 420, 9,
                guide ? Palette.alpha(Palette.INK, 230) : Palette.DIM);
        ui.textRight("1-7 · ESPACO · ESC · S · M · N", Ui.W - 14, y + 7, 9, Palette.DIMMER);
    }

    public Consumer<GameState> onLoadGame;
}
