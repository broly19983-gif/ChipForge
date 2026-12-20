package chipforge.core;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Três idiomas: português (BR), inglês e espanhol. Fallback sempre para pt-BR. */
public final class I18n {

    public enum Lang {
        PT("pt-BR", "Português (BR)", "pt", "BR"),
        EN("en", "English", "en", "US"),
        ES("es", "Español", "es", "ES");

        public final String code, label, l, c;

        Lang(String code, String label, String l, String c) {
            this.code = code;
            this.label = label;
            this.l = l;
            this.c = c;
        }

        public static Lang of(String code) {
            for (Lang x : values()) if (x.code.equals(code)) return x;
            return PT;
        }
    }

    private static Lang lang = Lang.PT;

    private I18n() {}

    public static Lang lang() { return lang; }

    /** idioma do sistema (com fallback para português) */
    public static Lang detect() {
        String l = Locale.getDefault().getLanguage();
        if (l != null) {
            if (l.startsWith("pt")) return Lang.PT;
            if (l.startsWith("es")) return Lang.ES;
            if (l.startsWith("en")) return Lang.EN;
        }
        return Lang.PT;
    }

    public static void set(Lang l) { if (l != null) lang = l; }

    private static final Map<String, Map<String, String>> D = new LinkedHashMap<>();
    private static final Map<String, String> PT = new LinkedHashMap<>();
    private static final Map<String, String> EN = new LinkedHashMap<>();
    private static final Map<String, String> ES = new LinkedHashMap<>();

    static {
        D.put("pt-BR", PT);
        D.put("en", EN);
        D.put("es", ES);
        fillPt();
        fillEn();
        fillEs();
        fillTech();
        fillExtra();
    }

    public static String t(String key) {
        Map<String, String> m = D.get(lang.code);
        if (m != null && m.containsKey(key)) return m.get(key);
        if (PT.containsKey(key)) return PT.get(key);
        return key;
    }

    /** t("x", "n", 5, "money", "R$ 10") substitui {n} e {money} */
    public static String t(String key, Object... kv) {
        String s = t(key);
        if (kv != null) {
            for (int i = 0; i + 1 < kv.length; i += 2) {
                s = s.replace("{" + kv[i] + "}", String.valueOf(kv[i + 1]));
            }
        }
        return s;
    }

    /* ---------------- números ---------------- */

    private static DecimalFormat df() {
        DecimalFormatSymbols s = new DecimalFormatSymbols(new Locale(lang.l, lang.c));
        DecimalFormat f = new DecimalFormat("#,##0", s);
        return f;
    }

    public static String num(long v) {
        return df().format(v);
    }

    public static String money(double v) {
        long n = Math.round(Math.abs(v));
        return (v < -0.5 ? "-" : "") + "R$ " + df().format(n);
    }

    public static String moneyShort(double v) {
        double a = Math.abs(v);
        String sign = v < -0.5 ? "-" : "";
        if (a >= 1_000_000) return sign + "R$ " + String.format(new Locale(lang.l, lang.c), "%.1fM", a / 1_000_000);
        if (a >= 100_000) return sign + "R$ " + String.format(new Locale(lang.l, lang.c), "%.0fk", a / 1000);
        if (a >= 10_000) return sign + "R$ " + String.format(new Locale(lang.l, lang.c), "%.1fk", a / 1000);
        return money(v);
    }

    public static String pct(double v) {
        return Math.round(v * 100) + "%";
    }

    public static String dayLabel(int d) {
        return t("hud.dayN", "n", d);
    }

