package Principal;

// ============================================
// IMPORTAÇÕES DO JAVA
// ============================================

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.List;
import javax.swing.JPanel;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.Timer;

import Persistencia.SaveDAO;

// ============================================
// IMPORTAÇÕES DAS ENTIDADES
// ============================================

import Entity.Player;
import Entity.NPC;
import Entity.NPCChefe;
import Entity.GerenciadorNPC;
import Entity.GerenciadorNPCChefes;

// ============================================
// IMPORTAÇÕES DO SISTEMA POKÉMON
// ============================================

import Pokemon.Pokemon;
import Pokemon.PokemonAPI;
import Pokemon.EquipePokemon;
import Pokemon.MenuPokemon;
import Pokemon.SelecaoPokemon;
import Pokemon.TelaBatalha;
import Pokemon.TelaEvolucao;
import Pokemon.Golpe;
import Pokemon.GerenciadorEncontros;
import Pokemon.Inventario;
import Pokemon.MenuMochila;

// ============================================
// IMPORTAÇÕES DO SISTEMA DE CAMPANHA
// ============================================

import Pokemon.Campanha;
import Pokemon.Chefe;

// ============================================
// IMPORTAÇÃO DOS MAPAS
// ============================================

import tile.TileManager;

public class PainelDeJogo extends JPanel {

    private static final long serialVersionUID = 1L;

    // ========================================
    // 1. CONFIGURAÇÕES DA TELA
    // ========================================

    final int originalTileSize = 16;
    final int scale = 3;

    public final int tileSize = originalTileSize * scale;

    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;

    // Resolução: 768 x 576
    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    private final BufferedImage quadro = new BufferedImage(
            screenWidth, screenHeight, BufferedImage.TYPE_INT_RGB);
    private Rectangle limitesJanela;

    // ========================================
    // 2. CONFIGURAÇÕES DO MUNDO
    // ========================================

    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;

    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;

    // ========================================
    // 3. CONFIGURAÇÕES DE FPS
    // ========================================

    private static final long PASSO_NS = 1_000_000_000L / 60;
    private final Timer relogio = new Timer(8, e -> atualizarQuadro());
    private long ultimoPasso;

    // ========================================
    // 4. SISTEMAS PRINCIPAIS
    // ========================================

    public TileManager tileM =
        new TileManager(this);

    KeyHandler KeyH =
        new KeyHandler(this);

    // ========================================
    // 5. SISTEMA DE CAMPANHA E PERSISTÊNCIA
    // ========================================

    public Campanha campanha =
        new Campanha();

    public int usuarioId = 1;
    private boolean inicialSalvo = false;
    private boolean aguardandoFimEvolucao = false;

    // ========================================
    // 6. SISTEMA DE POKÉMON
    // ========================================

    public EquipePokemon equipePokemon =
        new EquipePokemon();

    // ========================================
    // INVENTÁRIO DE FELIPE
    // ========================================

    public final Inventario inventario =
        new Inventario();

    // ========================================
    // MENU DA MOCHILA
    // ========================================

    public final MenuMochila menuMochila =
        new MenuMochila(inventario);

    public TelaBatalha telaBatalha =
        new TelaBatalha();

    public TelaEvolucao telaEvolucao =
        new TelaEvolucao();

    // ========================================
    // SISTEMA DE ENCONTROS SELVAGENS
    // ========================================

    public final GerenciadorEncontros gerenciadorEncontros =
        new GerenciadorEncontros(tileM.mapScale);

    private CompletableFuture<Runnable> carregamento;
    private String tituloCarregamento;
    private boolean batalhaSelvagem;
    private Golpe golpeEspecial;

    // Fila de Pokémon aguardando evolução

    private final Queue<Pokemon> filaEvolucoes =
        new ArrayDeque<>();

    public MenuPokemon menuPokemon =
        new MenuPokemon(equipePokemon);

    public SelecaoPokemon selecaoPokemon;

    // ========================================
    // 7. SISTEMA DE COLISÕES E JOGADOR
    // ========================================

    public CollisionChecker cChecker =
        new CollisionChecker(this);

    public Player player =
        new Player(this, KeyH);

    // ========================================
    // 8. SISTEMA DE NPCs
    // ========================================

    public NPC tioRecepcao =
        new NPC(this);

    public GerenciadorNPC gerenciadorNPC =
        new GerenciadorNPC(this);

    public GerenciadorNPCChefes gerenciadorNPCChefes =
        new GerenciadorNPCChefes(this);

    // ========================================
    // 9. SISTEMA DE DIÁLOGOS E GAME OVER
    // ========================================

    public Dialogo dialogo =
        new Dialogo(this);

    // Tela de Game Over
    public TelaGameOver telaGameOver =
        new TelaGameOver(this);

    // Tela Final (Wilson)
    public final TelaFinal telaFinal = new TelaFinal(this);

    // Solicitação de reinício da campanha
    private volatile boolean reiniciarSolicitado = false;

    // Chefe aguardando o início da batalha
    private Chefe chefePendente = null;

    // Chefe enfrentado na batalha atual
    private Chefe chefeEmBatalha = null;

    // ========================================
    // 10. CATRACAS E TRANSIÇÕES
    // ========================================

    public Catraca catraca =
        new Catraca(tileM.mapScale);

    public TransicaoMapa transicao =
        new TransicaoMapa(this);

    public int mapaAtual = 1;

    // ========================================
    // 11. CONSTRUTOR
    // ========================================

    public PainelDeJogo() {
        this(1);
    }

