package chipforge.ui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import chipforge.core.Audio;
import chipforge.core.GameState;
import chipforge.core.I18n;
import chipforge.data.Infra;
import chipforge.data.InfraCatalog;
import chipforge.data.Research;
import chipforge.data.ResearchCatalog;
import chipforge.data.Staff;
import chipforge.data.StaffCatalog;
import chipforge.ui.modal.ConfirmModal;

/** Abas 4 a 7: equipe, pesquisa, infraestrutura e finanças. */
final class BizPanels {
    private BizPanels() {}
}

/* ==================================================================== *
 *  EQUIPE
 * ==================================================================== */
final class TeamPanel implements Panel {
    private final GameScreen screen;

    TeamPanel(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public String id() { return "team"; }

    @Override
    public String titleKey() { return "team.title"; }

    @Override
    public String shortKey() { return "tab.team"; }

    @Override
    public String subKey() { return "team.sub"; }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GameState st = screen.st;
        int leftW = 660;

        ui.text(I18n.t("team.capacity") + "  " + I18n.t("team.capacityVal", "a", st.staff.size(), "b", st.capacity()),
                x, y, 11, Palette.DIM);
        ui.textRight(I18n.t("team.payroll", "v", I18n.money(st.wages())), x + leftW, y, 11, Palette.AMBER);
        ui.textRight(I18n.t("team.candidates"), x + w, y, 11, Palette.DIM);

        /* contratados */
        int ly = y + 22;
        ui.fill(x, ly, leftW, h - 26, new Color(0x0A, 0x11, 0x1B));
        ui.border(x, ly, leftW, h - 26, Palette.LINE, 2);
        if (st.staff.isEmpty()) {
            ui.text(I18n.t("team.noHired"), x + 16, ly + 18, 11, Palette.DIMMER);
        }
        for (int i = 0; i < st.staff.size(); i++) {
            Staff s = st.staff.get(i);
            int ry = ly + 8 + i * 62;
            if (ry + 58 > ly + h - 30) break;
            ui.fill(x + 8, ry, leftW - 16, 54, new Color(0x10, 0x1A, 0x28));
            ui.border(x + 8, ry, leftW - 16, 54, new Color(0x2A, 0x4A, 0x60), 2);
            ui.fill(x + 14, ry + 9, 36, 36, new Color(0x0B, 0x14, 0x20));
            Icons.avatar(ui, s.name.hashCode(), x + 18, ry + 12, 28, avatarColor(s));
            ui.textClip(s.name, x + 60, ry + 8, 200, 13, Palette.WHITE);
            ui.textClip(s.roleName(), x + 60, ry + 25, 200, 10, Palette.CYAN);
            skill(ui, s.skill, x + 60, ry + 40);
            ui.textClip(s.effectText(), x + 190, ry + 25, 290, 10, Palette.DIM);
            ui.text(I18n.t("team.salary", "v", I18n.money(s.salary)), x + 190, ry + 7, 10, Palette.AMBER);
            if (ui.button(I18n.t("team.fire"), x + leftW - 108, ry + 12, 88, 30, Ui.Kind.DANGER, true, 10)) {
                final Staff target = s;
                screen.open(new ConfirmModal(I18n.t("team.fire"), target.name + " · " + target.roleName(),
                        I18n.t("team.fire"), I18n.t("common.cancel"), () -> {
                            st.staff.remove(target);
                            screen.toast(I18n.t("team.firedMsg", "name", target.name), 3);
                        }));
            }
        }

        /* candidatos */
        int cx = x + leftW + 16, cw = w - leftW - 16;
        ui.fill(cx, ly, cw, h - 26, new Color(0x0A, 0x11, 0x1B));
        ui.border(cx, ly, cw, h - 26, Palette.LINE, 2);
        if (st.candidates.isEmpty()) {
            ui.text(I18n.t("team.noCandidates"), cx + 16, ly + 18, 11, Palette.DIMMER);
        }
        for (int i = 0; i < st.candidates.size(); i++) {
            Staff s = st.candidates.get(i);
            int ry = ly + 8 + i * 116;
            if (ry + 110 > ly + h - 30) break;
            ui.fill(cx + 8, ry, cw - 16, 108, new Color(0x10, 0x1A, 0x28));
            ui.border(cx + 8, ry, cw - 16, 108, Palette.LINE, 2);
            ui.fill(cx + 16, ry + 12, 46, 46, new Color(0x0B, 0x14, 0x20));
            Icons.avatar(ui, s.name.hashCode(), cx + 19, ry + 15, 40, avatarColor(s));
            ui.textClip(s.name, cx + 72, ry + 8, cw - 96, 13, Palette.WHITE);
            ui.textClip(s.roleName(), cx + 72, ry + 25, cw - 96, 10, Palette.CYAN);
            skill(ui, s.skill, cx + 72, ry + 41);
            ui.textClip(s.effectText(), cx + 72, ry + 56, cw - 96, 9, Palette.GREEN);
            ui.text(I18n.t("team.salary", "v", I18n.money(s.salary)), cx + 72, ry + 76, 10, Palette.AMBER);
            ui.text(I18n.t("team.hireCost", "v", I18n.money(StaffCatalog.hireFee(s))), cx + 210, ry + 76, 9, Palette.DIM);

            boolean room = st.staff.size() < st.capacity();
            boolean cash = st.cash >= StaffCatalog.hireFee(s);
            if (ui.button(I18n.t("team.hire"), cx + cw - 118, ry + 62, 98, 34, Ui.Kind.GOOD, room && cash, 10)) {
                st.spend(StaffCatalog.hireFee(s), I18n.t("team.hire"));
                st.staff.add(s);
                st.candidates.remove(s);
                screen.toast(I18n.t("team.hiredMsg", "name", s.name), 1);
                Audio.accept();
                break;
            }
        }
    }