    /* ================================================================== *
     *  PORTUGUÊS
     * ================================================================== */
    private static void fillPt() {
        Map<String, String> m = PT;
        m.put("app.title", "CHIPFORGE");
        m.put("menu.tagline", "OFICINA DE HARDWARE");
        m.put("menu.new", "Novo Jogo");
        m.put("menu.load", "Carregar / Salvar");
        m.put("menu.settings", "Configurações");
        m.put("menu.hint", "Setas para escolher · Enter confirma · mouse ou toque");
        m.put("menu.version", "v1.0 · pixel edition");
        m.put("menu.controls", "teclado + mouse/toque");

        m.put("common.cancel", "Cancelar");
        m.put("common.confirm", "Confirmar");
        m.put("common.close", "Fechar");
        m.put("common.back", "Voltar");
        m.put("common.save", "Salvar");
        m.put("common.load", "Carregar");
        m.put("common.delete", "Apagar");
        m.put("common.yes", "Sim");
        m.put("common.no", "Não");
        m.put("common.ok", "OK");
        m.put("common.none", "nenhum");
        m.put("common.buy", "Comprar");
        m.put("common.sell", "Vender");
        m.put("common.cost", "custo");
        m.put("common.price", "preço");
        m.put("common.day", "dia");
        m.put("common.days", "dias");
        m.put("common.units", "unid.");
        m.put("common.left", "restam");
        m.put("common.each", "cada");
        m.put("common.total", "total");
        m.put("common.lvl", "Nv.");
        m.put("common.notEnoughCash", "Dinheiro insuficiente.");
        m.put("common.locked", "Bloqueado");
        m.put("common.owned", "em estoque");
        m.put("common.perDay", "por dia");
        m.put("common.parts", "peças");
        m.put("common.empty", "Nada aqui ainda.");
        m.put("common.page", "Página {a}/{b}");

        m.put("hud.day", "Dia");
        m.put("hud.dayN", "Dia {n}");
        m.put("hud.level", "Nível");
        m.put("hud.cash", "Caixa");
        m.put("hud.score", "Pontos");
        m.put("hud.rep", "Reputação");
        m.put("hud.hours", "Horas hoje");
        m.put("hud.nextDay", "Dormir");
        m.put("hud.saved", "Salvo");

        m.put("tabs.workshop", "Oficina");
        m.put("tabs.contracts", "Contratos");
        m.put("tabs.market", "Mercado");
        m.put("tabs.team", "Equipe");
        m.put("tabs.research", "Pesquisa");
        m.put("tabs.infra", "Infra");
        m.put("tabs.finance", "Finanças");

        m.put("scene.sub", "Quarto-oficina · {city}");
        m.put("scene.city", "Rio de Janeiro");

        m.put("settings.title", "Configurações");
        m.put("settings.language", "Idioma");
        m.put("settings.audio", "Som");
        m.put("settings.sfx", "Efeitos sonoros");
        m.put("settings.music", "Música de fundo");
        m.put("settings.reset", "Apagar todos os saves");
        m.put("settings.resetConfirm", "Apagar TODOS os saves deste computador? Não dá para desfazer.");
        m.put("settings.resetDone", "Saves apagados.");
        m.put("settings.saved", "Configurações salvas.");
        m.put("settings.keys", "Teclas: 1-7 seções · Espaço teste · Esc fecha · S salva · M som");

        m.put("saves.title", "Carregar / Salvar");
        m.put("saves.slot", "Slot {n}");
        m.put("saves.empty", "Slot vazio");
        m.put("saves.autosave", "automático");
        m.put("saves.noGame", "Nenhum jogo em andamento. Comece um Novo Jogo.");
        m.put("saves.saved", "Jogo salvo no slot {n}.");
        m.put("saves.loaded", "Jogo carregado.");
        m.put("saves.deleted", "Slot {n} apagado.");
        m.put("saves.overwrite", "Sobrescrever o slot {n}?");
        m.put("saves.corrupt", "Save inválido ou de outra versão.");
        m.put("saves.slotInfo", "{day} · Nv.{lvl} · {money} · {score} pts");

        m.put("tier.S", "S");
        m.put("tier.A", "A");
        m.put("tier.B", "B");
        m.put("tier.C", "C");

        m.put("cat.cpu", "Processador");
        m.put("cat.gpu", "Placa de vídeo");
        m.put("cat.mobo", "Placa-mãe");
        m.put("cat.ram", "Memória RAM");
        m.put("cat.cooler", "Cooler");
        m.put("cat.psu", "Fonte");
        m.put("cat.storage", "Armazenamento");
        m.put("cat.case", "Gabinete");
        m.put("cat.monitor", "Monitor");

        m.put("model.office", "Home Office");
        m.put("model.gamer", "Gamer");
        m.put("model.creator", "Creator");
        m.put("model.workstation", "Workstation");

        m.put("persona.gamer", "Gamer");
        m.put("persona.gamer.desc", "Quer FPS alto e RGB. Olha a placa de vídeo primeiro.");
        m.put("persona.streamer", "Streamer");
        m.put("persona.streamer.desc", "Transmite ao vivo: precisa de CPU forte e cooler silencioso.");
        m.put("persona.creator", "Criador 3D");
        m.put("persona.creator.desc", "Renderiza e edita vídeo. RAM e processador valem ouro.");
        m.put("persona.office", "Home office");
        m.put("persona.office.desc", "Planilha e videochamada. Quer gastar pouco e não ter dor de cabeça.");
        m.put("persona.student", "Estudante");
        m.put("persona.student.desc", "Aulas e jogos leves. Orçamento curto, prazo elástico.");
        m.put("persona.dev", "Dev / IA");
        m.put("persona.dev.desc", "Compila e treina modelos. Muita RAM e disco rápido.");
        m.put("persona.audio", "Produtor musical");
        m.put("persona.audio.desc", "Baixa latência e silêncio absoluto. Fonte e cooler importam.");
        m.put("persona.family", "Família");
        m.put("persona.family.desc", "PC para a casa toda. Confiabilidade acima de tudo.");

        m.put("workshop.title", "Oficina de montagem");
        m.put("workshop.sub", "Encaixe as peças certas, passe no teste de bancada e entregue.");
        m.put("workshop.noContract", "Nenhum contrato aceito ainda.");
        m.put("workshop.goContracts", "Ver contratos");
        m.put("workshop.contracts", "Contratos em produção");
        m.put("workshop.slots", "Componentes do PC");
        m.put("workshop.slotEmpty", "vazio — clique para escolher");
        m.put("workshop.choose", "Escolher peça");
        m.put("workshop.stock", "estoque");
        m.put("workshop.buyInstall", "Comprar e instalar");
        m.put("workshop.install", "Instalar");
        m.put("workshop.remove", "Remover");
        m.put("workshop.build", "Montar unidade");
        m.put("workshop.benchTest", "Montar + testar");
        m.put("workshop.hoursCost", "leva {h}h");
        m.put("workshop.hoursLeft", "{h}h restantes hoje");
        m.put("workshop.nextDay", "Dormir / próximo dia");
        m.put("workshop.quality", "Qualidade");
        m.put("workshop.estimate", "Estimativa");
        m.put("workshop.avgTier", "Nível médio das peças");
        m.put("workshop.required", "exigido");
        m.put("workshop.fit", "Afinidade com o cliente");
        m.put("workshop.power", "Consumo / fonte");
        m.put("workshop.thermal", "Calor / cooler");
        m.put("workshop.compat", "Compatibilidade");
        m.put("workshop.progress", "Progresso");
        m.put("workshop.unitsDone", "{a}/{b} unidades");
        m.put("workshop.missing", "Faltam peças");
        m.put("workshop.buyAll", "Comprar tudo que falta");
        m.put("workshop.suggest", "Sugerir peças");
        m.put("workshop.suggestNeed", "Requer pesquisa IA de Compatibilidade");
        m.put("workshop.incompatible", "Incompatível");
        m.put("workshop.overheat", "Vai esquentar");
        m.put("workshop.psuWeak", "Fonte fraca");
        m.put("workshop.noStock", "sem estoque");
        m.put("workshop.inStock", "{n} em estoque");
        m.put("workshop.fillAll", "Preencha todos os componentes.");
        m.put("workshop.cancelContract", "Abandonar contrato");
        m.put("workshop.cancelWarn", "Abandonar aplica multa de {fee} e perde reputação. Continuar?");
        m.put("workshop.openPicker", "Escolher");
        m.put("workshop.currentUnit", "Unidade atual");
        m.put("workshop.needPart", "Falta peça");
        m.put("workshop.ok", "Tudo compatível");
        m.put("workshop.tab_hint", "Clique num slot para trocar a peça");
        m.put("workshop.summary", "Resumo do pedido");
        m.put("workshop.client", "Cliente");
        m.put("workshop.payment", "Pagamento/unid.");
        m.put("workshop.deadline", "Prazo");
        m.put("workshop.late", "ATRASADO");
        m.put("workshop.daysLeft", "restam {d} dias");
        m.put("workshop.overdue", "{d}d de atraso");
        m.put("workshop.salary", "Salários/dia");

        m.put("bench.title", "Teste de bancada");
        m.put("bench.sub", "Pare o marcador na faixa verde para calibrar tensão e clock.");
        m.put("bench.hint", "ESPAÇO ou clique para parar");
        m.put("bench.voltage", "Tensão");
        m.put("bench.clock", "Clock");
        m.put("bench.temp", "Temp.");
        m.put("bench.perfect", "PERFEITO!");
        m.put("bench.good", "BOM");
        m.put("bench.ok", "ACEITÁVEL");
        m.put("bench.bad", "INSTÁVEL");
        m.put("bench.stop", "Parar");
        m.put("bench.result", "Nota do teste: {v}");
        m.put("bench.auto", "O teste falhou: unidade enviada com clock conservador.");

        m.put("contracts.title", "Contratos");
        m.put("contracts.sub", "Prazo e valor calculados pelo modelo e pela quantidade pedida.");
        m.put("contracts.offers", "Pedidos disponíveis");
        m.put("contracts.active", "Em produção");
        m.put("contracts.accept", "Aceitar");
        m.put("contracts.deadline", "Prazo");
        m.put("contracts.deadlineVal", "{d} dias (até dia {end})");
        m.put("contracts.reward", "Pagamento");
        m.put("contracts.perUnit", "{v} por unidade");
        m.put("contracts.qty", "Quantidade");
        m.put("contracts.model", "Modelo");
        m.put("contracts.minQuality", "Qualidade mín.");
        m.put("contracts.repReq", "Reputação exigida");
        m.put("contracts.noOffers", "Sem pedidos novos. Durma para o mercado se mexer.");
        m.put("contracts.accepted", "Contrato aceito: {name}");
        m.put("contracts.late", "ATRASADO");
        m.put("contracts.slotsFull", "Limite de contratos ativos atingido ({n}).");
        m.put("contracts.estHours", "~{h}h de montagem");
        m.put("contracts.fair", "valor justo");
        m.put("contracts.penalty", "Multa por atraso {v}/dia");
        m.put("contracts.open", "Ver na oficina");
        m.put("contracts.needRep", "Precisa de {n} de reputação");
        m.put("contracts.completed", "Contrato concluído: {name}");
        m.put("contracts.failed", "Contrato falhou: {name}");
        m.put("contracts.bonus", "Bônus de pontualidade +{v}");
        m.put("contracts.units", "{a}/{b} prontas");
        m.put("contracts.client", "Cliente");

        m.put("market.title", "Mercado de peças");
        m.put("market.sub", "Preços mudam a cada dia. Estoque e gerações variam com o nível.");
        m.put("market.gen", "Geração {n}");
        m.put("market.trendUp", "subindo");
        m.put("market.trendDown", "caindo");
        m.put("market.trendFlat", "estável");
        m.put("market.buy1", "Comprar");
        m.put("market.buy5", "+5");
        m.put("market.sell", "Vender");
        m.put("market.bought", "Comprou {n}× {name}.");
        m.put("market.sold", "Vendeu 1× {name} por {v}.");
        m.put("market.bulk", "Atacado −{v}");
        m.put("market.noParts", "Nenhuma peça nesse filtro.");
        m.put("market.stock", "Estoque");
        m.put("market.outOfStock", "Fornecedor sem estoque hoje");
        m.put("market.brand", "Marca");
        m.put("market.perk", "Diferencial");
        m.put("market.reqLevel", "Nível {n}");
        m.put("market.filters", "Categoria");
        m.put("market.sort", "Ordenar: {v}");
        m.put("market.sortPrice", "preço");
        m.put("market.sortTier", "nível");
        m.put("market.sortName", "nome");
        m.put("market.invTitle", "Seu estoque");
        m.put("market.invEmpty", "Sem peças no estoque.");
        m.put("market.levelLocked", "Libera no nível {n}");
        m.put("market.unitPrice", "un.");

        m.put("team.title", "Equipe");
        m.put("team.sub", "Cada pessoa reduz tempo, melhora qualidade ou valoriza os contratos.");
        m.put("team.candidates", "Candidatos");
        m.put("team.hired", "Contratados ({a}/{b})");
        m.put("team.hire", "Contratar");
        m.put("team.fire", "Demitir");
        m.put("team.salary", "Salário {v}/dia");
        m.put("team.hireCost", "Taxa {v}");
        m.put("team.skill", "Habilidade {v}/5");
        m.put("team.payroll", "Folha de pagamento: {v}/dia");
        m.put("team.noCandidates", "Ninguém disponível. Novos candidatos a cada dia.");
        m.put("team.noHired", "Ninguém contratado ainda.");
        m.put("team.hiredMsg", "Contratado: {name}");
        m.put("team.firedMsg", "Demitido: {name}");
        m.put("team.full", "Sem espaço. Melhore a infraestrutura.");
        m.put("team.roles.builder", "Técnico de montagem");
        m.put("team.roles.tech", "Diagnóstico");
        m.put("team.roles.sales", "Comercial");
        m.put("team.roles.researcher", "Pesquisador");
        m.put("team.roles.electrician", "Eletrotécnico");
        m.put("team.eff.builder", "−{v} no tempo de montagem");
        m.put("team.eff.tech", "+{v} de qualidade fixa");
        m.put("team.eff.sales", "+{v} no pagamento");
        m.put("team.eff.researcher", "+{v} P&D por dia");
        m.put("team.eff.electrician", "−{v} na conta de luz");
        m.put("team.capacity", "Vagas de trabalho");
        m.put("team.capacityVal", "{a} de {b}");
        m.put("team.benches", "Bancadas");

        m.put("research.title", "Pesquisa e desenvolvimento");
        m.put("research.sub", "Gaste P&D e dinheiro para destravar tecnologia.");
        m.put("research.points", "Pontos de P&D");
        m.put("research.perDay", "+{v} por dia");
        m.put("research.unlock", "Pesquisar");
        m.put("research.done", "Concluído");
        m.put("research.needLevel", "Requer nível {n}");
        m.put("research.needRp", "Requer {n} P&D");
        m.put("research.needMoney", "Custa {v}");
        m.put("research.requires", "Requer: {v}");
        m.put("research.completed", "Pesquisa concluída: {name}");
        m.put("research.noRp", "P&D insuficiente.");
        m.put("research.req", "Pré-requisito");

        m.put("infra.title", "Infraestrutura");
        m.put("infra.sub", "Placas solares, baterias e bancadas mantêm a oficina viva e barata.");
        m.put("infra.energy", "Energia");
        m.put("infra.use", "Consumo diário");
        m.put("infra.kwh", "{v} kWh/dia");
        m.put("infra.solar", "Geração solar");
        m.put("infra.bill", "Conta de luz");
        m.put("infra.billVal", "{v}/dia");
        m.put("infra.blackout", "Risco de apagão");
        m.put("infra.blackoutVal", "{v}/dia");
        m.put("infra.protect", "Bateria cobre {v}");
        m.put("infra.install", "Instalar");
        m.put("infra.owned", "Instalado {n}×");
        m.put("infra.max", "Máximo {n}");
        m.put("infra.reqLevel", "Nível {n}");
        m.put("infra.installed", "{name} instalado.");
        m.put("infra.blackoutMsg", "APAGÃO! {h}h perdidas e {money} de prejuízo.");
        m.put("infra.blackoutSafe", "Apagão evitado pela bateria!");
        m.put("infra.effect", "Efeito");
        m.put("infra.items.solar", "Placa solar");
        m.put("infra.items.solar.desc", "Gera {v} kWh/dia e reduz a conta de luz.");
        m.put("infra.items.battery", "Banco de baterias");
        m.put("infra.items.battery.desc", "Cobre {v} de consumo em apagões.");
        m.put("infra.items.bench", "Bancada extra");
        m.put("infra.items.bench.desc", "+1 vaga de trabalho e +2h por dia.");
        m.put("infra.items.ac", "Ar-condicionado");
        m.put("infra.items.ac.desc", "−{v} de calor: qualidade sobe em dias quentes.");
        m.put("infra.items.fiber", "Fibra dedicada");
        m.put("infra.items.fiber.desc", "+{v} P&D/dia e pedidos melhores.");
        m.put("infra.items.rack", "Rack de teste");
        m.put("infra.items.rack.desc", "+{v} de precisão no teste de bancada.");

        m.put("finance.title", "Finanças");
        m.put("finance.sub", "Fluxo de caixa, dívidas e risco de falência.");
        m.put("finance.cash", "Caixa");
        m.put("finance.debt", "Dívida");
        m.put("finance.assets", "Patrimônio");
        m.put("finance.daily", "Custos diários");
        m.put("finance.revenue", "Receita total");
        m.put("finance.expense", "Despesa total");
        m.put("finance.profit", "Lucro");
        m.put("finance.loan", "Empréstimo");
        m.put("finance.loanTake", "Pegar {v}");
        m.put("finance.loanRate", "Juros {v}/dia");
        m.put("finance.loanRepay", "Pagar {v}");
        m.put("finance.loanMax", "Limite de crédito atingido.");
        m.put("finance.loanDone", "Empréstimo de {v} aprovado.");
        m.put("finance.loanRepayDone", "Pagou {v} da dívida.");
        m.put("finance.loanNone", "Sem dívidas. Parabéns!");
        m.put("finance.ledger", "Últimos lançamentos");
        m.put("finance.chart", "Caixa nos últimos 14 dias");
        m.put("finance.bankruptWarn", "FALÊNCIA EM {n} DIAS");
        m.put("finance.rent", "Aluguel do quarto");
        m.put("finance.energy", "Energia elétrica");
        m.put("finance.wages", "Salários");
        m.put("finance.interest", "Juros");
        m.put("finance.sales", "Vendas de PCs");
        m.put("finance.parts", "Compra de peças");
        m.put("finance.infraSpend", "Infraestrutura");
        m.put("finance.researchSpend", "Pesquisa");
        m.put("finance.fines", "Multas");
        m.put("finance.empty", "Sem lançamentos.");
        m.put("finance.credit", "Crédito disponível");
        m.put("finance.netWorth", "Patrimônio líquido");

        m.put("day.advanced", "Dia {n}. Custos pagos: {v}.");
        m.put("day.energy", "Energia −{v}");
        m.put("day.wages", "Salários −{v}");
        m.put("day.rent", "Aluguel −{v}");
        m.put("day.interest", "Juros −{v}");
        m.put("day.offers", "Novos pedidos chegaram.");
        m.put("day.heat", "Hoje está {t}°C na oficina.");
        m.put("day.weekend", "Fim de semana: mais pedidos gamer.");
        m.put("day.title", "Novo dia");
        m.put("day.needSleep", "Sem horas suficientes: o dia terminou.");

        m.put("level.name1", "Quarto emprestado");
        m.put("level.name2", "Boca de rua");
        m.put("level.name3", "Loja pequena");
        m.put("level.name4", "Oficina conhecida");
        m.put("level.name5", "Referência do bairro");
        m.put("level.name6", "Loja premium");
        m.put("level.name7", "Centro de montagem");
        m.put("level.name8", "Rede regional");
        m.put("level.name9", "Marca nacional");
        m.put("level.name10", "Lenda do hardware");
        m.put("level.upTitle", "NÍVEL {n}");
        m.put("level.upSub", "{name} · contratos maiores e peças de geração nova.");
        m.put("level.progress", "{a}/{b} reputação");
        m.put("level.desc", "Modelos maiores, prazos mais curtos, clientes mais exigentes.");

        m.put("gameover.title", "FALÊNCIA");
        m.put("gameover.sub", "O caixa ficou negativo por dias demais e os credores tomaram a oficina.");
        m.put("gameover.score", "Pontuação final");
        m.put("gameover.level", "Nível alcançado");
        m.put("gameover.days", "Dias no mercado");
        m.put("gameover.restart", "Recomeçar");
        m.put("gameover.menu", "Menu inicial");
        m.put("gameover.winTitle", "LENDA DO HARDWARE");
        m.put("gameover.winSub", "Você dominou o mercado de hardware do quarto ao país inteiro.");
        m.put("gameover.continue", "Continuar jogando");

        m.put("quit.title", "Sair para o menu?");
        m.put("quit.sub", "O progresso não salvo será perdido.");
        m.put("quit.saveExit", "Salvar e sair");
        m.put("quit.exit", "Sair sem salvar");

        m.put("help.title", "Como jogar");
        m.put("help.body", "Aceite contratos, compre peças no mercado, monte os PCs na oficina e passe no teste de bancada. Prazos curtos e qualidade alta dão pontos e reputação. Cuide do caixa: sem dinheiro, falência.");
        m.put("help.keys", "1-7 seções · Espaço no teste · Esc fecha · S salva · M som");

        m.put("toast.saved", "Jogo salvo.");
        m.put("toast.autosaved", "Salvo automaticamente.");
        m.put("toast.levelup", "Subiu de nível!");
        m.put("toast.negative", "Caixa negativo! Venda peças ou peça empréstimo.");
        m.put("toast.blackout", "Apagão!");
        m.put("toast.noHours", "Sem horas hoje. Durma para continuar.");
        m.put("toast.needMoney", "Dinheiro insuficiente.");
        m.put("toast.nothing", "Nada para fazer aqui.");
        m.put("toast.height", "Quarto quente: −{v} qualidade.");
    }

