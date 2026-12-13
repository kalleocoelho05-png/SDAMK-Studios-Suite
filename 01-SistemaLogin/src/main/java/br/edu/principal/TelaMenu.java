package br.edu.principal;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import br.edu.dao.UsuarioDAO;
import br.edu.util.SomUtil;
import br.edu.util.TemaUtil;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

/**
 * Menu Principal V2 da SDAMK Studios.
 * - Exibe avatar circular (foto do MySQL ou iniciais) e saudacao personalizada.
 * - Aplica os 5 temas CSS e efeitos sonoros sincronizados.
 * - Recarrega tema/som/perfil automaticamente ao voltar da Agenda de Contatos.
 * - Abre 02-AgendaContatos e 03-PokeIf via launchers nativos Java 21 (instalador)
 *   ou via JDK local (modo desenvolvimento).
 */
public class TelaMenu {

    // Sobrecarga mantida por compatibilidade com chamadas legadas da V1
    public static void mostrar(Stage stage, String nomeUsuario) {
        Usuario fallback = new Usuario(1, nomeUsuario, nomeUsuario, "", "JOGADOR");
        mostrar(stage, fallback);
    }

    public static void mostrar(Stage stage, Usuario usuarioInicial) {
        final Usuario[] usuarioAtual = new Usuario[] { usuarioInicial };
        final UsuarioDAO usuarioDAO = new UsuarioDAO();

        stage.setTitle("Menu Principal - SDAMK Studios");
        TemaUtil.aplicarIcone(stage);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("menu-root");

        // --- Barra Superior ---
        HBox header = new HBox(12);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);

        Image logo = TemaUtil.carregarIconeSdamk();
        if (logo != null) {
            ImageView ivLogo = new ImageView(logo);
            ivLogo.setFitWidth(34);
            ivLogo.setFitHeight(34);
            ivLogo.setPreserveRatio(false);
            ivLogo.setSmooth(true);
            ivLogo.setClip(new Circle(17, 17, 17));
            header.getChildren().add(ivLogo);
        }

        Label lblMarca = new Label("SDAMK Studios");
        lblMarca.getStyleClass().add("title-section");

        Label badgeV2 = new Label("V2.0");
        badgeV2.getStyleClass().add("badge-accent");

        Region espacoHeader = new Region();
        HBox.setHgrow(espacoHeader, Priority.ALWAYS);

        Button btnConfig = new Button("⚙  Configurações & Perfil");
        btnConfig.getStyleClass().add("btn-secondary");
        SomUtil.anexarSomBotao(btnConfig);

        Button btnSair = new Button("Sair");
        btnSair.getStyleClass().add("btn-danger");
        SomUtil.anexarSomBotao(btnSair);

        header.getChildren().addAll(lblMarca, badgeV2, espacoHeader, btnConfig, btnSair);
        root.setTop(header);

        // --- Conteudo Central ---
        VBox centro = new VBox(24);
        centro.setAlignment(Pos.CENTER);
        centro.setPadding(new Insets(26, 36, 26, 36));

        // Bloco de boas-vindas com Avatar Circular
        HBox blocoUsuario = new HBox(18);
        blocoUsuario.getStyleClass().add("card");
        blocoUsuario.setAlignment(Pos.CENTER_LEFT);
        blocoUsuario.setMaxWidth(640);
        blocoUsuario.setPadding(new Insets(20, 26, 20, 26));

        StackPane avatarWrap = ModalConfiguracoes.criarAvatarCircular(
                usuarioAtual[0].getFotoPerfil(),
                usuarioAtual[0].getNomeExibicao(),
                82
        );

        VBox infoUsuario = new VBox(5);
        Label lblSaudacao = new Label("Olá, " + usuarioAtual[0].getNomeExibicao() + "!");
        lblSaudacao.getStyleClass().add("title-main");

        Label lblDetalhes = new Label(montarSubtituloUsuario(usuarioAtual[0]));
        lblDetalhes.getStyleClass().add("subtitle");

        HBox badgesLinha = new HBox(8);
        badgesLinha.setAlignment(Pos.CENTER_LEFT);
        Label badgePerfil = new Label(usuarioAtual[0].getPerfil());
        badgePerfil.getStyleClass().add("badge-accent");
        badgesLinha.getChildren().add(badgePerfil);