    private static java.awt.Color avatarColor(Staff s) {
        String role = s.role == null ? "" : s.role;
        switch (role) {
            case "builder": return Palette.CYAN;
            case "tech": return Palette.GREEN;
            case "sales": return Palette.AMBER;
            case "researcher": return Palette.VIOLET;
            case "electrician": return Palette.PINK;
            default: return Palette.mix(Palette.CYAN, Palette.AMBER, (Math.abs(s.name.hashCode()) % 100) / 100.0);
        }
    }

    private void skill(Ui ui, int v, int x, int y) {
        for (int i = 0; i < 5; i++) {
            ui.fill(x + i * 12, y, 9, 9, i < v ? Palette.CYAN : new Color(0x1C, 0x29, 0x3A));
            ui.border(x + i * 12, y, 9, 9, i < v ? Palette.alpha(Palette.CYAN, 160) : Palette.LINE, 1);
        }
    }
}

/* ==================================================================== *
 *  PESQUISA
 * ==================================================================== */
final class ResearchPanel implements Panel {
    private final GameScreen screen;
    private int page = 0;

    ResearchPanel(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public String id() { return "research"; }

    @Override
    public String titleKey() { return "research.title"; }

    @Override
    public String shortKey() { return "tab.research"; }

    @Override
    public String subKey() { return "research.sub"; }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GameState st = screen.st;
        ui.text(I18n.t("research.points") + ": " + String.format("%.1f", st.rp), x, y, 13, Palette.CYAN);
        ui.text(I18n.t("research.perDay", "v", String.format("%.1f", st.rpPerDay())), x, y + 17, 9, Palette.DIM);

        List<Research> all = ResearchCatalog.all();
        int perPage = 8;
        int pages = (all.size() + perPage - 1) / perPage;
        page = Math.max(0, Math.min(pages - 1, page));
        if (pages > 1) {
            if (ui.button("<", x + w - 92, y, 34, 26, Ui.Kind.NORMAL, page > 0, 11)) page--;
            ui.textCenter((page + 1) + " / " + pages, x + w - 50, y + 6, 10, Palette.DIM);
            if (ui.button(">", x + w - 30, y, 34, 26, Ui.Kind.NORMAL, page < pages - 1, 11)) page++;
        }

        int cols = 4, gap = 10;
        int cw = (w - gap * (cols - 1)) / cols;
        int ch = (h - 44 - gap) / 2;
        int start = page * perPage;
        for (int i = 0; i < perPage && start + i < all.size(); i++) {
            Research r = all.get(start + i);
            int cxx = x + (i % cols) * (cw + gap);
            int cyy = y + 40 + (i / cols) * (ch + gap);
            card(ui, st, r, cxx, cyy, cw, ch);
        }
    }