    /* ================================================================== *
     *  ENGLISH
     * ================================================================== */
    private static void fillEn() {
        Map<String, String> m = EN;
        m.put("app.title", "CHIPFORGE");
        m.put("menu.tagline", "HARDWARE WORKSHOP");
        m.put("menu.new", "New Game");
        m.put("menu.load", "Load / Save");
        m.put("menu.settings", "Settings");
        m.put("menu.hint", "Arrows to choose · Enter confirms · mouse or touch");
        m.put("menu.version", "v1.0 · pixel edition");
        m.put("menu.controls", "keyboard + mouse/touch");

        m.put("common.cancel", "Cancel");
        m.put("common.confirm", "Confirm");
        m.put("common.close", "Close");
        m.put("common.back", "Back");
        m.put("common.save", "Save");
        m.put("common.load", "Load");
        m.put("common.delete", "Delete");
        m.put("common.yes", "Yes");
        m.put("common.no", "No");
        m.put("common.ok", "OK");
        m.put("common.none", "none");
        m.put("common.buy", "Buy");
        m.put("common.sell", "Sell");
        m.put("common.cost", "cost");
        m.put("common.price", "price");
        m.put("common.day", "day");
        m.put("common.days", "days");
        m.put("common.units", "units");
        m.put("common.left", "left");
        m.put("common.each", "each");
        m.put("common.total", "total");
        m.put("common.lvl", "Lv.");
        m.put("common.notEnoughCash", "Not enough cash.");
        m.put("common.locked", "Locked");
        m.put("common.owned", "in stock");
        m.put("common.perDay", "per day");
        m.put("common.parts", "parts");
        m.put("common.empty", "Nothing here yet.");
        m.put("common.page", "Page {a}/{b}");

        m.put("hud.day", "Day");
        m.put("hud.dayN", "Day {n}");
        m.put("hud.level", "Level");
        m.put("hud.cash", "Cash");
        m.put("hud.score", "Score");
        m.put("hud.rep", "Reputation");
        m.put("hud.hours", "Hours today");
        m.put("hud.nextDay", "Sleep");
        m.put("hud.saved", "Saved");

        m.put("tabs.workshop", "Workshop");
        m.put("tabs.contracts", "Contracts");
        m.put("tabs.market", "Market");
        m.put("tabs.team", "Team");
        m.put("tabs.research", "Research");
        m.put("tabs.infra", "Infra");
        m.put("tabs.finance", "Finance");

        m.put("scene.sub", "Bedroom workshop · {city}");
        m.put("scene.city", "Rio de Janeiro");

        m.put("settings.title", "Settings");
        m.put("settings.language", "Language");
        m.put("settings.audio", "Audio");
        m.put("settings.sfx", "Sound effects");
        m.put("settings.music", "Background music");
        m.put("settings.reset", "Delete all saves");
        m.put("settings.resetConfirm", "Delete ALL saves on this computer? This cannot be undone.");
        m.put("settings.resetDone", "Saves deleted.");
        m.put("settings.saved", "Settings saved.");
        m.put("settings.keys", "Keys: 1-7 sections · Space test · Esc closes · S saves · M sound");

        m.put("saves.title", "Load / Save");
        m.put("saves.slot", "Slot {n}");
        m.put("saves.empty", "Empty slot");
        m.put("saves.autosave", "autosave");
        m.put("saves.noGame", "No game in progress. Start a New Game.");
        m.put("saves.saved", "Game saved to slot {n}.");
        m.put("saves.loaded", "Game loaded.");
        m.put("saves.deleted", "Slot {n} deleted.");
        m.put("saves.overwrite", "Overwrite slot {n}?");
        m.put("saves.corrupt", "Invalid or outdated save.");
        m.put("saves.slotInfo", "{day} · Lv.{lvl} · {money} · {score} pts");

        m.put("tier.S", "S");
        m.put("tier.A", "A");
        m.put("tier.B", "B");
        m.put("tier.C", "C");

        m.put("cat.cpu", "CPU");
        m.put("cat.gpu", "Graphics card");
        m.put("cat.mobo", "Motherboard");
        m.put("cat.ram", "Memory");
        m.put("cat.cooler", "Cooler");
        m.put("cat.psu", "Power supply");
        m.put("cat.storage", "Storage");
        m.put("cat.case", "Case");
        m.put("cat.monitor", "Monitor");

        m.put("model.office", "Home Office");
        m.put("model.gamer", "Gamer");
        m.put("model.creator", "Creator");
        m.put("model.workstation", "Workstation");

        m.put("persona.gamer", "Gamer");
        m.put("persona.gamer.desc", "Wants high FPS and RGB. Looks at the GPU first.");
        m.put("persona.streamer", "Streamer");
        m.put("persona.streamer.desc", "Streams live: strong CPU and a quiet cooler.");
        m.put("persona.creator", "3D Creator");
        m.put("persona.creator.desc", "Renders and edits video. RAM and CPU are gold.");
        m.put("persona.office", "Home office");
        m.put("persona.office.desc", "Spreadsheets and video calls. Cheap and trouble-free.");
        m.put("persona.student", "Student");
        m.put("persona.student.desc", "Classes and light games. Short budget, loose deadline.");
        m.put("persona.dev", "Dev / AI");
        m.put("persona.dev.desc", "Compiles and trains models. Lots of RAM and fast storage.");
        m.put("persona.audio", "Music producer");
        m.put("persona.audio.desc", "Low latency and total silence. PSU and cooler matter.");
        m.put("persona.family", "Family");
        m.put("persona.family.desc", "A PC for the whole house. Reliability above all.");

        m.put("workshop.title", "Build bench");
        m.put("workshop.sub", "Fit the right parts, pass the bench test and deliver.");
        m.put("workshop.noContract", "No accepted contract yet.");
        m.put("workshop.goContracts", "See contracts");
        m.put("workshop.contracts", "Contracts in production");
        m.put("workshop.slots", "PC components");
        m.put("workshop.slotEmpty", "empty — click to choose");
        m.put("workshop.choose", "Choose part");
        m.put("workshop.stock", "stock");
        m.put("workshop.buyInstall", "Buy & install");
        m.put("workshop.install", "Install");
        m.put("workshop.remove", "Remove");
        m.put("workshop.build", "Build unit");
        m.put("workshop.benchTest", "Build + test");
        m.put("workshop.hoursCost", "takes {h}h");
        m.put("workshop.hoursLeft", "{h}h left today");
        m.put("workshop.nextDay", "Sleep / next day");
        m.put("workshop.quality", "Quality");
        m.put("workshop.estimate", "Estimate");
        m.put("workshop.avgTier", "Average part tier");
        m.put("workshop.required", "required");
        m.put("workshop.fit", "Client fit");
        m.put("workshop.power", "Draw / PSU");
        m.put("workshop.thermal", "Heat / cooler");
        m.put("workshop.compat", "Compatibility");
        m.put("workshop.progress", "Progress");
        m.put("workshop.unitsDone", "{a}/{b} units");
        m.put("workshop.missing", "Missing parts");
        m.put("workshop.buyAll", "Buy all missing");
        m.put("workshop.suggest", "Suggest parts");
        m.put("workshop.suggestNeed", "Requires Compatibility AI research");
        m.put("workshop.incompatible", "Incompatible");
        m.put("workshop.overheat", "Will overheat");
        m.put("workshop.psuWeak", "Weak PSU");
        m.put("workshop.noStock", "out of stock");
        m.put("workshop.inStock", "{n} in stock");
        m.put("workshop.fillAll", "Fill every component.");
        m.put("workshop.cancelContract", "Abandon contract");
        m.put("workshop.cancelWarn", "Abandoning applies a {fee} fine and loses reputation. Continue?");
        m.put("workshop.openPicker", "Choose");
        m.put("workshop.currentUnit", "Current unit");
        m.put("workshop.needPart", "Missing part");
        m.put("workshop.ok", "All compatible");
        m.put("workshop.tab_hint", "Click a slot to swap the part");
        m.put("workshop.summary", "Order summary");
        m.put("workshop.client", "Client");
        m.put("workshop.payment", "Pay/unit");
        m.put("workshop.deadline", "Deadline");
        m.put("workshop.late", "LATE");
        m.put("workshop.daysLeft", "{d} days left");
        m.put("workshop.overdue", "{d}d late");
        m.put("workshop.salary", "Wages/day");

        m.put("bench.title", "Bench test");
        m.put("bench.sub", "Stop the needle in the green band to calibrate voltage and clock.");
        m.put("bench.hint", "SPACE or click to stop");
        m.put("bench.voltage", "Voltage");
        m.put("bench.clock", "Clock");
        m.put("bench.temp", "Temp.");
        m.put("bench.perfect", "PERFECT!");
        m.put("bench.good", "GOOD");
        m.put("bench.ok", "OK");
        m.put("bench.bad", "UNSTABLE");
        m.put("bench.stop", "Stop");
        m.put("bench.result", "Test grade: {v}");
        m.put("bench.auto", "Test failed: unit shipped with conservative clock.");

        m.put("contracts.title", "Contracts");
        m.put("contracts.sub", "Deadline and pay come from the model and the quantity ordered.");
        m.put("contracts.offers", "Open requests");
        m.put("contracts.active", "In production");
        m.put("contracts.accept", "Accept");
        m.put("contracts.deadline", "Deadline");
        m.put("contracts.deadlineVal", "{d} days (by day {end})");
        m.put("contracts.reward", "Payout");
        m.put("contracts.perUnit", "{v} per unit");
        m.put("contracts.qty", "Quantity");
        m.put("contracts.model", "Model");
        m.put("contracts.minQuality", "Min. quality");
        m.put("contracts.repReq", "Reputation required");
        m.put("contracts.noOffers", "No new requests. Sleep so the market moves.");
        m.put("contracts.accepted", "Contract accepted: {name}");
        m.put("contracts.late", "LATE");
        m.put("contracts.slotsFull", "Active contract limit reached ({n}).");
        m.put("contracts.estHours", "~{h}h of assembly");
        m.put("contracts.fair", "fair value");
        m.put("contracts.penalty", "Late fee {v}/day");
        m.put("contracts.open", "Open in workshop");
        m.put("contracts.needRep", "Needs {n} reputation");
        m.put("contracts.completed", "Contract complete: {name}");
        m.put("contracts.failed", "Contract failed: {name}");
        m.put("contracts.bonus", "On-time bonus +{v}");
        m.put("contracts.units", "{a}/{b} done");
        m.put("contracts.client", "Client");

        m.put("market.title", "Parts market");
        m.put("market.sub", "Prices move daily. Stock and generations vary with level.");
        m.put("market.gen", "Generation {n}");
        m.put("market.trendUp", "rising");
        m.put("market.trendDown", "falling");
        m.put("market.trendFlat", "stable");
        m.put("market.buy1", "Buy");
        m.put("market.buy5", "+5");
        m.put("market.sell", "Sell");
        m.put("market.bought", "Bought {n}× {name}.");
        m.put("market.sold", "Sold 1× {name} for {v}.");
        m.put("market.bulk", "Bulk −{v}");
        m.put("market.noParts", "No part matches this filter.");
        m.put("market.stock", "Stock");
        m.put("market.outOfStock", "Supplier out of stock today");
        m.put("market.brand", "Brand");
        m.put("market.perk", "Perk");
        m.put("market.reqLevel", "Level {n}");
        m.put("market.filters", "Category");
        m.put("market.sort", "Sort: {v}");
        m.put("market.sortPrice", "price");
        m.put("market.sortTier", "tier");
        m.put("market.sortName", "name");
        m.put("market.invTitle", "Your stock");
        m.put("market.invEmpty", "No parts in stock.");
        m.put("market.levelLocked", "Unlocks at level {n}");
        m.put("market.unitPrice", "unit");

        m.put("team.title", "Team");
        m.put("team.sub", "Each person cuts build time, improves quality or lifts contract value.");
        m.put("team.candidates", "Candidates");
        m.put("team.hired", "Hired ({a}/{b})");
        m.put("team.hire", "Hire");
        m.put("team.fire", "Fire");
        m.put("team.salary", "Salary {v}/day");
        m.put("team.hireCost", "Fee {v}");
        m.put("team.skill", "Skill {v}/5");
        m.put("team.payroll", "Payroll: {v}/day");
        m.put("team.noCandidates", "Nobody available. New candidates every day.");
        m.put("team.noHired", "Nobody hired yet.");
        m.put("team.hiredMsg", "Hired: {name}");
        m.put("team.firedMsg", "Fired: {name}");
        m.put("team.full", "No room. Upgrade infrastructure.");
        m.put("team.roles.builder", "Assembly tech");
        m.put("team.roles.tech", "Diagnostics");
        m.put("team.roles.sales", "Sales");
        m.put("team.roles.researcher", "Researcher");
        m.put("team.roles.electrician", "Electrician");
        m.put("team.eff.builder", "−{v} build time");
        m.put("team.eff.tech", "+{v} flat quality");
        m.put("team.eff.sales", "+{v} payout");
        m.put("team.eff.researcher", "+{v} R&D per day");
        m.put("team.eff.electrician", "−{v} power bill");
        m.put("team.capacity", "Work slots");
        m.put("team.capacityVal", "{a} of {b}");
        m.put("team.benches", "Benches");

        m.put("research.title", "Research & development");
        m.put("research.sub", "Spend R&D points and cash to unlock technology.");
        m.put("research.points", "R&D points");
        m.put("research.perDay", "+{v} per day");
        m.put("research.unlock", "Research");
        m.put("research.done", "Completed");
        m.put("research.needLevel", "Requires level {n}");
        m.put("research.needRp", "Requires {n} R&D");
        m.put("research.needMoney", "Costs {v}");
        m.put("research.requires", "Requires: {v}");
        m.put("research.completed", "Research complete: {name}");
        m.put("research.noRp", "Not enough R&D.");
        m.put("research.req", "Prerequisite");

        m.put("infra.title", "Infrastructure");
        m.put("infra.sub", "Solar panels, batteries and benches keep the shop alive and cheap.");
        m.put("infra.energy", "Power");
        m.put("infra.use", "Daily use");
        m.put("infra.kwh", "{v} kWh/day");
        m.put("infra.solar", "Solar output");
        m.put("infra.bill", "Power bill");
        m.put("infra.billVal", "{v}/day");
        m.put("infra.blackout", "Blackout risk");
        m.put("infra.blackoutVal", "{v}/day");
        m.put("infra.protect", "Battery covers {v}");
        m.put("infra.install", "Install");
        m.put("infra.owned", "Installed {n}×");
        m.put("infra.max", "Max {n}");
        m.put("infra.reqLevel", "Level {n}");
        m.put("infra.installed", "{name} installed.");
        m.put("infra.blackoutMsg", "BLACKOUT! {h}h lost and {money} in damage.");
        m.put("infra.blackoutSafe", "Blackout avoided by the battery!");
        m.put("infra.effect", "Effect");
        m.put("infra.items.solar", "Solar panel");
        m.put("infra.items.solar.desc", "Generates {v} kWh/day and lowers the bill.");
        m.put("infra.items.battery", "Battery bank");
        m.put("infra.items.battery.desc", "Covers {v} of use during blackouts.");
        m.put("infra.items.bench", "Extra bench");
        m.put("infra.items.bench.desc", "+1 work slot and +2h per day.");
        m.put("infra.items.ac", "Air conditioning");
        m.put("infra.items.ac.desc", "−{v} heat: quality rises on hot days.");
        m.put("infra.items.fiber", "Dedicated fiber");
        m.put("infra.items.fiber.desc", "+{v} R&D/day and better requests.");
        m.put("infra.items.rack", "Test rack");
        m.put("infra.items.rack.desc", "+{v} precision on the bench test.");

        m.put("finance.title", "Finance");
        m.put("finance.sub", "Cash flow, debt and bankruptcy risk.");
        m.put("finance.cash", "Cash");
        m.put("finance.debt", "Debt");
        m.put("finance.assets", "Assets");
        m.put("finance.daily", "Daily costs");
        m.put("finance.revenue", "Total revenue");
        m.put("finance.expense", "Total expenses");
        m.put("finance.profit", "Profit");
        m.put("finance.loan", "Loan");
        m.put("finance.loanTake", "Take {v}");
        m.put("finance.loanRate", "{v} interest/day");
        m.put("finance.loanRepay", "Repay {v}");
        m.put("finance.loanMax", "Credit limit reached.");
        m.put("finance.loanDone", "Loan of {v} approved.");
        m.put("finance.loanRepayDone", "Repaid {v} of debt.");
        m.put("finance.loanNone", "No debt. Well done!");
        m.put("finance.ledger", "Recent entries");
        m.put("finance.chart", "Cash over the last 14 days");
        m.put("finance.bankruptWarn", "BANKRUPT IN {n} DAYS");
        m.put("finance.rent", "Room rent");
        m.put("finance.energy", "Power bill");
        m.put("finance.wages", "Wages");
        m.put("finance.interest", "Interest");
        m.put("finance.sales", "PC sales");
        m.put("finance.parts", "Parts purchases");
        m.put("finance.infraSpend", "Infrastructure");
        m.put("finance.researchSpend", "Research");
        m.put("finance.fines", "Fines");
        m.put("finance.empty", "No entries.");
        m.put("finance.credit", "Available credit");
        m.put("finance.netWorth", "Net worth");

        m.put("day.advanced", "Day {n}. Costs paid: {v}.");
        m.put("day.energy", "Power −{v}");
        m.put("day.wages", "Wages −{v}");
        m.put("day.rent", "Rent −{v}");
        m.put("day.interest", "Interest −{v}");
        m.put("day.offers", "New requests arrived.");
        m.put("day.heat", "It's {t}°C in the shop today.");
        m.put("day.weekend", "Weekend: more gaming orders.");
        m.put("day.title", "New day");
        m.put("day.needSleep", "Not enough hours: the day ended.");

        m.put("level.name1", "Borrowed bedroom");
        m.put("level.name2", "Street corner");
        m.put("level.name3", "Small shop");
        m.put("level.name4", "Known workshop");
        m.put("level.name5", "Neighborhood reference");
        m.put("level.name6", "Premium store");
        m.put("level.name7", "Assembly center");
        m.put("level.name8", "Regional chain");
        m.put("level.name9", "National brand");
        m.put("level.name10", "Hardware legend");
        m.put("level.upTitle", "LEVEL {n}");
        m.put("level.upSub", "{name} · bigger contracts and new generation parts.");
        m.put("level.progress", "{a}/{b} reputation");
        m.put("level.desc", "Bigger models, tighter deadlines, pickier clients.");

        m.put("gameover.title", "BANKRUPT");
        m.put("gameover.sub", "Cash stayed negative too long and creditors took the shop.");
        m.put("gameover.score", "Final score");
        m.put("gameover.level", "Level reached");
        m.put("gameover.days", "Days in business");
        m.put("gameover.restart", "Restart");
        m.put("gameover.menu", "Main menu");
        m.put("gameover.winTitle", "HARDWARE LEGEND");
        m.put("gameover.winSub", "You conquered the hardware market, from bedroom to nationwide.");
        m.put("gameover.continue", "Keep playing");

        m.put("quit.title", "Quit to menu?");
        m.put("quit.sub", "Unsaved progress will be lost.");
        m.put("quit.saveExit", "Save & quit");
        m.put("quit.exit", "Quit without saving");

        m.put("help.title", "How to play");
        m.put("help.body", "Accept contracts, buy parts, build PCs in the workshop and pass the bench test. Tight deadlines and high quality earn points and reputation. Watch your cash: no money means bankruptcy.");
        m.put("help.keys", "1-7 sections · Space in the test · Esc closes · S saves · M sound");

        m.put("toast.saved", "Game saved.");
        m.put("toast.autosaved", "Autosaved.");
        m.put("toast.levelup", "Level up!");
        m.put("toast.negative", "Negative cash! Sell parts or take a loan.");
        m.put("toast.blackout", "Blackout!");
        m.put("toast.noHours", "No hours left today. Sleep to continue.");
        m.put("toast.needMoney", "Not enough cash.");
        m.put("toast.nothing", "Nothing to do here.");
        m.put("toast.height", "Hot room: −{v} quality.");
    }

