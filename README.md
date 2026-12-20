# ChipForge — Oficina de Hardware

> Um jogo de gestão em **Java puro (Swing/Java2D)**, com visual pixel art, onde você monta PCs
> sob encomenda no seu quarto-oficina, testa cada máquina na bancada e transforma um
> quarto emprestado em uma lenda do hardware.

![Menu principal](docs/screenshots/01-menu.png)

ChipForge é um jogo desktop de verdade: **sem navegador, sem HTML/JS, sem dependências externas**.
Todo o desenho é feito em um canvas 1280×720 com escala inteira (pixel perfect), fontes bitmap e
um cenário pixel art do quarto/ oficina.

---

## Sumário

- [Como jogar (rápido)](#como-jogar-rápido)
- [Requisitos](#requisitos)
- [Compilar e executar](#compilar-e-executar)
- [Controles](#controles)
- [Sistemas do jogo](#sistemas-do-jogo)
  - [Contratos](#contratos)
  - [Oficina e montagem](#oficina-e-montagem)
  - [Teste de bancada](#teste-de-bancada)
  - [Mercado de peças](#mercado-de-peças)
  - [Equipe](#equipe)
  - [Pesquisa e desenvolvimento](#pesquisa-e-desenvolvimento)
  - [Infraestrutura](#infraestrutura)
  - [Finanças e falência](#finanças-e-falência)
  - [Progressão, níveis e pontuação](#progressão-níveis-e-pontuação)
- [Idiomas, áudio e saves](#idiomas-áudio-e-saves)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Galeria](#galeria)
- [English](#english)
- [Licença](#licença)

---

## Como jogar (rápido)

1. **Novo Jogo** no menu.
2. Aba **Contratos**: aceite um pedido (cliente, modelo, quantidade, prazo e pagamento).
3. Aba **Oficina**: clique em cada slot e escolha a peça. O painel da direita mostra qualidade
   estimada, compatibilidade, consumo, horas e pagamento.
4. **Montar + testar**: pare o marcador na faixa verde (tensão/clock) para ganhar qualidade.
5. Aba **Mercado** para comprar peças em falta (ou use “Comprar tudo que falta” na oficina).
6. **Dormir (N)** para virar o dia: chegam pedidos novos, o mercado muda de preço e as contas vencem.
7. Reinvista o lucro em pesquisa, equipe e infraestrutura para produzir mais e melhor.

O objetivo é chegar ao **nível 10** (“Lenda do hardware”) antes de quebrar. Três dias seguidos no
vermelho = falência.

## Requisitos

- **JDK 17 ou superior** (testado com JDK 25). Funciona em Windows, Linux e macOS.
- Nenhuma biblioteca externa, nenhum build tool: só `javac` + `jar`.
- Não é necessário internet para jogar.

## Compilar e executar

### Scripts prontos (recomendado)

```bash
./build.sh     # compila src/main/java -> out/classes e gera ChipForge.jar
./run.sh       # inicia o jogo
```

No Windows:

```bat
build.bat
run.bat
```

### Manualmente

```bash
# compilar
mkdir -p out/classes
javac -encoding UTF-8 -d out/classes $(find src/main/java -name '*.java')

# rodar direto das classes
java -cp out/classes chipforge.Main

# ou gerar um jar executável (com a arte do cenário embutida)
jar --create --file ChipForge.jar --main-class chipforge.Main -C out/classes . -C assets assets
java -jar ChipForge.jar
```

> **Dica:** com o jar pronto basta `java -jar ChipForge.jar`. A arte do cenário
> (`assets/bg-bedroom.png`) é procurada no classpath e também ao lado do executável.

### Verificações de desenvolvimento

O projeto inclui dois utilitários de linha de comando:

```bash
# gera as 15 telas principais em PNG (modo headless, ótimo para revisar layout)
java -Djava.awt.headless=true -cp out/classes chipforge.tools.Snapshots pasta/de/saida
```

## Controles

| Ação | Teclado | Mouse / toque |
|------|---------|---------------|
| Navegar no menu | ↑ ↓ / W S | passar o mouse e clicar |
| Confirmar | Enter / Espaço | clique |
| Trocar de aba | 1 … 7 | clique nas abas |
| Montar + testar | Espaço / Enter | botão **Montar + testar** |
| Parar o marcador da bancada | Espaço | clique |
| Dormir (virar o dia) | N | botão **Dormir** |
| Salvar rápido | S | ícone de disquete |
| Menu de saves | — | ícone **S** |
| Configurações | — | ícone **☰** |
| Ajuda | F1 | — |
| Voltar / fechar modal | Esc | botão Fechar |
| Tela cheia | F11 | — |

O jogo aceita mouse e toque (no desktop, o toque chega como evento de mouse), além de todo o
fluxo por teclado.

## Sistemas do jogo

### Contratos

Cada pedido traz cliente, persona (gamer, streamer, estudante, editor, escritório…), modelo,
quantidade, prazo e pagamento por unidade.

- **O prazo é derivado do modelo**: horas base do modelo × quantidade ÷ horas úteis do dia,
  com folga que diminui conforme o nível sobe.
- **O valor é justo por unidade**: soma do custo de referência das peças do modelo
  (custo do fornecedor, sem margem de oficina), multiplicado por um fator de dificuldade
  (que cresce com o nível e com a persona) mais o custo de horas de trabalho.
- Entregar com qualidade abaixo do mínimo rende menos; atrasar gera multa diária e perda de reputação.
- Contratos atrasados podem ser abandonados (com penalidade de reputação).
- Os pedidos disponíveis se renovam a cada dia.

### Oficina e montagem

- 9 categorias de peças: **CPU, placa de vídeo, placa-mãe, memória RAM, cooler, fonte,
  armazenamento, gabinete e monitor**.
- Cada peça tem marca, geração/versão, tier (**C, B, A, S**) e especificações reais
  (núcleos, threads, TDP, VRAM, watts, capacidade, velocidade, socket, formato).
- Marcas de ponta por área: Vulkan/Vertex (CPU), NovaForce/Prism (GPU), IronRock (placa-mãe),
  Ghostline/Obsidian/StarVault (memória e armazenamento), Aeris (cooler), Voltariz (fonte),
  LumenWorks (gabinete), Pixelshift (monitor).
- **Compatibilidade** é calculada de verdade: socket da CPU e chipset da placa-mãe, formato da
  placa-mãe no gabinete, DDR, potência da fonte (com folga de 20%), altura do cooler e monitor.
  Peça incompatível reduz a qualidade e é mostrada em vermelho.
- **Afinidade com o cliente**: cada persona tem categorias favoritas; combiná-las aumenta a
  qualidade final e o pagamento.
- **Dicas da IA** (desbloqueada com a pesquisa *IA de Compatibilidade*) sugerem a peça ideal por
  slot; sem ela, você escolhe no seletor de peças.
- **Estoque**: comprar peças antecipadamente acelera a produção; o estoque é compartilhado entre
  todos os contratos.

### Teste de bancada

Um minigame de timing: o marcador corre pela régua e você precisa pará-lo na faixa verde.

- Quanto mais perto do centro da faixa, maior o **bônus de qualidade** (até +18 pontos).
- Tensão, clock e temperatura reagem ao resultado — CPUs quentes mostram °C mais altos.
- A **Bancada de teste** (infraestrutura) alarga a faixa e reduz o risco.
- Fundir a máquina por excesso de calor/tensão reduz a qualidade da unidade.

### Mercado de peças

- Preços oscilam por dia e por geração do mercado (gerações mais novas = peças melhores e caras).
- Cada peça tem **estoque do fornecedor** no dia (acabou, espere amanhã ou use outra).
- Comprar 5+ unidades aplica **preço de atacado** (pesquisa *Compra em atacado* melhora).
- Vender peças do estoque devolve parte do valor.

### Equipe

Candidatos aparecem a cada dia. Funções: **montador** (mais horas/dia), **técnico** (qualidade
fixa), **comercial** (mais pagamento), **pesquisador** (mais P&D), **eletricista** (menos consumo).
Cada um tem salário diário, taxa de contratação e nível de habilidade.

### Pesquisa e desenvolvimento

14 tecnologias em três ramos (produção, comercial, infraestrutura), todas com custo em **P&D**:

| Ramo | Exemplos |
|------|----------|
| Produção | Banca Pro, Diagnóstico automático, Perfil de overclock, Laboratório next-gen |
| Comercial | Marketing digital, Compra em atacado, Portfólio, IA de Compatibilidade |
| Infraestrutura | Painéis eficientes, Bateria inteligente, Refrigeração líquida, Fibra dedicada |

P&D é gerado por dia (base + pesquisadores + nível) e por entregas acima da qualidade mínima.

### Infraestrutura

- **Placas solares**: geram energia e reduzem a conta de luz.
- **Banco de baterias**: cobre o consumo em apagões.
- **Ar-condicionado**: reduz a temperatura e o calor do quarto.
- **Fibra dedicada**: mais P&D e pedidos melhores.
- **Rack de teste**: mais precisão no teste de bancada.
- **Bancada extra**: mais uma vaga de trabalho simultânea.

Apagões acontecem quando o consumo passa da geração — sem bateria, você perde horas e qualidade.

### Finanças e falência

- Receita por entrega, despesas com peças, aluguel, energia, salários e juros.
- Empréstimos com juros diários (limite de crédito cresce com o patrimônio).
- Histórico dos últimos 14 dias em gráfico e lançamentos no livro-caixa.
- **Falência** após 3 dias consecutivos com caixa negativo.

### Progressão, níveis e pontuação

10 níveis, de **“Quarto emprestado”** a **“Lenda do hardware”**. Reputação sobe com entregas
boas e cai com atrasos, falhas e abandono. Cada nível libera modelos maiores, mais vagas,
pedidos melhores e preços mais altos — e cobra mais aluguel e exigência de qualidade.

A pontuação soma qualidade, dificuldade do modelo e bônus de entrega; o melhor resultado fica
registrado no save.

## Idiomas, áudio e saves

- **Configurações** (no menu): idioma **PT-BR / EN / ES** e efeitos sonoros ligados/desligados.
  O idioma é detectado automaticamente na primeira execução.
- **Áudio** é sintetizado em tempo de execução: efeitos (cliques, moedas, erros, aceite) e uma
  trilha chiptune opcional geradas por uma thread de áudio em PCM 16-bit — sem arquivos de som e
  sem bibliotecas. Se a máquina não tiver dispositivo de áudio, o jogo segue normalmente.
- **Saves**: 3 slots manuais + salvamento automático ao dormir, em
  `~/.chipforge/saves/slot*.sav` (`%USERPROFILE%\.chipforge` no Windows).
  Salvar rápido com **S**.

## Estrutura do projeto

```
assets/                          cenário pixel art do quarto-oficina
docs/screenshots/                capturas usadas neste README
src/main/java/chipforge/
├── Main.java                    entrada (java -jar)
├── App.java                     janela, canvas 1280×720, laço de 60 fps, entrada
├── core/
│   ├── GameState.java           todo o estado da partida (serializável)
│   ├── I18n.java                PT-BR / EN / ES + formatação de dinheiro
│   ├── Ledger.java              lançamentos do caixa
│   ├── Settings.java            idioma e som (~/.chipforge)
│   ├── Saves.java               3 slots + autosave
│   └── Audio.java               síntese de efeitos
├── data/                        catálogo de peças, personas, modelos, pesquisa, equipe, infra
├── sim/
│   ├── Contract.java            pedido + progresso
│   ├── ContractFactory.java     geração de pedidos (prazo e preço)
│   ├── Market.java              preços, estoque do dia, tendências
│   ├── Build.java               compatibilidade, qualidade, horas, custo
│   └── Simulator.java           entrega, reputação, dia, falência
├── ui/                          telas, painéis, widgets e ícones pixel
│   └── modal/                   bancada, seletor de peças, saves, configurações, level up…
└── tools/Snapshots.java         gerador de capturas headless (desenvolvimento)
```

## Galeria

| Oficina | Contratos |
|---|---|
| ![](docs/screenshots/02-oficina.png) | ![](docs/screenshots/03-contratos.png) |

| Mercado | Pesquisa |
|---|---|
| ![](docs/screenshots/04-mercado.png) | ![](docs/screenshots/06-pesquisa.png) |

| Finanças | Teste de bancada |
|---|---|
| ![](docs/screenshots/08-financas.png) | ![](docs/screenshots/10-bancada.png) |

| Equipe | Novo nível |
|---|---|
| ![](docs/screenshots/05-equipe.png) | ![](docs/screenshots/13-nivel.png) |

Ajuda rápida (**F1**) e configurações (**☰**) ficam sempre a um clique:

![Ajuda](docs/screenshots/15-ajuda.png)

## English

**ChipForge** is a pixel-art hardware-workshop management game written in plain **Java (Swing /
Java2D)** with no external dependencies.

- Build: `./build.sh` (or `build.bat`), then `./run.sh`.
- Requires JDK 17+. The game renders to a 1280×720 canvas with nearest-neighbour scaling, so the
  pixels stay crisp at any window size.
- Take contracts, pick parts for each slot (compatibility, tier and client affinity matter), pass
  the bench timing test, buy stock, research upgrades, hire staff and keep the lights on.
- Full keyboard **and** mouse/touch support, three save slots plus autosave, and PT-BR / EN / ES.

## Licença

Distribuído sob a licença incluída em [`LICENSE`](LICENSE).