    private void card(Ui ui, GameState st, Research r, int x, int y, int w, int h) {
        boolean done = st.has(r.id);
        boolean avail = st.canResearch(r.id, null);
        String why = null;
        if (!done && !avail) {
            StringBuilder sb = new StringBuilder();
            st.canResearch(r.id, sb);
            why = sb.toString();
        }

        ui.fill(x, y, w, h, done ? new Color(0x0D, 0x20, 0x18) : new Color(0x0E, 0x18, 0x26));
        ui.border(x, y, w, h, done ? new Color(0x2F, 0x8B, 0x5F) : (avail ? new Color(0x2B, 0x6D, 0x84) : Palette.LINE), 2);

        Icons.motif(ui, r.id.hashCode(), x + w - 74, y + 44, 52,
                Palette.alpha(done ? Palette.GREEN : Palette.CYAN, 22));
        ui.text("+", x + 10, y + 8, 14, done ? Palette.GREEN : Palette.CYAN);
        ui.textClip(r.name(), x + 26, y + 10, w - 40, 12, done ? Palette.GREEN : Palette.WHITE);
        ui.wrap(r.desc(), x + 10, y + 32, w - 104, 9, Palette.DIM, 13);

        int by = y + h - 44;
        ui.text(r.rp + " P&D", x + 10, by + 8, 10, Palette.CYAN);
        ui.text(I18n.money(r.money), x + 74, by + 8, 10, Palette.AMBER);
        ui.text(I18n.t("common.lvl") + " " + r.reqLevel, x + 10, by + 24, 9, Palette.DIMMER);

        if (done) {
            ui.textRight(I18n.t("research.done"), x + w - 10, by + 14, 10, Palette.GREEN);
        } else if (ui.button(I18n.t("research.unlock"), x + w - 104, by + 4, 94, 34,
                Ui.Kind.PRIMARY, avail, 10)) {
            if (st.buyResearch(r.id)) {
                screen.toast(I18n.t("research.completed", "name", r.name()), 1);
                Audio.levelUp();
            } else {
                Audio.error();
            }
        } else if (why != null) {
            ui.textClip(why, x + 10, by - 18, w - 20, 8, Palette.DIMMER);
        }
    }
}

/* ==================================================================== *
 *  INFRAESTRUTURA
 * ==================================================================== */
final class InfraPanel implements Panel {
    private final GameScreen screen;

    InfraPanel(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public String id() { return "infra"; }

    @Override
    public String titleKey() { return "infra.title"; }

    @Override
    public String shortKey() { return "tab.infra"; }

    @Override
    public String subKey() { return "infra.sub"; }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GameState st = screen.st;

        int bw = (w - 3 * 10) / 4;
        Widgets.stat(ui, I18n.t("infra.use"), I18n.t("infra.kwh", "v", String.format("%.1f", st.energyUse())),
                Palette.INK, x, y, bw, 50);
        Widgets.stat(ui, I18n.t("infra.solar"), I18n.t("infra.kwh", "v", String.format("%.1f", st.solarKwh())),
                Palette.GREEN, x + bw + 10, y, bw, 50);
        Widgets.stat(ui, I18n.t("infra.bill"), I18n.money(st.energyBill()) + "/dia",
                Palette.AMBER, x + 2 * (bw + 10), y, bw, 50);
        Widgets.stat(ui, I18n.t("infra.blackout"), st.has("batterybank") ? "0%" : String.format("%.0f%%", st.blackoutRisk() * 100),
                Palette.RED, x + 3 * (bw + 10), y, bw, 50);

        int cols = 3, gap = 10;
        int cw = (w - gap * (cols - 1)) / cols;
        int ch = (h - 64 - gap) / 2;
        List<Infra> items = InfraCatalog.all();
        for (int i = 0; i < items.size(); i++) {
            Infra it = items.get(i);
            int cxx = x + (i % cols) * (cw + gap);
            int cyy = y + 62 + (i / cols) * (ch + gap);
            card(ui, st, it, cxx, cyy, cw, ch);
        }
    }