    /* ================================================================== *
     *  ESPAÑOL
     * ================================================================== */
    private static void fillEs() {
        Map<String, String> m = ES;
        m.put("app.title", "CHIPFORGE");
        m.put("menu.tagline", "TALLER DE HARDWARE");
        m.put("menu.new", "Nueva Partida");
        m.put("menu.load", "Cargar / Guardar");
        m.put("menu.settings", "Ajustes");
        m.put("menu.hint", "Flechas para elegir · Enter confirma · ratón o toque");
        m.put("menu.version", "v1.0 · pixel edition");
        m.put("menu.controls", "teclado + ratón/toque");

        m.put("common.cancel", "Cancelar");
        m.put("common.confirm", "Confirmar");
        m.put("common.close", "Cerrar");
        m.put("common.back", "Volver");
        m.put("common.save", "Guardar");
        m.put("common.load", "Cargar");
        m.put("common.delete", "Borrar");
        m.put("common.yes", "Sí");
        m.put("common.no", "No");
        m.put("common.ok", "OK");
        m.put("common.none", "ninguno");
        m.put("common.buy", "Comprar");
        m.put("common.sell", "Vender");
        m.put("common.cost", "coste");
        m.put("common.price", "precio");
        m.put("common.day", "día");
        m.put("common.days", "días");
        m.put("common.units", "uds.");
        m.put("common.left", "quedan");
        m.put("common.each", "cada");
        m.put("common.total", "total");
        m.put("common.lvl", "Nv.");
        m.put("common.notEnoughCash", "Dinero insuficiente.");
        m.put("common.locked", "Bloqueado");
        m.put("common.owned", "en stock");
        m.put("common.perDay", "por día");
        m.put("common.parts", "piezas");
        m.put("common.empty", "Nada por aquí todavía.");
        m.put("common.page", "Página {a}/{b}");

        m.put("hud.day", "Día");
        m.put("hud.dayN", "Día {n}");
        m.put("hud.level", "Nivel");
        m.put("hud.cash", "Caja");
        m.put("hud.score", "Puntos");
        m.put("hud.rep", "Reputación");
        m.put("hud.hours", "Horas hoy");
        m.put("hud.nextDay", "Dormir");
        m.put("hud.saved", "Guardado");

        m.put("tabs.workshop", "Taller");
        m.put("tabs.contracts", "Contratos");
        m.put("tabs.market", "Mercado");
        m.put("tabs.team", "Equipo");
        m.put("tabs.research", "I+D");
        m.put("tabs.infra", "Infra");
        m.put("tabs.finance", "Finanzas");

        m.put("scene.sub", "Habitación-taller · {city}");
        m.put("scene.city", "Río de Janeiro");

        m.put("settings.title", "Ajustes");
        m.put("settings.language", "Idioma");
        m.put("settings.audio", "Sonido");
        m.put("settings.sfx", "Efectos de sonido");
        m.put("settings.music", "Música de fondo");
        m.put("settings.reset", "Borrar todas las partidas");
        m.put("settings.resetConfirm", "¿Borrar TODAS las partidas de este ordenador? No se puede deshacer.");
        m.put("settings.resetDone", "Partidas borradas.");
        m.put("settings.saved", "Ajustes guardados.");
        m.put("settings.keys", "Teclas: 1-7 secciones · Espacio prueba · Esc cierra · S guarda · M sonido");

        m.put("saves.title", "Cargar / Guardar");
        m.put("saves.slot", "Ranura {n}");
        m.put("saves.empty", "Ranura vacía");
        m.put("saves.autosave", "automático");
        m.put("saves.noGame", "No hay partida en curso. Empieza una Nueva Partida.");
        m.put("saves.saved", "Partida guardada en la ranura {n}.");
        m.put("saves.loaded", "Partida cargada.");
        m.put("saves.deleted", "Ranura {n} borrada.");
        m.put("saves.overwrite", "¿Sobrescribir la ranura {n}?");
        m.put("saves.corrupt", "Partida inválida o de otra versión.");
        m.put("saves.slotInfo", "{day} · Nv.{lvl} · {money} · {score} pts");

        m.put("tier.S", "S");
        m.put("tier.A", "A");
        m.put("tier.B", "B");
        m.put("tier.C", "C");

        m.put("cat.cpu", "Procesador");
        m.put("cat.gpu", "Tarjeta gráfica");
        m.put("cat.mobo", "Placa base");
        m.put("cat.ram", "Memoria RAM");
        m.put("cat.cooler", "Refrigeración");
        m.put("cat.psu", "Fuente");
        m.put("cat.storage", "Almacenamiento");
        m.put("cat.case", "Caja");
        m.put("cat.monitor", "Monitor");

        m.put("model.office", "Home Office");
        m.put("model.gamer", "Gamer");
        m.put("model.creator", "Creator");
        m.put("model.workstation", "Workstation");

        m.put("persona.gamer", "Gamer");
        m.put("persona.gamer.desc", "Quiere FPS alto y RGB. Mira la gráfica primero.");
        m.put("persona.streamer", "Streamer");
        m.put("persona.streamer.desc", "Emite en vivo: CPU potente y refrigeración silenciosa.");
        m.put("persona.creator", "Creador 3D");
        m.put("persona.creator.desc", "Renderiza y edita vídeo. RAM y CPU valen oro.");
        m.put("persona.office", "Home office");
        m.put("persona.office.desc", "Hojas de cálculo y videollamadas. Barato y sin líos.");
        m.put("persona.student", "Estudiante");
        m.put("persona.student.desc", "Clases y juegos ligeros. Presupuesto corto, plazo flexible.");
        m.put("persona.dev", "Dev / IA");
        m.put("persona.dev.desc", "Compila y entrena modelos. Mucha RAM y disco rápido.");
        m.put("persona.audio", "Productor musical");
        m.put("persona.audio.desc", "Baja latencia y silencio total. Fuente y refrigeración importan.");
        m.put("persona.family", "Familia");
        m.put("persona.family.desc", "PC para toda la casa. Fiabilidad ante todo.");

        m.put("workshop.title", "Banco de montaje");
        m.put("workshop.sub", "Encaja las piezas, pasa la prueba de banco y entrega.");
        m.put("workshop.noContract", "Sin contrato aceptado todavía.");
        m.put("workshop.goContracts", "Ver contratos");
        m.put("workshop.contracts", "Contratos en producción");
        m.put("workshop.slots", "Componentes del PC");
        m.put("workshop.slotEmpty", "vacío — clic para elegir");
        m.put("workshop.choose", "Elegir pieza");
        m.put("workshop.stock", "stock");
        m.put("workshop.buyInstall", "Comprar e instalar");
        m.put("workshop.install", "Instalar");
        m.put("workshop.remove", "Quitar");
        m.put("workshop.build", "Montar unidad");
        m.put("workshop.benchTest", "Montar + probar");
        m.put("workshop.hoursCost", "tarda {h}h");
        m.put("workshop.hoursLeft", "quedan {h}h hoy");
        m.put("workshop.nextDay", "Dormir / siguiente día");
        m.put("workshop.quality", "Calidad");
        m.put("workshop.estimate", "Estimación");
        m.put("workshop.avgTier", "Nivel medio de piezas");
        m.put("workshop.required", "requerido");
        m.put("workshop.fit", "Afinidad con el cliente");
        m.put("workshop.power", "Consumo / fuente");
        m.put("workshop.thermal", "Calor / refrigeración");
        m.put("workshop.compat", "Compatibilidad");
        m.put("workshop.progress", "Progreso");
        m.put("workshop.unitsDone", "{a}/{b} unidades");
        m.put("workshop.missing", "Faltan piezas");
        m.put("workshop.buyAll", "Comprar todo lo que falta");
        m.put("workshop.suggest", "Sugerir piezas");
        m.put("workshop.suggestNeed", "Requiere investigación IA de Compatibilidad");
        m.put("workshop.incompatible", "Incompatible");
        m.put("workshop.overheat", "Se va a calentar");
        m.put("workshop.psuWeak", "Fuente débil");
        m.put("workshop.noStock", "sin stock");
        m.put("workshop.inStock", "{n} en stock");
        m.put("workshop.fillAll", "Rellena todos los componentes.");
        m.put("workshop.cancelContract", "Abandonar contrato");
        m.put("workshop.cancelWarn", "Abandonar aplica multa de {fee} y pierdes reputación. ¿Seguir?");
        m.put("workshop.openPicker", "Elegir");
        m.put("workshop.currentUnit", "Unidad actual");
        m.put("workshop.needPart", "Falta pieza");
        m.put("workshop.ok", "Todo compatible");
        m.put("workshop.tab_hint", "Haz clic en un hueco para cambiar la pieza");
        m.put("workshop.summary", "Resumen del pedido");
        m.put("workshop.client", "Cliente");
        m.put("workshop.payment", "Pago/unidad");
        m.put("workshop.deadline", "Plazo");
        m.put("workshop.late", "ATRASADO");
        m.put("workshop.daysLeft", "quedan {d} días");
        m.put("workshop.overdue", "{d}d de atraso");
        m.put("workshop.salary", "Salarios/día");

        m.put("bench.title", "Prueba de banco");
        m.put("bench.sub", "Detén la aguja en la banda verde para calibrar tensión y reloj.");
        m.put("bench.hint", "ESPACIO o clic para parar");
        m.put("bench.voltage", "Tensión");
        m.put("bench.clock", "Reloj");
        m.put("bench.temp", "Temp.");
        m.put("bench.perfect", "¡PERFECTO!");
        m.put("bench.good", "BUENO");
        m.put("bench.ok", "ACEPTABLE");
        m.put("bench.bad", "INESTABLE");
        m.put("bench.stop", "Parar");
        m.put("bench.result", "Nota de la prueba: {v}");
        m.put("bench.auto", "La prueba falló: unidad enviada con reloj conservador.");

        m.put("contracts.title", "Contratos");
        m.put("contracts.sub", "Plazo y pago se calculan por modelo y cantidad pedida.");
        m.put("contracts.offers", "Pedidos disponibles");
        m.put("contracts.active", "En producción");
        m.put("contracts.accept", "Aceptar");
        m.put("contracts.deadline", "Plazo");
        m.put("contracts.deadlineVal", "{d} días (hasta el día {end})");
        m.put("contracts.reward", "Pago");
        m.put("contracts.perUnit", "{v} por unidad");
        m.put("contracts.qty", "Cantidad");
        m.put("contracts.model", "Modelo");
        m.put("contracts.minQuality", "Calidad mín.");
        m.put("contracts.repReq", "Reputación necesaria");
        m.put("contracts.noOffers", "Sin pedidos. Duerme para que el mercado se mueva.");
        m.put("contracts.accepted", "Contrato aceptado: {name}");
        m.put("contracts.late", "ATRASADO");
        m.put("contracts.slotsFull", "Límite de contratos activos alcanzado ({n}).");
        m.put("contracts.estHours", "~{h}h de montaje");
        m.put("contracts.fair", "valor justo");
        m.put("contracts.penalty", "Multa por atraso {v}/día");
        m.put("contracts.open", "Ver en el taller");
        m.put("contracts.needRep", "Necesita {n} de reputación");
        m.put("contracts.completed", "Contrato completado: {name}");
        m.put("contracts.failed", "Contrato fallido: {name}");
        m.put("contracts.bonus", "Bono por puntualidad +{v}");
        m.put("contracts.units", "{a}/{b} listas");
        m.put("contracts.client", "Cliente");

        m.put("market.title", "Mercado de piezas");
        m.put("market.sub", "Los precios cambian a diario. Stock y generaciones varían por nivel.");
        m.put("market.gen", "Generación {n}");
        m.put("market.trendUp", "subiendo");
        m.put("market.trendDown", "bajando");
        m.put("market.trendFlat", "estable");
        m.put("market.buy1", "Comprar");
        m.put("market.buy5", "+5");
        m.put("market.sell", "Vender");
        m.put("market.bought", "Compraste {n}× {name}.");
        m.put("market.sold", "Vendiste 1× {name} por {v}.");
        m.put("market.bulk", "Mayor −{v}");
        m.put("market.noParts", "Ninguna pieza con ese filtro.");
        m.put("market.stock", "Stock");
        m.put("market.outOfStock", "Proveedor sin stock hoy");
        m.put("market.brand", "Marca");
        m.put("market.perk", "Diferencial");
        m.put("market.reqLevel", "Nivel {n}");
        m.put("market.filters", "Categoría");
        m.put("market.sort", "Ordenar: {v}");
        m.put("market.sortPrice", "precio");
        m.put("market.sortTier", "nivel");
        m.put("market.sortName", "nombre");
        m.put("market.invTitle", "Tu stock");
        m.put("market.invEmpty", "Sin piezas en stock.");
        m.put("market.levelLocked", "Se libera en el nivel {n}");
        m.put("market.unitPrice", "ud.");

        m.put("team.title", "Equipo");
        m.put("team.sub", "Cada persona reduce tiempo, mejora calidad o sube el valor de los contratos.");
        m.put("team.candidates", "Candidatos");
        m.put("team.hired", "Contratados ({a}/{b})");
        m.put("team.hire", "Contratar");
        m.put("team.fire", "Despedir");
        m.put("team.salary", "Salario {v}/día");
        m.put("team.hireCost", "Tasa {v}");
        m.put("team.skill", "Habilidad {v}/5");
        m.put("team.payroll", "Nómina: {v}/día");
        m.put("team.noCandidates", "Nadie disponible. Nuevos candidatos cada día.");
        m.put("team.noHired", "Nadie contratado todavía.");
        m.put("team.hiredMsg", "Contratado: {name}");
        m.put("team.firedMsg", "Despedido: {name}");
        m.put("team.full", "Sin espacio. Mejora la infraestructura.");
        m.put("team.roles.builder", "Técnico de montaje");
        m.put("team.roles.tech", "Diagnóstico");
        m.put("team.roles.sales", "Comercial");
        m.put("team.roles.researcher", "Investigador");
        m.put("team.roles.electrician", "Electricista");
        m.put("team.eff.builder", "−{v} tiempo de montaje");
        m.put("team.eff.tech", "+{v} calidad fija");
        m.put("team.eff.sales", "+{v} en el pago");
        m.put("team.eff.researcher", "+{v} I+D por día");
        m.put("team.eff.electrician", "−{v} en la factura");
        m.put("team.capacity", "Puestos de trabajo");
        m.put("team.capacityVal", "{a} de {b}");
        m.put("team.benches", "Bancos");

        m.put("research.title", "Investigación y desarrollo");
        m.put("research.sub", "Gasta puntos de I+D y dinero para desbloquear tecnología.");
        m.put("research.points", "Puntos de I+D");
        m.put("research.perDay", "+{v} por día");
        m.put("research.unlock", "Investigar");
        m.put("research.done", "Completado");
        m.put("research.needLevel", "Requiere nivel {n}");
        m.put("research.needRp", "Requiere {n} I+D");
        m.put("research.needMoney", "Cuesta {v}");
        m.put("research.requires", "Requiere: {v}");
        m.put("research.completed", "Investigación completada: {name}");
        m.put("research.noRp", "I+D insuficiente.");
        m.put("research.req", "Prerrequisito");

        m.put("infra.title", "Infraestructura");
        m.put("infra.sub", "Paneles solares, baterías y bancos mantienen el taller barato.");
        m.put("infra.energy", "Energía");
        m.put("infra.use", "Consumo diario");
        m.put("infra.kwh", "{v} kWh/día");
        m.put("infra.solar", "Generación solar");
        m.put("infra.bill", "Factura eléctrica");
        m.put("infra.billVal", "{v}/día");
        m.put("infra.blackout", "Riesgo de apagón");
        m.put("infra.blackoutVal", "{v}/día");
        m.put("infra.protect", "La batería cubre {v}");
        m.put("infra.install", "Instalar");
        m.put("infra.owned", "Instalado {n}×");
        m.put("infra.max", "Máximo {n}");
        m.put("infra.reqLevel", "Nivel {n}");
        m.put("infra.installed", "{name} instalado.");
        m.put("infra.blackoutMsg", "¡APAGÓN! {h}h perdidas y {money} de daños.");
        m.put("infra.blackoutSafe", "¡Apagón evitado por la batería!");
        m.put("infra.effect", "Efecto");
        m.put("infra.items.solar", "Panel solar");
        m.put("infra.items.solar.desc", "Genera {v} kWh/día y baja la factura.");
        m.put("infra.items.battery", "Banco de baterías");
        m.put("infra.items.battery.desc", "Cubre {v} de consumo en apagones.");
        m.put("infra.items.bench", "Banco extra");
        m.put("infra.items.bench.desc", "+1 puesto de trabajo y +2h al día.");
        m.put("infra.items.ac", "Aire acondicionado");
        m.put("infra.items.ac.desc", "−{v} de calor: mejor calidad en días calurosos.");
        m.put("infra.items.fiber", "Fibra dedicada");
        m.put("infra.items.fiber.desc", "+{v} I+D/día y mejores pedidos.");
        m.put("infra.items.rack", "Rack de pruebas");
        m.put("infra.items.rack.desc", "+{v} de precisión en la prueba de banco.");

        m.put("finance.title", "Finanzas");
        m.put("finance.sub", "Flujo de caja, deudas y riesgo de quiebra.");
        m.put("finance.cash", "Caja");
        m.put("finance.debt", "Deuda");
        m.put("finance.assets", "Patrimonio");
        m.put("finance.daily", "Costes diarios");
        m.put("finance.revenue", "Ingresos totales");
        m.put("finance.expense", "Gastos totales");
        m.put("finance.profit", "Beneficio");
        m.put("finance.loan", "Préstamo");
        m.put("finance.loanTake", "Pedir {v}");
        m.put("finance.loanRate", "{v} de interés/día");
        m.put("finance.loanRepay", "Pagar {v}");
        m.put("finance.loanMax", "Límite de crédito alcanzado.");
        m.put("finance.loanDone", "Préstamo de {v} aprobado.");
        m.put("finance.loanRepayDone", "Pagaste {v} de la deuda.");
        m.put("finance.loanNone", "Sin deudas. ¡Bien!");
        m.put("finance.ledger", "Últimos movimientos");
        m.put("finance.chart", "Caja de los últimos 14 días");
        m.put("finance.bankruptWarn", "QUIEBRA EN {n} DÍAS");
        m.put("finance.rent", "Alquiler");
        m.put("finance.energy", "Electricidad");
        m.put("finance.wages", "Salarios");
        m.put("finance.interest", "Intereses");
        m.put("finance.sales", "Ventas de PCs");
        m.put("finance.parts", "Compra de piezas");
        m.put("finance.infraSpend", "Infraestructura");
        m.put("finance.researchSpend", "Investigación");
        m.put("finance.fines", "Multas");
        m.put("finance.empty", "Sin movimientos.");
        m.put("finance.credit", "Crédito disponible");
        m.put("finance.netWorth", "Patrimonio neto");

        m.put("day.advanced", "Día {n}. Costes pagados: {v}.");
        m.put("day.energy", "Energía −{v}");
        m.put("day.wages", "Salarios −{v}");
        m.put("day.rent", "Alquiler −{v}");
        m.put("day.interest", "Intereses −{v}");
        m.put("day.offers", "Llegaron nuevos pedidos.");
        m.put("day.heat", "Hoy hay {t}°C en el taller.");
        m.put("day.weekend", "Fin de semana: más pedidos gamer.");
        m.put("day.title", "Nuevo día");
        m.put("day.needSleep", "Sin horas suficientes: el día terminó.");

        m.put("level.name1", "Habitación prestada");
        m.put("level.name2", "Esquina de la calle");
        m.put("level.name3", "Tienda pequeña");
        m.put("level.name4", "Taller conocido");
        m.put("level.name5", "Referencia del barrio");
        m.put("level.name6", "Tienda premium");
        m.put("level.name7", "Centro de montaje");
        m.put("level.name8", "Cadena regional");
        m.put("level.name9", "Marca nacional");
        m.put("level.name10", "Leyenda del hardware");
        m.put("level.upTitle", "NIVEL {n}");
        m.put("level.upSub", "{name} · contratos mayores y piezas de nueva generación.");
        m.put("level.progress", "{a}/{b} reputación");
        m.put("level.desc", "Modelos mayores, plazos más cortos, clientes exigentes.");

        m.put("gameover.title", "QUIEBRA");
        m.put("gameover.sub", "La caja estuvo negativa demasiado tiempo y los acreedores se llevaron el taller.");
        m.put("gameover.score", "Puntuación final");
        m.put("gameover.level", "Nivel alcanzado");
        m.put("gameover.days", "Días en el mercado");
        m.put("gameover.restart", "Reiniciar");
        m.put("gameover.menu", "Menú inicial");
        m.put("gameover.winTitle", "LEYENDA DEL HARDWARE");
        m.put("gameover.winSub", "Dominaste el mercado, de la habitación al país entero.");
        m.put("gameover.continue", "Seguir jugando");

        m.put("quit.title", "¿Salir al menú?");
        m.put("quit.sub", "El progreso sin guardar se perderá.");
        m.put("quit.saveExit", "Guardar y salir");
        m.put("quit.exit", "Salir sin guardar");

        m.put("help.title", "Cómo jugar");
        m.put("help.body", "Acepta contratos, compra piezas, monta los PCs en el taller y pasa la prueba de banco. Plazos cortos y calidad alta dan puntos y reputación. Cuida la caja: sin dinero, quiebra.");
        m.put("help.keys", "1-7 secciones · Espacio en la prueba · Esc cierra · S guarda · M sonido");

        m.put("toast.saved", "Partida guardada.");
        m.put("toast.autosaved", "Guardado automático.");
        m.put("toast.levelup", "¡Subiste de nivel!");
        m.put("toast.negative", "¡Caja negativa! Vende piezas o pide un préstamo.");
        m.put("toast.blackout", "¡Apagón!");
        m.put("toast.noHours", "Sin horas hoy. Duerme para continuar.");
        m.put("toast.needMoney", "Dinero insuficiente.");
        m.put("toast.nothing", "Nada que hacer aquí.");
        m.put("toast.height", "Habitación caliente: −{v} calidad.");
    }