        if (usuarioAtual[0].isContaGoogleVinculada()) {
            Label badgeGoogle = new Label("Google conectado");
            badgeGoogle.getStyleClass().add("badge-status");
            badgesLinha.getChildren().add(badgeGoogle);
        }

        infoUsuario.getChildren().addAll(lblSaudacao, lblDetalhes, badgesLinha);
        blocoUsuario.getChildren().addAll(avatarWrap, infoUsuario);

        // Cards dos Aplicativos
        HBox cardsBox = new HBox(22);
        cardsBox.setAlignment(Pos.CENTER);
        cardsBox.setMaxWidth(640);

        VBox cardAgenda = criarCardModulo(
                "📇",
                "Agenda de Contatos",
                "Gerencie seus contatos privados, sincronizados com seu perfil e tema.",
                "Abrir Agenda",
                () -> abrirAgenda(usuarioAtual[0].getId())
        );

        VBox cardPokeIf = criarCardModulo(
                "🎮",
                "PokéIF (RPG 2D)",
                "Continue sua campanha no IF com salvamento automático no MySQL.",
                "Jogar PokéIF",
                () -> abrirPokeIf(usuarioAtual[0].getId())
        );

        HBox.setHgrow(cardAgenda, Priority.ALWAYS);
        HBox.setHgrow(cardPokeIf, Priority.ALWAYS);
        cardsBox.getChildren().addAll(cardAgenda, cardPokeIf);

        centro.getChildren().addAll(blocoUsuario, cardsBox);
        root.setCenter(centro);

        // --- Rodape ---
        Label lblRodape = new Label("Escolha um módulo para começar • Preferências sincronizadas em tempo real");
        lblRodape.getStyleClass().add("label-muted");
        HBox footer = new HBox(lblRodape);
        footer.getStyleClass().add("footer-bar");
        footer.setAlignment(Pos.CENTER);
        root.setBottom(footer);

        // --- Acoes ---
        Runnable atualizarCabecalhoUsuario = () -> {
            Usuario u = usuarioAtual[0];
            lblSaudacao.setText("Olá, " + u.getNomeExibicao() + "!");
            lblDetalhes.setText(montarSubtituloUsuario(u));
            ModalConfiguracoes.atualizarAvatarContainer(avatarWrap, u.getFotoPerfil(), u.getNomeExibicao(), 82);
        };

        btnConfig.setOnAction(e -> ModalConfiguracoes.mostrar(stage, usuarioAtual[0], atualizado -> {
            usuarioAtual[0] = atualizado;
            atualizarCabecalhoUsuario.run();
        }));

        btnSair.setOnAction(e -> {
            SomUtil.tocarAtencao();
            new Principal().start(stage);
        });

        // Ao voltar para a janela do Menu (ex.: depois de mudar tema/foto na Agenda), sincroniza tudo
        stage.focusedProperty().addListener((obs, estavaFocada, estaFocada) -> {
            if (estaFocada && stage.getScene() != null && stage.getScene().getRoot() == root) {
                TemaUtil.recarregarDoPreferences();
                int id = usuarioAtual[0].getId();
                if (id > 0) {
                    Thread sync = new Thread(() -> {
                        try {
                            Usuario atualizado = usuarioDAO.buscarPorId(id);
                            if (atualizado != null) {
                                TemaUtil.carregarPreferenciasDoBanco(id);
                                Platform.runLater(() -> {
                                    usuarioAtual[0] = atualizado;
                                    atualizarCabecalhoUsuario.run();
                                });
                            }
                        } catch (Exception ignored) {
                        }
                    }, "sdamk-menu-sync");
                    sync.setDaemon(true);
                    sync.start();
                }
            }
        });

        Scene scene = new Scene(root, 840, 640);
        TemaUtil.aplicarTema(scene);
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    private static VBox criarCardModulo(String icone, String titulo, String descricao, String textoBotao, Runnable acao) {
        VBox card = new VBox(12);
        card.getStyleClass().add("menu-card");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(300);
        card.setMinHeight(240);

        Label lblIcone = new Label(icone);
        lblIcone.setStyle("-fx-font-size: 42px;");

        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("title-section");

        Label lblDesc = new Label(descricao);
        lblDesc.getStyleClass().add("subtitle");
        lblDesc.setWrapText(true);
        lblDesc.setAlignment(Pos.CENTER);
        lblDesc.setStyle("-fx-text-alignment: center;");

        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);

