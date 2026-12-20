package chipforge.tools;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import java.util.Random;

import javax.imageio.ImageIO;

import chipforge.core.GameState;
import chipforge.core.Settings;
import chipforge.data.Part;
import chipforge.sim.Build;
import chipforge.sim.Contract;
import chipforge.sim.Simulator;
import chipforge.ui.GameScreen;
import chipforge.ui.MarketPanel;
import chipforge.ui.MenuScreen;
import chipforge.ui.Ui;
import chipforge.ui.modal.BenchModal;
import chipforge.ui.modal.PartPickerModal;
import chipforge.ui.modal.EndModal;
import chipforge.ui.modal.HelpModal;
import chipforge.ui.modal.NameModal;
import chipforge.ui.modal.LevelUpModal;
import chipforge.ui.modal.SavesModal;
import chipforge.ui.modal.SettingsModal;

/**
 * Ferramenta de desenvolvimento: renderiza telas para PNG sem abrir janela.
 * Uso: java chipforge.tools.Snapshots <pasta>
 */
public final class Snapshots {
    private Snapshots() {}

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        String dir = args.length > 0 ? args[0] : "shots";
        new File(dir).mkdirs();

        Settings settings = Settings.load();
        MenuScreen menu = new MenuScreen(settings);
        shot(menu, dir + "/01-menu.png");

        GameState st = GameState.newGame(new Random(7));
        GameScreen game = new GameScreen(settings, st);

        // monta um cenário de jogo médio
        Simulator.acceptOffer(st, st.offers.get(0));
        Contract c = st.active.get(0);
        game.selectContract(c.id);
        Map<String, Part> sug = Simulator.suggest(st, c);
        double cost = 0;
        for (Map.Entry<String, Part> e : sug.entrySet()) {
            st.draft(c.id).put(e.getKey(), e.getValue().id);
            st.addStock(e.getValue().id, 2);
        }
        st.cash += 18000;
        st.rep = 620;
        st.level = 3;
        st.score = 1450;
        st.day = 4;
        st.tempC = 31;
        st.company = "NEXUS TECH";
        st.guideStep = 2;
        st.rp = 9;
        st.infra.put("solar", 1);
        st.staff.add(chipforge.data.StaffCatalog.random(3, new Random(3)));
        st.staff.add(chipforge.data.StaffCatalog.random(3, new Random(5)));
        st.research.add("diag");
        Simulator.acceptOffer(st, st.offers.get(0));

        game.tab = 0;
        shot(game, dir + "/02-oficina.png");
        game.tab = 1;
        shot(game, dir + "/03-contratos.png");
        game.tab = 2;
        shot(game, dir + "/04-mercado.png");
        game.tab = 3;
        shot(game, dir + "/05-equipe.png");
        game.tab = 4;
        shot(game, dir + "/06-pesquisa.png");
        game.tab = 5;
        shot(game, dir + "/07-infra.png");
        game.tab = 6;
        shot(game, dir + "/08-financas.png");

        game.tab = 0;
        game.open(new PartPickerModal(st, c, "gpu", p -> {}));
        shot(game, dir + "/09-seletor.png");

        game.modal = null;
        BenchModal bench = new BenchModal(st);
        bench.update(0.42);
        game.open(bench);
        shot(game, dir + "/10-bancada.png");

        game.modal = null;
        game.open(new SettingsModal(settings));
        shot(game, dir + "/11-config.png");

        game.modal = null;
        game.open(new SavesModal(st, s -> {}, i -> {}));
        shot(game, dir + "/12-saves.png");

        game.modal = null;
        game.open(new LevelUpModal(st, 3));
        shot(game, dir + "/13-nivel.png");

        game.modal = null;
        game.open(new EndModal(st, false, () -> {}, () -> {}, () -> {}));
        shot(game, dir + "/14-fim.png");

        game.modal = null;
        game.tab = 7;
        // registra dois modelos da marca para a aba de produtos
        Map<String, Part> sug2 = Simulator.suggest(st, c);
        chipforge.data.OwnedProduct m1 = chipforge.ui.ProductsPanel.register(st, "TITAN PRIME", c, sug2, 74);
        chipforge.data.OwnedProduct m2 = chipforge.ui.ProductsPanel.register(st, "NITRO MAX", c, sug2, 58);
        st.showcase.put(m1.id, 2);
        st.showcase.put(m2.id, 1);
        st.unitsSold = 3;
        st.shopRevenue = 7400;
        shot(game, dir + "/16-produtos.png");

        game.modal = null;
        game.open(new NameModal("name.productTitle", "name.productHint", true, null, n -> {}));
        shot(game, dir + "/17-nome.png");

        game.modal = null;
        st.level = 9;
        st.rep = 9500;
        st.staff.clear();
        st.staff.add(chipforge.data.StaffCatalog.random(5, new Random(9)));
        st.staff.add(chipforge.data.StaffCatalog.random(5, new Random(10)));
        st.staff.add(chipforge.data.StaffCatalog.random(4, new Random(11)));
        game.tab = 0;
        shot(game, dir + "/18-imperio.png");

        game.modal = null;
        game.open(new HelpModal());
        shot(game, dir + "/15-ajuda.png");

        game.modal = null;
        Build.Result r = Build.evaluate(st, c, st.chosenParts(c.id), 0.8);
        System.out.println("qualidade estimada: " + Math.round(r.quality) + " issues=" + r.issues);
        System.out.println("snapshots em " + dir);
    }

    private static void shot(MenuScreen menu, String path) throws Exception {
        BufferedImage img = new BufferedImage(Ui.W, Ui.H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Ui ui = new Ui(g);
        ui.beginFrame();
        ui.mx = 400;
        ui.my = 380;
        menu.render(ui);
        g.dispose();
        ImageIO.write(img, "png", new File(path));
    }

    private static void shot(GameScreen game, String path) throws Exception {
        BufferedImage img = new BufferedImage(Ui.W, Ui.H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Ui ui = new Ui(g);
        ui.beginFrame();
        ui.mx = 640;
        ui.my = 400;
        game.render(ui);
        g.dispose();
        ImageIO.write(img, "png", new File(path));
    }
}