    /* ================================================================== *
     *  TECNOLOGIAS (nome + descrição em três idiomas)
     * ================================================================== */
    private static void tech(Map<String, String> m, String id, String name, String desc) {
        m.put("tech." + id + ".name", name);
        m.put("tech." + id + ".desc", desc);
    }

    private static void fillTech() {
        // português
        tech(PT, "benchpro", "Bancada Pro", "−20% no tempo de montagem de cada PC.");
        tech(PT, "diag", "Diagnóstico automático", "+5 de qualidade e leitura de compatibilidade.");
        tech(PT, "ocprofile", "Perfil de overclock", "Faixa verde do teste 6% mais larga.");
        tech(PT, "bulk", "Compra em atacado", "−8% no preço de todas as peças.");
        tech(PT, "marketing", "Marketing digital", "+1 contrato ativo, +1 pedido, +5% de pagamento.");
        tech(PT, "solareff", "Painéis eficientes", "+50% de geração solar.");
        tech(PT, "batterybank", "Bateria inteligente", "A oficina fica imune a apagões.");
        tech(PT, "nextgen", "Laboratório next-gen", "Peças de geração nova um nível antes.");
        tech(PT, "qa", "QA rigoroso", "+10 de qualidade fixa em toda montagem.");
        tech(PT, "compat", "IA de compatibilidade", "Sugere as peças ideais para cada contrato.");
        tech(PT, "warranty", "Garantia estendida", "Multa por atraso cai pela metade.");
        tech(PT, "fibernet", "Fibra dedicada", "+1 ponto de P&D por dia.");
        tech(PT, "automation", "Automação de montagem", "+1 vaga, +2h por dia e −10% no tempo.");
        tech(PT, "brand", "Marca nacional", "+15% de pagamento e +1 contrato ativo.");

        // inglês
        tech(EN, "benchpro", "Pro bench", "−20% assembly time for every PC.");
        tech(EN, "diag", "Auto diagnostics", "+5 quality and compatibility readout.");
        tech(EN, "ocprofile", "Overclock profile", "Bench test sweet spot 6% wider.");
        tech(EN, "bulk", "Bulk buying", "−8% on every part price.");
        tech(EN, "marketing", "Digital marketing", "+1 active contract, +1 offer, +5% payout.");
        tech(EN, "solareff", "Efficient panels", "+50% solar output.");
        tech(EN, "batterybank", "Smart battery", "The shop becomes blackout-proof.");
        tech(EN, "nextgen", "Next-gen lab", "New generation parts one level earlier.");
        tech(EN, "qa", "Strict QA", "+10 flat quality on every build.");
        tech(EN, "compat", "Compatibility AI", "Suggests the ideal parts for each contract.");
        tech(EN, "warranty", "Extended warranty", "Late fees are halved.");
        tech(EN, "fibernet", "Dedicated fiber", "+1 R&D point per day.");
        tech(EN, "automation", "Build automation", "+1 work slot, +2h/day and −10% time.");
        tech(EN, "brand", "National brand", "+15% payout and +1 active contract.");

        // espanhol
        tech(ES, "benchpro", "Banco Pro", "−20% en el tiempo de montaje de cada PC.");
        tech(ES, "diag", "Diagnóstico automático", "+5 de calidad y lectura de compatibilidad.");
        tech(ES, "ocprofile", "Perfil de overclock", "Banda verde de la prueba 6% más ancha.");
        tech(ES, "bulk", "Compra al por mayor", "−8% en el precio de todas las piezas.");
        tech(ES, "marketing", "Marketing digital", "+1 contrato activo, +1 pedido, +5% de pago.");
        tech(ES, "solareff", "Paneles eficientes", "+50% de generación solar.");
        tech(ES, "batterybank", "Batería inteligente", "El taller queda libre de apagones.");
        tech(ES, "nextgen", "Laboratorio next-gen", "Piezas de nueva generación un nivel antes.");
        tech(ES, "qa", "QA riguroso", "+10 de calidad fija en cada montaje.");
        tech(ES, "compat", "IA de compatibilidad", "Sugiere las piezas ideales para cada contrato.");
        tech(ES, "warranty", "Garantía extendida", "La multa por atraso se reduce a la mitad.");
        tech(ES, "fibernet", "Fibra dedicada", "+1 punto de I+D por día.");
        tech(ES, "automation", "Automatización", "+1 puesto, +2h/día y −10% de tiempo.");
        tech(ES, "brand", "Marca nacional", "+15% de pago y +1 contrato activo.");
    }