    private void card(Ui ui, GameState st, Infra it, int x, int y, int w, int h) {
        int owned = st.infra(it.id);
        boolean maxed = owned >= it.max;
        boolean levelOk = st.level >= it.reqLevel;
        boolean afford = st.cash >= it.cost;
        boolean can = !maxed && levelOk && afford;

        ui.fill(x, y, w, h, owned > 0 ? new Color(0x0E, 0x1D, 0x24) : new Color(0x0E, 0x18, 0x26));
        ui.border(x, y, w, h, owned > 0 ? new Color(0x2B, 0x6D, 0x84) : Palette.LINE, 2);

        Icons.draw(ui, it.id, x + w - 74, y + 32, 52, Palette.alpha(owned > 0 ? Palette.CYAN : Palette.LINE2, 150));
        ui.textClip(it.name(), x + 12, y + 10, w - 30, 13, Palette.WHITE);
        ui.textRight(I18n.t("infra.owned", "n", owned), x + w - 12, y + 12, 10, Palette.CYAN);
        ui.wrap(it.desc(), x + 12, y + 32, w - 90, 9, Palette.DIM, 13);

        ui.text(I18n.t("infra.max", "n", it.max), x + 12, y + h - 40, 9, Palette.DIMMER);
        if (!levelOk) ui.text(I18n.t("infra.reqLevel", "n", it.reqLevel), x + 12, y + h - 26, 9, Palette.AMBER);
        else ui.text(I18n.money(it.cost), x + 12, y + h - 26, 11, Palette.AMBER);

        if (maxed) {
            ui.textRight(I18n.t("infra.max", "n", it.max), x + w - 12, y + h - 32, 10, Palette.DIMMER);
        } else if (ui.button(I18n.t("infra.install"), x + w - 120, y + h - 42, 108, 32,
                Ui.Kind.PRIMARY, can, 10)) {
            st.spend(it.cost, I18n.t("finance.infraSpend"));
            st.infra.put(it.id, owned + 1);
            screen.toast(I18n.t("infra.installed", "name", it.name()), 1);
            Audio.accept();
        }
    }
}

/* ==================================================================== *
 *  FINANÇAS
 * ==================================================================== */
final class FinancePanel implements Panel {
    private final GameScreen screen;

    FinancePanel(GameScreen screen) {
        this.screen = screen;
    }

    @Override
    public String id() { return "finance"; }

    @Override
    public String titleKey() { return "finance.title"; }

    @Override
    public String shortKey() { return "tab.finance"; }

    @Override
    public String subKey() { return "finance.sub"; }

    @Override
    public void render(Ui ui, int x, int y, int w, int h) {
        GameState st = screen.st;
        int leftW = 560;
        int bw = (leftW - 10) / 2;

        Widgets.stat(ui, I18n.t("finance.cash"), I18n.money(st.cash), st.cash < 0 ? Palette.RED : Palette.GREEN,
                x, y, bw, 54);
        Widgets.stat(ui, I18n.t("finance.debt"), I18n.money(st.debt), Palette.RED, x + bw + 10, y, bw, 54);
        Widgets.stat(ui, I18n.t("finance.assets"), I18n.money(st.assetsValue()), Palette.CYAN,
                x, y + 62, bw, 54);
        Widgets.stat(ui, I18n.t("finance.daily"), I18n.money(st.dailyCosts()), Palette.AMBER,
                x + bw + 10, y + 62, bw, 54);

        /* empréstimo */
        int ly = y + 128;
        ui.fill(x, ly, leftW, 134, Palette.PANEL2);
        ui.border(x, ly, leftW, 134, Palette.LINE, 2);
        ui.text(I18n.t("finance.loan"), x + 12, ly + 9, 11, Palette.DIM);
        ui.textRight(I18n.t("finance.loanRate", "v", String.format("%.1f%%", st.interestRate() * 100)),
                x + leftW - 12, ly + 10, 9, Palette.DIMMER);
        ui.text(I18n.t("finance.credit") + ": " + I18n.money(st.creditAvailable()), x + 12, ly + 26, 10, Palette.CYAN);

        double[] offers = {1000, 3000, 8000};
        for (int i = 0; i < offers.length; i++) {
            double amount = Math.min(offers[i], st.creditAvailable());
            boolean ok = amount >= 100 && st.creditAvailable() > 0;
            if (ui.button(I18n.t("finance.loanTake", "v", I18n.moneyShort(amount)),
                    x + 12 + i * 174, ly + 46, 164, 38, Ui.Kind.PRIMARY, ok, 10)) {
                st.takeLoan(amount);
                screen.toast(I18n.t("finance.loanDone", "v", I18n.money(amount)), 1);
                Audio.coin();
            }
        }

        if (st.debt > 0) {
            double repay = Math.min(st.debt, st.cash);
            if (ui.button(I18n.t("finance.loanRepay", "v", I18n.moneyShort(repay)),
                    x + 12, ly + 94, 230, 32, Ui.Kind.GOOD, repay > 0, 10)) {
                st.repay(repay);
                screen.toast(I18n.t("finance.loanRepayDone", "v", I18n.money(repay)), 1);
                Audio.coin();
            }
            ui.textRight(I18n.t("finance.debt") + ": " + I18n.money(st.debt), x + leftW - 12, ly + 102, 10, Palette.RED);
        } else {
            ui.text(I18n.t("finance.loanNone"), x + 12, ly + 102, 10, Palette.GREEN);
        }
        if (st.negativeDays > 0) {
            ui.textRight(I18n.t("finance.bankruptWarn", "n", Math.max(1, 3 - st.negativeDays)),
                    x + leftW - 12, ly + 102, 10, Palette.RED);
        }

        /* resumo */
        int sy = ly + 144;
        int sh2 = Math.max(70, h - (sy - y));
        ui.fill(x, sy, leftW, sh2, Palette.PANEL2);
        ui.border(x, sy, leftW, sh2, Palette.LINE, 2);
        ui.text(I18n.t("finance.profit"), x + 12, sy + 8, 10, Palette.DIM);
        double profit = st.totalRevenue - st.totalExpense;
        ui.textRight(I18n.money(profit), x + leftW - 12, sy + 8, 11, profit >= 0 ? Palette.GREEN : Palette.RED);
        ui.kv(I18n.t("finance.revenue"), I18n.money(st.totalRevenue), x + 12, sy + 28, leftW - 24, Palette.GREEN);
        ui.kv(I18n.t("finance.expense"), I18n.money(st.totalExpense), x + 12, sy + 46, leftW - 24, Palette.RED);
        ui.kv(I18n.t("finance.netWorth"), I18n.money(st.netWorth()), x + 12, sy + 64, leftW - 24, Palette.CYAN);

        /* gráfico + extrato */
        int rx = x + leftW + 16, rw = w - leftW - 16;
        ui.fill(rx, y, rw, 132, Palette.PANEL2);
        ui.border(rx, y, rw, 132, Palette.LINE, 2);
        ui.text(I18n.t("finance.chart"), rx + 12, y + 8, 10, Palette.DIM);
        chart(ui, st, rx + 12, y + 30, rw - 24, 92);

        int ly2 = y + 142;
        int lh = h - 146;
        ui.fill(rx, ly2, rw, lh, Palette.PANEL2);
        ui.border(rx, ly2, rw, lh, Palette.LINE, 2);
        ui.text(I18n.t("finance.ledger"), rx + 12, ly2 + 8, 10, Palette.DIM);
        ui.clip(rx + 2, ly2 + 24, rw - 4, lh - 28);
        if (st.ledger.isEmpty()) {
            ui.text(I18n.t("finance.empty"), rx + 14, ly2 + 34, 10, Palette.DIMMER);
        }
        for (int i = 0; i < Math.min(8, st.ledger.size()); i++) {
            chipforge.core.Ledger l = st.ledger.get(i);
            int ry = ly2 + 28 + i * 20;
            ui.textClip(l.label, rx + 12, ry, rw - 160, 9, Palette.DIM);
            ui.textRight(I18n.money(l.amount), rx + rw - 12, ry, 9,
                    l.amount >= 0 ? Palette.GREEN : Palette.RED);
        }
        ui.noClip();
    }