        Button btnAbrir = new Button(textoBotao);
        btnAbrir.getStyleClass().add("btn-primary");
        btnAbrir.setMaxWidth(Double.MAX_VALUE);
        SomUtil.anexarSomBotao(btnAbrir);
        btnAbrir.setOnAction(e -> acao.run());

        card.setOnMouseClicked(e -> {
            if (e.getTarget() != btnAbrir) {
                SomUtil.tocarClique();
                acao.run();
            }
        });

        card.getChildren().addAll(lblIcone, lblTitulo, lblDesc, espaco, btnAbrir);
        return card;
    }

    private static String montarSubtituloUsuario(Usuario u) {
        StringBuilder sb = new StringBuilder("@").append(u.getLogin());
        if (u.getEmail() != null && !u.getEmail().isBlank()) {
            sb.append("  •  ").append(u.getEmail());
        }
        return sb.toString();
    }

    // =========================================================================
    // LANCAMENTO DOS MODULOS (02-AgendaContatos e 03-PokeIf)
    // =========================================================================

    private static void abrirAgenda(int usuarioId) {
        try {
            File pastaRaiz = obterPastaRaiz();
            File pastaAgenda = resolverPastaModulo(
                    pastaRaiz,
                    "02-AgendaContatos" + File.separator + "src" + File.separator + "AgendaContatos",
                    "modules" + File.separator + "02-AgendaContatos"
            );

            // 1) Modo Instalador (.exe): usa o launcher nativo jpackage com Java 21 embutido
            File launcherNativo = obterLauncherNativo(pastaRaiz, "SDAMK-Agenda.exe");
            if (launcherNativo != null) {
                ProcessBuilder pb = new ProcessBuilder(
                        launcherNativo.getAbsolutePath(),
                        String.valueOf(usuarioId)
                );
                if (pastaAgenda.isDirectory()) {
                    pb.directory(pastaAgenda);
                }
                iniciarComMonitoramento("Agenda de Contatos", "agenda.log", pb, usuarioId);
                return;
            }

            // 2) Modo Desenvolvimento / JAR: usa java/javaw do JDK local
            File targetClasses = new File(pastaAgenda, "target" + File.separator + "classes");
            File binAgenda = new File(pastaAgenda, "bin");
            File resourcesAgenda = new File(pastaAgenda, ".." + File.separator + ".." + File.separator + "resources");
            File resourcesLocal = new File(pastaAgenda, "resources");

            if (!targetClasses.exists() && !binAgenda.exists()) {
                mostrarAviso("Agenda não encontrada",
                        "Pastas target/classes e bin não encontradas em:\n" + pastaAgenda.getAbsolutePath());
                return;
            }

            List<String> cp = new ArrayList<>();
            if (targetClasses.exists()) {
                cp.add(targetClasses.getAbsolutePath());
            }
            if (binAgenda.exists()) {
                cp.add(binAgenda.getAbsolutePath());
            }
            if (resourcesLocal.exists()) {
                cp.add(resourcesLocal.getAbsolutePath());
            }
            if (resourcesAgenda.exists()) {
                cp.add(resourcesAgenda.getCanonicalPath());
            }

            adicionarJarsPasta(new File(pastaAgenda, "lib"), cp);
            adicionarJarsDoClasspathAtual(cp, false);

            ProcessBuilder pb = new ProcessBuilder(
                    obterExecutavelJava(),
                    "-Dfile.encoding=UTF-8",
                    "-cp", String.join(File.pathSeparator, cp),
                    "br.edu.principal.Principal",
                    String.valueOf(usuarioId)
            );
            pb.directory(pastaAgenda);
            iniciarComMonitoramento("Agenda de Contatos", "agenda.log", pb, usuarioId);

        } catch (Exception ex) {
            ex.printStackTrace();
            SomUtil.tocarErro();
            mostrarAviso("Erro ao abrir Agenda", "Não foi possível iniciar a Agenda:\n" + ex.getMessage());
        }
    }

    private static void abrirPokeIf(int usuarioId) {
        try {
            File pastaRaiz = obterPastaRaiz();
            File pastaPokeIf = resolverPastaModulo(
                    pastaRaiz,
                    "03-PokeIf" + File.separator + "src" + File.separator + "PokeIf",
                    "modules" + File.separator + "03-PokeIf"
            );

            // 1) Modo Instalador (.exe): usa o launcher nativo jpackage com Java 21 embutido
            File launcherNativo = obterLauncherNativo(pastaRaiz, "SDAMK-PokeIF.exe");
            if (launcherNativo != null) {
                ProcessBuilder pb = new ProcessBuilder(
                        launcherNativo.getAbsolutePath(),
                        String.valueOf(usuarioId)
                );
                if (pastaPokeIf.isDirectory()) {
                    pb.directory(pastaPokeIf);
                }
                iniciarComMonitoramento("PokéIF", "pokeif.log", pb, usuarioId);
                return;
            }

            // 2) Modo Desenvolvimento / JAR: usa java/javaw do JDK local
            File binPokeIf = new File(pastaPokeIf, "bin");
            File targetClasses = new File(pastaPokeIf, "target" + File.separator + "classes");
            File resPokeIf = new File(pastaPokeIf, "res");

            if (!binPokeIf.exists() && !targetClasses.exists()) {
                mostrarAviso("PokéIF não encontrado",
                        "Pasta bin não encontrada em:\n" + pastaPokeIf.getAbsolutePath());
                return;
            }

            List<String> cp = new ArrayList<>();
            if (binPokeIf.exists()) {
                cp.add(binPokeIf.getAbsolutePath());
            }
            if (targetClasses.exists()) {
                cp.add(targetClasses.getAbsolutePath());
            }
            if (resPokeIf.exists()) {
                cp.add(resPokeIf.getAbsolutePath());
            }

            adicionarJarsPasta(new File(pastaPokeIf, "lib"), cp);
            adicionarJarsDoClasspathAtual(cp, true);

            ProcessBuilder pb = new ProcessBuilder(
                    obterExecutavelJava(),
                    "-Dfile.encoding=UTF-8",
                    "-cp", String.join(File.pathSeparator, cp),
                    "Principal.Principal",
                    String.valueOf(usuarioId)
            );
            pb.directory(pastaPokeIf);
            iniciarComMonitoramento("PokéIF", "pokeif.log", pb, usuarioId);

        } catch (Exception ex) {
            ex.printStackTrace();
            SomUtil.tocarErro();
            mostrarAviso("Erro ao abrir PokéIF", "Não foi possível iniciar o jogo PokéIF:\n" + ex.getMessage());
        }
    }

    private static void iniciarComMonitoramento(
            String nomeModulo,
            String nomeLog,
            ProcessBuilder pb,
            int usuarioId) throws Exception {

        File pastaLogs = new File(System.getProperty("user.home"), ".sdamk-studios");
        if (!pastaLogs.exists()) {
            pastaLogs.mkdirs();
        }
        File arquivoLog = new File(pastaLogs, nomeLog);

        pb.redirectErrorStream(true);
        pb.redirectOutput(arquivoLog);

        Process proc = pb.start();
        System.out.println("[MENU] " + nomeModulo + " iniciado para usuario_id=" + usuarioId
                + " | log=" + arquivoLog.getAbsolutePath());

        Thread monitor = new Thread(() -> {
            try {
                boolean terminou = proc.waitFor(2500, TimeUnit.MILLISECONDS);
                if (terminou && proc.exitValue() != 0) {
                    String detalhe = "";
                    if (arquivoLog.isFile()) {
                        List<String> linhas = Files.readAllLines(arquivoLog.toPath(), StandardCharsets.UTF_8);
                        int limite = Math.min(18, linhas.size());
                        detalhe = String.join("\n", linhas.subList(0, limite));
                    }
                    final String msgFinal = detalhe.isBlank()
                            ? "Código de saída: " + proc.exitValue()
                            : detalhe;
                    Platform.runLater(() -> {
                        SomUtil.tocarErro();
                        mostrarErroDetalhado("Falha ao abrir " + nomeModulo, msgFinal);
                    });
                }
            } catch (Exception ignored) {
            }
        }, "sdamk-monitor-" + nomeLog);
        monitor.setDaemon(true);
        monitor.start();
    }

    private static File obterLauncherNativo(File pastaRaiz, String nomeExecutavel) {
        if (pastaRaiz == null) {
            return null;
        }
        File direto = new File(pastaRaiz, nomeExecutavel);
        if (direto.isFile()) {
            return direto;
        }
        File pai = pastaRaiz.getParentFile();
        if (pai != null) {
            File noPai = new File(pai, nomeExecutavel);
            if (noPai.isFile()) {
                return noPai;
            }
        }
        return null;
    }

    private static File obterPastaRaiz() {
        try {
            CodeSource cs = TelaMenu.class.getProtectionDomain().getCodeSource();
            if (cs != null && cs.getLocation() != null) {
                File loc = new File(cs.getLocation().toURI());
                File pastaJar = loc.isFile() ? loc.getParentFile() : loc;
                if (pastaJar != null) {
                    if (new File(pastaJar, "02-AgendaContatos").isDirectory()
                            || new File(pastaJar, "03-PokeIf").isDirectory()) {
                        return pastaJar;
                    }
                    File subAppJar = new File(pastaJar, "app");
                    if (new File(subAppJar, "02-AgendaContatos").isDirectory()
                            || new File(subAppJar, "03-PokeIf").isDirectory()) {
                        return subAppJar;
                    }
                    File paiJar = pastaJar.getParentFile();
                    if (paiJar != null && (new File(paiJar, "02-AgendaContatos").isDirectory()
                            || new File(paiJar, "03-PokeIf").isDirectory())) {
                        return paiJar;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        File dirAtual = new File(System.getProperty("user.dir"));

        File subApp = new File(dirAtual, "app");
        if (new File(subApp, "02-AgendaContatos").isDirectory()
                || new File(subApp, "03-PokeIf").isDirectory()) {
            return subApp;
        }

        if (new File(dirAtual, "02-AgendaContatos").isDirectory()
                || new File(dirAtual, "03-PokeIf").isDirectory()) {
            return dirAtual;
        }

        File pai = dirAtual.getParentFile();
        return (pai != null) ? pai : dirAtual;
    }

    private static File resolverPastaModulo(File pastaRaiz, String caminhoDev, String caminhoDist) {
        File dev = new File(pastaRaiz, caminhoDev);
        if (dev.exists()) {
            return dev;
        }
        File dist = new File(pastaRaiz, caminhoDist);
        if (dist.exists()) {
            return dist;
        }
        return dev;
    }

    private static String obterExecutavelJava() {
        String javaHome = System.getProperty("java.home");
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        if (windows) {
            File javaw = new File(javaHome, "bin" + File.separator + "javaw.exe");
            if (javaw.exists()) {
                return javaw.getAbsolutePath();
            }
            File java = new File(javaHome, "bin" + File.separator + "java.exe");
            if (java.exists()) {
                return java.getAbsolutePath();
            }
            return "javaw";
        }
        File javaUnix = new File(javaHome, "bin" + File.separator + "java");
        return javaUnix.exists() ? javaUnix.getAbsolutePath() : "java";
    }

    private static void adicionarJarsPasta(File pastaLib, List<String> cp) {
        if (pastaLib == null || !pastaLib.isDirectory()) {
            return;
        }
        File[] arquivos = pastaLib.listFiles((dir, name) -> name.toLowerCase().endsWith(".jar"));
        if (arquivos == null) {
            return;
        }
        for (File jar : arquivos) {
            String caminho = jar.getAbsolutePath();
            if (!cp.contains(caminho)) {
                cp.add(caminho);
            }
        }
    }

    private static void adicionarJarsDoClasspathAtual(List<String> cp, boolean somenteMysql) {
        String classpathAtual = System.getProperty("java.class.path", "");
        for (String entrada : classpathAtual.split(Pattern.quote(File.pathSeparator))) {
            String lower = entrada.toLowerCase();
            if (!lower.endsWith(".jar")) {
                continue;
            }
            boolean ehFatJar = lower.contains("sdamk-studios");
            if (somenteMysql && !ehFatJar && !lower.contains("mysql") && !lower.contains("protobuf")) {
                continue;
            }
            if (!cp.contains(entrada)) {
                cp.add(entrada);
            }
        }
    }

    private static void mostrarAviso(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        TemaUtil.aplicarTema(alert.getDialogPane().getScene());
        Stage alertStage = (Stage) alert.getDialogPane().getScene().getWindow();
        TemaUtil.aplicarIcone(alertStage);
        alert.showAndWait();
    }

    private static void mostrarErroDetalhado(String titulo, String detalhe) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText("O módulo encerrou inesperadamente:");

        TextArea area = new TextArea(detalhe);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefWidth(560);
        area.setPrefHeight(240);
        alert.getDialogPane().setContent(area);

        TemaUtil.aplicarTema(alert.getDialogPane().getScene());
        Stage alertStage = (Stage) alert.getDialogPane().getScene().getWindow();
        TemaUtil.aplicarIcone(alertStage);
        alert.showAndWait();
    }
}