    private static void put(Map<String, String> pt, Map<String, String> en, Map<String, String> es,
                            String key, String a, String b, String c) {
        pt.put(key, a);
        en.put(key, b);
        es.put(key, c);
    }

    private static void fillExtra() {
        put(PT, EN, ES, "market.all", "Tudo", "All", "Todo");
        put(PT, EN, ES, "contracts.refreshNote", "Pedidos renovam a cada dia",
                "Requests refresh every day", "Los pedidos se renuevan cada día");
        put(PT, EN, ES, "finance.start", "Capital inicial", "Starting capital", "Capital inicial");
        put(PT, EN, ES, "scene.place", "{place} · {city}", "{place} · {city}", "{place} · {city}");
        put(PT, EN, ES, "scene.place.garage", "Garagem emprestada", "Borrowed garage", "Garaje prestado");
        put(PT, EN, ES, "scene.place.bedroom", "Quarto-oficina", "Bedroom workshop", "Habitación-taller");
        put(PT, EN, ES, "scene.place.lab", "Laboratório próprio", "Own laboratory", "Laboratorio propio");
        put(PT, EN, ES, "tab.workshop", "Oficina", "Workshop", "Taller");
        put(PT, EN, ES, "tab.contracts", "Contratos", "Contracts", "Contratos");
        put(PT, EN, ES, "tab.market", "Mercado", "Market", "Mercado");
        put(PT, EN, ES, "tab.team", "Equipe", "Team", "Equipo");
        put(PT, EN, ES, "tab.research", "P&D", "R&D", "I+D");
        put(PT, EN, ES, "tab.infra", "Infra", "Infra", "Infra");
        put(PT, EN, ES, "tab.finance", "Finanças", "Finance", "Finanzas");
        put(PT, EN, ES, "tab.products", "Produtos", "Products", "Productos");
        put(PT, EN, ES, "products.title", "Produtos da marca", "Brand products", "Productos de la marca");
        put(PT, EN, ES, "products.sub", "Batize seus modelos e venda na vitrine",
                "Name your own models and sell them", "Nombra tus modelos y véndelos");
        put(PT, EN, ES, "products.brand", "Marca: {name}", "Brand: {name}", "Marca: {name}");
        put(PT, EN, ES, "products.count", "{n} modelos registrados", "{n} models registered",
                "{n} modelos registrados");
        put(PT, EN, ES, "products.showcase", "Vitrine: {n}", "Showcase: {n}", "Vitrina: {n}");
        put(PT, EN, ES, "products.emptyTitle", "Sua marca ainda não tem modelos.",
                "Your brand has no models yet.", "Tu marca aún no tiene modelos.");
        put(PT, EN, ES, "products.emptyBody",
                "Vá até a Oficina, escolha as peças do PC e clique em \"Registrar modelo\" para dar um nome ao seu projeto. "
                        + "Depois produza para a vitrine e venda por conta própria.",
                "Open the Workshop, pick the PC parts and hit \"Register model\" to name your design. "
                        + "Then build units for the showcase and sell them on your own.",
                "Abre el Taller, elige las piezas del PC y pulsa \"Registrar modelo\" para nombrar tu diseño. "
                        + "Luego produce unidades para la vitrina y véndelas por tu cuenta.");
        put(PT, EN, ES, "products.goWorkshop", "Ir para a oficina", "Go to the workshop", "Ir al taller");
        put(PT, EN, ES, "products.vitrine", "Vitrine", "Showcase", "Vitrina");
        put(PT, EN, ES, "products.vitrineEmpty",
                "Nenhuma unidade pronta. Produza um modelo para começar a vender.",
                "No units ready. Produce a model to start selling.",
                "Ninguna unidad lista. Produce un modelo para empezar a vender.");
        put(PT, EN, ES, "products.shopRevenue", "Receita da vitrine: {v}", "Showcase revenue: {v}",
                "Ingresos de la vitrina: {v}");
        put(PT, EN, ES, "products.sold", "Unidades vendidas: {n}", "Units sold: {n}", "Unidades vendidas: {n}");
        put(PT, EN, ES, "products.sellAll", "Vender vitrine (92%)", "Sell showcase (92%)", "Vender vitrina (92%)");
        put(PT, EN, ES, "products.soldToast", "Vitrine: {n} unidade(s) por {v}",
                "Showcase: {n} unit(s) for {v}", "Vitrina: {n} unidad(es) por {v}");
        put(PT, EN, ES, "products.quality", "Qualidade {v}%", "Quality {v}%", "Calidad {v}%");
        put(PT, EN, ES, "products.cost", "Custo {v}", "Cost {v}", "Coste {v}");
        put(PT, EN, ES, "products.price", "Preço {v}", "Price {v}", "Precio {v}");
        put(PT, EN, ES, "products.unitsShort", "prontas: {n}", "ready: {n}", "listas: {n}");
        put(PT, EN, ES, "products.produce", "Produzir 1", "Produce 1", "Producir 1");
        put(PT, EN, ES, "products.useInContract", "Usar no contrato", "Use in contract", "Usar en contrato");
        put(PT, EN, ES, "products.applied", "Peças de {name} aplicadas no contrato",
                "{name} parts applied to the contract", "Piezas de {name} aplicadas al contrato");
        put(PT, EN, ES, "products.readyToBuild", "peças em estoque", "parts in stock", "piezas en stock");
        put(PT, EN, ES, "products.missingParts", "faltam peças", "missing parts", "faltan piezas");
        put(PT, EN, ES, "products.cantProduce", "Precisa das peças em estoque e de horas livres.",
                "Needs the parts in stock and free hours.", "Necesitas las piezas en stock y horas libres.");
        put(PT, EN, ES, "products.produced", "{name} saiu da bancada. Já está na vitrine!",
                "{name} left the bench. It is on the showcase!", "¡{name} salió del banco y ya está en la vitrina!");
        put(PT, EN, ES, "products.registered", "Modelo \"{name}\" registrado na marca!",
                "Model \"{name}\" registered to your brand!", "¡Modelo \"{name}\" registrado en tu marca!");
        put(PT, EN, ES, "products.myModels", "Seus modelos:", "Your models:", "Tus modelos:");
        put(PT, EN, ES, "workshop.register", "Registrar modelo", "Register model", "Registrar modelo");
        put(PT, EN, ES, "workshop.registerHint", "Dê um nome ao seu projeto",
                "Give your design a name", "Ponle nombre a tu diseño");
        put(PT, EN, ES, "name.companyTitle", "Nome da sua marca", "Your brand name", "Nombre de tu marca");
        put(PT, EN, ES, "name.companyHint",
                "Esse nome aparece na oficina, nos contratos e na vitrine.",
                "This name shows up in the workshop, contracts and showcase.",
                "Este nombre aparece en el taller, los contratos y la vitrina.");
        put(PT, EN, ES, "name.productTitle", "Nome do modelo", "Model name", "Nombre del modelo");
        put(PT, EN, ES, "name.productHint",
                "Batize o PC que você acabou de montar. As peças viram um modelo reutilizável.",
                "Name the PC you just built. Its parts become a reusable model.",
                "Nombra el PC que acabas de montar. Sus piezas se vuelven un modelo reutilizable.");
        put(PT, EN, ES, "name.random", "Sortear", "Random", "Sortear");
        put(PT, EN, ES, "name.keys", "Digite com o teclado · Backspace apaga · Enter confirma",
                "Type with the keyboard · Backspace deletes · Enter confirms",
                "Escribe con el teclado · Retroceso borra · Enter confirma");
        put(PT, EN, ES, "name.confirm", "Começar", "Start", "Empezar");
        put(PT, EN, ES, "name.create", "Registrar", "Register", "Registrar");
        put(PT, EN, ES, "menu.slogan", "DIA 1: GARAGEM. DIA 100: IMPÉRIO.",
                "DAY 1: GARAGE. DAY 100: EMPIRE.", "DÍA 1: GARAJE. DÍA 100: IMPERIO.");
        put(PT, EN, ES, "guide.label", "Passo {n}/{total}", "Step {n}/{total}", "Paso {n}/{total}");
        put(PT, EN, ES, "guide.step0", "Aceite um contrato na aba Contratos",
                "Accept a contract in the Contracts tab", "Acepta un contrato en la pestaña Contratos");
        put(PT, EN, ES, "guide.step1", "Escolha uma peça para cada slot (clique nos quadros)",
                "Pick a part for every slot (click the boxes)", "Elige una pieza por ranura (clic en los cuadros)");
        put(PT, EN, ES, "guide.step2", "Clique em Montar + testar e pare na faixa verde",
                "Hit Build + test and stop on the green band", "Pulsa Montar + probar y para en la banda verde");
        put(PT, EN, ES, "guide.step3", "Dê um nome ao projeto com Registrar modelo",
                "Name the design with Register model", "Nombra el diseño con Registrar modelo");
        put(PT, EN, ES, "guide.step4", "Na aba Produtos, produza 1 unidade para a vitrine",
                "In the Products tab, produce 1 unit for the showcase",
                "En la pestaña Productos, produce 1 unidad para la vitrina");
        put(PT, EN, ES, "level.company", "Marca: {name}", "Brand: {name}", "Marca: {name}");
        put(PT, EN, ES, "menu.you", "você", "you", "tú");
        put(PT, EN, ES, "toast.welcomeCompany", "Bem-vindo à {name}!", "Welcome to {name}!", "¡Bienvenido a {name}!");
        put(PT, EN, ES, "deliver.product", "Entregue: {name}", "Delivered: {name}", "Entregado: {name}");
        put(PT, EN, ES, "day.showcaseSales", "Vitrine: {n} unidade(s) · {v}",
                "Showcase: {n} unit(s) · {v}", "Vitrina: {n} unidad(es) · {v}");
        put(PT, EN, ES, "scene.status", "Nível {n} · {name} · {a}/{b} vagas",
                "Level {n} · {name} · {a}/{b} slots", "Nivel {n} · {name} · {a}/{b} puestos");
        put(PT, EN, ES, "toast.needStock", "Compre as peças que faltam",
                "Buy the missing parts", "Compra las piezas que faltan");
        put(PT, EN, ES, "finance.loanShort", "Empréstimo rápido", "Quick loan", "Préstamo rápido");
        put(PT, EN, ES, "toast.contractLate", "Contrato atrasado: {name}",
                "Contract late: {name}", "Contrato atrasado: {name}");
        put(PT, EN, ES, "toast.noHours", "Horas do dia esgotadas. Durma para continuar.",
                "Out of hours today. Sleep to continue.", "Se acabaron las horas del día. Duerme para seguir.");
        put(PT, EN, ES, "workshop.fillAll", "Escolha uma peça para cada slot antes de montar.",
                "Pick a part for every slot before building.", "Elige una pieza para cada ranura antes de montar.");
        put(PT, EN, ES, "saves.autosave", "Salvamento automático", "Autosave", "Guardado automático");
        put(PT, EN, ES, "saves.loaded", "Partida carregada. Bom trabalho!",
                "Game loaded. Back to work!", "Partida cargada. ¡A trabajar!");
        put(PT, EN, ES, "help.title", "Como jogar", "How to play", "Cómo jugar");
        put(PT, EN, ES, "help.body",
                "Aceite contratos, monte os PCs na oficina e passe no teste de bancada para entregar. "
                        + "Cada cliente tem um tipo de uso: escolha peças com afinidade e qualidade acima do mínimo. "
                        + "Durma para virar o dia: chegam novos pedidos, o mercado muda de preço e as contas vencem. "
                        + "Invista em pesquisa, equipe e infraestrutura para produzir mais rápido.",
                "Take contracts, build the PCs in the workshop and pass the bench test to deliver. "
                        + "Every client has a use case: pick parts with affinity and quality above the minimum. "
                        + "Sleep to end the day: new orders arrive, the market shifts and bills come due. "
                        + "Invest in research, staff and infrastructure to build faster.",
                "Acepta contratos, monta los PCs en el taller y pasa la prueba de banco para entregar. "
                        + "Cada cliente tiene un uso: elige piezas con afinidad y calidad sobre el mínimo. "
                        + "Duerme para cambiar el día: llegan pedidos, cambia el mercado y vencen las cuentas. "
                        + "Invierte en investigación, equipo e infraestructura para producir más rápido.");
        put(PT, EN, ES, "level.perk", "Nível {n}: novos modelos e vagas liberados",
                "Level {n}: new models and slots unlocked", "Nivel {n}: nuevos modelos y puestos");
        put(PT, EN, ES, "settings.danger", "Zona de perigo", "Danger zone", "Zona de peligro");
        put(PT, EN, ES, "market.supplier", "Fornecedor", "Supplier", "Proveedor");
        put(PT, EN, ES, "market.supplyLeft", "restam {n}", "{n} left", "quedan {n}");
        put(PT, EN, ES, "market.yours", "seu estoque: {n}", "your stock: {n}", "tu stock: {n}");
        put(PT, EN, ES, "help.keys",
                "Atalhos: 1-7 abas · ESPAÇO monta na oficina · N dormir · S salvar · ESC menu · F1 ajuda",
                "Keys: 1-7 tabs · SPACE builds in the workshop · N sleep · S save · ESC menu · F1 help",
                "Atajos: 1-7 pestañas · ESPACIO monta en el taller · N dormir · S guardar · ESC menú · F1 ayuda");
    }
    /** nomes de tecnologia / infraestrutura vindos dos catálogos */
    public static String techName(String id) { return t("tech." + id + ".name"); }
    public static String techDesc(String id) { return t("tech." + id + ".desc"); }
}