    private void chart(Ui ui, GameState st, int x, int y, int w, int h) {
        List<Double> hist = new ArrayList<>(st.cashHistory);
        while (hist.size() > 14) hist.remove(0);
        if (hist.isEmpty()) hist.add(st.cash);
        double max = 1;
        for (double v : hist) max = Math.max(max, Math.abs(v));
        int n = hist.size();
        int gap = 6;
        int bw = Math.min(46, Math.max(8, (w - gap * (n - 1)) / Math.max(1, n)));
        int totalW = n * bw + (n - 1) * gap;
        int startX = x + Math.max(0, (w - totalW) / 2);
        int zero = y + h / 2;
        ui.fill(x, zero, w, 1, Palette.LINE);
        for (int i = 0; i < n; i++) {
            double v = hist.get(i);
            int bh = (int) Math.max(2, Math.abs(v) / max * (h / 2 - 4));
            int bx = startX + i * (bw + gap);
            Color c = v < 0 ? Palette.RED : (i == n - 1 ? Palette.CYAN : new Color(0x2B, 0x6D, 0x84));
            if (v >= 0) {
                ui.fill(bx, zero - bh, bw, bh, c);
                ui.fill(bx, zero - bh, bw, 2, Palette.alpha(Palette.WHITE, 90));
            } else {
                ui.fill(bx, zero, bw, bh, c);
            }
        }
        ui.text(I18n.moneyShort(max), x + 2, y, 8, Palette.DIMMER);
        ui.textRight(I18n.moneyShort(hist.get(hist.size() - 1)), x + w - 2, y, 8,
                hist.get(hist.size() - 1) < 0 ? Palette.RED : Palette.CYAN);
    }
}