    public PainelDeJogo(int usuarioId) {
        this.usuarioId = usuarioId;

        // Define o tamanho da janela
        this.setPreferredSize(
            new Dimension(screenWidth, screenHeight)
        );

        this.setBackground(Color.BLACK);

        this.setDoubleBuffered(true);

        this.addKeyListener(KeyH);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent evento) {
                limparComandos();
                KeyH.liberarTeclas();
            }
        });

        this.setFocusable(true);

        // Carrega as colisões iniciais
        cChecker.loadMap001Collisions();

        carregarChefes();
        carregarIniciais();
    }

    // Atualização, desenho e teclado compartilham a fila de eventos do Swing.
    public void iniciar() {
        ultimoPasso = System.nanoTime();
        relogio.start();
    }

    public void parar() {
        relogio.stop();
    }

    public boolean podeSalvarAoFechar() {
        return !estaCarregando()
            && selecaoPokemon != null
            && !selecaoPokemon.ativo
            && !telaGameOver.ativo
            && equipePokemon != null
            && equipePokemon.getQuantidade() > 0;
    }

    private void atualizarQuadro() {
        long agora = System.nanoTime();
        long passos = (agora - ultimoPasso) / PASSO_NS;
        if (passos == 0) return;

        // Descartar o atraso de pausas longas, mantendo a fração do próximo passo.
        ultimoPasso += passos * PASSO_NS;
        for (int i = 0; i < Math.min(2, passos); i++) {
            update();
        }
        repaint();
    }

    public boolean estaCarregando() {
        return carregamento != null;
    }

    // Só a consulta roda em segundo plano. O resultado é aplicado no próximo update.
    private <T> void carregar(String titulo, Callable<T> consulta,
                              Consumer<T> sucesso, Runnable falha) {
        limparComandos();
        tituloCarregamento = titulo;
        carregamento = CompletableFuture.supplyAsync(() -> {
            try {
                T dados = consulta.call();
                return () -> sucesso.accept(dados);
            } catch (Exception e) {
                if (e instanceof InterruptedException) Thread.currentThread().interrupt();
                System.err.println(titulo + " - " + e.getMessage());
                return falha;
            }
        });
    }

    private record InicioCarregado(SelecaoPokemon selecao, SaveDAO.DadosSave save) {}

    void carregarIniciais() {
        if (estaCarregando() || selecaoPokemon != null) return;
        EquipePokemon equipe = equipePokemon;
        carregar("Carregando PokéIF", () -> {
            SaveDAO.DadosSave save = SaveDAO.carregarDadosSave(usuarioId);
            if (save != null) {
                SelecaoPokemon selecao = new SelecaoPokemon(save.equipe);
                selecao.ativo = false;
                return new InicioCarregado(selecao, save);
            }
            return new InicioCarregado(new SelecaoPokemon(equipe), null);
        }, resultado -> {
            selecaoPokemon = resultado.selecao();
            if (resultado.save() != null) {
                SaveDAO.aplicarSaveNoPainel(resultado.save(), this);
                inicialSalvo = true;
            } else {
                tileM.updateCamera();
            }
        }, () -> selecaoPokemon = null);
    }

    // ========================================
    // 14. ATUALIZAÇÃO PRINCIPAL
    // ========================================

    public void update() {

        // ====================================
        // 14.0 - GAME OVER
        // ====================================

        // Processa a solicitação de reinício
        if (reiniciarSolicitado) {

            reiniciarSolicitado = false;

            reiniciarCampanha();

            return;
        }

        if (telaFinal.isAtiva() || telaGameOver.ativo) {

            return;
        }

        // ========================================
        // Aplicar uma única vez, sem esperar a rede na interface.
        if (estaCarregando()) {
            if (carregamento.isDone()) {
                Runnable concluir = carregamento.join();
                carregamento = null;
                limparComandos();
                concluir.run();
            }
            return;
        }

        // ====================================
        // 14.1 - SISTEMA DE EVOLUÇÃO UNIVERSAL
        // ====================================

        if (telaEvolucao.ativo) {

            aguardandoFimEvolucao = true;

            telaEvolucao.update();

            return;
        }

        // Verificar próxima evolução da fila

        if (!filaEvolucoes.isEmpty()) {

            iniciarProximaEvolucao();

            if (telaEvolucao.ativo) {

                aguardandoFimEvolucao = true;

                return;
            }
        }

        // Salva uma única vez após concluir todas as evoluções
        if (aguardandoFimEvolucao) {

            aguardandoFimEvolucao = false;

            if (!telaGameOver.ativo) {
                SaveDAO.salvarProgresso(usuarioId, this);
            }
        }

        // ====================================
        // 14.2 - TELA DE BATALHA
        // ====================================

        if (telaBatalha.ativo) {

            telaBatalha.update();

            return;
        }

        // ========================================
        // 14.3 - RESULTADO E EVOLUÇÃO DA EQUIPE
        // V7.10.0
        // ========================================

        if (telaBatalha.batalha != null &&
            !telaBatalha.batalha.ativa) {

            boolean venceu =
                telaBatalha.batalha.vitoria;

            // ====================================
            // PROCESSAR RESULTADO DA BATALHA
            // ====================================

            if (chefeEmBatalha != null) {

                processarResultadoChefe();

            } else if (batalhaSelvagem) {

                processarResultadoSelvagem(
                    venceu,
                    telaBatalha.batalha.fugiu,
                    telaBatalha.batalha.capturado
                );
            }

            // Limpar batalha encerrada

            telaBatalha.batalha = null;

            // Limpar efeitos temporários da equipe

            equipePokemon.resetarStatusEquipe();

            // ====================================
            // IMPEDIR EVOLUÇÕES APÓS WILSON
            // ====================================

            if (campanha.jogoEncerrado()) {

                filaEvolucoes.clear();

                for (Pokemon pokemon :
                     equipePokemon.getEquipe()) {

                    pokemon.evolucaoAutomatica = true;
                }

                SaveDAO.salvarProgresso(usuarioId, this);

                limparComandos();

                return;
            }

            // Impedir evolução durante Game Over

            if (telaGameOver.ativo) {

                return;
            }

            // ====================================
            // VERIFICAR EVOLUÇÕES APÓS A VITÓRIA
            // ====================================

            if (venceu) {

                verificarEvolucoesEquipe();

                iniciarProximaEvolucao();

            } else {

                // Restaurar evolução automática

                for (Pokemon pokemon :
                     equipePokemon.getEquipe()) {

                    pokemon.evolucaoAutomatica = true;
                }
            }

            limparComandos();

            // Salva UMA única vez ao encerrar a batalha
            SaveDAO.salvarProgresso(usuarioId, this);

            // Aguardar todas as evoluções

            if (telaEvolucao.ativo) {

                aguardandoFimEvolucao = true;

                return;
            }
        }

        // ====================================
        // 14.4 - SELEÇÃO DO POKÉMON INICIAL
        // ====================================

        if (selecaoPokemon == null ||
            selecaoPokemon.ativo) {

            return;
        }

        if (!inicialSalvo && equipePokemon.getQuantidade() > 0) {
            inicialSalvo = true;
            SaveDAO.salvarProgresso(usuarioId, this);
        }

        // ====================================
        // 14.5 - MENU DA EQUIPE
        // ====================================

        if (menuPokemon.ativo) {

            return;
        }

        // ====================================
        // 14.5.1 - MENU DA MOCHILA
        // ====================================

        if (menuMochila.ativo) {

            return;
        }

        // ====================================
        // 14.6 - SISTEMA DE DIÁLOGOS
        // V7.10.0 - SISTEMA DE ESCOLHAS
        // ====================================

        if (dialogo.ativo) {

            if (KeyH.interactPressed) {

                KeyH.interactPressed = false;

                // Verificar se existe uma escolha

                if (dialogo.isModoEscolha()) {

                    int escolha =
                        dialogo.getOpcaoSelecionada();

                    dialogo.fechar();

                    processarEscolhaWilson(escolha);

                    return;
                }

                // Fechar diálogo comum

                dialogo.fechar();

                if (campanha.jogoEncerrado()) {
                    limparComandos();
                    telaFinal.abrir();
                    return;
                }

                // Inicia batalha após o diálogo

                if (chefePendente != null) {

                    Chefe chefe = chefePendente;

                    chefePendente = null;

                    iniciarBatalhaChefe(chefe);
                }
            }

            return;
        }

        // ========================================
        // 14.6.1 - ENCERRAMENTO DA CAMPANHA
        // V7.10.0
        // ========================================

        if (campanha.jogoEncerrado()) {

            limparComandos();

            return;
        }

        // ====================================
        // 14.8 - SISTEMA DE INTERAÇÕES
        // ====================================

        if (KeyH.interactPressed) {

            KeyH.interactPressed = false;

            Rectangle areaJogador = new Rectangle(

                player.worldX + player.solidArea.x,

                player.worldY + player.solidArea.y,

                player.solidArea.width,

                player.solidArea.height
            );

            // ================================
            // INTERAÇÃO COM A CATRACA
            // ================================

            if (mapaAtual == 2 &&
                catraca.estaProximo(areaJogador) &&
                !catraca.isEntradaLiberada()) {

                // Exige a vitória contra Igor Pain

                if (!campanha.isCatracaLiberada()) {

                    dialogo.abrir(
                        "Catraca",
                        "Acesso bloqueado!\n"
                        + "Derrote Igor Pain para conseguir "
                        + "a senha da catraca."
                    );

                } else {

                    // Solicita a senha

                    catraca.solicitarSenha(this);
                }

                limparComandos();

                requestFocusInWindow();

                return;
            }

            // ================================
            // INTERAÇÃO COM OS CHEFES
            // ================================

            NPCChefe npcChefe =
                gerenciadorNPCChefes.buscarChefeProximo();

            if (npcChefe != null) {

                interagirComChefe(npcChefe);

                return;
            }

            // ================================
            // INTERAÇÃO COM NPCs COMUNS
            // V7.9.0 - REPOSIÇÃO DE POKÉBOLAS
            // ================================

            NPC npc =
                gerenciadorNPC.buscarNPCProximo();

            if (npc != null) {

                String mensagem = npc.getDialogo();

                // =================================
                // TIO DA RECEPÇÃO
                // =================================

                if (npc == tioRecepcao) {
                    if (campanha.isCatracaLiberada()) {
                        mensagem += "\n" + Campanha.LEMBRETE_CATRACA;
                    }

                    // Repor estoque até cinco Pokébolas

                    int recebidas =
                        inventario.reporPokebolas();

                    if (recebidas > 0) {
                        SaveDAO.salvarProgresso(usuarioId, this);
                    }

                    // Acrescentar diálogo de reposição

                    mensagem +=
                        npc.getDialogoReposicao(recebidas);

                    System.out.println("====================");

                    System.out.println(
                        "INTERACAO COM TIO DA RECEPCAO"
                    );

                    System.out.println(
                        "Pokebolas recebidas: "
                        + recebidas
                    );

                    System.out.println(
                        "Estoque atual: "
                        + inventario.getPokebolas()
                    );

                    System.out.println("====================");
                }

                // Exibir diálogo do NPC

                dialogo.abrir(
                    npc.nome,
                    mensagem
                );

                limparComandos();

                return;
            }
        }

        // ========================================
        // 14.9 - ATUALIZAÇÃO DO JOGADOR
        // ========================================

        // Guardar posição anterior

        int xAnterior = player.worldX;
        int yAnterior = player.worldY;

        // Atualizar movimentação

        player.update();

        // Calcular deslocamento real

        int deslocamentoX =
            player.worldX - xAnterior;

        int deslocamentoY =
            player.worldY - yAnterior;

        // Verificar encontros selvagens

        if (!dialogo.ativo &&
            verificarEncontroSelvagem(
                deslocamentoX,
                deslocamentoY
            )) {

            tileM.updateCamera();

            return;
        }

        // ====================================
        // 14.10 - TRANSIÇÕES AUTOMÁTICAS
        // ====================================

        transicao.verificarTransicao();

        // ====================================
        // 14.11 - ATUALIZAÇÃO DA CÂMERA
        // ====================================

        tileM.updateCamera();
    }

    // ========================================
    // 15. RENDERIZAÇÃO DO JOGO
    // ========================================

    void alternarTelaCheia() {
        if (!(SwingUtilities.getWindowAncestor(this) instanceof JFrame janela)) return;
        boolean entrar = limitesJanela == null;
        Rectangle destino;
        if (entrar) {
            limitesJanela = janela.getBounds();
            destino = janela.getGraphicsConfiguration().getBounds();
        } else {
            destino = limitesJanela;
            limitesJanela = null;
        }

        // Manter o mesmo painel, sua partida e seu relógio nas duas exibições.
        janela.dispose();
        janela.setUndecorated(entrar);
        janela.setBounds(destino);
        janela.setVisible(true);
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Renderizar tudo na resolução lógica, inclusive diálogos e menus.
        Graphics2D cena = quadro.createGraphics();
        try {
            cena.setColor(getBackground());
            cena.fillRect(0, 0, screenWidth, screenHeight);
            desenharCena(cena);
        } finally {
            cena.dispose();
        }

        int unidade = Math.min(getWidth() / 4, getHeight() / 3);
        int largura = unidade * 4;
        int altura = unidade * 3;
        Graphics2D tela = (Graphics2D) g.create();
        try {
            tela.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            tela.drawImage(quadro, (getWidth() - largura) / 2, (getHeight() - altura) / 2,
                    largura, altura, null);
        } finally {
            tela.dispose();
        }
    }

    private void desenharCena(Graphics2D g2) {
        if (telaFinal.isAtiva()) {
            telaFinal.draw(g2, screenWidth, screenHeight);
            return;
        }

        // ========================================
        // TELA DE CARREGAMENTO
        // ========================================

        if (estaCarregando()) {

            g2.setColor(new Color(30, 16, 48));

            g2.fillRect(
                0, 0,
                screenWidth, screenHeight
            );

            g2.setColor(new Color(190, 145, 255));

            g2.setFont(
                g2.getFont().deriveFont(30f)
            );

            String titulo = tituloCarregamento;

            int larguraTitulo =
                g2.getFontMetrics().stringWidth(titulo);

            g2.drawString(
                titulo,
                (screenWidth - larguraTitulo) / 2,
                screenHeight / 2 - 20
            );

            g2.setColor(Color.WHITE);

            g2.setFont(
                g2.getFont().deriveFont(18f)
            );

            String mensagem =
                "Carregando dados da PokéAPI...";

            int larguraMensagem =
                g2.getFontMetrics().stringWidth(mensagem);

            g2.drawString(
                mensagem,
                (screenWidth - larguraMensagem) / 2,
                screenHeight / 2 + 25
            );

            return;
        }

        // ====================================
        // 15.0 - GAME OVER
        // ====================================

        if (telaGameOver.ativo) {

            telaGameOver.draw(
                g2,
                screenWidth,
                screenHeight
            );

            return;
        }

        // ====================================
        // 15.1 - TELA DE EVOLUÇÃO
        // ====================================

        if (telaEvolucao.ativo) {

            telaEvolucao.draw(
                g2,
                screenWidth,
                screenHeight
            );

            return;
        }

        // ====================================
        // 15.2 - TELA DE BATALHA
        // ====================================

        if (telaBatalha.ativo) {

            telaBatalha.draw(
                g2,
                screenWidth,
                screenHeight
            );

            return;
        }

        // ====================================
        // 15.3 - ERRO NO CARREGAMENTO
        // ====================================

        if (selecaoPokemon == null) {

            g2.setColor(Color.WHITE);

            g2.setFont(g2.getFont().deriveFont(18f));
            g2.drawString("Não foi possível carregar os Pokémon iniciais.", 185, 265);
            g2.drawString("Verifique a conexão e pressione ENTER para tentar de novo.", 137, 305);

        // ====================================
        // 15.4 - SELEÇÃO DO POKÉMON
        // ====================================

        } else if (selecaoPokemon.ativo) {

            selecaoPokemon.draw(
                g2,
                screenWidth,
                screenHeight
            );

        // ========================================
        // 15.5 - MENU DA EQUIPE
        // ========================================

        } else if (menuPokemon.ativo) {

            menuPokemon.draw(
                g2,
                screenWidth,
                screenHeight
            );

        // ========================================
        // 15.5.1 - MENU DA MOCHILA
        // ========================================

        } else if (menuMochila.ativo) {

            menuMochila.draw(
                g2,
                screenWidth,
                screenHeight
            );

        // ========================================
        // 15.6 - EXPLORAÇÃO NORMAL
        // ========================================

        } else {

            // Desenha o mapa
            tileM.draw(g2);

            // Desenha NPCs comuns
            gerenciadorNPC.draw(g2);

            // Desenha os chefes
            gerenciadorNPCChefes.draw(
                g2,
                tileM.cameraX,
                tileM.cameraY
            );

            // Desenha Felipe
            player.draw(g2);

            // Desenha os diálogos
            dialogo.draw(g2);
        }
    }

    // ========================================
    // 17. CARREGAMENTO DOS CHEFES
    // ========================================

    private void carregarChefes() {

        System.out.println("====================");
        System.out.println("CARREGANDO CHEFES");
        System.out.println("====================");

        // ====================================
        // 17.1 - IGOR PAIN
        // ====================================

        // Próximo às plantas do Map001

        gerenciadorNPCChefes.adicionarChefe(
            "Igor Pain",
            1,
            1392,
            480
        );

        // ====================================
        // 17.2 - GODTHEUS
        // ====================================

        // Depois das catracas do Map002

        gerenciadorNPCChefes.adicionarChefe(
            "Godtheus",
            2,
            864,
            96
        );

        // ====================================
        // 17.3 - THO+
        // ====================================

        // Próximo à primeira porta azul

        gerenciadorNPCChefes.adicionarChefe(
            "Tho+",
            3,
            240,
            240
        );

        // ====================================
        // 17.4 - OGER
        // ====================================

        // Ao lado direito da segunda porta azul

        gerenciadorNPCChefes.adicionarChefe(
            "Oger",
            3,
            768,
            96
        );

        // ====================================
        // 17.5 - WILSON
        // CHEFE SECRETO - V7.10.0
        // ====================================

        // Obter Wilson separadamente

        Chefe wilson = campanha
            .getGerenciadorChefes()
            .getWilson();

        // Adicionar Wilson ao laboratorio

        gerenciadorNPCChefes.adicionarChefe(
            wilson,
            4,
            360,
            864
        );

        // ====================================
        // RESULTADO DO CARREGAMENTO
        // ====================================

        int quantidade =
            gerenciadorNPCChefes.getChefes().size();

        System.out.println("====================");

        System.out.println(
            "Chefes cadastrados: " + quantidade + "/5"
        );

        if (quantidade == 5) {

            System.out.println(
                "Todos os chefes foram cadastrados!"
            );

        } else {

            System.err.println(
                "Erro no cadastro dos chefes."
            );
        }

        System.out.println("====================");
    }

    // ========================================
    // 18. INTERAÇÃO COM OS CHEFES
    // ========================================

    void cancelarTreino() {
        if (chefePendente != null && chefePendente.ordem == 1 && chefePendente.foiDerrotado()) {
            chefePendente = null;
            dialogo.fechar();
            limparComandos();
        }
    }

    private void interagirComChefe(NPCChefe npc) {

        Chefe chefe = npc.chefe;

        chefePendente = null;

        limparComandos();

        // ========================================
        // 18.0 - INTERAÇÃO COM WILSON
        // V7.10.0
        // ========================================

        if (chefe == campanha.getGerenciadorChefes()
                             .getWilson()) {

            interagirComWilson(chefe);

            return;
        }

        // ========================================
        // 18.1 - CHEFE JÁ DERROTADO
        // ========================================

        if (chefe.foiDerrotado()) {

            // ====================================
            // IGOR PAIN - TREINAMENTO
            // ====================================

            if (chefe.ordem == 1) {

                chefePendente = chefe;

                dialogo.abrir(
                    chefe.nome,
                    Campanha.LEMBRETE_CATRACA + "\n"
                    + "Quer recuperar sua equipe e treinar, Felipe?\n"
                    + "E para treinar ou Esc para voltar ao mapa."
                );

            // ====================================
            // GODTHEUS - RECUPERAÇÃO
            // ====================================

            } else if (chefe.ordem == 2 &&
                       campanha.isRecuperacaoLiberada()) {

                Pokemon jogador =
                    equipePokemon.getPokemonPrincipal();

                if (jogador != null) {

                    // Recupera toda a equipe
                    equipePokemon.recuperarEquipe();
                    SaveDAO.salvarProgresso(usuarioId, this);

                    dialogo.abrir(
                        chefe.nome,
                        "Ola, Felipe!\n"
                        + "Recuperei completamente seu Pokemon!\n"
                        + "Sempre que precisar, volte aqui."
                    );

                    System.out.println("====================");
                    System.out.println("RECUPERACAO COM GODTHEUS");
                    System.out.println("HP: " + jogador.hpAtual
                        + "/" + jogador.hpMaximo);
                    System.out.println("PP completamente restaurados!");
                    System.out.println("====================");
                }

            // ====================================
            // DEMAIS CHEFES DERROTADOS
            // ====================================

            } else {

                dialogo.abrir(
                    chefe.nome,
                    chefe.dialogoVitoria
                );
            }

            return;
        }

        // ====================================
        // 18.2 - CHEFE BLOQUEADO
        // ====================================

        if (!campanha.getGerenciadorChefes()
                .podeEnfrentar(chefe)) {

            dialogo.abrir(
                chefe.nome,
                chefe.dialogoBloqueado
            );

            return;
        }

        // ====================================
        // 18.3 - CHEFE DISPONÍVEL
        // ====================================

        chefePendente = chefe;

        dialogo.abrir(
            chefe.nome,
            chefe.dialogoInicial
        );

        System.out.println(
            "Interacao com chefe: " + chefe.nome
        );
    }

    // ========================================
    // 18.4 - INTERAÇÃO COM WILSON
    // ========================================

    private void interagirComWilson(Chefe wilson) {

        limparComandos();

        chefePendente = null;

        // Verificar se o jogo já terminou

        if (campanha.jogoEncerrado()) {

            return;
        }

        // Exigir a vitória contra Oger

        if (!campanha.isWilsonLiberado()) {

            dialogo.abrir(
                wilson.nome,
                wilson.dialogoBloqueado
            );

            return;
        }

        // Abrir menu de escolha

        dialogo.abrirEscolha(
            wilson.nome,
            wilson.dialogoInicial
            + "\nVocê aceita o desafio?"
        );

        System.out.println("====================");
        System.out.println("DESAFIO DE WILSON");
        System.out.println("Aguardando escolha...");
        System.out.println("====================");
    }

    // ========================================
    // 18.5 - PROCESSAR ESCOLHA DE WILSON
    // V7.10.0
    // ========================================

    private void processarEscolhaWilson(int escolha) {

        limparComandos();

        if (!campanha.isWilsonLiberado()) {

            return;
        }

        Chefe wilson = campanha
            .getGerenciadorChefes()
            .getWilson();

        // ====================================
        // SIM - ACEITAR DESAFIO
        // ====================================

        if (escolha == 0) {

            chefePendente = wilson;

            dialogo.abrir(
                wilson.nome,
                "Excelente, Felipe!\n"
                + "Vamos para nossa última batalha!\n"
                + "Pressione E para começar!"
            );

            System.out.println("====================");
            System.out.println("DESAFIO ACEITO!");
            System.out.println("Felipe VS Wilson");
            System.out.println("====================");

        // ====================================
        // NÃO - RECUSAR DESAFIO
        // ====================================

        } else if (escolha == 1) {

            chefePendente = null;

            // Registrar encerramento da campanha

            campanha.recusarDesafioWilson();
            SaveDAO.salvarProgresso(usuarioId, this);

            // Último diálogo de Wilson

            dialogo.abrir(
                wilson.nome,
                "Tudo bem, Felipe!\n"
                + "Agora vá se sentar.\n"
                + "Vamos começar a aula!"
            );

            limparComandos();
        }
    }

    // ========================================
    // 19. INICIAR BATALHA CONTRA CHEFE
    // V7.5.0 - BATALHA ENTRE EQUIPES
    // ========================================

    private void iniciarBatalhaChefe(Chefe chefe) {

        if (chefe == null ||
            telaGameOver.ativo ||
            telaBatalha.ativo ||
            telaEvolucao.ativo ||
            telaBatalha.batalha != null) {

            return;
        }

        // ====================================
        // 19.1 - IDENTIFICAR TREINAMENTO
        // ====================================

        boolean treinamento =
            chefe.ordem == 1 &&
            chefe.foiDerrotado();

        // Identificar batalha secreta

        boolean desafioWilson =
            chefe == campanha.getGerenciadorChefes()
                             .getWilson();

        // Verificar disponibilidade de Wilson

        if (desafioWilson) {

            if (!campanha.isWilsonLiberado()) {

                return;
            }

        } else if (!treinamento &&
            !campanha.getGerenciadorChefes()
                .podeEnfrentar(chefe)) {

            return;
        }

        Pokemon jogador =
            equipePokemon.getPokemonAtivo();

        if (jogador == null) {

            return;
        }

        // ====================================
        // 19.2 - VERIFICAR EQUIPE DISPONÍVEL
        // ====================================

        if (!treinamento &&
            jogador.estaDerrotado()) {

            int indice =
                equipePokemon.buscarProximoDisponivel();

            if (indice == -1) {

                dialogo.abrir(
                    chefe.nome,
                    "Sua equipe esta sem energia!\n"
                    + "Recupere seus Pokemon antes de batalhar."
                );

                return;
            }

            if (!equipePokemon.trocarPokemon(indice)) {

                return;
            }
        }

        Pokemon inicial = equipePokemon.getPokemonPrincipal();
        if (!treinamento && chefe.ordem == 1) {
            campanha.getGerenciadorChefes().configurarIgorAdaptavel(inicial);
        }

        int nivel = jogador.nivel;
        String especial = chefe.ordem == 2 ? nomeGolpeEspecial(inicial) : null;
        carregar(treinamento ? "Treino com Igor Pain" : "Desafio de " + chefe.nome, () -> {
            if (treinamento) {
                Pokemon adversario = PokemonAPI.carregarPokemonChefe(chefe);
                adversario.definirNivel(nivel);
                return new DadosBatalha(List.of(adversario), null);
            }
            // Preparar inclusive a recompensa antes de avançar a campanha.
            return new DadosBatalha(PokemonAPI.carregarEquipeChefe(chefe),
                    especial == null ? null : PokemonAPI.buscarGolpe(especial));
        }, dados -> {
            if (treinamento) {
                equipePokemon.recuperarEquipe();
                telaBatalha.iniciar(equipePokemon, dados.adversarios().get(0));
                telaBatalha.batalha.definirMultiplicadorExperiencia(100);
            } else {
                telaBatalha.iniciar(equipePokemon, dados.adversarios());
                telaBatalha.batalha.definirNivelRecompensa(chefe.nivelRecompensa);
            }
            golpeEspecial = dados.especial();
            telaBatalha.batalha.definirInventario(inventario);
            chefeEmBatalha = chefe;
        }, () -> dialogo.abrir(chefe.nome,
                "Não foi possível iniciar a batalha.\nVerifique a conexão e fale comigo novamente."));
    }

    private record DadosBatalha(List<Pokemon> adversarios, Golpe especial) {}

    // ========================================
    // 20. PROCESSAR RESULTADO CONTRA CHEFE
    // V7.10.0
    // ========================================

    private void processarResultadoChefe() {

        if (chefeEmBatalha == null ||
            telaBatalha.batalha == null) {

            return;
        }

        Chefe chefe = chefeEmBatalha;
        Golpe premio = golpeEspecial;
        golpeEspecial = null;

        Pokemon jogador =
            telaBatalha.batalha.jogador;

        // Impede processamento duplicado

        chefeEmBatalha = null;

        jogador.resetarStatusBatalha();

        // ========================================
        // 20.0 - RESULTADO CONTRA WILSON
        // ========================================

        if (chefe == campanha.getGerenciadorChefes()
                             .getWilson()) {

            // ====================================
            // VITÓRIA CONTRA WILSON
            // ====================================

            if (telaBatalha.batalha.vitoria) {

                Pokemon mewtwo =
                    telaBatalha.batalha.adversario;

                // Registrar vitória e recompensa

                campanha.registrarVitoriaWilson(mewtwo);

                dialogo.abrir(
                    chefe.nome,
                    chefe.dialogoVitoria
                );

            // ====================================
            // DERROTA CONTRA WILSON
            // ====================================

            } else {

                campanha.registrarDerrotaWilson();

                dialogo.abrir(
                    chefe.nome,
                    chefe.dialogoDerrota
                );
            }

            limparComandos();

            return;
        }

        // ========================================
        // RECUPERAÇÃO APÓS TREINAMENTO
        // ========================================

        if (chefe.ordem == 1 && chefe.foiDerrotado()) {

            equipePokemon.recuperarEquipe();

            System.out.println(
                "HP e PP recuperados apos treinamento!"
            );
        }

        // ========================================
        // 20.1 - VITÓRIA CONTRA O CHEFE
        // ========================================

        if (telaBatalha.batalha.vitoria) {

            boolean primeiraVitoria =
                !chefe.foiDerrotado();

            if (primeiraVitoria) {

                // Registrar vitória na campanha

                campanha.registrarVitoria(chefe);

                // Restaurar também os integrantes que não encerraram a batalha.
                equipePokemon.recuperarEquipe();

                // ================================
                // RECOMPENSA ESPECIAL DE GODTHEUS
                // ================================

                String mensagemVitoria =
                    chefe.dialogoVitoria;

                if (chefe.ordem == 2) {

                    mensagemVitoria += aprenderGolpeEspecial(equipePokemon.getPokemonPrincipal(), premio);
                }

                // Exibir diálogo de vitória

                dialogo.abrir(
                    chefe.nome,
                    mensagemVitoria
                );

            } else {

                // Vitória durante treinamento

                dialogo.abrir(
                    chefe.nome,
                    "Excelente treinamento, Felipe!\n"
                    + "Recuperei completamente seu Pokemon!\n"
                    + "Continue fortalecendo sua equipe!"
                );
            }

            System.out.println(
                "Objetivo atual: "
                + campanha.getObjetivoAtual()
            );

        // ========================================
        // 20.2 - DERROTA CONTRA O CHEFE
        // ========================================

        } else {

            // ====================================
            // GAME OVER CONTRA IGOR PAIN
            // ====================================

            if (chefe.ordem == 1 &&
                !chefe.foiDerrotado()) {

                dialogo.fechar();

                chefePendente = null;

                limparComandos();

                telaGameOver.abrir();

            // ====================================
            // DERROTA DURANTE TREINAMENTO
            // ====================================

            } else if (chefe.ordem == 1 &&
                       chefe.foiDerrotado()) {

                dialogo.abrir(
                    chefe.nome,
                    "Ainda precisamos treinar mais, Felipe!\n"
                    + "Volte a falar comigo para tentar novamente."
                );

            // ====================================
            // DERROTA CONTRA OUTROS CHEFES
            // ====================================

            } else {

                dialogo.abrir(
                    chefe.nome,
                    chefe.dialogoDerrota
                    + "\nVolte para treinar com Igor Pain!"
                );
            }
        }

        // Restabelecer evolução automática

        if (!jogador.evolucaoPendente) {

            jogador.evolucaoAutomatica = true;
        }

        limparComandos();
    }

    // ========================================
    // 21. SOLICITAR REINÍCIO DA CAMPANHA
    // ========================================

    public void solicitarReinicioCampanha() {

        reiniciarSolicitado = true;
    }

    // ========================================
    // 22. REINICIAR CAMPANHA
    // ========================================

    private void reiniciarCampanha() {

        System.out.println("====================");
        System.out.println("REINICIANDO CAMPANHA");
        System.out.println("====================");

        // ====================================
        // 22.1 - LIMPAR COMANDOS
        // ====================================

        limparComandos();

        // ====================================
        // 22.2 - REINICIAR CAMPANHA
        // ====================================

        telaFinal.fechar();
        campanha = new Campanha();

        // Restaurar as cinco Pokébolas iniciais

        inventario.reiniciar();

        // Fechar mochila da campanha anterior

        menuMochila.fechar();

        chefePendente = null;

        chefeEmBatalha = null;

        // Resetar persistência no MySQL
        inicialSalvo = false;
        aguardandoFimEvolucao = false;
        SaveDAO.resetarProgresso(usuarioId);

        // Reiniciar encontros selvagens

        gerenciadorEncontros.reiniciar();

        batalhaSelvagem = false;

        carregamento = null;
        golpeEspecial = null;

        // ====================================
        // 22.3 - REINICIAR EQUIPE POKÉMON
        // ====================================

        // Limpar evoluções da campanha anterior

        filaEvolucoes.clear();

        equipePokemon = new EquipePokemon();

        menuPokemon =
            new MenuPokemon(equipePokemon);

        // ====================================
        // 22.4 - REINICIAR TELAS
        // ====================================

        telaBatalha = new TelaBatalha();

        telaEvolucao = new TelaEvolucao();

        dialogo.fechar();

        // ====================================
        // 22.5 - REINICIAR MAPA
        // ====================================

        mapaAtual = 1;

        tileM.loadMap("/maps/Map001.png");

        cChecker.loadMap001Collisions();

        player.setDefaultValues();

        player.collisionOn = false;
        player.spriteCounter = 0;
        player.spriteNum = 1;

        catraca.bloquearEntrada();
        transicao = new TransicaoMapa(this);

        // ====================================
        // 22.6 - REINICIAR NPCs
        // ====================================

        gerenciadorNPCChefes =
            new GerenciadorNPCChefes(this);

        carregarChefes();

        tioRecepcao = new NPC(this);
        gerenciadorNPC =
            new GerenciadorNPC(this);

        // ====================================
        // 22.7 - SELECIONAR NOVO POKÉMON
        // ====================================

        selecaoPokemon = null;
        carregarIniciais();

        // ====================================
        // 22.8 - FINALIZAR REINÍCIO
        // ====================================

        tileM.updateCamera();

        limparComandos();

        telaGameOver.fechar();

        requestFocusInWindow();
    }

    // ========================================
    // 23. LIMPAR COMANDOS DO TECLADO
    // ========================================

    private void limparComandos() {

        KeyH.upPressed = false;

        KeyH.downPressed = false;

        KeyH.leftPressed = false;

        KeyH.rightPressed = false;

        KeyH.interactPressed = false;
    }

    // ========================================
    // 24. APRENDER GOLPE ESPECIAL
    // V7.4.0 - RECOMPENSA DE GODTHEUS
    // ========================================

    private String nomeGolpeEspecial(Pokemon jogador) {
        return switch (jogador.nome) {
            case "bulbasaur", "ivysaur", "venusaur" -> "razor-leaf";
            case "charmander", "charmeleon", "charizard" -> "flamethrower";
            case "squirtle", "wartortle", "blastoise" -> "water-pulse";
            default -> null;
        };
    }

    private String aprenderGolpeEspecial(Pokemon jogador, Golpe golpe) {
        if (golpe == null || jogador.getGolpes().size() < 3) return "";
        Golpe anterior = jogador.getGolpes().get(2);
        if (!jogador.substituirGolpe(2, golpe)) return "";
        return "\n" + jogador.nome + " esqueceu " + anterior.nome
                + " e aprendeu " + golpe.nome + "!";
    }

    // ========================================
    // 25. SISTEMA DE EVOLUÇÃO UNIVERSAL
    // V7.5.0
    // ========================================

    // ========================================
    // 25.1 - VERIFICAR EVOLUÇÕES DA EQUIPE
    // ========================================

    private void verificarEvolucoesEquipe() {

        filaEvolucoes.clear();

        System.out.println("====================");
        System.out.println("VERIFICANDO EVOLUCOES");
        System.out.println("====================");

        for (Pokemon pokemon :
             equipePokemon.getEquipe()) {

            pokemon.evolucaoPendente =
                pokemon.podeEvoluir();

            if (pokemon.evolucaoPendente) {

                pokemon.evolucaoAutomatica = false;

                filaEvolucoes.offer(pokemon);

                System.out.println(
                    pokemon.nome
                    + " | Nv. " + pokemon.nivel
                    + " | Evolucao: "
                    + pokemon.getProximaEvolucao()
                );

            } else {

                pokemon.evolucaoAutomatica = true;
            }
        }

        System.out.println(
            "Pokemons aguardando evolucao: "
            + filaEvolucoes.size()
        );

        System.out.println("====================");
    }

    // ========================================
    // 25.2 - INICIAR PRÓXIMA EVOLUÇÃO
    // ========================================

    private void iniciarProximaEvolucao() {

        if (telaEvolucao.ativo ||
            telaGameOver.ativo ||
            telaBatalha.ativo ||
            telaBatalha.batalha != null) {

            return;
        }

        while (!filaEvolucoes.isEmpty()) {

            Pokemon pokemon =
                filaEvolucoes.poll();

            if (!pokemon.podeEvoluir()) {

                pokemon.evolucaoPendente = false;

                pokemon.evolucaoAutomatica = true;

                continue;
            }

            limparComandos();

            telaEvolucao.iniciar(pokemon);

            if (telaEvolucao.ativo) {

                return;
            }
        }
    }

    // ========================================
    // 26. SISTEMA DE ENCONTROS SELVAGENS
    // ========================================

    // ========================================
    // 26.1 - VERIFICAR ENCONTRO
    // ========================================

    private boolean verificarEncontroSelvagem(
            int deslocamentoX,
            int deslocamentoY) {

        if (telaBatalha.ativo ||
            telaBatalha.batalha != null ||
            telaEvolucao.ativo ||
            telaGameOver.ativo ||
            dialogo.ativo ||
            menuPokemon.ativo ||
            estaCarregando()) {

            return false;
        }

        // Obter área de colisão de Felipe

        Rectangle areaJogador = new Rectangle(

            player.worldX + player.solidArea.x,

            player.worldY + player.solidArea.y,

            player.solidArea.width,

            player.solidArea.height
        );

        // Verificar se ocorreu um encontro

        boolean encontro =
            gerenciadorEncontros.verificarEncontro(

                mapaAtual,

                areaJogador,

                deslocamentoX,

                deslocamentoY
            );

        if (!encontro) {

            return false;
        }

        return iniciarCarregamentoSelvagem();
    }

    // ========================================
    // 26.2 - INICIAR CARREGAMENTO SELVAGEM
    // ========================================

    private boolean iniciarCarregamentoSelvagem() {

        Pokemon jogador =
            equipePokemon.getPokemonAtivo();

        if (jogador == null) {

            return false;
        }

        // Verificar Pokémon disponível

        if (jogador.estaDerrotado()) {

            int indice =
                equipePokemon.buscarProximoDisponivel();

            if (indice == -1) {

                return false;
            }

            if (!equipePokemon.trocarPokemon(indice)) {

                return false;
            }
        }

        carregar("Encontro selvagem", gerenciadorEncontros::gerarPokemonSelvagem, adversario -> {
            chefeEmBatalha = null;
            chefePendente = null;
            telaBatalha.iniciarSelvagem(equipePokemon, adversario, inventario);
            batalhaSelvagem = true;
        }, () -> {
            gerenciadorEncontros.protegerAposBatalha();
            dialogo.abrir("Encontro selvagem",
                    "Não foi possível carregar o Pokémon.\nVerifique a conexão.");
        });
        return true;
    }

    // ========================================
    // 26.4 - PROCESSAR RESULTADO SELVAGEM
    // ========================================

    private void processarResultadoSelvagem(
            boolean venceu,
            boolean fugiu,
            boolean capturado) {

        batalhaSelvagem = false;

        // Proteção de três passos

        gerenciadorEncontros.protegerAposBatalha();

        // ====================================
        // CAPTURA BEM-SUCEDIDA
        // ====================================

        if (capturado) {

            Pokemon novoPokemon =
                telaBatalha.batalha.adversario;

            System.out.println("====================");
            System.out.println("CAPTURA SELVAGEM CONCLUIDA");
            System.out.println("====================");

            System.out.println(
                "Pokemon capturado: "
                + novoPokemon.nome
            );

            System.out.println(
                "Nivel: " + novoPokemon.nivel
            );

            System.out.println(
                "Raridade: "
                + novoPokemon.getRaridade()
            );

            System.out.println(
                "Equipe: "
                + equipePokemon.getQuantidade()
                + "/" + EquipePokemon.LIMITE_EQUIPE
            );

            System.out.println(
                "Pokebolas restantes: "
                + inventario.getPokebolas()
            );

            System.out.println(
                "Felipe retornou ao mapa!"
            );

            System.out.println("====================");

        // ====================================
        // FUGA BEM-SUCEDIDA
        // ====================================

        } else if (fugiu) {

            System.out.println("====================");
            System.out.println("FUGA SELVAGEM CONCLUIDA");
            System.out.println("====================");

            System.out.println(
                "Felipe retornou ao mapa!"
            );

            System.out.println(
                "Nenhuma experiencia recebida."
            );

        // ====================================
        // VITÓRIA
        // ====================================

        } else if (venceu) {

            System.out.println(
                "Vitoria contra Pokemon selvagem!"
            );

        // ====================================
        // DERROTA
        // ====================================

        } else {

            System.out.println(
                "Derrota contra Pokemon selvagem!"
            );

            if (equipePokemon.todosDerrotados()) {

                equipePokemon.recuperarEquipe();

                player.setDefaultValues();

                tileM.updateCamera();

                dialogo.abrir(
                    "Recuperacao",
                    "Sua equipe ficou sem energia!\n"
                    + "Seus Pokemon foram recuperados."
                );
            }
        }

        limparComandos();
    }

    // ========================================
    // 27. SISTEMA DE MOCHILA
    // V7.9.0
    // ========================================

    // ========================================
    // 27.2 - VERIFICAR SE PODE ABRIR MOCHILA
    // ========================================

    public boolean podeAbrirMochila() {

        return !campanha.jogoEncerrado()
            && !telaGameOver.ativo
            && !reiniciarSolicitado
            && !telaBatalha.ativo
            && telaBatalha.batalha == null
            && !telaEvolucao.ativo
            && filaEvolucoes.isEmpty()
            && !dialogo.ativo
            && !menuPokemon.ativo
            && selecaoPokemon != null
            && !selecaoPokemon.ativo
            && !estaCarregando();
    }

    // ========================================
    // 27.3 - ABRIR OU FECHAR MOCHILA
    // ========================================

    public void alternarMochila() {

        if (menuMochila.ativo) {

            fecharMochila();

            return;
        }

        if (!podeAbrirMochila()) {

            return;
        }

        limparComandos();

        menuMochila.abrir();
    }

    // ========================================
    // 27.4 - FECHAR MOCHILA
    // ========================================

    public void fecharMochila() {

        menuMochila.fechar();

        limparComandos();
    }
}